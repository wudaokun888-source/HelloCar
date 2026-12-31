package io.github.hypercar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.hypercar.ui.theme.HigMotion
import io.github.hypercar.ui.theme.HigRadius
import io.github.hypercar.ui.theme.HigType
import io.github.hypercar.ui.theme.LocalAppPalette
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

/**
 * V4 玻璃面板：半透明底 + 顶部高光渐变 + 顶亮底暗的发丝描边 + 可选彩色辉光。
 * 底下模糊柔光会透上来，形成 iOS 毛玻璃卡片的厚度感（不是一张平色块）。
 */
@Composable
fun Modifier.glassPanel(
    cornerRadius: Dp = HigRadius.card,
    glow: Boolean = false,
    glowColor: Color = Color.Transparent,
): Modifier {
    val p = LocalAppPalette.current
    val shape = RoundedCornerShape(cornerRadius.coerceIn(10.dp, 28.dp))
    // 玻璃顶部受光：浅色主题靠白光提亮，深色主题靠淡白光压出磨砂面
    val sheen = Color.White.copy(alpha = if (p.dark) 0.08f else 0.34f)
    val edgeTop = p.glassStroke.copy(alpha = (p.glassStroke.alpha * 2.4f).coerceAtMost(1f))
    val edgeBottom = p.glassStroke.copy(alpha = p.glassStroke.alpha * 0.45f)
    return this
        .then(
            if (glow) Modifier.background(
                Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.10f), Color.Transparent),
                ),
                shape,
            ) else Modifier
        )
        .background(p.panel, shape)
        .background(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(0f to sheen, 0.42f to Color.Transparent, 1f to Color.Transparent),
            ),
            shape = shape,
        )
        .border(
            width = 0.8.dp,
            brush = Brush.verticalGradient(listOf(edgeTop, edgeBottom)),
            shape = shape,
        )
}

/** 面板：实心底 + 统一 16dp 内边距。 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HigRadius.card,
    glow: Boolean = false,
    glowColor: Color = Color.Transparent,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.glassPanel(cornerRadius = cornerRadius, glow = glow, glowColor = glowColor)
            .padding(contentPadding),
        content = content,
    )
}


/** 章节标题：一行灰色小字 + 左侧 4dp 起点，和 iOS 分组标题一致。 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = io.github.hypercar.ui.theme.TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp),
    )
}

/**
 * 主 / 次按钮：12dp 圆角块，最小高 48dp，按压缩到 0.97。
 * [filled] = true 为实心主色按钮；false 为浅灰底按钮（字为主色）。
 */
@Composable
fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    containerColor: Color = io.github.hypercar.ui.theme.ElectricCyan,
    contentColor: Color = Color.Unspecified,
    borderColor: Color = io.github.hypercar.ui.theme.ElectricCyan,
    leadingIcon: ImageVector? = null,
    horizontalPadding: Dp = 16.dp,
    textStyle: TextStyle? = null,
) {
    val palette = LocalAppPalette.current
    val resolvedContent = when {
        contentColor != Color.Unspecified -> contentColor
        filled -> palette.onAccent
        else -> palette.accent
    }
    val tint = resolvedContent.copy(alpha = if (enabled) 1f else 0.35f)
    val fill = if (filled) {
        containerColor.copy(alpha = if (enabled) 1f else 0.22f)
    } else {
        palette.inset
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = tween((HigMotion.pressSeconds * 1000).toInt()),
        label = "capsule-press",
    )
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(HigRadius.control))
            .background(fill)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = textStyle ?: HigType.subheadline.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1,
        )
    }
}

/** 状态指示：8dp 圆点。 */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, dotSize: Dp = 8.dp) {
    Box(
        modifier
            .size(dotSize)
            .clip(RoundedCornerShape(HigRadius.capsule))
            .background(color),
    )
}
