package io.github.hypercar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hypercar.ui.theme.HigMetric
import io.github.hypercar.ui.theme.HigMotion
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.LocalAppPalette

val LocalFloatingNavBarClearance = androidx.compose.runtime.compositionLocalOf { 0.dp }

/** 底部一项：标签 + 图标。 */
@Immutable
data class LiquidGlassNavItem(val label: String, val icon: ImageVector)

/**
 * 底部标签栏 V3
 * ---------------------------------------------------------------------------
 * 与 V2 的区别：**选中项变成一枚浅色胶囊**（图标 + 文字一起裹进去），
 * 未选中只剩灰色图标与文字；栏体是扁平底 + 顶部 0.5dp 发丝线，
 * 投屏进行中时发丝线转主色，作为「后台正在投屏」的全局信号。
 *
 * HIG 指标：栏高 52dp、每项命中区整格（宽 = 屏宽/项数）、按压缩到 0.94。
 */
@Composable
fun LiquidGlassNavBar(
    items: List<LiquidGlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdropLayer: Any,
    backdropOriginInRoot: Offset,
    projectionBusy: Boolean,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val p = LocalAppPalette.current
    val clampedSelected = selectedIndex.coerceIn(items.indices)
    val hairline = if (projectionBusy) p.accent else p.outline

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(p.navigation)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(hairline.copy(alpha = if (projectionBusy) 0.9f else 1f)),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(HigMetric.tabBarHeight)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == clampedSelected
                val tint by animateColorAsState(
                    targetValue = if (selected) p.accent else p.secondaryText,
                    animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
                    label = "nav-tint",
                )
                val capsuleAlpha by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
                    label = "nav-capsule",
                )
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.94f else 1f,
                    animationSpec = tween((HigMotion.pressSeconds * 1000).toInt()),
                    label = "nav-press",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = !selected,
                        ) { onSelect(index) }
                        .padding(horizontal = 3.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .scale(scale)
                            .background(
                                p.accent.copy(alpha = 0.12f * capsuleAlpha),
                                RoundedCornerShape(HigRadius.control),
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(21.dp),
                        )
                        if (selected) {
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = item.label,
                                color = tint,
                                style = io.github.hypercar.ui.theme.HigType.caption1.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(end = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
