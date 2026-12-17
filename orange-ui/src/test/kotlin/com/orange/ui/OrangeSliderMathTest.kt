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
}
