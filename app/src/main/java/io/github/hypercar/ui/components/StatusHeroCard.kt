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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hypercar.R
import io.github.hypercar.core.LinkState
import io.github.hypercar.ui.theme.HigDivider
import io.github.hypercar.ui.theme.HigMotion
import io.github.hypercar.ui.theme.HigPrimaryButton
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.HigRow
import io.github.hypercar.ui.theme.HigSpacing
import io.github.hypercar.ui.theme.HigSwitch
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette
import kotlinx.coroutines.delay

/**
 * 首页状态卡（按 Apple HIG 重绘）
 * ---------------------------------------------------------------------------
 * 层级只由排版与留白决定：
 *  1. 车标徽章居中，外圈状态色做极轻呼吸（连接态不动，避免无意义动效）
 *  2. 状态标题 Title1(28/SemiBold)，副标题 Footnote(13) 次级灰，最多两行
 *  3. 车机档案降为 Caption(12) 胶囊标签，不与标题争层级
 *  4. 主操作 50dp 填充胶囊：连接为系统蓝，断开为红色 destructive
 *  5. 次级操作（可发现模式）用 tinted 按钮，和主操作拉开强弱
 *  6.「上车自动连接」独立分组行，HIG 开关右对齐，命中区 48dp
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
        animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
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
        ).joinToString("  ·  ")
        is LinkState.Negotiating -> link.step.ifBlank { manualRetryHint }
        is LinkState.Failed -> listOfNotNull(
            link.reason.takeIf { it.isNotBlank() },
            manualRetryHint,
        ).joinToString("  ·  ")
        is LinkState.Stopping -> stringResource(R.string.phone_releasing_the_session)
        is LinkState.Idle -> idleHint ?: stringResource(R.string.phone_automatic_listening_hint)
    }

    Column(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = HigSpacing.pageHorizontal)
                .clip(RoundedCornerShape(HigRadius.card))
                .background(p.panel)
                .padding(horizontal = HigSpacing.l, vertical = HigSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandHalo(
                badgeKey = badgeKey,
                label = profileLabel.orEmpty(),
                ringColor = statusColor,
                pulse = link !is LinkState.Connected,
            )

            Spacer(Modifier.height(HigSpacing.m))

            Text(
                text = title,
                style = HigType.title1,
                color = p.text,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(HigSpacing.xs))

            Text(
                text = detail,
                style = HigType.footnote,
                color = p.secondaryText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (!profileLabel.isNullOrBlank()) {
                Spacer(Modifier.height(HigSpacing.s))
                Text(
                    text = profileLabel,
                    style = HigType.caption1,
                    color = p.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(HigRadius.capsule))
                        .background(p.inset)
                        .padding(horizontal = HigSpacing.s, vertical = 5.dp),
                )
            }

            Spacer(Modifier.height(HigSpacing.l))

            key(connectionAttemptId, link.javaClass) {
                val busy = link is LinkState.Connected || link is LinkState.Negotiating || link is LinkState.Stopping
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
                if (onMakeDiscoverable != null && link is LinkState.Negotiating) {
                    Spacer(Modifier.height(HigSpacing.xs))
                    Text(
                        text = stringResource(R.string.phone_bmw_invitation_hint),
                        style = HigType.footnote,
                        color = p.secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(HigSpacing.xs))
                    key(connectionAttemptId) {
                        HigPrimaryButton(
                            text = stringResource(R.string.phone_enable_discoverability),
                            onClick = onMakeDiscoverable,
                            tonal = true,
                        )
                    }
                }
                if (!startEnabled && !busy) {
                    Spacer(Modifier.height(HigSpacing.s))
                    Text(
                        text = startBlockReason ?: stringResource(R.string.phone_complete_the_setup_guide_first),
                        style = HigType.footnote,
                        color = p.warning,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (onToggleAutoConnect != null) {
            Spacer(Modifier.height(HigSpacing.groupGap))
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HigSpacing.pageHorizontal)
                    .clip(RoundedCornerShape(HigRadius.card))
                    .background(p.panel),
            ) {
                HigRow(
                    title = stringResource(R.string.phone_auto_connect_setting),
                    subtitle = if (autoConnectToggleEnabled) null else stringResource(R.string.phone_auto_connect_overlay_hint),
                    trailing = {
                        HigSwitch(
                            checked = autoConnectEnabled,
                            enabled = autoConnectToggleEnabled,
                            onCheckedChange = onToggleAutoConnect,
                        )
                    },
                )
                HigDivider()
            }
        }
    }
}

/** 车标徽章：88dp 圆形淡底 + 状态色细环（呼吸只改环透明度）。 */
@Composable
private fun BrandHalo(
    badgeKey: String,
    label: String,
    ringColor: Color,
    pulse: Boolean,
) {
    val p = LocalAppPalette.current
    val glow = if (pulse) {
        val transition = rememberInfiniteTransition(label = "hero-halo")
        transition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
            label = "hero-halo-alpha",
        )
    } else {
        null
    }
    val level = glow?.value ?: 1f
    val ringAlpha = 0.16f + 0.26f * level
    Box(
        Modifier
            .size(88.dp)
            .clip(CircleShape)
            .background(p.inset, CircleShape)
            .border(1.5.dp, ringColor.copy(alpha = ringAlpha), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CarBrandBadge(badgeKey, label, size = 52.dp, framed = false)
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
