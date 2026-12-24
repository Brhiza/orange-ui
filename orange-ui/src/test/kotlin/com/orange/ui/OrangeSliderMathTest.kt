package com.orange.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class OrangeSliderMathTest {
    @Test
    fun `applyBipolarDetent snaps near center zero`() {
        assertEquals(0.5f, applyBipolarDetent(0.51f, 0.5f, 0.025f), 1e-5f)
        assertEquals(0.5f, applyBipolarDetent(0.475f, 0.5f, 0.025f), 1e-5f)
    }

    @Test
    fun `applyBipolarDetent preserves outside detent`() {
        assertEquals(0.62f, applyBipolarDetent(0.62f, 0.5f, 0.025f), 1e-5f)
        assertEquals(0.20f, applyBipolarDetent(0.20f, 0.5f, 0.025f), 1e-5f)
    }

    @Test
    fun `applyBipolarDetent handles zero detent width`() {
        assertEquals(0.51f, applyBipolarDetent(0.51f, 0.5f, 0f), 1e-5f)
    }

    @Test
    fun `extreme range normalize and interpolate do not overflow to infinity or NaN`() {
        assertEquals(0.5f, orangeNormalizeFraction(0f, -1e38f, 1e38f), 1e-5f)
        assertEquals(0f, orangeNormalizeFraction(Float.NaN, -1e38f, 1e38f), 1e-5f)
        assertEquals(0f, orangeNormalizeFraction(10f, 10f, 10f), 1e-5f)
        assertEquals(0f, orangeInterpolateValue(0.5f, -1e38f, 1e38f), 1e32f)
        assertEquals(10f, orangeInterpolateValue(0.8f, 10f, 10f), 1e-5f)
        assertEquals(1f, 5f.coerceFiniteIn(10f, 2f, fallback = 1f), 1e-5f)
    }

    @Test
    fun `visibleStepSegments caps excessive step dots and dense tracks`() {
        assertEquals(0, orangeVisibleStepSegments(steps = 0, trackWidthPx = 400f))
        assertEquals(5, orangeVisibleStepSegments(steps = 4, trackWidthPx = 400f))
        assertEquals(0, orangeVisibleStepSegments(steps = 1000, trackWidthPx = 400f))
        assertEquals(0, orangeVisibleStepSegments(steps = 20, trackWidthPx = 100f, minSpacingPx = 8f))
    }

    @Test
    fun `mirrorFractionIfRtl mirrors cleanly and clamps non-finite inputs`() {
        assertEquals(0.25f, orangeMirrorFractionIfRtl(0.25f, isRtl = false), 1e-5f)
        assertEquals(0.75f, orangeMirrorFractionIfRtl(0.25f, isRtl = true), 1e-5f)
        assertEquals(1f, orangeMirrorFractionIfRtl(Float.NaN, isRtl = true), 1e-5f)
    }
}
