package io.github.hypercar.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import io.github.hypercar.ui.theme.AppPalette
import io.github.hypercar.ui.theme.DarkAppPalette
import io.github.hypercar.ui.theme.DawnAppPalette
import io.github.hypercar.ui.theme.LightAppPalette
import io.github.hypercar.ui.theme.ObsidianAppPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 浮层底色护栏。
 *
 * 1.0.0.59 的真实事故：更新弹窗曾把 [AppPalette.inset]（5%–8% 的透明微底）当成对话框实底，
 * 结果整个弹窗是透明的，更新说明直接叠在首页圆盘和瓦片上。
 * 页面上的卡片用半透明的 panel 没问题（背后就是同一张页面底），
 * 但盖在任意内容之上的浮层必须完全不透明，这里用测试锁死。
 */
class OpaqueSurfaceTest {

    private val allPalettes: List<Pair<String, AppPalette>> = listOf(
        "Dark" to DarkAppPalette,
        "Light" to LightAppPalette,
        "Dawn" to DawnAppPalette,
        "Obsidian" to ObsidianAppPalette,
    )

    private fun contrast(a: Color, b: Color): Float {
        val first = a.luminance()
        val second = b.luminance()
        return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
    }

    @Test fun dialogSurfaceIsFullyOpaqueInEveryTheme() {
        for ((name, p) in allPalettes) {
            assertEquals("$name 的 dialog 底色必须完全不透明", 1f, p.dialog.alpha, 0f)
        }
    }

    @Test fun insetStaysTranslucentSoItIsNeverMistakenForAnOverlay() {
        for ((name, p) in allPalettes) {
            assertTrue("$name 的 inset 应是浅透明微底", p.inset.alpha < 0.2f)
        }
    }

    @Test fun dialogTextIsReadableInEveryTheme() {
        for ((name, p) in allPalettes) {
            assertTrue("$name 正文在弹窗底上对比度不足", contrast(p.text, p.dialog) >= 4.5f)
            assertTrue("$name 次要文字在弹窗底上对比度不足", contrast(p.secondaryText, p.dialog) >= 3f)
            assertTrue("$name 强调色在弹窗底上对比度不足", contrast(p.accent, p.dialog) >= 3f)
        }
    }

    @Test fun pageTextIsReadableInEveryTheme() {
        for ((name, p) in allPalettes) {
            assertTrue("$name 正文在页面底上对比度不足", contrast(p.text, p.background) >= 4.5f)
            assertTrue("$name 次要文字在页面底上对比度不足", contrast(p.secondaryText, p.background) >= 3f)
        }
    }
}
