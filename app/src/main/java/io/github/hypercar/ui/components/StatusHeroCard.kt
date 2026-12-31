package io.github.hypercar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hypercar.R
import io.github.hypercar.core.LinkState
import io.github.hypercar.ui.theme.HigDivider
import io.github.hypercar.ui.theme.HigMotion
import io.github.hypercar.ui.theme.HigPrimaryButton
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.HigSwitch
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.HigRow
import io.github.hypercar.ui.theme.LocalAppPalette
import io.github.hypercar.ui.theme.HigTint
import kotlinx.coroutines.delay
import io.github.hypercar.ui.theme.HigStatusDot
import androidx.compose.material.icons.rounded.Autorenew

/**
 * 连接舞台卡（V3 重绘）
 * ---------------------------------------------------------------------------
 * 与旧版（居中车标 + 呼吸光环 + 居中大标题）完全不同：改成**左对齐信息面板**，
 * 像车机屏幕上的状态条那样，一行读完「现在什么状态、连了多久、下一步点什么」。
 *
 * 版式：
 *  1. 顶行：状态胶囊（圆点 + 状态词，底色随状态浅色化）｜右侧计时（等宽数字）
 *  2. 主标题 28/粗（车名或状态）
 *  3. 副标题 15/次级灰（步骤、原因、提示）
 *  4. 车机档案行：品牌小徽标 + 档案名 + 12pt 灰字说明
 *  5. 发丝线 + 主按钮（52dp）；协商中可追加「允许被发现」次按钮
 *  6. 「上车自动连接」独立一行分组（开关右对齐，命中区 ≥ 48dp）
 */
@Composable
fun StatusHeroCard(
    link: LinkState,
    connectionAttemptId: Long = 0L,
    autoConnectEnabled: Boolean = true,
    startEnabled: Boolean = true,
    startBlockReason: String? = null,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    onMakeDiscoverable: (() -> Unit)? = null,
    onToggleAutoConnect: ((Boolean) -> Unit)? = null,
    autoConnectToggleEnabled: Boolean = true,
    profileLabel: String? = null,
    badgeKey: String = "",
    modifier: Modifier = Modifier,
    idleHint: String? = null,
    connectedLabel: String = stringResource(R.string.phone_control_channel_connected),
    manualRetryHint: String = stringResource(R.string.phone_connection_retry_hint),
) {
    val p = LocalAppPalette.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val statusColor by animateColorAsState(
        targetValue = when (link) {
            is LinkState.Connected -> p.success
            is LinkState.Failed -> p.error
            is LinkState.Negotiating -> if (link.mfiRejected) p.error else p.accent
            is LinkState.Stopping -> p.warning
            is LinkState.Idle -> p.secondaryText
        },
        animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
        label = "stage-accent",
    )

    val statusWord = when (link) {
        is LinkState.Connected -> stringResource(R.string.phone_connected)
        is LinkState.Failed -> stringResource(R.string.phone_connection_failed)
        is LinkState.Negotiating -> stringResource(R.string.phone_negotiating)
        is LinkState.Stopping -> stringResource(R.string.phone_disconnecting_status)
        is LinkState.Idle -> stringResource(R.string.phone_standby)
    }

    val title = when (link) {
        is LinkState.Connected -> link.carName.takeIf { it.isNotBlank() } ?: stringResource(R.string.phone_connected)
        is LinkState.Failed -> stringResource(R.string.phone_failed)
        is LinkState.Negotiating -> stringResource(R.string.phone_negotiating_connection)
        is LinkState.Stopping -> stringResource(R.string.phone_stopping)
        is LinkState.Idle -> stringResource(R.string.phone_waiting_for_your_car)
    }

    val detail = when (link) {
        is LinkState.Connected -> connectedLabel
        is LinkState.Negotiating -> link.step.ifBlank { manualRetryHint }
        is LinkState.Failed -> listOfNotNull(
            link.reason.takeIf { it.isNotBlank() },
            manualRetryHint,
        ).joinToString(" · ")
        is LinkState.Stopping -> stringResource(R.string.phone_releasing_the_session)
        is LinkState.Idle -> idleHint ?: stringResource(R.string.phone_automatic_listening_hint)
    }

    val timer = (link as? LinkState.Connected)
        ?.let { formatDuration((nowMillis - it.sinceMillis).coerceAtLeast(0L)) }

    Column(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(HigRadius.card))
                .background(p.panel)
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp),
        ) {
            // 顶行：状态胶囊 + 计时
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(HigRadius.capsule))
                        .background(statusColor.copy(alpha = 0.13f))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HigStatusDot(color = statusColor, size = 7.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = statusWord,
                        style = HigType.caption1.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
                        color = statusColor,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (timer != null) {
                    Text(
                        text = timer,
                        style = HigType.subheadline.copy(fontWeight = FontWeight.Medium),
                        color = p.secondaryText,
                        maxLines = 1,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = title,
                style = HigType.title1,
                color = p.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = detail,
                style = HigType.subheadline,
                color = p.secondaryText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            if (!profileLabel.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(p.inset),
                        contentAlignment = Alignment.Center,
                    ) {
                        CarBrandBadge(badgeKey, profileLabel, size = 18.dp, framed = false)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = profileLabel,
                        style = HigType.footnote,
                        color = p.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            HigDivider(inset = 0.dp)
            Spacer(Modifier.height(16.dp))

            key(connectionAttemptId, link.javaClass) {
                val busy = link is LinkState.Connected || link is LinkState.Negotiating || link is LinkState.Stopping
                val showSecondary = onMakeDiscoverable != null && link is LinkState.Negotiating
                if (showSecondary) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f)) {
                            HigPrimaryButton(
                                text = stringResource(R.string.phone_stop),
                                enabled = link !is LinkState.Stopping,
                                destructive = true,
                                onClick = onStopClick,
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            HigPrimaryButton(
                                text = stringResource(R.string.phone_enable_discoverability),
                                onClick = onMakeDiscoverable!!,
                                tonal = true,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.phone_bmw_invitation_hint),
                        style = HigType.footnote,
                        color = p.secondaryText,
                    )
                } else {
                    HigPrimaryButton(
                        text = when (link) {
                            is LinkState.Connected -> stringResource(R.string.phone_stop)
                            is LinkState.Stopping -> stringResource(R.string.phone_stopping)
                            is LinkState.Negotiating -> stringResource(R.string.phone_stop)
                            else -> stringResource(R.string.phone_start_connection)
                        },
                        enabled = if (busy) link !is LinkState.Stopping else startEnabled,
                        destructive = link is LinkState.Connected || link is LinkState.Negotiating,
                        onClick = { if (busy) onStopClick() else onStartClick() },
                    )
                }
                if (!startEnabled && !busy) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = startBlockReason ?: stringResource(R.string.phone_complete_the_setup_guide_first),
                        style = HigType.footnote,
                        color = p.warning,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (onToggleAutoConnect != null) {
            Spacer(Modifier.height(20.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(HigRadius.card))
                    .background(p.panel),
            ) {
                HigRow(
                    title = stringResource(R.string.phone_auto_connect_setting),
                    subtitle = if (autoConnectToggleEnabled) null else stringResource(R.string.phone_auto_connect_overlay_hint),
                    leadingIcon = androidx.compose.material.icons.Icons.Rounded.Autorenew,
                    leadingTint = HigTint.orange,
                    trailing = {
                        HigSwitch(
                            checked = autoConnectEnabled,
                            enabled = autoConnectToggleEnabled,
                            onCheckedChange = onToggleAutoConnect,
                        )
                    },
                )
            }
        }
    }
}


/** mm:ss；超过一小时显示 h:mm:ss。 */
internal fun formatDuration(millis: Long): String {
    val total = (millis / 1000L).coerceAtLeast(0L)
    val h = total / 3600L
    val m = (total % 3600L) / 60L
    val s = total % 60L
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
