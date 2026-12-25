package com.orange.glass

import com.orange.core.theme.OrangeTexturedTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test
    fun l4FastPathAndProgressiveAlphaRampWorkProperly() {
        assertTrue(shouldUseL4FastPath(OrangeGlassSpecs.resolve(OrangeGlassLevel.L4, OrangeTexturedTier.REAL, false)))
        assertTrue(shouldUseL4FastPath(OrangeGlassSpecs.resolve(OrangeGlassLevel.L4, OrangeTexturedTier.NATURAL, true)))
        assertFalse(shouldUseL4FastPath(OrangeGlassSpecs.resolve(OrangeGlassLevel.L4, OrangeTexturedTier.SOFT, false)))
        assertFalse(shouldUseL4FastPath(OrangeGlassSpecs.resolve(OrangeGlassLevel.L4, OrangeTexturedTier.OFF, false)))
        assertFalse(shouldUseL4FastPath(OrangeGlassSpecs.resolve(OrangeGlassLevel.L1, OrangeTexturedTier.NATURAL, false)))

        assertEquals(0f, computeLowProgressAlphaRamp(0f), 1e-4f)
        val midRamp = computeLowProgressAlphaRamp(0.075f)
        assertTrue(midRamp > 0.45f && midRamp < 0.55f)
        assertEquals(1f, computeLowProgressAlphaRamp(0.15f), 1e-4f)
        assertEquals(1f, computeLowProgressAlphaRamp(0.8f), 1e-4f)
    }

    @Test
    fun backdropRecordTrackerAndRecursionGuardWorkCleanly() {
        val tracker = BackdropRecordTracker()
        val sourceA = Any()
        val sourceB = Any()
        var notified = 0

        assertFalse(tracker.hasRecorded)
        tracker.addFirstRecordListener { notified += 1 }
        tracker.markRecorded(sourceA)
        assertTrue(tracker.hasRecorded)
        assertEquals(1, notified)

        // Repeated markRecorded should bump recordVersion without firing first-record listener again
        assertEquals(1L, tracker.recordVersion)
        tracker.markRecorded(sourceA)
        assertEquals(1, notified)
        assertEquals(2L, tracker.recordVersion)

        // Clearing from non-owner is ignored
        assertFalse(tracker.clearRecording(sourceB))
        assertTrue(tracker.hasRecorded)
        assertEquals(2L, tracker.recordVersion)
        assertTrue(tracker.clearRecording(sourceA))
        assertFalse(tracker.hasRecorded)
        assertEquals(3L, tracker.recordVersion)

        // Guard tracks nested recording depth
        assertEquals(0, OrangeGlassRecordingGuard.current())
        OrangeGlassRecordingGuard.increment()
        OrangeGlassRecordingGuard.increment()
        assertEquals(2, OrangeGlassRecordingGuard.current())
        OrangeGlassRecordingGuard.decrement()
        OrangeGlassRecordingGuard.decrement()
        assertEquals(0, OrangeGlassRecordingGuard.current())
        OrangeGlassRecordingGuard.decrement()
        assertEquals(0, OrangeGlassRecordingGuard.current())
    }

    @Test
    fun shaderUniformSanitizationHandlesNonFiniteAndOversizedRadii() {
        val spec = OrangeGlassSpecs.resolve(OrangeGlassLevel.L2, OrangeTexturedTier.NATURAL, isDark = false)
        val u = sanitizeGlassUniforms(
            spec = spec,
            widthPx = Float.NaN,
            heightPx = Float.POSITIVE_INFINITY,
            topRightRadiusPx = 999f,
            bottomRightRadiusPx = Float.NaN,
            topLeftRadiusPx = Float.NEGATIVE_INFINITY,
            bottomLeftRadiusPx = -12f,
            blurPx = Float.NaN,
            refractionRangePx = Float.POSITIVE_INFINITY,
            intensity = Float.NaN,
            pointerX = Float.NaN,
            pointerY = Float.NEGATIVE_INFINITY,
            pointerGlow = Float.POSITIVE_INFINITY,
            strokeScale = Float.NaN,
            refractionScale = Float.POSITIVE_INFINITY,
            skipRefraction = false,
        )
        assertTrue(u.widthPx.isFinite() && u.widthPx >= 1f)
        assertTrue(u.heightPx.isFinite() && u.heightPx >= 1f)
        assertEquals(0.5f, u.topRightRadiusPx, 1e-4f)
        assertEquals(0f, u.bottomRightRadiusPx, 1e-4f)
        assertEquals(0f, u.topLeftRadiusPx, 1e-4f)
        assertEquals(0f, u.bottomLeftRadiusPx, 1e-4f)
        assertEquals(1f, u.blurPx, 1e-4f)
        assertEquals(0f, u.refractionRangePx, 1e-4f)
        assertEquals(0f, u.refractionIntensity, 1e-4f)
        assertEquals(0f, u.intensity, 1e-4f)
        assertEquals(0f, u.pointerX, 1e-4f)
        assertEquals(0f, u.pointerY, 1e-4f)
        assertEquals(0f, u.pointerGlow, 1e-4f)
        assertTrue(u.innerLightStrokePx.isFinite() && u.innerLightStrokePx >= 1.25f)

        val clamped = clampCornerRadiusPx(radiusPx = 200f, widthPx = 120f, heightPx = 80f)
        assertEquals(40f, clamped, 1e-4f)
        assertEquals(0f, computeLowProgressAlphaRamp(Float.NaN), 1e-4f)
    }

    @Test
    fun oversizedCaptureDownscalesGracefullyWithoutDroppingOut() {
        val downscaled = resolveGlassCaptureSize(
            widthPx = 6000f,
            heightPx = 3000f,
            requestedScale = 1f,
            maxDimPx = 4096,
        )
        assertTrue(downscaled != null)
        assertEquals(4096, downscaled!!.widthPx)
        assertEquals(2048, downscaled.heightPx)
        assertEquals(4096f / 6000f, downscaled.effectiveScaleX, 1e-4f)
        assertEquals(2048f / 3000f, downscaled.effectiveScaleY, 1e-4f)

        assertEquals(null, resolveGlassCaptureSize(Float.NaN, 100f, 1f))
        assertEquals(null, resolveGlassCaptureSize(100f, Float.POSITIVE_INFINITY, 1f))
        assertEquals(null, resolveGlassCaptureSize(2f, 100f, 1f))
        assertEquals(null, resolveGlassCaptureSize(100f, 100f, Float.NaN))
        assertEquals(null, resolveGlassCaptureSize(100f, 100f, 0f))
    }

    @Test
    fun captureReuseAndWindowTokenGuardsRejectStaleOrCrossWindowBackdrops() {
        assertTrue(isCompatibleWindowToken(null, null))
        assertFalse(isCompatibleWindowToken(null, "winA"))
        assertFalse(isCompatibleWindowToken("winA", null))
        assertTrue(isCompatibleWindowToken("winA", "winA"))
        assertFalse(isCompatibleWindowToken("winA", "winB"))

        val backdropA = Any()
        val backdropB = Any()
        val base = GlassCaptureKey(
            backdropIdentity = backdropA,
            recordVersion = 4L,
            windowToken = "winA",
            widthPx = 300,
            heightPx = 120,
            dx = 10f,
            dy = 20f,
            scaleX = 0.5f,
            scaleY = 0.5f,
        )
        assertFalse(canReuseCapturedLayer(null, base))
        assertTrue(canReuseCapturedLayer(base, base.copy(dx = 10.2f, dy = 19.8f)))
        assertFalse(canReuseCapturedLayer(base, base.copy(recordVersion = 5L)))
        assertFalse(canReuseCapturedLayer(base, base.copy(backdropIdentity = backdropB)))
        assertFalse(canReuseCapturedLayer(base, base.copy(windowToken = "winB")))
        assertFalse(canReuseCapturedLayer(base, base.copy(widthPx = 301)))
        assertFalse(canReuseCapturedLayer(base, base.copy(dx = 10.6f)))
        assertFalse(canReuseCapturedLayer(base, base.copy(scaleX = 0.6f)))
        assertFalse(canReuseCapturedLayer(base, base.copy(dx = Float.NaN)))
    }
}
