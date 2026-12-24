package io.github.hypercar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hypercar.R
import io.github.hypercar.core.LinkState
import io.github.hypercar.ui.theme.LocalAppPalette
import io.github.hypercar.ui.theme.MintGreen
import io.github.hypercar.ui.theme.MonoReadout
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * 状态主控台（Console Gauge）
 *
 * 与上游「渐变英雄卡 + 圆形徽标」完全不同的表达：没有插图、没有圆形、没有渐变，
 * 只是一块硬边面板——左上 4dp 状态立条 + 大写状态词、中部超大等宽计时、
 * 底部一整条矩形主操作按钮。状态只靠「色条 + 状态词 + 计时」三件事表达。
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
            is LinkState.Connected -> MintGreen
            is LinkState.Failed -> p.error
            is LinkState.Negotiating -> if (link.mfiRejected) p.error else p.accent
            is LinkState.Stopping -> p.warning
            is LinkState.Idle -> p.secondary
        },
        animationSpec = tween(220),
        label = "gauge-color",
    )

    val statusWord = when (link) {
        is LinkState.Connected -> stringResource(R.string.phone_connected)
        is LinkState.Failed -> stringResource(R.string.phone_failed)
        is LinkState.Negotiating -> stringResource(R.string.phone_negotiating_connection)
        is LinkState.Stopping -> stringResource(R.string.phone_stopping)
        is LinkState.Idle -> stringResource(R.string.phone_standby)
    }

    val subtitle = when (link) {
        is LinkState.Connected -> listOfNotNull(
            link.carName.takeIf { it.isNotBlank() },
            connectedLabel,
        ).joinToString(" · ")
        is LinkState.Negotiating -> link.step.ifBlank { manualRetryHint }
        is LinkState.Failed -> listOfNotNull(link.reason.takeIf { it.isNotBlank() }, manualRetryHint)
            .joinToString(" · ")
        is LinkState.Stopping -> stringResource(R.string.phone_releasing_the_session)
        is LinkState.Idle -> listOfNotNull(
            idleHint,
            if (autoConnectEnabled) stringResource(R.string.phone_automatic_listening_hint) else null,
        ).joinToString(" · ")
    }

    val readout = when (val current = link) {
        is LinkState.Connected -> formatDuration((nowMillis - current.sinceMillis).coerceAtLeast(0L))
        is LinkState.Negotiating, is LinkState.Stopping -> "··:··"
        else -> "--:--"
    }

    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp),
    ) {
        // ── 顶栏：状态立条 + 状态词 + 档案名 | 自动连接开关 ──
        Row(
            Modifier
                .fillMaxWidth()
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .background(statusColor),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = statusWord.uppercase(),
                color = statusColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.2.sp,
                maxLines = 1,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = profileLabel.orEmpty(),
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            if (onToggleAutoConnect != null) {
                AutoSwitch(
                    checked = autoConnectEnabled,
                    enabled = autoConnectToggleEnabled,
                    onCheckedChange = onToggleAutoConnect,
                )
            }
            Spacer(Modifier.width(14.dp))
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(p.outline),
        )

        // ── 主体：大号等宽计时 + 副标题 ──
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = readout,
                style = MonoReadout,
                color = TextPrimary,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(p.outline),
        )

        // ── 操作区：整宽矩形主按钮 ──
        key(connectionAttemptId, link.javaClass) {
            Column(Modifier.padding(12.dp)) {
                val busy = link is LinkState.Connected ||
                    link is LinkState.Negotiating ||
                    link is LinkState.Stopping
                ConsoleButton(
                    text = when (link) {
                        is LinkState.Connected -> stringResource(R.string.phone_stop)
                        is LinkState.Stopping -> stringResource(R.string.phone_stopping)
                        is LinkState.Negotiating -> stringResource(R.string.phone_stop)
                        else -> stringResource(R.string.phone_start_connection)
                    },
                    enabled = if (busy) link !is LinkState.Stopping else startEnabled,
                    danger = link is LinkState.Connected || link is LinkState.Negotiating,
                    onClick = { if (busy) onStopClick() else onStartClick() },
                )
                if (onMakeDiscoverable != null && link is LinkState.Negotiating) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.phone_bmw_invitation_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    key(connectionAttemptId) {
                        ConsoleButton(
                            text = stringResource(R.string.phone_enable_discoverability),
                            filled = false,
                            onClick = onMakeDiscoverable,
                        )
                    }
                }
                if (!startEnabled && link !is LinkState.Connected && link !is LinkState.Negotiating) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = startBlockReason ?: stringResource(R.string.phone_complete_the_setup_guide_first),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.warning,
                    )
                }
            }
        }
    }
}

/** 整宽直角按钮：主操作实心（琥珀），连接中的停止为描边红。 */
@Composable
private fun ConsoleButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    filled: Boolean = true,
    danger: Boolean = false,
) {
    val p = LocalAppPalette.current
    val fill = when {
        !filled -> Color.Transparent
        danger -> Color.Transparent
        else -> p.accent
    }
    val content = when {
        danger -> p.error
        filled -> p.onAccent
        else -> p.text
    }
    val border = when {
        danger -> p.error.copy(alpha = if (enabled) 0.85f else 0.3f)
        filled -> fill
        else -> p.outline
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(fill, RoundedCornerShape(3.dp))
            .border(1.dp, border, RoundedCornerShape(3.dp))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = content.copy(alpha = if (enabled) 1f else 0.35f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            maxLines = 1,
        )
    }
}

/** 方形开关：轨道 44×24，滑块 18×18，硬边，不用 Material 的圆形气泡开关。 */
@Composable
private fun AutoSwitch(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val p = LocalAppPalette.current
    val track by animateColorAsState(
        targetValue = if (checked) p.accent.copy(alpha = 0.22f) else p.inset,
        animationSpec = tween(160),
        label = "switch-track",
    )
    val knob by animateColorAsState(
        targetValue = if (checked) p.accent else p.secondaryText,
        animationSpec = tween(160),
        label = "switch-knob",
    )
    Row(
        modifier = Modifier
            .size(width = 44.dp, height = 24.dp)
            .background(track, RoundedCornerShape(2.dp))
            .border(1.dp, if (checked) p.accent.copy(alpha = 0.8f) else p.outline, RoundedCornerShape(2.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .semantics { stateDescription = if (checked) "on" else "off" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (checked) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            Modifier
                .padding(horizontal = 3.dp)
                .size(18.dp)
                .background(knob.copy(alpha = if (enabled) 1f else 0.4f), RoundedCornerShape(1.dp)),
        )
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
