package com.origix.glass

import com.origix.core.theme.OrigixTexturedTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrigixGlassSpecsTest {
    @Test
    fun allLevelsAndTiersResolveCleanly() {
        for (level in OrigixGlassLevel.entries) {
            for (tier in OrigixTexturedTier.entries) {
                for (isDark in listOf(false, true)) {
                    val spec = OrigixGlassSpecs.resolve(level, tier, isDark)
                    assertTrue(spec.blurRadiusDp >= 0f)
                    assertTrue(spec.refractionIntensity >= 0f)
                    if (tier == OrigixTexturedTier.SOFT || tier == OrigixTexturedTier.OFF) {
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
        val real = OrigixGlassSpecs.resolve(OrigixGlassLevel.L2, OrigixTexturedTier.REAL, false)
        val natural = OrigixGlassSpecs.resolve(OrigixGlassLevel.L2, OrigixTexturedTier.NATURAL, false)
        assertTrue(real.blurRadiusNormalized < natural.blurRadiusNormalized)
    }

    @Test
    fun qualityPresetsDecreaseCaptureScaleMonotonically() {
        assertTrue(OrigixGlassQuality.High.captureScale > OrigixGlassQuality.Balanced.captureScale)
        assertTrue(OrigixGlassQuality.Balanced.captureScale > OrigixGlassQuality.LowPower.captureScale)
        assertTrue(OrigixGlassQuality.LowPower.captureScale > 0f)
    }
}
