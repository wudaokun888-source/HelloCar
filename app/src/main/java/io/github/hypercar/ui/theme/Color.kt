package io.github.hypercar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * HelloCar 设计语言 V4「Apple Glass」
 * ---------------------------------------------------------------------------
 * 四套主题，全部取自 Apple 系统色板与系统材质观感：
 *  · 玻璃浅色 / 玻璃深色：iOS systemGroupedBackground + 半透明白/深灰玻璃面板
 *  · 晨曦蓝：清冷蓝灰底 + Apple Blue 强调，白天强光下依旧清爽
 *  · 曜石黑：石墨黑底 + Indigo 强调，夜间不刺眼、质感偏沉稳
 * 层级靠「玻璃面板 + 发丝描边 + 背景柔光」三件套建立，
 * 强调色只出现在真正可点的元素与状态上，装饰一律中性。
 */
@Immutable
data class AppPalette(
    val dark: Boolean,
    val background: Color,
    val panel: Color,
    val outline: Color,
    val accent: Color,
    val secondary: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val text: Color,
    val secondaryText: Color,
    val onAccent: Color,
    val inset: Color,
    val navigation: Color,
    val scrim: Color,
    /**
     * 浮层/弹窗底色，必须完全不透明。
     * 页面上的卡片用 [panel]（半透明玻璃）没问题，因为它背后就是同一张页面底；
     * 但弹窗背后是任意内容，一旦用半透明色，文字会直接压在首页上（1.0.0.59 的真实事故）。
     */
    val dialog: Color,
    /** 页面网格色：V4 不用网格，与底色同色即等于关掉。 */
    val grid: Color = Color(0xFF000000),
    /** 玻璃发丝描边。 */
    val glassStroke: Color = Color(0x33FFFFFF),
    /** 背景柔光主色（大色斑）。 */
    val glowPrimary: Color = Color.Transparent,
    /** 背景柔光副色（小色斑）。 */
    val glowSecondary: Color = Color.Transparent,
)

/** 玻璃深色：纯黑底 + 半透明深灰玻璃，iOS 深色模式观感。 */
val DarkAppPalette = AppPalette(
    dark = true,
    background = Color(0xFF000000),
    panel = Color(0xA61C1C1E),
    outline = Color(0x1FFFFFFF),
    accent = Color(0xFF0A84FF),
    secondary = Color(0xFF64D2FF),
    success = Color(0xFF30D158),
    warning = Color(0xFFFFD60A),
    error = Color(0xFFFF453A),
    text = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF98989F),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0x14FFFFFF),
    navigation = Color(0xFF0A0A0C),
    dialog = Color(0xFF1C1C1E),
    scrim = Color(0xB3000000),
    grid = Color(0xFF000000),
    glassStroke = Color(0x26FFFFFF),
    glowPrimary = Color(0x330A84FF),
    glowSecondary = Color(0x26BF5AF2),
)

/** 玻璃浅色：iOS 分组底色 + 半透明白玻璃。 */
val LightAppPalette = AppPalette(
    dark = false,
    background = Color(0xFFF5F6F8),
    panel = Color(0xDBFFFFFF),
    outline = Color(0x243C3C43),
    accent = Color(0xFF007AFF),
    secondary = Color(0xFF30B0C7),
    success = Color(0xFF34C759),
    // 浅底上的琥珀色用 Apple「可访问橙」深色变体：#FF9F0A 在白卡上只有 2.06:1，
    // 作状态字/图标读不清；#C93400 提到 5.28:1，仍是系统橙的同一色相。
    warning = Color(0xFFC93400),
    error = Color(0xFFFF3B30),
    text = Color(0xFF1C1C1E),
    secondaryText = Color(0xFF8A8A8E),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0x0D3C3C43),
    navigation = Color(0xFFF9F9FB),
    dialog = Color(0xFFFFFFFF),
    scrim = Color(0x33000000),
    grid = Color(0xFFF5F6F8),
    glassStroke = Color(0x143C3C43),
    glowPrimary = Color(0x24007AFF),
    glowSecondary = Color(0x1A30B0C7),
)

/** 晨曦蓝：清冷蓝底 + Apple Blue，同属浅色的第二套气质。 */
val DawnAppPalette = AppPalette(
    dark = false,
    background = Color(0xFFEAF2FF),
    panel = Color(0xD9FFFFFF),
    outline = Color(0x264A6A8F),
    accent = Color(0xFF0071E3),
    secondary = Color(0xFF5AC8FA),
    success = Color(0xFF34C759),
    warning = Color(0xFFB25000),
    error = Color(0xFFFF3B30),
    text = Color(0xFF0B1B2E),
    secondaryText = Color(0xFF5C6C82),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0x140071E3),
    navigation = Color(0xFFF3F8FF),
    dialog = Color(0xFFFFFFFF),
    scrim = Color(0x33000000),
    grid = Color(0xFFEAF2FF),
    glassStroke = Color(0x1A3C5A80),
    glowPrimary = Color(0x4D0071E3),
    glowSecondary = Color(0x335AC8FA),
)

/** 曜石黑：石墨黑底 + Indigo 强调，夜色里最沉稳的一套。 */
val ObsidianAppPalette = AppPalette(
    dark = true,
    background = Color(0xFF0A0A0C),
    panel = Color(0xB31A1A1F),
    outline = Color(0x1FFFFFFF),
    accent = Color(0xFF5E5CE6),
    secondary = Color(0xFFBF5AF2),
    success = Color(0xFF30D158),
    warning = Color(0xFFFFD60A),
    error = Color(0xFFFF453A),
    text = Color(0xFFF5F5F7),
    secondaryText = Color(0xFF8E8E93),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0x14FFFFFF),
    navigation = Color(0xFF121216),
    dialog = Color(0xFF17171C),
    scrim = Color(0xB3000000),
    grid = Color(0xFF0A0A0C),
    glassStroke = Color(0x26FFFFFF),
    glowPrimary = Color(0x3D5E5CE6),
    glowSecondary = Color(0x26BF5AF2),
)

val LocalAppPalette = staticCompositionLocalOf { DarkAppPalette }

/**
 * 功能色块（固定色，不随明暗切换）：白色字形压在饱和色上，
 * 两种模式下都能保持 4.5:1 左右的可读性，是 V3 最显眼的识别特征。
 */
object HigTint {
    val indigo = Color(0xFF4F55D2)
    val teal = Color(0xFF0E8C82)
    val orange = Color(0xFFC46A11)
    val pink = Color(0xFFC0306B)
    val purple = Color(0xFF8A47C6)
    val green = Color(0xFF1D8A4E)
    val slate = Color(0xFF6B7280)
    val red = Color(0xFFC93B32)
}

// 兼容既有组件的语义色读取口
val DeepSpace: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.background

val PanelGlass: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.panel

val StrokeGlass: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.outline

val ElectricCyan: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.accent

val NebulaViolet: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.secondary

val MintGreen: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.success

val AmberWarning: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.warning

val CoralError: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.error

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.text

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.secondaryText

val InkBlack: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.onAccent

val SurfaceInset: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.inset

val SurfaceNavBar: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.navigation

/** 浮层/弹窗实底：盖在任意内容之上的容器必须用它，不能用 [SurfaceInset]（半透明）或 panel。 */
val SurfaceDialog: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.dialog

val ScrimDeepSpace: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.scrim

/** 背景刻度线颜色。 */
val GridLine: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.grid
