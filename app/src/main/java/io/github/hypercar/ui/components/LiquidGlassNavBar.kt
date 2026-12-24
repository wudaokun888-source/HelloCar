package io.github.hypercar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hypercar.ui.theme.LocalAppPalette

val LocalFloatingNavBarClearance = androidx.compose.runtime.compositionLocalOf { 0.dp }

@Immutable
data class LiquidGlassNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * 底部控制台栏（Console Rail）：
 * 通栏、哑光实底、顶部 1px 发丝线，四等分方格；选中格顶部一条 2dp 琥珀指示条，
 * 图标与标签转琥珀并加粗；未选中为灰。投屏进行中时顶部发丝线整条转琥珀。
 *
 * 刻意不使用模糊、折射与悬浮胶囊轮廓——与上游的液态玻璃悬浮底栏在形状与观感上完全不同。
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(p.navigation)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(if (projectionBusy) p.accent else p.outline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == clampedSelected
                val tint by animateColorAsState(
                    targetValue = if (selected) p.accent else p.secondaryText,
                    animationSpec = tween(160),
                    label = "nav-tint",
                )
                val interaction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = !selected,
                        ) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (selected) p.accent else Color.Transparent),
                    )
                    Spacer(Modifier.height(8.dp))
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = item.label,
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        letterSpacing = 1.1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                }
                if (index != items.lastIndex) {
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(p.outline),
                    )
                }
            }
        }
    }
}
