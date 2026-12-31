package io.github.hypercar.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
 * Apple HIG 落地层 V3「Vision」
 * ---------------------------------------------------------------------------
 * 页面只允许从这里取尺寸、字阶、色块与动效，避免每页各写一套魔法数字。
 * 与 V2 的差别（也是这次整体改版的骨架）：
 *  · 列表卡片圆角 18dp、内嵌控件 12dp、图标瓦片 9dp，比 V2 全面放大一档
 *  · 所有可点元素 ≥ 48dp；列表行 50dp；主按钮 52dp
 *  · 列表行一律「彩色图标瓦片 + 标题/副标题 + 尾部值/开关/雪佛龙」，靠颜色认功能
 *  · 分段控件自己画（轨道 + 白滑块），不用 Material 默认外观
 *  · 动效只做按压 0.12s、状态 0.24s、转场 0.30s，全部无回弹
 */
object HigSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 20.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** 页面左右安全边距。 */
    val pageHorizontal = 16.dp

    /** 分组与分组之间的留白。 */
    val groupGap = 20.dp

    /** 分组内行与行的分隔线左右内缩（无图标时的默认值）。 */
    val separatorInset = 16.dp

    /** 带图标瓦片的分隔线内缩：16 + 瓦片 30 + 间隙 12。 */
    val tileSeparatorInset = 58.dp
}

object HigRadius {
    val control = 12.dp
    val card = 18.dp
    val sheet = 30.dp
    val capsule = 999.dp
    val tile = 9.dp
}

object HigMetric {
    /** 最小命中区（含内边距）。 */
    val minTouchTarget = 48.dp

    /** 列表行视觉高度（单行文字）。 */
    val rowHeight = 50.dp

    /** 主按钮高度。 */
    val primaryButtonHeight = 52.dp

    /** 底部标签栏内容高度。 */
    val tabBarHeight = 52.dp

    /** 导航条内容高度。 */
    val navBarHeight = 49.dp

    /** 图标瓦片边长。 */
    val tile = 30.dp
}

object HigMotion {
    /** 按压反馈：短、不带回弹。 */
    const val pressSeconds = 0.12f

    /** 状态切换（开关、选中、颜色）。 */
    const val stateSeconds = 0.24f

    /** 页面/弹层转场。 */
    const val transitionSeconds = 0.30f

    val standard: Easing = FastOutSlowInEasing
    val enter: Easing = CubicBezierEasing(0.2f, 0.9f, 0.1f, 1f)
    val exit: Easing = LinearOutSlowInEasing

    fun <T> settle() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}

/**
 * 字阶。全部走系统字重，不使用 Light；中文不加字距，数字才用等宽。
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

    /** 分组标题：13pt、次级灰、句子式大小写。 */
    val sectionHeader = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)

    /** 分组脚注。 */
    val sectionFooter = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)

    /** 数据大字：等宽数字，用于仪表盘上的帧率/码率。 */
    val metric = TextStyle(fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp)

    /** 数据说明：数据大字下面那行 11pt 灰字。 */
    val metricLabel = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp)
}

/** 页面左右统一边距。 */
fun Modifier.higPagePadding(): Modifier = this.padding(horizontal = HigSpacing.pageHorizontal)

/** 分组标题（左对齐、灰色）。 */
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

/** 单层卡片：18dp 圆角、实心底，不描边。 */
@Composable
fun HigCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = HigRadius.card,
    fill: Color? = null,
    contentPadding: PaddingValues = PaddingValues(HigSpacing.m),
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalAppPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(fill ?: p.panel)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * iOS 分组卡片（Inset Grouped）：18dp 圆角实心卡片，行间发丝线由调用方插入。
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

/** 行内发丝线。默认左内缩 16dp；带图标瓦片的列表传 [tileSeparatorInset]。 */
@Composable
fun HigDivider(modifier: Modifier = Modifier, inset: Dp = HigSpacing.separatorInset) {
    val p = LocalAppPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = inset)
            .height(0.5.dp)
            .background(p.outline)
            .then(modifier),
    )
}

/**
 * 彩色图标瓦片：30dp 圆角方块（半径 9dp）+ 白色字形。
 * 这是 V3 的识别符号——用户靠颜色记位置，跟 iOS 设置页一样。
 */
@Composable
fun HigIconTile(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = HigMetric.tile,
    glyphSize: Dp = 17.dp,
) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(HigRadius.tile))
            .background(tint),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(glyphSize),
        )
    }
}

/**
 * 列表行：彩色瓦片 + 标题 +（可选）副标题 +（可选）尾部值 / 自定义尾部 / 雪佛龙。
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
            .heightIn(min = HigMetric.rowHeight)
            .padding(horizontal = HigSpacing.m, vertical = HigSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            HigIconTile(icon = leadingIcon, tint = leadingTint ?: HigTint.indigo)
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
            Spacer(Modifier.width(HigSpacing.xs))
            Text(value, style = HigType.subheadline, color = p.secondaryText, maxLines = 1)
        }
        if (trailing != null) {
            Spacer(Modifier.width(HigSpacing.xs))
            trailing()
        }
        if (chevron) {
            Spacer(Modifier.width(HigSpacing.xs))
            HigChevron()
        }
    }
}

/** 右向雪佛龙：17dp、三级灰。 */
@Composable
fun HigChevron(tint: Color? = null) {
    val p = LocalAppPalette.current
    Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = tint ?: p.secondaryText.copy(alpha = 0.55f),
        modifier = Modifier.size(17.dp),
    )
}

/** 主按钮：52dp 高、14dp 圆角实心块。按压缩到 0.97 并略降透明度。 */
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
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = tween((HigMotion.pressSeconds * 1000).toInt()),
        label = "hig-button-scale",
    )
    val fill = when {
        destructive -> p.error.copy(alpha = if (enabled) 1f else 0.3f)
        tonal -> p.accent.copy(alpha = if (enabled) 0.14f else 0.07f)
        else -> p.accent.copy(alpha = if (enabled) 1f else 0.3f)
    }
    val contentColor = when {
        destructive -> Color.White
        tonal -> p.accent
        else -> p.onAccent
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HigMetric.primaryButtonHeight)
            .scale(scale)
            .clip(RoundedCornerShape(HigRadius.control))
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

/** 次级按钮：淡色底、主色字。 */
@Composable
fun HigTintedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = HigPrimaryButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, tonal = true)

/** HIG 开关：51×31 轨道、27 直径白滑块；开启为主色。整块 ≥ 48dp 命中区。 */
@Composable
fun HigSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val p = LocalAppPalette.current
    val track by animateColorAsState(
        targetValue = if (checked) p.accent else p.secondaryText.copy(alpha = 0.28f),
        animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
        label = "hig-switch-track",
    )
    val thumbDistance = 20.dp
    val knobOffset by animateDpAsState(
        targetValue = if (checked) thumbDistance else 0.dp,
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

/** 状态圆点：8dp，带一圈同色淡底。 */
@Composable
fun HigStatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * 分段控件（HIG Segmented Control）：整体凹槽 + 选中项白/深色浮起滑块。
 * 相比 Material 的 SegmentedButton 更接近 iOS，且文案永远单行居中。
 */
@Composable
fun HigSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (options.isEmpty()) return
    val p = LocalAppPalette.current
    val clamped = selectedIndex.coerceIn(options.indices)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(HigRadius.tile + 1.dp))
            .background(p.inset)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val active = index == clamped
            val fg by animateColorAsState(
                targetValue = if (active) p.text else p.secondaryText,
                animationSpec = tween((HigMotion.stateSeconds * 1000).toInt()),
                label = "seg-fg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(HigRadius.tile - 1.dp))
                    .then(if (active) Modifier.background(p.panel) else Modifier)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** 数据格：大数字 + 灰色说明，用于首页仪表盘。 */
@Composable
fun HigMetricCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
    caption: String? = null,
) {
    val p = LocalAppPalette.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = HigType.metric,
            color = valueColor ?: p.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = HigType.metricLabel,
            color = p.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (caption != null) {
            Text(
                text = caption,
                style = HigType.caption1,
                color = p.secondaryText.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 小徽标：分组标题右侧的计数胶囊（如「3 项待办」）。 */
@Composable
fun HigBadge(text: String, tint: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold),
        color = tint,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(HigRadius.capsule))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** 内容区最大宽度：平板/车机上不让列表无限拉宽（HIG 的可读行宽）。 */
val HigContentPadding = PaddingValues(horizontal = HigSpacing.pageHorizontal)
