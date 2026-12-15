package com.origix.core

import com.origix.core.shape.G2CornerMode
import com.origix.core.shape.computeG2CornerMetrics
import org.junit.Assert.assertEquals
import org.junit.Test

class G2CornerMetricsTest {
    @Test
    fun standardCornerModeWhenSideExceeds2_6xRadius() {
        val m = computeG2CornerMetrics(width = 200f, height = 100f, radius = 24f)
        assertEquals(G2CornerMode.STANDARD, m.mode)
        assertEquals(24f * 1.3f, m.smoothRadius, 0.001f)
        assertEquals(24f * -0.013f, m.controlX, 0.0001f)
        assertEquals(24f * 0.61f, m.controlY, 0.001f)
    }

    @Test
    fun smallCornerModeWhenBetween2_2And2_6xRadius() {
        val m = computeG2CornerMetrics(width = 100f, height = 50f, radius = 20f)
        assertEquals(G2CornerMode.SMALL, m.mode)
        assertEquals(20f * 1.1f, m.smoothRadius, 0.001f)
        assertEquals(20f * -0.008f, m.controlX, 0.0001f)
        assertEquals(20f * 0.40f, m.controlY, 0.001f)
    }

    @Test
    fun fallbackNormalRoundRectWhenSideBelow2_2xRadius() {
        val m = computeG2CornerMetrics(width = 60f, height = 40f, radius = 24f)
        assertEquals(G2CornerMode.NORMAL_ROUND_RECT, m.mode)
        assertEquals(20f, m.effectiveRadius, 0.001f)
    }
}
