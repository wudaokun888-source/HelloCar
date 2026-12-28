package io.github.hypercar.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Apple Design / HIG 落地层
 * ---------------------------------------------------------------------------
 * 这一层把 HIG 的硬指标变成代码里的常量与基础组件，页面只允许从这里取尺寸、
 * 字阶与动效，避免每页各写一套魔法数字：
 *  · 间距：4pt 基准栅格（8 / 12 / 16 / 20 / 24 / 32），组内紧凑、组间留白
 *  · 命中区：任何可点元素 ≥ 48×48dp（HIG 要求 44×44pt，Android 再加 4dp 余量）
 *  · 字阶：Large Title 34 / Title1 28 / Title2 22 / Title3 20 / Headline 17 半粗
 *          Body 17 / Callout 16 / Subheadline 15 / Footnote 13 / Caption 12、11
 *  · 圆角：列表卡 14、内嵌控件 10、浮动底栏 26、弹层 28
 *  · 动效：按压 0.1s、状态切换 0.24s、转场 0.32s；统一缓动，不做弹跳
 */
object HigSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 20.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** 页面左右安全边距：iPhone 列表的 16pt 分组边距。 */
    val pageHorizontal = 16.dp

    /** 分组与分组之间的留白。 */
    val groupGap = 22.dp

    /** 分组内行与行的分隔线左右内缩。 */
    val separatorInset = 16.dp
}

object HigRadius {
    val control = 10.dp
    val card = 14.dp
    val sheet = 28.dp
    val capsule = 999.dp
}

object HigMetric {
    /** 最小命中区（含内边距）。 */
    val minTouchTarget = 48.dp

    /** 列表行视觉高度（单行文字）。 */
    val rowHeight = 48.dp

    /** 主按钮高度：HIG 的 50pt 大号填充按钮。 */
    val primaryButtonHeight = 50.dp

    /** 底部标签栏内容高度（49pt + 安全区由 windowInsets 负责）。 */
    val tabBarHeight = 50.dp

    /** 导航条内容高度。 */
    val navBarHeight = 44.dp
}

object HigMotion {
    /** 按压反馈：短、不带回弹。 */
    const val pressSeconds = 0.12f

    /** 状态切换（开关、选中、颜色）。 */
    const val stateSeconds = 0.24f

    /** 页面/弹层转场。 */
    const val transitionSeconds = 0.32f

    val standard: Easing = FastOutSlowInEasing
    val enter: Easing = CubicBezierEasing(0.2f, 0.9f, 0.1f, 1f)
    val exit: Easing = LinearOutSlowInEasing

    fun <T> settle() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}

/**
 * HIG 字阶。全部走系统字重，不使用 Light；中文不加字距，数字才用等宽。
 */
object HigType {
    val largeTitle = TextStyle(fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
    val title1 = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp)
    val title2 = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp)
    val title3 = TextStyle(fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
    val headline = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
    val callout = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal)
    val subheadline = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal)
    val footnote = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
    val caption1 = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal)
    val caption2 = TextStyle(fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Normal)

    /** 分组标题：13pt、次级灰、句子式大小写（HIG 推荐，不用全大写）。 */
    val sectionHeader = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)

    /** 分组脚注。 */
    val sectionFooter = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
}

/** 页面左右统一边距。 */
fun Modifier.higPagePadding(): Modifier = this.padding(horizontal = HigSpacing.pageHorizontal)

/** 分组标题（左对齐、灰色、可带上方的留白）。 */
@Composable
fun HigSectionHeader(text: String, modifier: Modifier = Modifier, topPadding: Dp = HigSpacing.groupGap) {
    val p = LocalAppPalette.current
    Text(
        text = text,
        style = HigType.sectionHeader,
        color = p.secondaryText,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = HigSpacing.m + 4.dp, end = HigSpacing.m, top = topPadding, bottom = HigSpacing.xs),
    )
}

/** 分组脚注：说明文字，13pt 次级灰。 */
@Composable
fun HigSectionFooter(text: String, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Text(
        text = text,
        style = HigType.sectionFooter,
        color = p.secondaryText,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = HigSpacing.m + 4.dp, end = HigSpacing.m, top = HigSpacing.xs, bottom = HigSpacing.xs),
    )
}

/**
 * iOS 分组卡片（Inset Grouped）：14dp 圆角实心卡片，内部行之间 0.5dp 发丝线，
 * 发丝线左侧内缩 16dp（与 iOS 设置页一致）。
 */
@Composable
fun HigGroup(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalAppPalette.current
    Column(modifier.fillMaxWidth()) {
        if (header != null) HigSectionHeader(header)
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = HigSpacing.pageHorizontal)
                .clip(RoundedCornerShape(HigRadius.card))
                .background(p.panel),
        ) { content() }
        if (footer != null) HigSectionFooter(footer)
    }
}

/** 行内发丝线。 */
@Composable
fun HigDivider(modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = HigSpacing.separatorInset)
            .height(0.5.dp)
            .background(p.outline)
            .then(modifier),
    )
}

/**
 * 列表行：标题 +（可选）副标题 +（可选）尾部内容 +（可选）雪佛龙。
 * 最小高度 48dp，整行可点，按压时底色变暗（HIG 的 pressed state）。
 */
@Composable
fun HigRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    leadingTint: Color? = null,
    value: String? = null,
    chevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val p = LocalAppPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg = if (pressed && onClick != null) p.inset else Color.Transparent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
            .then(if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null) { onClick() } else Modifier)
            .heightIn(min = HigMetric.minTouchTarget)
            .padding(horizontal = HigSpacing.m, vertical = HigSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingTint ?: p.accent,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(HigSpacing.s))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = HigType.body, color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = HigType.footnote, color = p.secondaryText, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        if (value != null) {
            Spacer(Modifier.width(HigSpacing.s))
            Text(value, style = HigType.body, color = p.secondaryText, maxLines = 1)
        }
        if (trailing != null) {
            Spacer(Modifier.width(HigSpacing.s))
            trailing()
        }
        if (chevron) {
            Spacer(Modifier.width(HigSpacing.xs))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = p.secondaryText.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * 主按钮：HIG 的填充胶囊（50dp 高、系统蓝底白字）。
 * 按压时缩到 0.97 并略降透明度，松手用弹簧回到 1，不做渐变与阴影。
 */
@Composable
fun HigPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    tonal: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val p = LocalAppPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = if (pressed && enabled) 0.97f else 1f
    val fill = when {
        destructive -> p.error.copy(alpha = if (enabled) 1f else 0.3f)
        tonal -> p.accent.copy(alpha = if (enabled) 0.14f else 0.07f)
        else -> p.accent.copy(alpha = if (enabled) 1f else 0.3f)
    }
    val contentColor = when {
        destructive -> p.onAccent
        tonal -> p.accent
        else -> p.onAccent
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HigMetric.primaryButtonHeight)
            .scale(scale)
            .clip(RoundedCornerShape(HigRadius.capsule))
            .background(fill)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = contentColor, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(HigSpacing.xs))
            }
            Text(
                text = text,
                style = HigType.headline,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 次级按钮：淡色底、系统蓝字（HIG 的 tinted button）。 */
@Composable
fun HigTintedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = HigPrimaryButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, tonal = true)

/**
 * HIG 开关：51×31 轨道、27 直径白滑块，开启绿、关闭灰，滑块位移带弹簧。
 * 整块为命中区（≥48dp 高）。
 */
@Composable
fun HigSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val p = LocalAppPalette.current
    val track by androidx.compose.animation.animateColorAsState(
        targetValue = if (checked) p.success else p.outline,
        animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
        label = "hig-switch-track",
    )
    val knobOffset by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = HigMotion.settle(),
        label = "hig-switch-knob",
    )
    Box(
        modifier = modifier
            .heightIn(min = HigMetric.minTouchTarget)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 51.dp, height = 31.dp)
                .clip(CircleShape)
                .background(track)
                .alpha(if (enabled) 1f else 0.5f),
        ) {
            Box(
                Modifier
                    .offset(x = knobOffset + 2.dp, y = 2.dp)
                    .size(27.dp)
                    .background(Color.White, CircleShape),
            )
        }
    }
}

/** 状态圆点：8dp，带一圈 20% 的同色光晕，用于列表状态提示。 */
@Composable
fun HigStatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.18f))
            .border(0.dp, Color.Transparent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(size / 2).clip(CircleShape).background(color))
    }
}

/** 内容区最大宽度：平板/车机上不让列表无限拉宽（HIG 的可读行宽）。 */
val HigContentPadding = PaddingValues(horizontal = HigSpacing.pageHorizontal)
