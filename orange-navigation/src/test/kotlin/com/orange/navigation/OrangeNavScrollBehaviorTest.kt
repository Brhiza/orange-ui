package com.orange.navigation

import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
        assertEquals(1, resolveAdaptiveColumnCount(OrangeWidthClass.COMPACT, compactColumns = 1, mediumColumns = 2, expandedColumns = 3))
        assertEquals(2, resolveAdaptiveColumnCount(OrangeWidthClass.MEDIUM, compactColumns = 1, mediumColumns = 2, expandedColumns = 3))
        assertEquals(3, resolveAdaptiveColumnCount(OrangeWidthClass.EXPANDED, compactColumns = 1, mediumColumns = 2, expandedColumns = 3))
    }

    @Test
    fun tabletTwoPaneCapsMasterWidthUnlessHingePresent() {
        val tabletWidth = resolveExpandedMasterWidth(
            availableWidth = 1056.dp,
            leftWeight = 0.4f,
            maxMasterWidth = 360.dp,
            useExpandedCap = true,
            hasVerticalHinge = false,
        )
        assertEquals(360.dp, tabletWidth)

        assertNull(
            resolveExpandedMasterWidth(
                availableWidth = 841.dp,
                leftWeight = 0.4f,
                maxMasterWidth = 360.dp,
                useExpandedCap = false,
                hasVerticalHinge = false,
            ),
        )
        assertNull(
            resolveExpandedMasterWidth(
                availableWidth = 1056.dp,
                leftWeight = 0.4f,
                maxMasterWidth = 360.dp,
                useExpandedCap = true,
                hasVerticalHinge = true,
            ),
        )
    }

    @Test
    fun navKindRoutesDuoClassicAndTabletCleanly() {
        assertEquals(
            OrangeResolvedNavKind.FloatingBottomBar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Duo, useRail = false, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.FloatingSideRail,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Duo, useRail = true, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.ClassicBottomBar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Classic, useRail = false, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.ClassicSideRail,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Classic, useRail = true, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.PermanentSidebar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Classic, useRail = true, usePermanentSidebar = true),
        )
    }
}
