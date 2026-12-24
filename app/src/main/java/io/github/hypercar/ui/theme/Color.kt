package io.github.hypercar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * HelloCar 设计语言 —— AppPalette
 *
 * 「石墨 · 信号琥珀」体系：哑光石墨 / 暖白纸作为唯一底色，全界面不使用半透明玻璃与模糊，
 * 只用 1px 发丝线切分区域；琥珀是唯一信号色（主操作与焦点），其余状态色低饱和。
 * 所有组件只读这里，改一处即整体换肤。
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
    /** 刻度网格色，工业仪表背景专用。 */
    val grid: Color = Color(0xFF141619),
)

/** 深色：哑光石墨底 + 琥珀信号，像车载仪表而不是玻璃卡片。 */
val DarkAppPalette = AppPalette(
    dark = true,
    background = Color(0xFF08090A),
    panel = Color(0xFF0F1113),
    outline = Color(0xFF262A30),
    accent = Color(0xFFF5A524),
    secondary = Color(0xFF8FA3B8),
    success = Color(0xFF46C08A),
    warning = Color(0xFFF5A524),
    error = Color(0xFFE5554E),
    text = Color(0xFFF2F3F5),
    secondaryText = Color(0xFF8B9199),
    onAccent = Color(0xFF120D05),
    inset = Color(0xFF141619),
    navigation = Color(0xFF0B0C0E),
    scrim = Color(0xD9000000),
    grid = Color(0xFF141619),
)

/** 浅色：暖白纸 + 墨黑字 + 深琥珀，白天车内强光下依然清晰。 */
val LightAppPalette = AppPalette(
    dark = false,
    background = Color(0xFFF5F4F1),
    panel = Color(0xFFFFFFFF),
    outline = Color(0xFFD9D7D2),
    accent = Color(0xFFB45309),
    secondary = Color(0xFF4A5563),
    success = Color(0xFF12795A),
    warning = Color(0xFF9A5806),
    error = Color(0xFFB42318),
    text = Color(0xFF0C0D0E),
    secondaryText = Color(0xFF6B7076),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0xFFEFEEEA),
    navigation = Color(0xFFFCFBF9),
    scrim = Color(0x99000000),
    grid = Color(0xFFE7E5E0),
)

val LocalAppPalette = staticCompositionLocalOf { DarkAppPalette }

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

val ScrimDeepSpace: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.scrim

/** 背景刻度线颜色。 */
val GridLine: Color
    @Composable @ReadOnlyComposable get() = LocalAppPalette.current.grid
