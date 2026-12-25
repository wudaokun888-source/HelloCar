package io.github.hypercar.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.hypercar.ui.theme.DarkAppPalette
import io.github.hypercar.ui.theme.LightAppPalette
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 配色可读性：新设计体系直接采用 iOS 系统色（次要文字即 systemGray），
 * 因此按 WCAG 两档底线校验——正文 4.5:1，次要文字/语义色/主按钮文字 3:1。
 */
class AppPaletteTest {
    private fun contrast(a: Color, b: Color): Float {
        val first = a.luminance()
        val second = b.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
    }

    @Test fun lightThemeBodyTextAndActionsHaveReadableContrast() {
        val p = LightAppPalette
        assertTrue("正文对比度不足: ${p.text}", contrast(p.text, p.panel) >= 4.5f)
        assertTrue("正文对比度不足: ${p.text}", contrast(p.text, p.background) >= 4.5f)
        for (color in listOf(p.secondaryText, p.accent, p.warning, p.error)) {
            assertTrue("对比度不足: $color", contrast(color, p.panel) >= 3f)
        }
        assertTrue("按钮文字对比度不足: ${p.onAccent}", contrast(p.onAccent, p.accent) >= 3f)
    }

    @Test fun darkThemeKeepsReadableBodyAndPrimaryAction() {
        val p = DarkAppPalette
        assertTrue("正文对比度不足: ${p.text}", contrast(p.text, p.background) >= 4.5f)
        assertTrue("正文对比度不足: ${p.text}", contrast(p.text, p.panel) >= 4.5f)
        assertTrue("按钮文字对比度不足: ${p.onAccent}", contrast(p.onAccent, p.accent) >= 3f)
    }
}
