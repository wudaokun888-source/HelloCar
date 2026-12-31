package io.github.hypercar.ui.components

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hypercar.R
import io.github.hypercar.perm.AppPermissions
import io.github.hypercar.perm.PermGroup
import io.github.hypercar.perm.PermissionSummary
import io.github.hypercar.ui.theme.AmberWarning
import io.github.hypercar.ui.theme.ElectricCyan
import io.github.hypercar.ui.theme.MintGreen
import io.github.hypercar.ui.theme.StrokeGlass
import io.github.hypercar.ui.theme.HigBadge
import io.github.hypercar.ui.theme.HigChevron
import io.github.hypercar.ui.theme.HigTint
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import io.github.hypercar.ui.theme.HigIconTile

/**
 * 首启权限检查清单。
 *
 * 背景：HyperOS / MIUI 对**侧载安装**的应用默认拒绝通知、定位等权限，且不会主动
 * 提示；此前应用只申请「附近设备」，导致蓝牙（iAP2 / 上车唤醒）一直处于未授权状态，
 * 用户看不到任何异常。
 *
 * **两类行的关键区别**（踩过的坑）：
 *  - **状态行**：权限能用系统 API 验证，所以显示 ✓ / 待授权——附近设备、定位、通知、悬浮窗。
 *  - **操作行**：系统**没有公开 API** 能查（自启动），或 OEM 改了状态也不写回 AOSP 标志
 *    （HyperOS 的「省电策略 → 无限制」不一定反映到 `isIgnoringBatteryOptimizations`），
 *    这类只给"去设置"入口、**不画状态点**——否则用户设置完回来还是灰点，会以为是失败。
 */
@Composable
fun PermissionChecklistCard(
    summary: PermissionSummary,
    selfDrawn: Boolean,
    locationServiceOn: Boolean,
    onRequest: (PermGroup) -> Unit,
    onRequestAll: () -> Unit,
    onOpenOverlay: () -> Unit,
    onBattery: () -> Unit,
    onAutostart: () -> Unit,
    /** 跳系统「通知使用权」页（音乐卡片必需；不在运行时权限体系里）。 */
    onNotificationAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val requiredMissing = listOf(
        !summary.nearby,
        summary.locationRequired && (!summary.location || !locationServiceOn),
        summary.notificationRequired && !summary.notification,
    ).count { it }

    // 卡片是否显示：必需项缺失，或还有可优化的项
    val overlayMissing = !summary.overlay
    val batteryMissing = !summary.batteryWhitelisted
    val phoneMissing = selfDrawn && !summary.phoneState
    val micMissing = selfDrawn && !summary.microphone
    if (requiredMissing == 0 && !phoneMissing && !micMissing && !overlayMissing && !batteryMissing && summary.notificationAccess) return

    // 可选项（自启动/电池）在 HyperOS 上无法回读，用户可主动收起，避免首页常年挂卡
    val context = LocalContext.current
    var optionalDismissed by remember { mutableStateOf(summary.optionalDismissed) }
    if (requiredMissing == 0 && !phoneMissing && !micMissing && optionalDismissed) return

    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        glow = requiredMissing > 0,
        glowColor = if (requiredMissing > 0) AmberWarning else ElectricCyan,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HigIconTile(
                icon = Icons.Rounded.Shield,
                tint = if (requiredMissing > 0) HigTint.orange else HigTint.green,
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.phone_1_grant_permissions),
                    style = HigType.headline,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.phone_sideload_permissions_hint),
                    style = HigType.footnote,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.size(10.dp))
            HigBadge(
                text = if (requiredMissing > 0) stringResource(R.string.phone_required_missing, requiredMissing)
                else stringResource(R.string.phone_optional_settings),
                tint = if (requiredMissing > 0) AmberWarning else TextSecondary,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        // ---- 必需项（可验证）----
        StatusRow(
            title = stringResource(R.string.phone_nearby_bluetooth_wifi),
            detail = stringResource(R.string.phone_nearby_permission_hint),
            granted = summary.nearby,
            required = true,
            onClick = { onRequest(PermGroup.Nearby) },
        )
        if (summary.locationRequired) {
            StatusRow(
                title = stringResource(R.string.phone_location),
                detail = if (summary.location && !locationServiceOn) {
                    stringResource(R.string.phone_location_service_disabled)
                } else {
                    stringResource(R.string.phone_location_permission_hint)
                },
                granted = summary.location && locationServiceOn,
                required = true,
                onClick = {
                    if (summary.location && !locationServiceOn) AppPermissions.openLocationSettings(context)
                    else onRequest(PermGroup.Location)
                },
            )
        }
        if (summary.notificationRequired) {
            StatusRow(
                title = stringResource(R.string.phone_notifications),
                detail = stringResource(R.string.phone_notification_permission_hint),
                granted = summary.notification,
                required = true,
                onClick = { onRequest(PermGroup.Notification) },
            )
        }
        if (selfDrawn) {
            StatusRow(
                title = stringResource(R.string.phone_phone_state),
                detail = stringResource(R.string.phone_phone_state_hint),
                granted = summary.phoneState,
                required = false,
                onClick = { onRequest(PermGroup.PhoneState) },
            )
            StatusRow(
                title = stringResource(R.string.phone_microphone),
                detail = stringResource(R.string.phone_microphone_hint),
                granted = summary.microphone,
                required = false,
                onClick = { onRequest(PermGroup.Microphone) },
            )
        }
        // Music metadata is optional and must not block CarWith or video connection.
        StatusRow(
            title = stringResource(R.string.phone_notification_access_music_card),
            detail = stringResource(R.string.phone_music_access_hint),
            granted = summary.notificationAccess,
            required = false,
            onClick = onNotificationAccess,
        )

        // ---- 可选优化 ----
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = StrokeGlass.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(6.dp))

        // 悬浮窗可用 Settings.canDrawOverlays 验证 → 状态行
        StatusRow(
            title = stringResource(R.string.phone_auto_connect_overlay),
            detail = stringResource(R.string.phone_auto_connect_overlay_hint),
            granted = summary.overlay,
            required = false,
            onClick = onOpenOverlay,
        )

        // 电池：能查到就是 ✓；查不到（HyperOS 常见）就退化成操作行，不画灰点
        if (summary.batteryWhitelisted) {
            StatusRow(
                title = stringResource(R.string.phone_battery_optimization_exemption),
                detail = stringResource(R.string.phone_battery_exempt_hint),
                granted = true,
                required = false,
                onClick = onBattery,
            )
        } else {
            ActionRow(
                title = stringResource(R.string.phone_battery_optimization_exemption),
                detail = stringResource(R.string.phone_battery_settings_hint),
                onClick = onBattery,
            )
        }

        // 自启动：能通过 MIUI AppOps（android:auto_start）读到就显示 ✓，
        // 读不到（多数版本）退化成操作行，不画状态点
        when (summary.autostart) {
            true -> StatusRow(
                title = stringResource(R.string.phone_autostart),
                detail = stringResource(R.string.phone_autostart_allowed_hint),
                granted = true,
                required = false,
                onClick = onAutostart,
            )
            else -> ActionRow(
                title = stringResource(R.string.phone_autostart_hyperos_miui),
                detail = if (summary.autostart == false) {
                    stringResource(R.string.phone_autostart_blocked_hint)
                } else {
                    stringResource(R.string.phone_autostart_unknown_hint)
                },
                onClick = onAutostart,
            )
        }

        if (requiredMissing == 0 && !phoneMissing) {
            // 必需项已齐备：给用户一个收起入口（这两项的状态我们永远读不到）
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.phone_hide_these_optional_suggestions),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .clickable {
                        AppPermissions.dismissOptional(context)
                        optionalDismissed = true
                    }
                    .padding(vertical = 6.dp, horizontal = 2.dp),
            )
        }

        if (requiredMissing > 0 || phoneMissing) {
            Spacer(modifier = Modifier.height(14.dp))
            CapsuleButton(
                text = when {
                    !phoneMissing -> stringResource(R.string.phone_grant_required_permissions)
                    requiredMissing == 0 -> stringResource(R.string.phone_request_phone_state_permission)
                    else -> stringResource(R.string.phone_request_permissions)
                },
                onClick = onRequestAll,
                modifier = Modifier.fillMaxWidth(),
                filled = true,
            )
            Text(stringResource(R.string.phone_permission_denied_open_app_settings), color = ElectricCyan,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clickable { AppPermissions.openAppDetails(context) }.padding(vertical = 8.dp))
        }
    }
}

/**
 * 状态行（V3）：22dp 状态符 + 标题 + 12pt 说明 + 右侧「授权」/ 雪佛龙。
 * 已授权用绿色实心勾，未授权用琥珀色描边圈，可点整行为 48dp。
 */
@Composable
private fun StatusRow(
    title: String,
    detail: String,
    granted: Boolean,
    required: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (granted) MintGreen else if (required) AmberWarning else TextSecondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (granted) Modifier else Modifier.clickable(onClick = onClick))
            .heightIn(min = 44.dp)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (granted) 1f else 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            if (granted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            } else {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = HigType.callout,
                color = if (granted) TextSecondary else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = HigType.caption1,
                color = TextSecondary.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!granted) {
            Text(
                text = stringResource(R.string.phone_grant),
                style = HigType.footnote.copy(fontWeight = FontWeight.SemiBold),
                color = ElectricCyan,
                modifier = Modifier.padding(start = 10.dp),
                maxLines = 1,
            )
        }
    }
}

/**
 * 操作行（V3）：系统无法回读状态的权限（自启动 / HyperOS 省电策略）。
 * 刻意不画状态符——设置完回来仍是「未授权」会像失败；只给入口和雪佛龙。
 */
@Composable
private fun ActionRow(
    title: String,
    detail: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(ElectricCyan.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(13.dp),
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = HigType.callout,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = HigType.caption1,
                color = TextSecondary.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.size(10.dp))
        HigChevron()
    }
}
