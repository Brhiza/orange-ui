package com.orange.glass

import com.orange.core.theme.OrangeTexturedTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeGlassSpecsTest {
    @Test
    fun allLevelsAndTiersResolveCleanly() {
        for (level in OrangeGlassLevel.entries) {
            for (tier in OrangeTexturedTier.entries) {
                for (isDark in listOf(false, true)) {
                    val spec = OrangeGlassSpecs.resolve(level, tier, isDark)
                    assertTrue(spec.blurRadiusDp >= 0f)
                    assertTrue(spec.refractionIntensity >= 0f)
                    if (tier == OrangeTexturedTier.SOFT || tier == OrangeTexturedTier.OFF) {
                        assertEquals(0f, spec.refractionIntensity, 0.001f)
                        assertEquals(0f, spec.refractionRangeDp, 0.001f)
                    } else {
                        assertTrue(spec.refractionIntensity > 0f)
                        assertTrue(spec.refractionRangeDp > 0f)
                    }
                }
            }
        }
    }

    @Test
    fun realTierHasLowerBlurThanNaturalTier() {
        val real = OrangeGlassSpecs.resolve(OrangeGlassLevel.L2, OrangeTexturedTier.REAL, false)
        val natural = OrangeGlassSpecs.resolve(OrangeGlassLevel.L2, OrangeTexturedTier.NATURAL, false)
        assertTrue(real.blurRadiusNormalized < natural.blurRadiusNormalized)
    }

    @Test
    fun qualityPresetsDecreaseCaptureScaleMonotonically() {
        assertTrue(OrangeGlassQuality.High.captureScale > OrangeGlassQuality.Balanced.captureScale)
        assertTrue(OrangeGlassQuality.Balanced.captureScale > OrangeGlassQuality.LowPower.captureScale)
        assertTrue(OrangeGlassQuality.LowPower.captureScale > 0f)
    }

    @Test
    fun allLevelsSatisfyBlurMonotonicityRealLessThanNaturalLessThanSoft() {
        for (level in OrangeGlassLevel.entries) {
            for (isDark in listOf(false, true)) {
                val real = OrangeGlassSpecs.resolve(level, OrangeTexturedTier.REAL, isDark)
                val natural = OrangeGlassSpecs.resolve(level, OrangeTexturedTier.NATURAL, isDark)
                val soft = OrangeGlassSpecs.resolve(level, OrangeTexturedTier.SOFT, isDark)
                assertTrue(
                    "$level isDark=$isDark: REAL (${real.blurRadiusDp}) < NATURAL (${natural.blurRadiusDp})",
                    real.blurRadiusDp < natural.blurRadiusDp,
                )
                assertTrue(
                    "$level isDark=$isDark: NATURAL (${natural.blurRadiusDp}) <= SOFT (${soft.blurRadiusDp})",
                    natural.blurRadiusDp <= soft.blurRadiusDp,
                )
            }
        }
    }

    @Test
    fun texturedTierSettingValueRoundTripsIncludingOff() {
        for (tier in OrangeTexturedTier.entries) {
            assertEquals(tier, OrangeTexturedTier.fromSettingValue(tier.settingValue))
        }
    }

    @Test
    fun sheetGlassLevelL4UsesSmoothHighBlurAndNeutralLightTint() {
        for (tier in listOf(OrangeTexturedTier.REAL, OrangeTexturedTier.NATURAL, OrangeTexturedTier.SOFT)) {
            val lightSpec = OrangeGlassSpecs.resolve(OrangeGlassLevel.L4, tier, isDark = false)
            assertTrue("L4 $tier blurRadiusDp should be >= 28f, got ${lightSpec.blurRadiusDp}", lightSpec.blurRadiusDp >= 28f)
            assertTrue("L4 $tier refractionRangeDp should be <= 40f, got ${lightSpec.refractionRangeDp}", lightSpec.refractionRangeDp <= 40f)
            assertTrue("Light L4 $tier mask2 should stay bright neutral", lightSpec.mask2.color.red >= 0.9f)
        }
    }
}
