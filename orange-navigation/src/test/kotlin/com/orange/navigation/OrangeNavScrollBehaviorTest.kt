package com.orange.navigation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeNavScrollBehaviorTest {

    @Test
    fun scrollDownMinimizesAndScrollUpExpandsWithThresholdReset() {
        val behavior = OrangeNavScrollBehavior(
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
    fun overscrollWithZeroConsumedDoesNotMinimizeAndThresholdUpdatePreservesState() {
        val behavior = OrangeNavScrollBehavior(
            collapseThresholdPx = 100f,
            expandThresholdPx = 50f,
        )
        // 短列表触底过滚：consumed.y == 0f，仅 available.y < 0f 不得误触发收纳
        behavior.nestedScrollConnection.onPostScroll(
            consumed = Offset.Zero,
            available = Offset(0f, -240f),
            source = NestedScrollSource.UserInput,
        )
        assertFalse(behavior.isMinimized)

        // 实际消费滚动后应正常收纳，且更新阈值（如 DPI 变更）不得重置 isMinimized
        behavior.nestedScrollConnection.onPostScroll(
            consumed = Offset(0f, -120f),
            available = Offset.Zero,
            source = NestedScrollSource.UserInput,
        )
        assertTrue(behavior.isMinimized)

        behavior.updateThresholds(collapseThresholdPx = 180f, expandThresholdPx = 90f)
        assertTrue(behavior.isMinimized)
        behavior.onScrollDelta(60f)
        assertTrue(behavior.isMinimized)
        behavior.onScrollDelta(40f)
        assertFalse(behavior.isMinimized)
    }

    @Test
    fun scrubTargetIndexAndOffsetClampSafely() {
        assertEquals(0, resolveScrubTargetIndex(positionPx = -50f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(0, resolveScrubTargetIndex(positionPx = 20f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(1, resolveScrubTargetIndex(positionPx = 50f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(3, resolveScrubTargetIndex(positionPx = 999f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(0, resolveScrubTargetIndex(positionPx = 100f, slotSizePx = 0f, gapPx = 8f, itemCount = 4))

        assertEquals(0f, clampScrubOffset(pointerCenterPx = 0f, slotSizePx = 40f, gapPx = 8f, itemCount = 4), 1e-4f)
        assertEquals(144f, clampScrubOffset(pointerCenterPx = 500f, slotSizePx = 40f, gapPx = 8f, itemCount = 4), 1e-4f)
        assertEquals(0f, clampScrubOffset(pointerCenterPx = 50f, slotSizePx = 40f, gapPx = 8f, itemCount = 1), 1e-4f)
    }
}
