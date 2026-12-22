package io.github.hypercar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * HelloCar 设计语言 —— AppPalette
 *
 * 「石墨 · 靛蓝」体系：中性石墨底色承载内容，靛蓝只用于主操作与焦点，
 * 青瓷绿作为第二强调（连接成功、在线态），状态色统一采用低饱和的 UI 语义色。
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
)

/** 深色：近黑石墨底 + 高亮靛蓝，长时间车机副屏观看不刺眼。 */
val DarkAppPalette = AppPalette(
    dark = true,
    background = Color(0xFF0B0C0F),
    panel = Color(0xE616181D),
    outline = Color(0xFF2A2E37),
    accent = Color(0xFF6D8CFF),
    secondary = Color(0xFF35D3BE),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171),
    text = Color(0xFFF3F4F6),
    secondaryText = Color(0xFF9AA3AF),
    onAccent = Color(0xFF08090C),
    inset = Color(0xFF12141A),
    navigation = Color(0xF50E1015),
    scrim = Color(0xB3000000),
)

/** 浅色：暖白纸感底 + 沉稳靛蓝，白天车内强光下对比度足够。 */
val LightAppPalette = AppPalette(
    dark = false,
    background = Color(0xFFF6F7F9),
    panel = Color(0xFFFFFFFF),
    outline = Color(0xFFE4E7EC),
    accent = Color(0xFF2F5BFF),
    secondary = Color(0xFF0E9384),
    success = Color(0xFF12805C),
    warning = Color(0xFFB54708),
    error = Color(0xFFB42318),
    text = Color(0xFF0F1115),
    secondaryText = Color(0xFF667085),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0xFFEFF1F5),
    navigation = Color(0xF7FFFFFF),
    scrim = Color(0x99000000),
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
