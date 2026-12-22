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
    accent = Brush.verticalGradient(
        listOf(p.accent, p.accent.copy(alpha = 0.86f)),
    ),
    heroIdle = Brush.linearGradient(
        listOf(p.inset, p.panel.copy(alpha = if (p.dark) 0.92f else 1f)),
    ),
    heroNegotiating = Brush.linearGradient(
        listOf(p.accent.copy(alpha = 0.92f), p.accent.copy(alpha = 0.62f)),
    ),
    heroConnected = Brush.linearGradient(
        listOf(p.success, p.secondary.copy(alpha = 0.88f)),
    ),
    heroFailed = Brush.linearGradient(
        listOf(p.error, p.error.copy(alpha = 0.72f)),
    ),
    screenBase = Brush.verticalGradient(
        if (p.dark) listOf(Color(0xFF0D0F13), p.background, Color(0xFF07080A))
        else listOf(Color(0xFFFAFBFC), p.background, Color(0xFFEFF1F5)),
    ),
)

private fun glassFor(p: AppPalette) = GlassSpecs(
    panelTint = if (p.dark) Color(0xB316181D) else Color(0xE6FFFFFF),
    strokeColor = p.outline.copy(alpha = if (p.dark) 0.9f else 1f),
    glowColor = p.accent,
    scrimColor = p.scrim,
    cornerRadius = if (p.dark) 24.dp else 22.dp,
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
 * 背景：一层中性渐变 + 两团极低透明度色雾（靛蓝、青瓷），
 * 让纯色底有纵深但不抢内容。
 */
@Composable
fun HyperCarBackground(modifier: Modifier = Modifier) {
    val base = LocalGradients.current.screenBase
    val p = LocalAppPalette.current
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(base)
        drawRect(
            Brush.radialGradient(
                listOf(p.accent.copy(alpha = if (p.dark) 0.08f else 0.045f), Color.Transparent),
                center = Offset(size.width * 0.88f, -size.height * 0.04f),
                radius = size.width * 0.92f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(p.secondary.copy(alpha = if (p.dark) 0.06f else 0.03f), Color.Transparent),
                center = Offset(-size.width * 0.06f, size.height * 1.02f),
                radius = size.width * 0.98f,
            ),
        )
    }
}

