@file:Suppress("DEPRECATION")   // 平台 API / 旧图标名已废弃但当前无替代，统一在此抑制
package io.github.hypercar.ui.screens

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.hypercar.ui.components.LocalFloatingNavBarClearance
import io.github.hypercar.R
import io.github.hypercar.core.localizedStatus
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Check
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import io.github.hypercar.ui.components.GlassSwitch
import androidx.compose.material3.Text
import androidx.compose.runtime.key
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hypercar.carui.CarUiSettings
import io.github.hypercar.headunit.ElectricVehicleProfile
import io.github.hypercar.settings.SettingsRevision
import io.github.hypercar.settings.SettingsStore
import io.github.hypercar.settings.ProjectionTarget
import io.github.hypercar.ui.components.AdaptiveChoiceGroup
import io.github.hypercar.ui.components.GlassPanel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import io.github.hypercar.ui.components.SectionLabel
import io.github.hypercar.ui.theme.HigIconTile
import io.github.hypercar.ui.theme.HigRow
import io.github.hypercar.ui.theme.HigTint
import io.github.hypercar.ui.theme.ElectricCyan
import io.github.hypercar.ui.theme.StrokeGlass
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import io.github.hypercar.update.UpdateCenter
import androidx.compose.foundation.layout.Box

private enum class SettingsPage(@androidx.annotation.StringRes val title: Int) {
    Main(R.string.phone_settings),
    Car(R.string.phone_my_head_unit),
    ElectricVehicle(R.string.phone_electric_vehicles),
    HeadUnitPicker(R.string.phone_choose_a_head_unit_profile),
    Display(R.string.phone_display_and_sound),
    CarUi(R.string.phone_car_ui),
    Permissions(R.string.phone_permissions_and_background),
    Advanced(R.string.phone_advanced_settings),
    Appearance(R.string.phone_appearance),
    Developer(R.string.phone_developer_menu);

    val parent: SettingsPage get() = when (this) {
        ElectricVehicle -> HeadUnitPicker
        HeadUnitPicker -> Car
        else -> Main
    }
}

/** Settings navigation changes presentation only; all writes keep their existing handlers. */
@Composable
fun SettingsScreen(
    startup: io.github.hypercar.session.StartupReadiness,
    onRefreshSetup: () -> Unit,
    modifier: Modifier = Modifier,
    linkConnected: Boolean = false,
) {
    var pageName by rememberSaveable { mutableStateOf(SettingsPage.Main.name) }
    var electricProfile by rememberSaveable { mutableStateOf(ElectricVehicleProfile.Yadea.name) }
    val pickerState = rememberSaveableStateHolder()
    val target = remember(SettingsRevision.value) { SettingsStore.projectionTarget }
    val developerMode = remember(SettingsRevision.value) { SettingsStore.developerModeEnabled }
    val developerMenuVisible = remember(SettingsRevision.value) { SettingsStore.developerMenuVisible }
    val isSelfRenderedUi = startup.source == "car_ui"
    val page = SettingsPage.entries.firstOrNull {
        it.name == pageName &&
            (it != SettingsPage.Developer || developerMenuVisible) &&
            (it != SettingsPage.CarUi || isSelfRenderedUi)
    } ?: SettingsPage.Main
    fun open(destination: SettingsPage) { pageName = destination.name }
    BackHandler(enabled = page != SettingsPage.Main && page != SettingsPage.HeadUnitPicker) { open(page.parent) }

    if (page == SettingsPage.HeadUnitPicker) {
        pickerState.SaveableStateProvider(SettingsPage.HeadUnitPicker.name) {
            HeadUnitPickerScreen(connected = linkConnected, modifier = modifier,
                onOpenElectricVehicle = {
                    electricProfile = it.name
                    open(SettingsPage.ElectricVehicle)
                }, onClose = {
                    pickerState.removeState(SettingsPage.HeadUnitPicker.name)
                    open(SettingsPage.Car)
                })
        }
        return
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        if (page == SettingsPage.Main) {
            // 主页面标题由外层大标题承担，这里只留一句说明
            Text(
                text = stringResource(R.string.phone_choose_a_setting),
                color = TextSecondary,
                style = io.github.hypercar.ui.theme.HigType.footnote,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 10.dp),
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(io.github.hypercar.ui.theme.LocalAppPalette.current.inset)
                        .clickable { open(page.parent) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = stringResource(R.string.phone_back),
                        tint = TextPrimary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(page.title),
                    color = TextPrimary,
                    style = io.github.hypercar.ui.theme.HigType.title2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        key(page) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(if (page == SettingsPage.Main) 10.dp else 14.dp),
            ) {
                when (page) {
                    SettingsPage.Main -> {
                        val menu = buildList {
                            add(MenuEntry(Icons.Rounded.DirectionsCar, HigTint.indigo,
                                stringResource(R.string.phone_my_head_unit),
                                stringResource(R.string.phone_car_settings_summary), SettingsPage.Car))
                            add(MenuEntry(Icons.Rounded.AspectRatio, HigTint.teal,
                                stringResource(R.string.phone_display_and_sound),
                                stringResource(R.string.phone_display_settings_summary), SettingsPage.Display))
                            if (isSelfRenderedUi) {
                                add(MenuEntry(Icons.Rounded.DesktopWindows, HigTint.purple,
                                    stringResource(R.string.phone_car_ui),
                                    stringResource(R.string.phone_car_ui_summary), SettingsPage.CarUi))
                            }
                            add(MenuEntry(Icons.Rounded.Palette, HigTint.pink,
                                stringResource(R.string.phone_appearance),
                                stringResource(R.string.phone_appearance_settings_summary), SettingsPage.Appearance))
                            add(MenuEntry(Icons.Rounded.Security, HigTint.orange,
                                stringResource(R.string.phone_permissions_and_background),
                                stringResource(R.string.phone_permission_settings_summary), SettingsPage.Permissions))
                            add(MenuEntry(Icons.Rounded.Settings, HigTint.slate,
                                stringResource(R.string.phone_advanced_settings),
                                stringResource(R.string.phone_advanced_settings_summary), SettingsPage.Advanced))
                            if (developerMenuVisible) {
                                add(MenuEntry(Icons.Rounded.BugReport, HigTint.red,
                                    stringResource(R.string.phone_developer_menu), null, SettingsPage.Developer))
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            menu.chunked(2).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    row.forEach { entry ->
                                        SettingsTile(entry, Modifier.weight(1f)) { open(entry.page) }
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    SettingsPage.Car -> {
                        if (target != ProjectionTarget.Browser) AutoConnectSection(startup)
                        HeadUnitSection(target = target, connected = linkConnected && target != ProjectionTarget.Yadea,
                            onOpenPicker = { open(SettingsPage.HeadUnitPicker) })
                        if (target != ProjectionTarget.Browser) TargetCarSection()
                    }
                    SettingsPage.ElectricVehicle -> when (ElectricVehicleProfile.entries.firstOrNull { it.name == electricProfile }
                        ?: ElectricVehicleProfile.Yadea) {
                        ElectricVehicleProfile.Yadea -> ElectricVehicleSettings(target == ProjectionTarget.Yadea, linkConnected)
                    }
                    SettingsPage.Display -> {
                        CarSourceSection(startup, onRefreshSetup, connected = linkConnected,
                            title = stringResource(R.string.phone_projection_source), compact = true)
                        AudioSection()
                        PhoneModelSection()
                        ResolutionSection()
                        BitrateSection()
                        ScreenResourceSection()
                    }
                    SettingsPage.CarUi -> {
                        var showProjectionApps by rememberSaveable { mutableStateOf(false) }
                        CarUiSection()
                        GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                            SettingsMenuItem(
                                stringResource(R.string.phone_projection_apps),
                                stringResource(R.string.phone_selected_apps_count, CarUiSettings.projectionPackages.size),
                            ) { showProjectionApps = true }
                        }
                        if (showProjectionApps) {
                            ProjectionAppsDialog { showProjectionApps = false }
                        }
                        VoiceAssistantSettingsSection()
                    }
                    SettingsPage.Permissions -> {
                        PermissionSettingsSection()
                        ShizukuSection()
                    }
                    SettingsPage.Appearance -> AppearanceSection()
                    SettingsPage.Advanced -> {
                        val context = LocalContext.current
                        var autoCheck by remember { mutableStateOf(UpdateCenter.startupEnabled(context)) }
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
                        }
                        IdentitySection()
                        ResetPairingSection()
                        if (developerMode) {
                            GlassPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                                SwitchRow(
                                    title = stringResource(R.string.phone_show_developer_menu),
                                    subtitle = stringResource(R.string.phone_show_developer_menu_hint),
                                    checked = developerMenuVisible,
                                    onCheckedChange = { SettingsStore.developerMenuVisible = it },
                                )
                            }
                        }
                    }
                    SettingsPage.Developer -> GlassPanel(contentPadding = PaddingValues(16.dp)) {
                        Text(stringResource(R.string.phone_no_developer_options), color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    SettingsPage.HeadUnitPicker -> Unit
                }
                Spacer(Modifier.height(8.dp + LocalFloatingNavBarClearance.current))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppearanceSection() {
    AppLanguageSetting()
    val mode = remember(io.github.hypercar.settings.SettingsRevision.value) { SettingsStore.appThemeMode }
    SectionLabel(stringResource(R.string.phone_theme_mode))
    GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
        ThemePicker(selected = mode, onSelect = { SettingsStore.appThemeMode = it })
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.phone_theme_takes_effect), color = TextSecondary,
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(2.dp))
        Text(stringResource(R.string.phone_phone_theme_hint), color = TextSecondary,
            style = MaterialTheme.typography.bodySmall)
    }
    GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Text(mode.label.localizedStatus(), color = TextPrimary, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(
                when (mode) {
                    io.github.hypercar.settings.AppThemeMode.Dark -> R.string.phone_theme_desc_dark
                    io.github.hypercar.settings.AppThemeMode.Dawn -> R.string.phone_theme_desc_dawn
                    io.github.hypercar.settings.AppThemeMode.Obsidian -> R.string.phone_theme_desc_obsidian
                    else -> R.string.phone_theme_desc_light
                }
            ),
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/** 主题预览：圆点里直接放该主题的底色 + 主色环，不用文字描述也能一眼分辨。 */
private data class ThemeSwatch(val background: Color, val accent: Color)

private fun swatchFor(mode: io.github.hypercar.settings.AppThemeMode): ThemeSwatch = when (mode) {
    io.github.hypercar.settings.AppThemeMode.Light -> ThemeSwatch(Color(0xFFF2F2F7), Color(0xFF007AFF))
    io.github.hypercar.settings.AppThemeMode.Dark -> ThemeSwatch(Color(0xFF000000), Color(0xFF0A84FF))
    io.github.hypercar.settings.AppThemeMode.Dawn -> ThemeSwatch(Color(0xFFEAF2FF), Color(0xFF0071E3))
    io.github.hypercar.settings.AppThemeMode.Obsidian -> ThemeSwatch(Color(0xFF0A0A0C), Color(0xFF5E5CE6))
    io.github.hypercar.settings.AppThemeMode.System -> ThemeSwatch(Color(0xFFD9D9DE), Color(0xFF8A8A8E))
}

@Composable
private fun ThemePicker(
    selected: io.github.hypercar.settings.AppThemeMode,
    onSelect: (io.github.hypercar.settings.AppThemeMode) -> Unit,
) {
    val p = io.github.hypercar.ui.theme.LocalAppPalette.current
    val entries = io.github.hypercar.settings.AppThemeMode.entries
    Column {
        entries.forEachIndexed { index, mode ->
            val swatch = swatchFor(mode)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(mode) }
                    .heightIn(min = 52.dp)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(swatch.background)
                        .border(2.dp, swatch.accent.copy(alpha = 0.9f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(swatch.accent),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = mode.label.localizedStatus(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = p.text,
                    maxLines = 1,
                )
                Spacer(Modifier.weight(1f))
                if (mode == selected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (index != entries.lastIndex) {
                // iOS 分组列表：分隔线左内缩到文字起点
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 44.dp)
                        .height(0.5.dp)
                        .background(p.outline.copy(alpha = 0.5f)),
                )
            }
        }
    }
}

@Composable
private fun SettingsMenuItem(title: String, description: String? = null, onClick: () -> Unit) {
    HigRow(
        title = title,
        subtitle = description,
        leadingIcon = Icons.Rounded.Settings,
        leadingTint = HigTint.slate,
        chevron = true,
        onClick = onClick,
    )
}

/** 设置首页的图标瓦片卡片（两列网格）。 */
@Composable
private fun SettingsTile(entry: MenuEntry, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = io.github.hypercar.ui.theme.LocalAppPalette.current
    Column(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(p.panel)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HigIconTile(icon = entry.icon, tint = entry.tint, size = 32.dp, glyphSize = 18.dp)
        Spacer(Modifier.height(2.dp))
        Text(
            text = entry.title,
            style = io.github.hypercar.ui.theme.HigType.callout.copy(
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            ),
            color = p.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (entry.subtitle != null) {
            Text(
                text = entry.subtitle,
                style = io.github.hypercar.ui.theme.HigType.caption1,
                color = p.secondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class MenuEntry(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tint: androidx.compose.ui.graphics.Color,
    val title: String,
    val subtitle: String?,
    val page: SettingsPage,
)

@Composable
internal fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    dimDisabledSubtitle: Boolean = true,
) {
    // 依赖项关闭时整行置灰、不可点（例如「待机通知」依赖「上车自动连接」）
    val rowAlpha = if (enabled) 1f else 0.45f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 56.dp)
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary.copy(alpha = rowAlpha),
                modifier = Modifier.weight(1f),
            )
            GlassSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = if (dimDisabledSubtitle) TextSecondary.copy(alpha = rowAlpha) else TextSecondary,
        )
    }
}
