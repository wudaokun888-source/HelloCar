package io.github.hypercar.shizuku

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import io.github.hypercar.session.AsyncLogcat as Log
import java.io.File
import java.security.MessageDigest

/**
 * 内置的 Shizuku 安装包（`assets/shizuku/shizuku.apk`）。
 *
 * 包是 Shizuku 官方构建的原样整包（包名 `moe.shizuku.privileged.api`、签名 CN=Rikka、
 * 图标与应用名都不改），遵循其 Apache-2.0 许可原样再分发；许可证随
 * `assets/licenses` 一并提供。`version.txt` 记录 tag/versionCode/size/sha256，装机前
 * 逐字节校验，资产被替换或解包损坏时宁可失败也不去装一个来路不明的包。
 *
 * 升级内置包只改 assets 与 `tools/shizuku-bundle.sh` 的输出，不动这里。
 */
object ShizukuBundle {
    /** Shizuku 的包名（官方发布，不可改）。 */
    const val PACKAGE = "moe.shizuku.privileged.api"

    private const val TAG = "SHIZUKU-BUNDLE"
    private const val DIR = "shizuku"
    private const val APK = "shizuku.apk"
    private const val META = "version.txt"

    /** `version.txt` 的内容。versionCode 用于和已装版本比新旧。 */
    data class Bundled(
        val tag: String,
        val versionName: String,
        val versionCode: Long,
        val size: Long,
        val sha256: String,
    )

    /** [install] 的结果，UI 据此决定下一步（引导授权 / 直接进 Shizuku）。 */
    sealed interface Launch {
        /** 系统安装器已拉起。 */
        data object Started : Launch

        /** 缺「安装未知应用」权限，已引导去设置；回来后重试即可。 */
        data object NeedUnknownSources : Launch

        /** 内置包不存在或校验不过（构建配置错误，不该在正式包里出现）。 */
        data object MissingAsset : Launch

        /** 拉起失败，附原因。 */
        data class Failed(val reason: String) : Launch
    }

    /** 读内置包元数据；正常包里必然存在。 */
    fun bundled(context: Context): Bundled? = runCatching {
        val map = context.assets.open("$DIR/$META").bufferedReader().use { reader ->
            reader.readLines().mapNotNull { line ->
                val i = line.indexOf('=')
                if (i <= 0) null else line.substring(0, i).trim() to line.substring(i + 1).trim()
            }.toMap()
        }
        Bundled(
            tag = map["tag"] ?: return@runCatching null,
            versionName = map["versionName"] ?: return@runCatching null,
            versionCode = map["versionCode"]?.toLongOrNull() ?: return@runCatching null,
            size = map["size"]?.toLongOrNull() ?: return@runCatching null,
            sha256 = map["sha256"] ?: return@runCatching null,
        )
    }.getOrNull()

    /** 已装 Shizuku 的 versionCode；未安装为 null。 */
    fun installedVersionCode(context: Context): Long? = runCatching {
        val info = context.packageManager.getPackageInfo(PACKAGE, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
    }.getOrNull()

    fun installedVersionName(context: Context): String? = runCatching {
        context.packageManager.getPackageInfo(PACKAGE, 0).versionName
    }.getOrNull()

    /** 未安装，或内置包比已装的新。 */
    fun needsInstall(context: Context): Boolean {
        val bundled = bundled(context) ?: return false
        val installed = installedVersionCode(context) ?: return true
        return bundled.versionCode > installed
    }

    /**
     * 把内置包解到 cache 并拉起系统安装器。**必须不在主线程调用**（读 assets + 算 sha256）。
     *
     * 小米/三星对「其他应用发起的安装」会额外弹一次风险确认，这是系统行为，不是失败。
     */
    fun install(context: Context): Launch {
        val bundled = bundled(context) ?: return Launch.MissingAsset
        if (!context.packageManager.canRequestPackageInstalls()) return Launch.NeedUnknownSources
        val apk = prepare(context, bundled) ?: return Launch.MissingAsset
        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
        }.getOrElse { return Launch.Failed("FileProvider: ${it.message}") }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            Log.i(TAG, "拉起安装器 versionName=${bundled.versionName} size=${apk.length()} versionCode=${bundled.versionCode}")
            Launch.Started
        }.getOrElse {
            Log.e(TAG, "拉起安装器失败 ${it.javaClass.simpleName}: ${it.message}")
            Launch.Failed(it.message ?: it.javaClass.simpleName)
        }
    }

    /** 「安装未知应用」授权页（部分 ROM 落到安全设置总页）。 */
    fun openUnknownSourcesSettings(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    /** cache 里可直接安装的包；已存在且校验通过就复用，省一次 2.5 MB 拷贝。 */
    private fun prepare(context: Context, bundled: Bundled): File? {
        val target = File(context.cacheDir, "$DIR/$APK")
        if (target.isFile && target.length() == bundled.size && sha256(target) == bundled.sha256) return target
        val dir = target.parentFile ?: return null
        dir.mkdirs()
        // 同目录 .part → rename，避免装到一半的残包被判成有效。
        val partial = File(dir, "$APK.part")
        partial.delete()
        runCatching {
            context.assets.open("$DIR/$APK").use { input -> partial.outputStream().use { input.copyTo(it) } }
        }.onFailure {
            partial.delete()
            Log.e(TAG, "解出内置包失败 ${it.javaClass.simpleName}: ${it.message}")
            return null
        }
        val actual = partial.length()
        val digest = sha256(partial)
        if (actual != bundled.size || digest != bundled.sha256) {
            partial.delete()
            Log.e(TAG, "内置包校验失败 size=$actual/${bundled.size} sha256=$digest/${bundled.sha256}")
            return null
        }
        target.delete()
        if (!partial.renameTo(target)) {
            partial.delete()
            Log.e(TAG, "内置包落盘失败 rename 未成功")
            return null
        }
        return target
    }

    private fun sha256(file: File): String? = runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }.getOrNull()
}
