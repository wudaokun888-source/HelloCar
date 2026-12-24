package io.github.hypercar.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * HelloCar 设计语言 —— AppPalette
 *
 * iOS 设置 / 支持 App 那一套：黑白灰底 + 一块实心卡片，主色只留给真正能点的东西。
 * 不画渐变、不做模糊、不加投影，层级全靠底色深浅与留白，颜色只承担「能不能点」的信号。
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
    /** 页面网格色：新体系不用网格，与底色同色即等于关掉。 */
    val grid: Color = Color(0xFF000000),
)

/** 深色：纯黑底 + #1C1C1E 卡片 + 系统蓝，和 HWCar 完全一致。 */
val DarkAppPalette = AppPalette(
    dark = true,
    background = Color(0xFF000000),
    panel = Color(0xFF1C1C1E),
    outline = Color(0xFF2C2C2E),
    accent = Color(0xFF0A84FF),
    secondary = Color(0xFF8E8E93),
    success = Color(0xFF30D158),
    warning = Color(0xFFFF9F0A),
    error = Color(0xFFFF453A),
    text = Color(0xFFF2F2F7),
    secondaryText = Color(0xFF8E8E93),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0xFF2C2C2E),
    navigation = Color(0xFF1C1C1E),
    scrim = Color(0xB3000000),
    grid = Color(0xFF000000),
)

/** 浅色：F2F2F7 底 + 白卡 + 深一点的系统蓝，白天车内强光下也看得清。 */
val LightAppPalette = AppPalette(
    dark = false,
    background = Color(0xFFF2F2F7),
    panel = Color(0xFFFFFFFF),
    outline = Color(0xFFE5E5EA),
    accent = Color(0xFF007AFF),
    secondary = Color(0xFF8A8A8E),
    success = Color(0xFF34C759),
    warning = Color(0xFFB25E00),
    error = Color(0xFFFF3B30),
    text = Color(0xFF0B0B0F),
    secondaryText = Color(0xFF8A8A8E),
    onAccent = Color(0xFFFFFFFF),
    inset = Color(0xFFEFEFF4),
    navigation = Color(0xFFFFFFFF),
    scrim = Color(0x40000000),
    grid = Color(0xFFF2F2F7),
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
