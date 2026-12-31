@file:Suppress("DEPRECATION")
package io.github.hypercar.ui.v4

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import io.github.hypercar.BuildConfig
import io.github.hypercar.R
import io.github.hypercar.core.LinkState
import io.github.hypercar.core.PipelineDiagnostics
import io.github.hypercar.core.SessionSnapshot
import io.github.hypercar.headunit.ElectricVehicleProfile
import io.github.hypercar.headunit.HeadUnitProfiles
import io.github.hypercar.settings.ProjectionTarget
import io.github.hypercar.settings.SettingsRevision
import io.github.hypercar.core.localizedStatus
import io.github.hypercar.settings.SettingsStore
import io.github.hypercar.ui.components.CapsuleButton
import io.github.hypercar.ui.components.ConnectionStageCard
import io.github.hypercar.ui.components.GlassPanel
import io.github.hypercar.ui.components.glassPanel
import io.github.hypercar.ui.components.SectionLabel
import io.github.hypercar.ui.components.StatGrid
import io.github.hypercar.ui.screens.AppLanguageSetting
import io.github.hypercar.ui.screens.AppearanceSection
import io.github.hypercar.ui.screens.AudioSection
import io.github.hypercar.ui.screens.AutoConnectSection
import io.github.hypercar.ui.screens.BitrateSection
import io.github.hypercar.ui.screens.CarSourceSection
import io.github.hypercar.ui.screens.CarUiSection
import io.github.hypercar.ui.screens.ElectricVehicleSettings
import io.github.hypercar.ui.screens.FirstConnectGuideCard
import io.github.hypercar.ui.screens.HeadUnitPickerScreen
import io.github.hypercar.ui.screens.HeadUnitSection
import io.github.hypercar.ui.screens.IdentitySection
import io.github.hypercar.ui.screens.PermissionSettingsSection
import io.github.hypercar.ui.screens.PhoneModelSection
import io.github.hypercar.ui.screens.ProjectionAppsDialog
import io.github.hypercar.ui.screens.ProjectionHelpCard
import io.github.hypercar.ui.screens.ReceiverPairingRecoveryCard
import io.github.hypercar.ui.screens.ResetPairingSection
import io.github.hypercar.ui.screens.ResolutionSection
import io.github.hypercar.ui.screens.ScreenResourceSection
import io.github.hypercar.ui.screens.ShizukuSection
import io.github.hypercar.ui.screens.SwitchRow
import io.github.hypercar.ui.screens.TargetCarSection
import io.github.hypercar.ui.screens.VoiceAssistantSettingsSection
import io.github.hypercar.ui.theme.HigIconTile
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.HigSpacing
import io.github.hypercar.ui.theme.HigTint
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import io.github.hypercar.update.UpdateCenter

/** V4 目的地。设置抽屉与首页瓦片共用同一套枚举。 */
enum class PilotPage(@StringRes val title: Int) {
    Root(R.string.phone_settings),
    Car(R.string.phone_my_head_unit),
    HeadUnitPicker(R.string.phone_choose_a_head_unit_profile),
    ElectricVehicle(R.string.phone_electric_vehicles),
    Display(R.string.phone_display_and_sound),
    CarUi(R.string.phone_car_ui),
    Appearance(R.string.phone_appearance),
    Permissions(R.string.phone_permissions_and_background),
    Advanced(R.string.phone_advanced_settings),
    Detail(R.string.phone_pilot_runtime_detail),
    Guide(R.string.phone_pilot_connection_guide),
    Diagnostics(R.string.phone_diagnostics),
    About(R.string.phone_about),
}

/**
 * V4 设置抽屉
 * ---------------------------------------------------------------------------
 * V3 是「底部第 2 个 Tab + 两列图标瓦片 + 逐层点进二级页」。
 * V4 改成 iOS 设置那样的**全高抽屉 + 分组索引列表**：
 *  · 每行右侧直接显示当前值（车机档案、画面、权限剩余数、诊断记录状态、版本号），
 *    不用点进去才知道现在是什么配置；
 *  · 顶部搜索框可一次命中全部设置项（新增能力，V3 没有）；
 *  · 分组页眉 + 组内发丝分隔线，标题 17、值 13 灰，行高 ≥ 52dp；
 *  · 二级页在抽屉内 push，返回手势/返回键都回索引页。
 * 诊断、关于不再占底部 Tab，作为索引页末两行进入。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilotSettingsSheet(
    startup: io.github.hypercar.session.StartupReadiness,
    snapshot: SessionSnapshot,
    permissions: io.github.hypercar.perm.PermissionSummary,
    linkConnected: Boolean,
    initialPage: PilotPage,
    onRefreshSetup: () -> Unit,
    onStop: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenAbout: () -> Unit,
    onDismiss: () -> Unit,
) {
    val p = LocalAppPalette.current
    var pageName by rememberSaveable { mutableStateOf(initialPage.name) }
    var electricProfile by rememberSaveable { mutableStateOf(ElectricVehicleProfile.Yadea.name) }
    var query by rememberSaveable { mutableStateOf("") }
    var guideExpanded by rememberSaveable { mutableStateOf(true) }
    val pickerState = rememberSaveableStateHolder()
    val revision = SettingsRevision.value
    val target = remember(revision) { SettingsStore.projectionTarget }
    val themeMode = remember(revision) { SettingsStore.appThemeMode }
    val developerMode = remember(revision) { SettingsStore.developerModeEnabled }
    val developerMenuVisible = remember(revision) { SettingsStore.developerMenuVisible }
    val isSelfRenderedUi = startup.source == "car_ui"
    val page = PilotPage.entries.firstOrNull {
        it.name == pageName && (it != PilotPage.CarUi || isSelfRenderedUi)
    } ?: PilotPage.Root
    fun open(destination: PilotPage) {
        query = ""
        pageName = destination.name
    }

    val handleRow: (PilotPage) -> Unit = { destination ->
        when (destination) {
            PilotPage.Diagnostics -> onOpenDiagnostics()
            PilotPage.About -> onOpenAbout()
            else -> open(destination)
        }
    }

    // 抽屉自己接管返回键：二级页 → 索引，索引 → 关闭。
    // 用自绘全屏浮层而不是 ModalBottomSheet：后者的返回回调在对话框窗口层，
    // 会抢在组件树的 BackHandler 之前把整层关掉，导致索引页被跳过。
    var closing by remember { mutableStateOf(false) }
    val reveal = remember { Animatable(0f) }
    fun requestClose() {
        if (!closing) closing = true
    }
    LaunchedEffect(Unit) {
        if (reveal.value < 1f) reveal.animateTo(1f, tween(280))
    }
    LaunchedEffect(closing) {
        if (closing) {
            reveal.animateTo(0f, tween(200))
            onDismiss()
        }
    }
    BackHandler {
        if (page == PilotPage.Root) requestClose() else open(PilotPage.Root)
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(p.scrim.copy(alpha = p.scrim.alpha * reveal.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { requestClose() },
        )
        val sheetColor = p.background
        Surface(
            color = sheetColor,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, ((1f - reveal.value) * 1200f).roundToInt()) },
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = HigSpacing.pageHorizontal),
        ) {
            // 顶部抓握条：保留 iOS 全屏面板的手感提示
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(p.outline),
                )
            }
            when (page) {
                PilotPage.Root -> IndexHeader(onDismiss = { requestClose() })
                else -> PageHeader(title = stringResource(page.title), onBack = { open(PilotPage.Root) })
            }

            if (page == PilotPage.Root) {
                SearchField(query = query, onQueryChange = { query = it })
                Spacer(Modifier.height(6.dp))
            }

            if (page == PilotPage.HeadUnitPicker) {
                pickerState.SaveableStateProvider(PilotPage.HeadUnitPicker.name) {
                    HeadUnitPickerScreen(
                        connected = linkConnected,
                        onOpenElectricVehicle = {
                            electricProfile = it.name
                            open(PilotPage.ElectricVehicle)
                        },
                        onClose = {
                            pickerState.removeState(PilotPage.HeadUnitPicker.name)
                            open(PilotPage.Car)
                        },
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (page) {
                        PilotPage.Root -> {
                            val context = LocalContext.current
                            val profileLabel = remember(revision) {
                                HeadUnitProfiles.selection().displayLabel(context)
                            }
                            val pendingChecks = listOf(
                                !permissions.nearby,
                                permissions.locationRequired && !permissions.location,
                                permissions.notificationRequired && !permissions.notification,
                                !permissions.overlay,
                                !permissions.batteryWhitelisted,
                                !permissions.notificationAccess,
                                permissions.autostart == false,
                            ).count { it }
                            val rows = buildList {
                                add(
                                    SettingRow(
                                        Icons.Rounded.DirectionsCar, HigTint.indigo,
                                        stringResource(R.string.phone_my_head_unit), profileLabel,
                                        PilotPage.Car,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.AspectRatio, HigTint.teal,
                                        stringResource(R.string.phone_display_and_sound),
                                        "${SettingsStore.videoWidth}×${SettingsStore.videoHeight} · ${SettingsStore.videoFps} fps",
                                        PilotPage.Display,
                                    )
                                )
                                if (isSelfRenderedUi) add(
                                    SettingRow(
                                        Icons.Rounded.DesktopWindows, HigTint.purple,
                                        stringResource(R.string.phone_car_ui), null, PilotPage.CarUi,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.ChevronRight, HigTint.slate,
                                        stringResource(R.string.phone_pilot_connection_guide), null,
                                        PilotPage.Guide,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.Security, HigTint.orange,
                                        stringResource(R.string.phone_permissions_and_background),
                                        if (pendingChecks > 0) stringResource(R.string.phone_pilot_pending_count, pendingChecks)
                                        else stringResource(R.string.phone_pilot_ready_all),
                                        PilotPage.Permissions,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.BugReport, HigTint.red,
                                        stringResource(R.string.phone_pilot_runtime_detail), null, PilotPage.Detail,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.BugReport, HigTint.slate,
                                        stringResource(R.string.phone_diagnostics),
                                        stringResource(
                                            if (snapshot.logRecording) R.string.phone_pilot_log_on
                                            else R.string.phone_pilot_log_off
                                        ),
                                        PilotPage.Diagnostics,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.Palette, HigTint.pink,
                                        stringResource(R.string.phone_appearance),
                                        themeMode.label.localizedStatus(),
                                        PilotPage.Appearance,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.Settings, HigTint.slate,
                                        stringResource(R.string.phone_advanced_settings), null, PilotPage.Advanced,
                                    )
                                )
                                if (developerMenuVisible) add(
                                    SettingRow(
                                        Icons.Rounded.BugReport, HigTint.red,
                                        stringResource(R.string.phone_developer_menu), null, PilotPage.Advanced,
                                    )
                                )
                                add(
                                    SettingRow(
                                        Icons.Rounded.Info, HigTint.teal,
                                        stringResource(R.string.phone_about), BuildConfig.VERSION_NAME,
                                        PilotPage.About,
                                    )
                                )
                            }
                            val filtered = if (query.isBlank()) rows
                            else rows.filter { it.title.contains(query, ignoreCase = true) }

                            if (query.isBlank()) {
                                GroupLabel(stringResource(R.string.phone_pilot_group_car))
                                RowsPanel(filtered.filter { it.page in carPages }, handleRow)
                                GroupLabel(stringResource(R.string.phone_pilot_group_system))
                                RowsPanel(filtered.filter { it.page in systemPages }, handleRow)
                                GroupLabel(stringResource(R.string.phone_pilot_group_look))
                                RowsPanel(filtered.filter { it.page in lookPages }, handleRow)
                                GroupLabel(stringResource(R.string.phone_pilot_group_maint))
                                RowsPanel(filtered.filter { it.page in maintPages }, handleRow)
                            } else if (filtered.isEmpty()) {
                                Text(
                                    stringResource(R.string.phone_pilot_no_match),
                                    style = HigType.footnote,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                                )
                            } else {
                                RowsPanel(filtered, handleRow)
                            }
                        }
                        PilotPage.Car -> {
                            if (target != ProjectionTarget.Browser) AutoConnectSection(startup)
                            HeadUnitSection(
                                target = target,
                                connected = linkConnected && target != ProjectionTarget.Yadea,
                                onOpenPicker = { open(PilotPage.HeadUnitPicker) },
                            )
                            if (target != ProjectionTarget.Browser) TargetCarSection()
                        }
                        PilotPage.ElectricVehicle -> when (
                            ElectricVehicleProfile.entries.firstOrNull { it.name == electricProfile }
                                ?: ElectricVehicleProfile.Yadea
                        ) {
                            ElectricVehicleProfile.Yadea -> ElectricVehicleSettings(
                                target == ProjectionTarget.Yadea, linkConnected,
                            )
                        }
                        PilotPage.Display -> {
                            CarSourceSection(
                                startup, onRefreshSetup,
                                connected = linkConnected,
                                title = stringResource(R.string.phone_projection_source),
                                compact = true,
                            )
                            AudioSection()
                            PhoneModelSection()
                            ResolutionSection()
                            BitrateSection()
                            ScreenResourceSection()
                        }
                        PilotPage.CarUi -> {
                            var showProjectionApps by rememberSaveable { mutableStateOf(false) }
                            CarUiSection()
                            GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                                androidx.compose.runtime.key(Unit) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showProjectionApps = true }
                                            .heightIn(min = 52.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.phone_projection_apps),
                                            style = HigType.body,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.phone_selected_apps_count,
                                                io.github.hypercar.carui.CarUiSettings.projectionPackages.size,
                                            ),
                                            style = HigType.footnote,
                                            color = TextSecondary,
                                        )
                                        Icon(
                                            Icons.Rounded.ChevronRight, null,
                                            tint = TextSecondary, modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            if (showProjectionApps) {
                                ProjectionAppsDialog { showProjectionApps = false }
                            }
                            VoiceAssistantSettingsSection()
                        }
                        PilotPage.Appearance -> AppearanceSection()
                        PilotPage.Permissions -> {
                            PermissionSettingsSection()
                            ShizukuSection()
                        }
                        PilotPage.Advanced -> AdvancedBody()
                        PilotPage.Detail -> {
                            ProjectionHelpCard(snapshot)
                            ReceiverPairingRecoveryCard(snapshot, onStop)
                            if (snapshot.link is LinkState.Connected) {
                                ConnectionStageCard(
                                    snapshot.pipeline.takeIf { it.active } ?: PipelineDiagnostics()
                                )
                            }
                            StatGrid(
                                snapshot = snapshot,
                                onOpenShizuku = { open(PilotPage.Permissions) },
                            )
                        }
                        PilotPage.Guide -> GuideBody(
                            startup = startup,
                            snapshot = snapshot,
                            expanded = guideExpanded,
                            onToggleGuide = { guideExpanded = !guideExpanded },
                            onRefreshSetup = onRefreshSetup,
                            linkConnected = linkConnected,
                        )
                        PilotPage.HeadUnitPicker -> Unit
                        PilotPage.Diagnostics -> Unit
                        PilotPage.About -> Unit
                    }
                }
            }
        }
        }
    }
}

private val carPages = setOf(PilotPage.Car, PilotPage.Display, PilotPage.CarUi, PilotPage.Guide)
private val systemPages = setOf(PilotPage.Permissions, PilotPage.Detail)
private val lookPages = setOf(PilotPage.Appearance)
private val maintPages = setOf(PilotPage.Advanced, PilotPage.Diagnostics, PilotPage.About)

private data class SettingRow(
    val icon: ImageVector,
    val tint: Color,
    val title: String,
    val value: String?,
    val page: PilotPage,
)

@Composable
private fun GroupLabel(text: String) {
    Text(
        text = text,
        style = HigType.caption1,
        color = TextSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
    )
}

@Composable
private fun RowsPanel(rows: List<SettingRow>, onRow: (PilotPage) -> Unit) {
    if (rows.isEmpty()) return
    val p = LocalAppPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HigRadius.card))
            .glassPanel(),
    ) {
        rows.forEachIndexed { index, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onRow(row.page) }
                    .heightIn(min = 52.dp)
                    .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HigIconTile(icon = row.icon, tint = row.tint, size = 28.dp, glyphSize = 15.dp)
                Spacer(Modifier.width(11.dp))
                Text(
                    text = row.title,
                    style = HigType.body,
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (!row.value.isNullOrBlank()) {
                    Text(
                        text = row.value,
                        style = HigType.footnote,
                        color = p.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .widthIn(max = 158.dp),
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = p.secondaryText.copy(alpha = 0.7f),
                    modifier = Modifier.size(17.dp),
                )
            }
            if (index != rows.lastIndex) {
                Box(
                    Modifier
                        .padding(start = 51.dp, end = 12.dp)
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(p.outline.copy(alpha = 0.5f)),
                )
            }
        }
    }
}

@Composable
private fun IndexHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.phone_settings), style = HigType.title2, color = TextPrimary)
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.phone_done), style = HigType.headline)
        }
    }
}

@Composable
private fun PageHeader(title: String, onBack: () -> Unit) {
    val p = LocalAppPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.inset)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.ChevronLeft, stringResource(R.string.phone_back),
                tint = TextPrimary, modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = HigType.title2,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val p = LocalAppPalette.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(stringResource(R.string.phone_pilot_search), style = HigType.callout, color = p.secondaryText)
        },
        leadingIcon = {
            Icon(Icons.Rounded.Search, null, tint = p.secondaryText, modifier = Modifier.size(18.dp))
        },
        textStyle = HigType.callout.copy(color = p.text),
        shape = RoundedCornerShape(HigRadius.control),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = p.inset,
            unfocusedContainerColor = p.inset,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = p.accent,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
    )
}

@Composable
private fun AdvancedBody() {
    val context = LocalContext.current
    var autoCheck by remember { mutableStateOf(UpdateCenter.startupEnabled(context)) }
    val developerMode = remember(SettingsRevision.value) { SettingsStore.developerModeEnabled }
    var developerMenuVisible by remember { mutableStateOf(SettingsStore.developerMenuVisible) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            SwitchRow(
                title = stringResource(R.string.phone_update_on_start),
                subtitle = stringResource(R.string.phone_update_on_start_hint),
                checked = autoCheck,
                onCheckedChange = {
                    UpdateCenter.setStartupEnabled(context, it)
                    autoCheck = it
                },
            )
            if (developerMode) {
                SwitchRow(
                    title = stringResource(R.string.phone_show_developer_menu),
                    subtitle = stringResource(R.string.phone_show_developer_menu_hint),
                    checked = developerMenuVisible,
                    onCheckedChange = {
                        SettingsStore.developerMenuVisible = it
                        developerMenuVisible = it
                    },
                )
            }
        }
        IdentitySection()
        ResetPairingSection()
    }
}

@Composable
private fun GuideBody(
    startup: io.github.hypercar.session.StartupReadiness,
    snapshot: SessionSnapshot,
    expanded: Boolean,
    onToggleGuide: () -> Unit,
    onRefreshSetup: () -> Unit,
    linkConnected: Boolean,
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (!startup.manualReady) {
            SectionLabel(text = stringResource(R.string.phone_first_setup_title))
            CarSourceSection(
                startup = startup,
                onRefreshSetup = onRefreshSetup,
                connected = linkConnected,
                compact = true,
            )
            if (!startup.bluetoothEnabled) {
                CapsuleButton(
                    text = stringResource(R.string.phone_open_bluetooth_settings),
                    onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
                            .recoverCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    filled = false,
                )
            }
            if (!startup.wifiEnabled) {
                CapsuleButton(
                    text = stringResource(R.string.phone_open_wifi_settings),
                    onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
                            .recoverCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    filled = false,
                )
            }
        }
        FirstConnectGuideCard(
            startup = startup,
            snapshot = snapshot,
            expanded = expanded,
            onToggleGuide = onToggleGuide,
        )
        Spacer(Modifier.height(4.dp))
    }
}
