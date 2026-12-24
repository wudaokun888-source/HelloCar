package io.github.hypercar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hypercar.ui.theme.ElectricCyan
import io.github.hypercar.ui.theme.LocalAppPalette
import io.github.hypercar.ui.theme.LocalGlass
import io.github.hypercar.ui.theme.TextSecondary

/** 工业直角圆角：所有面板统一 3dp，视觉上接近硬边。 */
private val PanelShape = RoundedCornerShape(3.dp)

/**
 * 面板 Modifier：哑光实底 + 1px 发丝描边 + 3dp 硬圆角。
 * 无模糊、无半透、无辉光——刻意与玻璃拟态相反。
 * 左上角一枚 14×2dp 的琥珀刻度，是这套界面的识别符号。
 */
@Composable
fun Modifier.glassPanel(
    cornerRadius: Dp = LocalGlass.current.cornerRadius,
    glow: Boolean = false,
    glowColor: Color = LocalGlass.current.glowColor,
): Modifier {
    val p = LocalAppPalette.current
    val shape = RoundedCornerShape(cornerRadius.coerceAtMost(4.dp))
    return this
        .background(p.panel, shape)
        .border(1.dp, p.outline, shape)
}

/** 面板：哑光底 + 发丝线，内容统一 16dp 内边距。 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = LocalGlass.current.cornerRadius,
    glow: Boolean = false,
    glowColor: Color = LocalGlass.current.glowColor,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.glassPanel(cornerRadius = cornerRadius, glow = glow, glowColor = glowColor)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * 章节标题：左侧 3dp 琥珀竖条 + 全大写宽字距小字。
 * 与标题正文形成「工程标签」气质，替代原来的圆润小标题。
 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Row(
        modifier = modifier.padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 3.dp, height = 12.dp)
                .background(p.accent),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
            ),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * 主 / 次按钮：直角块状（3dp），全宽 52dp，最小触达 44dp。
 * [filled] = true 琥珀实心 + 深色字；false 为 1px 描边按钮，无底色。
 */
@Composable
fun CapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    containerColor: Color = ElectricCyan,
    contentColor: Color = Color.Unspecified,
    borderColor: Color = ElectricCyan,
    leadingIcon: ImageVector? = null,
    horizontalPadding: Dp = 16.dp,
) {
    val palette = LocalAppPalette.current
    val resolvedContent = if (contentColor == Color.Unspecified) {
        if (filled) palette.onAccent else palette.text
    } else {
        contentColor
    }
    val tint = resolvedContent.copy(alpha = if (enabled) 1f else 0.35f)
    val fill = if (filled) {
        containerColor.copy(alpha = if (enabled) 1f else 0.22f)
    } else {
        Color.Transparent
    }
    val stroke = if (filled) fill else borderColor.copy(alpha = if (enabled) 0.75f else 0.25f)
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .background(fill, RoundedCornerShape(3.dp))
            .border(1.dp, stroke, RoundedCornerShape(3.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
            ),
            color = tint,
            maxLines = 1,
        )
    }
}

/** 状态指示：方形色块（在线为实心，离线为空心描边），替代原来的圆点。 */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, dotSize: Dp = 8.dp) {
    Box(
        modifier
            .size(dotSize)
            .background(color, RoundedCornerShape(1.dp)),
    )
}
