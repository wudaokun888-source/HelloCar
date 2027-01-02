package io.github.hypercar.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.repeatOnLifecycle
import io.github.hypercar.R
import io.github.hypercar.ui.theme.ElectricCyan
import io.github.hypercar.ui.theme.SurfaceDialog
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import io.github.hypercar.update.InstallState
import io.github.hypercar.update.ReleaseInfo
import io.github.hypercar.update.UpdateCenter
import io.github.hypercar.update.UpdateInstaller

internal fun openUpdateBrowser(context: Context, info: ReleaseInfo) {
    for (url in listOfNotNull(info.apkUrl, info.pageUrl)) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
            return
        } catch (_: RuntimeException) {
            // Try the release page if there is no handler for a direct APK link.
        }
    }
    Toast.makeText(context, R.string.phone_update_no_browser, Toast.LENGTH_SHORT).show()
}

/**
 * 弹窗外壳：自绘而不是用 Material AlertDialog。
 * 一是容器必须是实底（[SurfaceDialog]），任何半透明底盖在首页上都会让文字叠在一起；
 * 二是窄屏上三个按钮横排会挤成一行，这里统一改成每行一个按钮的纵向排布。
 */
@Composable
private fun UpdateDialogShell(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    body: @Composable ColumnScope.() -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = modifier.fillMaxWidth(0.9f).widthIn(max = 340.dp),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceDialog,
            tonalElevation = 0.dp,
            shadowElevation = 22.dp,
        ) {
            Column {
                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        title,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    body()
                }
                HorizontalDivider(thickness = 0.5.dp, color = TextSecondary.copy(alpha = 0.18f))
                buttons()
            }
        }
    }
}

/** 弹窗按钮：整行可点、高 48dp 命中区、居中文字、按钮之间一条发丝线。 */
@Composable
private fun DialogAction(
    label: String,
    emphasize: Boolean,
    onClick: () -> Unit,
) {
    Column {
        Text(
            label,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .heightIn(min = 48.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            color = if (emphasize) ElectricCyan else TextSecondary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
        )
        HorizontalDivider(thickness = 0.5.dp, color = TextSecondary.copy(alpha = 0.18f))
    }
}

@Composable
internal fun UpdateDialogs() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val lifecycle by owner.lifecycle.currentStateAsState()
    val pending by UpdateCenter.startupOffer.collectAsStateWithLifecycle()
    val install by UpdateInstaller.state.collectAsStateWithLifecycle()
    var offer by remember { mutableStateOf<ReleaseInfo?>(null) }
    LaunchedEffect(owner) {
        UpdateInstaller.restore(context.applicationContext)
        // singleTask can keep this composition alive across many foreground launches.
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            UpdateCenter.check(context, startup = true)
        }
    }
    install?.let {
        InstallDialog(it)
        return
    }
    val info = offer ?: pending?.takeIf { lifecycle == Lifecycle.State.RESUMED } ?: return
    val titles = remember(info) { info.updateTitles() }
    UpdateDialogShell(
        // Don't consume a reminder if the Activity stops before the dialog is laid out.
        modifier = Modifier.onGloballyPositioned {
            if (offer == null && owner.lifecycle.currentState == Lifecycle.State.RESUMED &&
                UpdateInstaller.state.value == null && UpdateCenter.takeStartupOffer(context, info)) {
                offer = info
            }
        },
        title = stringResource(R.string.phone_new_version_available, info.version),
        onDismiss = { offer = null },
        body = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.phone_installed_version, UpdateCenter.currentVersion),
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                titles.forEach { title ->
                    Text(
                        if (titles.size > 1) "• $title" else title,
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        buttons = {
            DialogAction(
                label = stringResource(if (info.apkUrl != null) R.string.phone_download_update else R.string.phone_open_release_page),
                emphasize = true,
            ) {
                offer = null
                if (info.apkUrl != null) UpdateInstaller.download(context, info)
                else openUpdateBrowser(context, info)
            }
            if (info.apkUrl != null) {
                DialogAction(label = stringResource(R.string.phone_update_browser), emphasize = false) {
                    offer = null
                    openUpdateBrowser(context, info)
                }
            }
            DialogAction(label = stringResource(R.string.phone_later), emphasize = false) { offer = null }
        },
    )
}

@Composable
private fun InstallDialog(state: InstallState) {
    val context = LocalContext.current
    if (state is InstallState.Downloading) return
    val ready = state as? InstallState.Ready
    var installError by remember(ready) { mutableStateOf(false) }
    var allowed by remember(ready) { mutableStateOf(ready != null && context.packageManager.canRequestPackageInstalls()) }
    fun install() {
        if (ready == null || UpdateInstaller.state.value !== ready) return
        runCatching {
            context.startActivity(UpdateInstaller.installIntent(context, ready))
            UpdateInstaller.close(context)
        }.onFailure { installError = true }
    }
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        allowed = context.packageManager.canRequestPackageInstalls()
        if (allowed) install()
    }
    UpdateDialogShell(
        title = "HelloCar ${state.info.version}",
        onDismiss = { UpdateInstaller.close(context) },
        body = {
            val message = when {
                state is InstallState.Failed -> stringResource(if (state.verification)
                    R.string.phone_update_invalid else R.string.phone_update_download_failed)
                else -> stringResource(when {
                    installError -> R.string.phone_update_install_failed
                    !allowed -> R.string.phone_update_allow_install
                    else -> R.string.phone_update_ready
                })
            }
            Text(
                message,
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        },
        buttons = {
            when (state) {
                is InstallState.Downloading -> Unit
                is InstallState.Failed -> DialogAction(
                    label = stringResource(R.string.phone_update_retry),
                    emphasize = true,
                ) { UpdateInstaller.download(context, state.info) }

                is InstallState.Ready -> DialogAction(
                    label = stringResource(if (allowed) R.string.phone_update_install else R.string.phone_open_settings),
                    emphasize = true,
                ) {
                    allowed = context.packageManager.canRequestPackageInstalls()
                    if (allowed) install()
                    else runCatching {
                        settings.launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
                    }.onFailure { installError = true }
                }
            }
            if (state is InstallState.Failed) {
                DialogAction(label = stringResource(R.string.phone_update_browser), emphasize = false) {
                    UpdateInstaller.close(context)
                    openUpdateBrowser(context, state.info)
                }
            }
            DialogAction(
                label = stringResource(if (ready != null) R.string.phone_later else R.string.phone_cancel),
                emphasize = false,
            ) { UpdateInstaller.close(context) }
        },
    )
}
