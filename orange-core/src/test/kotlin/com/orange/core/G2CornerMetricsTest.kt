package com.orange.core

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.shape.G2CornerMode
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.shape.computeG2CornerMetrics
import com.orange.core.shape.scaleG2Corners
import kotlin.math.tan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class G2CornerMetricsTest {
    @Test
    fun standardCornerModeWhenSideExceeds2_6xRadius() {
        val m = computeG2CornerMetrics(width = 200f, height = 100f, radius = 24f)
        assertEquals(G2CornerMode.STANDARD, m.mode)
        assertEquals(24f * 1.3f, m.smoothRadius, 0.001f)
        assertTrue(m.tangentDx > 0f && m.tangentDy > 0f)
        assertEquals(tan(Math.toRadians(25.0)).toFloat(), m.tangentDx / m.tangentDy, 0.001f)
        assertTrue(m.rectLineShort - m.tangentDx >= 0f)
        assertTrue(m.rectLineLong + m.tangentDy < m.smoothRadius - m.controlY)
    }

    @Test
    fun smallCornerModeWhenBetween2_2And2_6xRadius() {
        val m = computeG2CornerMetrics(width = 100f, height = 50f, radius = 20f)
        assertEquals(G2CornerMode.SMALL, m.mode)
        assertEquals(20f * 1.1f, m.smoothRadius, 0.001f)
        assertTrue(m.tangentDx > 0f && m.tangentDy > 0f)
        assertEquals(tan(Math.toRadians(25.0)).toFloat(), m.tangentDx / m.tangentDy, 0.001f)
        assertTrue(m.rectLineShort - m.tangentDx >= 0f)
        assertTrue(m.rectLineLong + m.tangentDy < m.smoothRadius - m.controlY)
    }

    @Test
    fun fallbackNormalRoundRectWhenSideBelow2_2xRadius() {
        val m = computeG2CornerMetrics(width = 60f, height = 40f, radius = 24f)
        assertEquals(G2CornerMode.NORMAL_ROUND_RECT, m.mode)
        assertEquals(20f, m.effectiveRadius, 0.001f)
    }

    @Test
    fun zeroSizeAndAsymmetricCornersAreSafe() {
        val shape = G2RoundedCornerShape(topStart = 70.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 0.dp)
        val density = Density(1f)
        assertEquals(
            Outline.Rectangle(Rect.Zero),
            shape.createOutline(Size.Zero, LayoutDirection.Ltr, density),
        )
        val asymmetric = scaleG2Corners(100f, 100f, tlRaw = 70f, trRaw = 0f, brRaw = 0f, blRaw = 0f)
        assertEquals(70f, asymmetric[0], 0.01f)
        assertEquals(0f, asymmetric[1], 0.01f)
        val clampedPair = scaleG2Corners(100f, 100f, tlRaw = 70f, trRaw = 70f, brRaw = 0f, blRaw = 0f)
        assertEquals(50f, clampedPair[0], 0.01f)
        assertEquals(50f, clampedPair[1], 0.01f)
    }
}
