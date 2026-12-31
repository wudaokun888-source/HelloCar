package io.github.hypercar.ui.screens

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.hypercar.ui.components.LocalFloatingNavBarClearance
import io.github.hypercar.R
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.hypercar.core.localizedStatus
import io.github.hypercar.settings.SettingsStore
import io.github.hypercar.ui.components.CapsuleButton
import io.github.hypercar.ui.components.GlassPanel
import io.github.hypercar.ui.components.InfoRow
import io.github.hypercar.ui.components.SectionLabel
import io.github.hypercar.ui.theme.CoralError
import io.github.hypercar.ui.theme.MintGreen
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import io.github.hypercar.update.UpdateCenter
import io.github.hypercar.update.UpdateUiState
import io.github.hypercar.update.UpdateInstaller
import io.github.hypercar.update.InstallState
import io.github.hypercar.update.UpdateDownloadService
import io.github.hypercar.ui.openUpdateBrowser

internal const val SUPPORT_EMAIL = "Cadillac.Club"
internal const val PROJECT_URL = "https://github.com/wudaokun888-source/HelloCar"
/** 赞赏主页（爱发电等）。留空则只显示赞赏码，不显示网页入口。 */
internal const val SPONSOR_URL = ""

/**
 * 「关于」页（独立 Tab，位于诊断之后）：版本信息、作者、仓库、以及更新检查。
 *
 * 更新检查逻辑在 [UpdateCenter]，这里只负责呈现：空闲 / 检查中 / 已最新 / 有新版本 / 失败。
 * 启动时的自动检查与弹窗仍在 MainActivity（与页面无关）。
 */
@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    onOpenDiagnostics: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val state by UpdateCenter.state.collectAsStateWithLifecycle()
    val checking = state is UpdateUiState.Checking
    var versionTaps by remember { mutableIntStateOf(0) }
    var lastVersionTap by remember { mutableLongStateOf(0L) }
    var showSupportQr by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ---- 品牌头（V3：居中英雄卡） ----
        GlassPanel(contentPadding = PaddingValues(vertical = 24.dp, horizontal = 20.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colorResource(R.color.ic_launcher_background)),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_glyph),
                        contentDescription = stringResource(R.string.phone_hypercar_logo),
                        modifier = Modifier.fillMaxSize().scale(1.28f),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "HelloCar",
                    style = HigType.title1,
                    color = TextPrimary,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.phone_about_summary),
                    style = HigType.footnote,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = UpdateCenter.currentVersion,
                    style = HigType.caption1.copy(fontWeight = FontWeight.Medium),
                    color = TextSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(HigRadius.capsule))
                        .background(LocalAppPalette.current.inset)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        // ---- 版本 ----
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(text = stringResource(R.string.phone_version))
            GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                InfoRow(label = stringResource(R.string.phone_installed_version_label), value = UpdateCenter.currentVersion)
                InfoRow(label = "versionCode", value = UpdateCenter.currentBuild.toString(), emphasizeClick = false) {
                    if (!SettingsStore.developerMenuVisible) {
                        val now = SystemClock.uptimeMillis()
                        if (now - lastVersionTap > 2_000L) versionTaps = 0
                        lastVersionTap = now
                        if (++versionTaps == 10) {
                            versionTaps = 0
                            SettingsStore.showDeveloperMenu()
                            Toast.makeText(context, R.string.phone_developer_mode_enabled, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                InfoRow(label = stringResource(R.string.phone_core), value = "Rust · arm64-v8a")
            }
        }

        // ---- 关于 ----
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(text = stringResource(R.string.phone_about))
            GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                InfoRow(label = stringResource(R.string.phone_author), value = "凯迪小拉克")
                InfoRow(label = "抖音号", value = SUPPORT_EMAIL) {
                    context.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("Douyin", SUPPORT_EMAIL))
                    Toast.makeText(context, "已复制 $SUPPORT_EMAIL，正在打开抖音…", Toast.LENGTH_SHORT).show()
                    openDouyin(context, SUPPORT_EMAIL)
                }
                InfoRow(
                    label = stringResource(R.string.phone_source_repository),
                    value = "github.com/wudaokun888-source/HelloCar",
                    onClick = { openUrl(context, PROJECT_URL) },
                )
                InfoRow(label = stringResource(R.string.phone_update_source), value = "GitHub Releases")
            }
        }

        // ---- 赞赏支持 ----
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(text = stringResource(R.string.phone_support_section))
            GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.phone_support_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                CapsuleButton(
                    text = stringResource(R.string.phone_support_action),
                    onClick = { showSupportQr = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // ---- 诊断与日志（从底栏移到这里，避免主界面拥挤） ----
        if (onOpenDiagnostics != null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(text = "诊断与日志")
                GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = "查看实时运行日志、性能指标，导出日志排查问题。",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CapsuleButton(
                        text = "打开诊断",
                        onClick = onOpenDiagnostics,
                        modifier = Modifier.fillMaxWidth(),
                        filled = false,
                    )
                }
            }
        }

        // ---- 更新 ----
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(text = stringResource(R.string.phone_updates))
            GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                val install by UpdateInstaller.state.collectAsStateWithLifecycle()
                val downloading = install as? InstallState.Downloading
                if (downloading != null) {
                    val percent = downloading.percent
                    val text = when {
                        !downloading.waiting -> stringResource(R.string.phone_update_progress, percent)
                        percent == 0 -> stringResource(R.string.phone_update_connecting)
                        else -> stringResource(R.string.phone_update_waiting, percent)
                    }
                    Text(text, color = TextSecondary)
                    CapsuleButton(text = stringResource(R.string.phone_cancel),
                        onClick = { UpdateDownloadService.cancel(context, downloading) }, filled = false)
                } else when (val s = state) {
                    is UpdateUiState.Available -> {
                        Text(
                            text = stringResource(R.string.phone_update_available_versions, s.info.version, UpdateCenter.currentVersion),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MintGreen,
                        )
                        if (s.info.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = s.info.notes.take(400),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        CapsuleButton(
                            text = if (s.info.apkUrl != null) stringResource(R.string.phone_download_update) else stringResource(R.string.phone_open_release_page),
                            onClick = {
                                if (s.info.apkUrl != null) UpdateInstaller.download(context, s.info)
                                else openUrl(context, s.info.pageUrl)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            filled = true,
                            containerColor = MintGreen,
                        )
                        if (s.info.apkUrl != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            CapsuleButton(text = stringResource(R.string.phone_update_browser),
                                onClick = { openUpdateBrowser(context, s.info) },
                                modifier = Modifier.fillMaxWidth(), filled = false)
                        }
                    }

                    is UpdateUiState.UpToDate -> Text(
                        text = stringResource(R.string.phone_up_to_date, s.latest),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    is UpdateUiState.Failed -> Text(
                        text = stringResource(R.string.phone_update_check_failed, s.message.localizedStatus()),
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )

                    UpdateUiState.Checking -> Text(
                        text = stringResource(R.string.phone_checking_for_updates),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    UpdateUiState.Idle -> Text(
                        text = stringResource(R.string.phone_update_source_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                CapsuleButton(
                    text = if (checking) stringResource(R.string.phone_checking) else stringResource(R.string.phone_check_for_updates),
                    onClick = { UpdateCenter.check(context) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !checking,
                    filled = false,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp + LocalFloatingNavBarClearance.current))
    }

    if (showSupportQr) {
        Dialog(onDismissRequest = { showSupportQr = false }) {
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.phone_support_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1B1B1F),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.phone_support_dialog_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5A5A66),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Image(
                    painter = painterResource(R.drawable.qr_reward),
                    contentDescription = stringResource(R.string.phone_support_dialog_title),
                    modifier = Modifier.size(252.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.phone_support_dialog_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8A8A96),
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                CapsuleButton(
                    text = stringResource(R.string.phone_support_save_wechat),
                    onClick = {
                        val saved = saveRewardQr(context)
                        val wx = context.packageManager.getLaunchIntentForPackage("com.tencent.mm")
                        Toast.makeText(
                            context,
                            if (saved) context.getString(R.string.phone_support_saved_toast)
                            else context.getString(R.string.phone_support_save_failed_toast),
                            Toast.LENGTH_LONG,
                        ).show()
                        if (wx != null) {
                            showSupportQr = false
                            runCatching { context.startActivity(wx.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (SPONSOR_URL.isNotBlank()) {
                    CapsuleButton(
                        text = stringResource(R.string.phone_support_web_action),
                        onClick = {
                            showSupportQr = false
                            openUrl(context, SPONSOR_URL)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        filled = false,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                CapsuleButton(
                    text = stringResource(R.string.phone_support_close),
                    onClick = { showSupportQr = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/** 打开抖音：优先用 App 内搜索直达该账号卡片，未安装抖音则退回网页搜索。 */
private fun openDouyin(context: android.content.Context, keyword: String) {
    val deep = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("snssdk1128://search?keyword=" + Uri.encode(keyword)),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (context.packageManager.resolveActivity(deep, 0) != null) {
        runCatching { context.startActivity(deep) }
    } else {
        openUrl(context, "https://www.douyin.com/search/" + Uri.encode(keyword))
    }
}

/** 把赞赏码写进相册（Android 29+ 免存储权限），便于微信"扫一扫 → 相册"直接识别。 */
private fun saveRewardQr(context: android.content.Context): Boolean = runCatching {
    val bitmap = android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.qr_reward)
        ?: return false
    val values = android.content.ContentValues().apply {
        put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "HelloCar_reward.png")
        put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/HelloCar")
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: return false
    resolver.openOutputStream(uri)?.use { out ->
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
    } ?: return false
    true
}.getOrDefault(false)

