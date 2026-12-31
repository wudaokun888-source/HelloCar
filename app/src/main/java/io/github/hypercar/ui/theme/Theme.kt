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
import androidx.compose.ui.draw.blur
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
    val strokeWidth: Dp = 0.dp,
    /** 圆角。 */
    val cornerRadius: Dp = 20.dp,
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
    // 苹果式斜向渐变：主色只在一头出现，另一头收敛到中性色
    accent = Brush.linearGradient(listOf(p.accent, p.accent.copy(alpha = 0.82f))),
    heroIdle = Brush.linearGradient(listOf(p.panel, p.panel)),
    heroNegotiating = Brush.linearGradient(listOf(p.panel, p.panel)),
    heroConnected = Brush.linearGradient(listOf(p.panel, p.panel)),
    heroFailed = Brush.linearGradient(listOf(p.panel, p.panel)),
    screenBase = Brush.linearGradient(listOf(p.background, p.background)),
)

private fun glassFor(p: AppPalette) = GlassSpecs(
    panelTint = p.panel,
    strokeColor = p.glassStroke,
    strokeWidth = 0.7.dp,
    glowColor = p.accent,
    scrimColor = p.scrim,
    cornerRadius = 22.dp,
)

val LocalGradients = staticCompositionLocalOf { gradientsFor(DarkAppPalette) }
val LocalGlass = staticCompositionLocalOf { glassFor(DarkAppPalette) }

@Composable
fun HelloCarTheme(
    mode: AppThemeMode = AppThemeMode.System,
    content: @Composable () -> Unit,
) {
    val dark = mode.isDark(isSystemInDarkTheme())
    val p = when (mode) {
        AppThemeMode.Light -> LightAppPalette
        AppThemeMode.Dark -> DarkAppPalette
        AppThemeMode.Dawn -> DawnAppPalette
        AppThemeMode.Obsidian -> ObsidianAppPalette
        AppThemeMode.System -> if (isSystemInDarkTheme()) DarkAppPalette else LightAppPalette
    }
    val gradients = remember(p) { gradientsFor(p) }
    val glass = remember(p) { glassFor(p) }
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
        inversePrimary = p.accent,
        outline = p.outline,
        outlineVariant = p.outline,
        scrim = Color.Black,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.panel,
        surfaceContainer = p.panel,
        surfaceContainerHigh = p.inset,
        surfaceContainerHighest = p.inset,
    )
    CompositionLocalProvider(
        LocalAppPalette provides p,
        LocalGradients provides gradients,
        LocalGlass provides glass,
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = HelloCarTypography, content = content)
    }
}

/**
 * 背景：底色 + 两团低饱和大色斑，整体过一层模糊，
 * 面板半透明后透上来就是苹果那种「毛玻璃背后有颜色在呼吸」的观感。
 */
@Composable
fun HelloCarBackground(modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Canvas(modifier = modifier.fillMaxSize().blur(70.dp)) {
        drawRect(p.background)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.glowPrimary, Color.Transparent),
                center = Offset(size.width * 0.16f, size.height * 0.06f),
                radius = size.width * 0.95f,
            ),
            radius = size.width * 0.95f,
            center = Offset(size.width * 0.16f, size.height * 0.06f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.glowSecondary, Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.42f),
                radius = size.width * 0.8f,
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.92f, size.height * 0.42f),
        )
    }
}
