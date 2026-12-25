package io.github.hypercar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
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
import io.github.hypercar.ui.theme.TextPrimary
import io.github.hypercar.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * 首页状态卡：品牌徽标 + 状态文案 + 圆角主按钮。
 *
 * 结构沿用早期版本的「圆形车标徽章」：左侧一个圆形底托，里面放当前车机档案的品牌标识，
 * 外圈用状态色描边并做呼吸；右侧是标题（等待上车 / 正在协商 / 已连接…）、副标题
 * （监听提示、协商步骤、连接时长）和档案名。底部是一条整宽圆角主按钮。
 * 视觉全部使用 iOS 设置风格的设计令牌：浅灰底、白卡、系统蓝。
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
            is LinkState.Idle -> p.accent
        },
        animationSpec = tween(240),
        label = "hero-accent",
    )

    val title = when (link) {
        is LinkState.Connected -> link.carName.takeIf { it.isNotBlank() } ?: stringResource(R.string.phone_connected)
        is LinkState.Failed -> stringResource(R.string.phone_failed)
        is LinkState.Negotiating -> stringResource(R.string.phone_negotiating_connection)
        is LinkState.Stopping -> stringResource(R.string.phone_stopping)
        is LinkState.Idle -> stringResource(R.string.phone_waiting_for_your_car)
    }

    val detail = when (link) {
        is LinkState.Connected -> listOfNotNull(
            connectedLabel,
            formatDuration((nowMillis - link.sinceMillis).coerceAtLeast(0L)),
        ).joinToString(" · ")
        is LinkState.Negotiating -> link.step.ifBlank { manualRetryHint }
        is LinkState.Failed -> listOfNotNull(
            link.reason.takeIf { it.isNotBlank() },
            manualRetryHint,
        ).joinToString(" · ")
        is LinkState.Stopping -> stringResource(R.string.phone_releasing_the_session)
        is LinkState.Idle -> idleHint ?: stringResource(R.string.phone_automatic_listening_hint)
    }

    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            BrandHalo(
                badgeKey = badgeKey,
                label = profileLabel.orEmpty(),
                ringColor = statusColor,
                breathing = link !is LinkState.Connected,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = detail,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!profileLabel.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = profileLabel,
                        color = TextSecondary.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (onToggleAutoConnect != null) {
                Spacer(Modifier.width(10.dp))
                AutoSwitch(
                    checked = autoConnectEnabled,
                    enabled = autoConnectToggleEnabled,
                    onCheckedChange = onToggleAutoConnect,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        key(connectionAttemptId, link.javaClass) {
            val busy = link is LinkState.Connected ||
                link is LinkState.Negotiating ||
                link is LinkState.Stopping
            PillButton(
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
                Spacer(Modifier.height(8.dp))
                key(connectionAttemptId) {
                    PillButton(
                        text = stringResource(R.string.phone_enable_discoverability),
                        filled = false,
                        onClick = onMakeDiscoverable,
                    )
                }
            }
            if (!startEnabled && !busy) {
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

/** 圆形车标托：浅色圆底 + 状态色描边 + 呼吸，内置真实车标。 */
@Composable
private fun BrandHalo(
    badgeKey: String,
    label: String,
    ringColor: Color,
    breathing: Boolean,
) {
    val p = LocalAppPalette.current
    val breath = if (breathing) {
        val transition = rememberInfiniteTransition(label = "hero-halo")
        transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
            label = "hero-halo-alpha",
        )
    } else {
        null
    }
    val ringAlpha = 0.22f + 0.33f * (breath?.value ?: 1f)
    Box(
        Modifier
            .size(74.dp)
            .clip(CircleShape)
            .background(p.inset, CircleShape)
            .border(1.5.dp, ringColor.copy(alpha = ringAlpha), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CarBrandBadge(badgeKey, label, size = 44.dp, framed = false)
    }
}

/** 整宽圆角主按钮：实心系统蓝；连接中改为红色描边。 */
@Composable
private fun PillButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    filled: Boolean = true,
    danger: Boolean = false,
) {
    val p = LocalAppPalette.current
    val fill = when {
        danger -> p.error.copy(alpha = if (enabled) 0.10f else 0.05f)
        filled -> p.accent.copy(alpha = if (enabled) 1f else 0.35f)
        else -> p.inset
    }
    val content = when {
        danger -> p.error
        filled -> p.onAccent
        else -> p.text
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(fill)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = content.copy(alpha = if (enabled) 1f else 0.45f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** 方形开关：轨道 51×31，滑块 27，iOS 形态。 */
@Composable
private fun AutoSwitch(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val p = LocalAppPalette.current
    val track by animateColorAsState(
        targetValue = if (checked) p.success else p.outline,
        animationSpec = tween(160),
        label = "switch-track",
    )
    Row(
        modifier = Modifier
            .size(width = 51.dp, height = 31.dp)
            .background(track, CircleShape)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .semantics { stateDescription = if (checked) "on" else "off" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (checked) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            Modifier
                .padding(2.dp)
                .size(27.dp)
                .background(Color.White.copy(alpha = if (enabled) 1f else 0.6f), CircleShape),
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
