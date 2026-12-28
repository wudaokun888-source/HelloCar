package io.github.hypercar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hypercar.ui.theme.HigMetric
import io.github.hypercar.ui.theme.HigMotion
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette

val LocalFloatingNavBarClearance = androidx.compose.runtime.compositionLocalOf { 0.dp }

@Immutable
data class LiquidGlassNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * 底部标签栏（按 Apple HIG 的 Tab Bar 重做）
 * ---------------------------------------------------------------------------
 * · 内容高度 50dp，叠在系统导航条安全区之上；顶部 0.5dp 发丝线，不做模糊与投影
 * · 图标 23dp + 标签 Caption(11)，选中态整体转系统蓝，未选中为次级灰
 * · 命中区为整格（宽 = 屏宽/项数，高 50dp），按压时缩到 0.94 并在 0.12s 内回弹
 * · 投屏进行中时，发丝线与选中项一起转强调色，作为「正在投屏」的全局信号
 * 参数与原实现保持一致，调用方无需改动；[backdropLayer] 仅为兼容保留。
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
                .background(hairline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(HigMetric.tabBarHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == clampedSelected
                val tint by animateColorAsState(
                    targetValue = if (selected) p.accent else p.secondaryText,
                    animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
                    label = "nav-tint",
                )
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.94f else 1f,
                    animationSpec = tween((HigMotion.pressSeconds * 1000).toInt()),
                    label = "nav-press",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = !selected,
                        ) { onSelect(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier
                            .size(23.dp)
                            .scale(scale)
                            .alpha(if (selected) 1f else 0.92f),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = tint,
                        style = HigType.caption2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }
            }
        }
    }
}
