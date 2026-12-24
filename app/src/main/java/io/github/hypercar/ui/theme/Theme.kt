package io.github.hypercar.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import io.github.hypercar.settings.AppThemeMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 渐变集合：全局通过 [LocalGradients] 提供，组件用它保持视觉一致。 */
@Immutable
data class GradientSpecs(
    /** 主强调渐变（实心主按钮等）。 */
    val accent: Brush,
    /** 待机态英雄卡渐变。 */
    val heroIdle: Brush,
    /** 协商态英雄卡渐变。 */
    val heroNegotiating: Brush,
    /** 已连接英雄卡渐变。 */
    val heroConnected: Brush,
    /** 失败态英雄卡渐变。 */
    val heroFailed: Brush,
    /** 屏幕底色渐变。 */
    val screenBase: Brush,
)

/** 玻璃拟态参数：全局通过 [LocalGlass] 提供。 */
@Immutable
data class GlassSpecs(
    /** 面板半透填充。 */
    val panelTint: Color,
    /** 1px 描边基色。 */
    val strokeColor: Color,
    /** 描边宽度。 */
    val strokeWidth: Dp = 1.dp,
    /** 圆角。 */
    val cornerRadius: Dp = 24.dp,
    /** 辉光颜色（可选发光）。 */
    val glowColor: Color,
    /** 遮罩色（弹窗）。 */
    val scrimColor: Color,
)

/**
 * 渐变策略：低饱和、单向斜切，强调色只占一头，
 * 另一端收敛到中性色，避免「电竞味」的霓虹对撞。
 */
private fun gradientsFor(p: AppPalette) = GradientSpecs(
    // 工业风：不使用渐变，全部拍成纯色，避免任何「玻璃/霓虹」观感
    accent = Brush.linearGradient(listOf(p.accent, p.accent)),
    heroIdle = Brush.linearGradient(listOf(p.panel, p.panel)),
    heroNegotiating = Brush.linearGradient(
        listOf(p.accent.copy(alpha = 0.16f), p.accent.copy(alpha = 0.16f)),
    ),
    heroConnected = Brush.linearGradient(
        listOf(p.success.copy(alpha = 0.14f), p.success.copy(alpha = 0.14f)),
    ),
    heroFailed = Brush.linearGradient(
        listOf(p.error.copy(alpha = 0.14f), p.error.copy(alpha = 0.14f)),
    ),
    screenBase = Brush.linearGradient(listOf(p.background, p.background)),
)

private fun glassFor(p: AppPalette) = GlassSpecs(
    panelTint = p.panel,
    strokeColor = p.outline,
    strokeWidth = 1.dp,
    glowColor = p.accent,
    scrimColor = p.scrim,
    cornerRadius = 3.dp,
)

val LocalGradients = staticCompositionLocalOf { gradientsFor(DarkAppPalette) }
val LocalGlass = staticCompositionLocalOf { glassFor(DarkAppPalette) }

@Composable
fun HyperCarTheme(
    mode: AppThemeMode = AppThemeMode.System,
    content: @Composable () -> Unit,
) {
    val dark = mode.isDark(isSystemInDarkTheme())
    val p = if (dark) DarkAppPalette else LightAppPalette
    val gradients = remember(dark) { gradientsFor(p) }
    val glass = remember(dark) { glassFor(p) }
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val colorScheme = base.copy(
        primary = p.accent,
        onPrimary = p.onAccent,
        primaryContainer = p.accent.copy(alpha = if (dark) 0.18f else 0.10f),
        onPrimaryContainer = p.accent,
        secondary = p.secondary,
        onSecondary = p.onAccent,
        secondaryContainer = p.secondary.copy(alpha = if (dark) 0.20f else 0.10f),
        onSecondaryContainer = p.secondary,
        tertiary = p.success,
        onTertiary = p.onAccent,
        tertiaryContainer = p.success.copy(alpha = 0.12f),
        onTertiaryContainer = p.success,
        error = p.error,
        onError = p.onAccent,
        errorContainer = p.error.copy(alpha = 0.12f),
        onErrorContainer = p.error,
        background = p.background,
        onBackground = p.text,
        surface = if (dark) p.background else p.panel,
        onSurface = p.text,
        surfaceVariant = p.inset,
        onSurfaceVariant = p.secondaryText,
        surfaceTint = p.accent,
        inverseSurface = p.text,
        inverseOnSurface = p.background,
        inversePrimary = if (dark) Color(0xFF3E56C9) else Color(0xFFB9C6FF),
        outline = p.outline,
        outlineVariant = if (dark) Color(0xFF1C2028) else p.outline,
        scrim = Color.Black,
        surfaceContainerLowest = if (dark) Color(0xFF08090C) else Color.White,
        surfaceContainerLow = if (dark) Color(0xFF0F1116) else Color(0xFFF8F9FB),
        surfaceContainer = if (dark) Color(0xFF14161B) else Color(0xFFF1F3F7),
        surfaceContainerHigh = if (dark) Color(0xFF1A1D24) else Color(0xFFEAEDF2),
        surfaceContainerHighest = if (dark) Color(0xFF21252D) else Color(0xFFE3E7EE),
    )
    CompositionLocalProvider(
        LocalAppPalette provides p,
        LocalGradients provides gradients,
        LocalGlass provides glass,
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = HyperCarTypography, content = content)
    }
}

/**
 * 背景：哑光纯色底 + 6dp 刻度网格 + 顶部一条琥珀刻度线，
 * 用工程网格替代原来的色雾渐变，与玻璃拟态彻底切割。
 */
@Composable
fun HyperCarBackground(modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(p.background)
        val step = 28.dp.toPx()
        val line = p.grid
        var y = 0f
        while (y < size.height) {
            drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
        var x = 0f
        while (x < size.width) {
            drawLine(line.copy(alpha = line.alpha * 0.55f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        // 顶部刻度短竖线：仪表盘观感
        val tick = 12.dp.toPx()
        val tickStep = 14.dp.toPx()
        var tx = 0f
        while (tx < size.width) {
            drawLine(
                p.accent.copy(alpha = if (p.dark) 0.18f else 0.12f),
                Offset(tx, 0f),
                Offset(tx, tick),
                strokeWidth = 1f,
            )
            tx += tickStep
        }
    }
}
