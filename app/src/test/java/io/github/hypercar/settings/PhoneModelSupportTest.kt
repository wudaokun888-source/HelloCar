package io.github.hypercar.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneModelSupportTest {

    @Test
    fun galaxyS26FamilyResolvesByModelPrefix() {
        assertEquals("galaxy_s26_ultra", PhoneModelSupport.resolve("samsung", "SM-S9480").id)
        assertEquals("galaxy_s26_ultra", PhoneModelSupport.resolve("Samsung", "SM-S948B").id)
        assertEquals("galaxy_s26_ultra", PhoneModelSupport.resolve("samsung", "SM-S948U1").id)
        assertEquals("galaxy_s26_plus", PhoneModelSupport.resolve("samsung", "SM-S947B").id)
        assertEquals("galaxy_s26", PhoneModelSupport.resolve("samsung", "SM-S9420").id)
    }

    @Test
    fun galaxyS26UltraCarriesVerifiedPanelAndPreset() {
        val profile = PhoneModelSupport.resolve("samsung", "SM-S9480")
        assertEquals(PhoneSupportTier.OPTIMIZED, profile.tier)
        assertEquals(3120, profile.panel?.width)
        assertEquals(1440, profile.panel?.height)
        assertEquals(120, profile.panel?.maxFps)
        assertEquals(498, profile.panel?.densityDpi)
        assertEquals(1, profile.recommendedBitratePreset)
        assertEquals(60, profile.recommendedFps)
    }

    @Test
    fun otherSamsungModelFallsBackToSeriesTier() {
        val profile = PhoneModelSupport.resolve("samsung", "SM-S938B") // S25 Ultra，未单独收录
        assertEquals("samsung_one_ui", profile.id)
        assertEquals(PhoneSupportTier.SERIES, profile.tier)
        assertNull(profile.panel)
    }

    @Test
    fun xiaomi14ResolvesAsOptimized() {
        val profile = PhoneModelSupport.resolve("Xiaomi", "23127PN0CC")
        assertEquals("xiaomi_14", profile.id)
        assertEquals(PhoneSupportTier.OPTIMIZED, profile.tier)
        assertEquals(1200, profile.panel?.width)
        assertEquals(2670, profile.panel?.height)
        assertEquals(460, profile.panel?.densityDpi)
        assertEquals("xiaomi_14", PhoneModelSupport.resolve("Xiaomi", "23127PN0CG").id)
    }

    @Test
    fun unknownBrandKeepsGenericPreset() {
        val profile = PhoneModelSupport.resolve("OnePlus", "PKR110")
        assertEquals("generic", profile.id)
        assertEquals(PhoneSupportTier.GENERIC, profile.tier)
        assertEquals(0, profile.recommendedBitratePreset)
        assertNull(profile.panel)
    }

    @Test
    fun modelPrefixMustMatchWholeSegment() {
        // SM-S946 不属于已收录的三款 S26，不能贪心匹配到 SM-S94x
        assertEquals("samsung_one_ui", PhoneModelSupport.resolve("samsung", "SM-S946B").id)
        // 非三星品牌即使型号字符串相似也走通用档
        assertEquals("generic", PhoneModelSupport.resolve("Google", "SM-S9480").id)
    }

    @Test
    fun optimizedModelsCoverRegionalVariants() {
        assertEquals(
            listOf("SM-S948", "SM-S947", "SM-S942", "23127PN0"),
            PhoneModelSupport.optimizedModels,
        )
    }
}
