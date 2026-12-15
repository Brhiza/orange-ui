package com.origix.navigation

import com.origix.core.adaptive.OrigixWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrigixNavScrollBehaviorTest {

    @Test
    fun scrollDownMinimizesAndScrollUpExpandsWithThresholdReset() {
        val behavior = OrigixNavScrollBehavior(
            collapseThresholdPx = 100f,
            expandThresholdPx = 50f,
        )
        assertFalse(behavior.isMinimized)

        // 不足阈值不触发收纳
        behavior.onScrollDelta(-60f)
        assertFalse(behavior.isMinimized)

        // 向上轻微回滚应重置累计并保持展开
        behavior.onScrollDelta(20f)
        assertFalse(behavior.isMinimized)

        // 连续向下滚过阈值后收纳
        behavior.onScrollDelta(-60f)
        assertFalse(behavior.isMinimized)
        behavior.onScrollDelta(-50f)
        assertTrue(behavior.isMinimized)

        // 向上滚过展开阈值后重新展开
        behavior.onScrollDelta(30f)
        assertTrue(behavior.isMinimized)
        behavior.onScrollDelta(25f)
        assertFalse(behavior.isMinimized)
    }

    @Test
    fun scrubTargetIndexAndOffsetClampSafely() {
        assertEquals(0, resolveScrubTargetIndex(positionPx = -10f, slotSizePx = 100f, gapPx = 10f, itemCount = 3))
        assertEquals(0, resolveScrubTargetIndex(positionPx = 50f, slotSizePx = 100f, gapPx = 10f, itemCount = 3))
        assertEquals(1, resolveScrubTargetIndex(positionPx = 120f, slotSizePx = 100f, gapPx = 10f, itemCount = 3))
        assertEquals(2, resolveScrubTargetIndex(positionPx = 500f, slotSizePx = 100f, gapPx = 10f, itemCount = 3))

        assertEquals(0f, clampScrubOffset(pointerCenterPx = 0f, slotSizePx = 100f, gapPx = 10f, itemCount = 3), 0.01f)
        assertEquals(220f, clampScrubOffset(pointerCenterPx = 500f, slotSizePx = 100f, gapPx = 10f, itemCount = 3), 0.01f)
    }

    @Test
    fun adaptiveColumnCountScalesWithWidthClass() {
        assertEquals(1, resolveAdaptiveColumnCount(OrigixWidthClass.COMPACT, compactColumns = 1, mediumColumns = 2, expandedColumns = 3))
        assertEquals(2, resolveAdaptiveColumnCount(OrigixWidthClass.MEDIUM, compactColumns = 1, mediumColumns = 2, expandedColumns = 3))
        assertEquals(3, resolveAdaptiveColumnCount(OrigixWidthClass.EXPANDED, compactColumns = 1, mediumColumns = 2, expandedColumns = 3))
    }
}
