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
}
