package com.orange.navigation

import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeNavigationStateTest {

    @Test
    fun navStackSupportsPushPopPopUpToClearAndDuplicateIds() {
        val stack = OrangeNavStackState("home")
        assertEquals(listOf("home"), stack.backStack)
        assertFalse(stack.canPop)
        assertFalse(stack.pop())

        stack.push("detail")
        stack.push("detail")
        assertEquals(3, stack.depth)
        assertTrue(stack.canPop)
        val ids = stack.entryStack.map { it.id }
        assertEquals(3, ids.toSet().size)

        val snapshot = stack.backStack
        stack.push("settings")
        assertEquals(3, snapshot.size)
        assertEquals(4, stack.depth)

        assertTrue(stack.popUpTo(inclusive = false) { it == "detail" })
        assertEquals(listOf("home", "detail", "detail"), stack.backStack)

        assertTrue(stack.popUpTo(inclusive = true) { it == "detail" })
        assertEquals(listOf("home", "detail"), stack.backStack)

        stack.clearAndNavigate("root2")
        assertEquals(listOf("root2"), stack.backStack)
        assertFalse(stack.canPop)
        assertEquals("root2", stack.currentRoute)

        stack.push("a")
        stack.push("b")
        stack.popToRoot()
        assertEquals(listOf("root2"), stack.backStack)
    }

    @Test
    fun drawerStateOpensClosesAndToggles() {
        val drawer = OrangeDrawerState(initialOpen = false)
        assertFalse(drawer.isOpen)
        drawer.open()
        assertTrue(drawer.isOpen)
        drawer.toggle()
        assertFalse(drawer.isOpen)
        drawer.toggle()
        assertTrue(drawer.isOpen)
        drawer.close()
        assertFalse(drawer.isOpen)
    }

    @Test
    fun scrubIndexAndOffsetClampCleanly() {
        assertEquals(0, resolveScrubTargetIndex(positionPx = -50f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(0, resolveScrubTargetIndex(positionPx = 20f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(1, resolveScrubTargetIndex(positionPx = 50f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(3, resolveScrubTargetIndex(positionPx = 999f, slotSizePx = 40f, gapPx = 8f, itemCount = 4))
        assertEquals(0, resolveScrubTargetIndex(positionPx = 100f, slotSizePx = 0f, gapPx = 8f, itemCount = 4))

        assertEquals(0f, clampScrubOffset(pointerCenterPx = 0f, slotSizePx = 40f, gapPx = 8f, itemCount = 4), 1e-4f)
        assertEquals(144f, clampScrubOffset(pointerCenterPx = 500f, slotSizePx = 40f, gapPx = 8f, itemCount = 4), 1e-4f)
        assertEquals(0f, clampScrubOffset(pointerCenterPx = 50f, slotSizePx = 40f, gapPx = 8f, itemCount = 1), 1e-4f)
    }

    @Test
    fun resolveNavKindAndAdaptiveSizingFollowBreakpoints() {
        assertEquals(
            OrangeResolvedNavKind.FloatingBottomBar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Duo, useRail = false, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.ClassicBottomBar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Classic, useRail = false, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.FloatingSideRail,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Duo, useRail = true, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.ClassicSideRail,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Classic, useRail = true, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.PermanentSidebar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Duo, useRail = true, usePermanentSidebar = true),
        )
        assertEquals(
            OrangeResolvedNavKind.ClassicSideRail,
            resolveNavKind(OrangeNavLayoutMode.ClassicSideRail, OrangeNavStyle.Duo, useRail = false, usePermanentSidebar = false),
        )

        assertEquals(1, resolveAdaptiveColumnCount(OrangeWidthClass.COMPACT))
        assertEquals(2, resolveAdaptiveColumnCount(OrangeWidthClass.MEDIUM))
        assertEquals(3, resolveAdaptiveColumnCount(OrangeWidthClass.EXPANDED))
        assertEquals(1, resolveAdaptiveColumnCount(OrangeWidthClass.COMPACT, compactColumns = 0))

        assertEquals(null, resolveExpandedMasterWidth(1000.dp, 0.4f, 360.dp, useExpandedCap = false, hasVerticalHinge = false))
        assertEquals(null, resolveExpandedMasterWidth(1000.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = true))
        assertEquals(360.dp, resolveExpandedMasterWidth(1200.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = false))
        assertEquals(320.dp, resolveExpandedMasterWidth(800.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = false))
        assertEquals(
            OrangeResolvedNavKind.FloatingSideRail,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Duo, useRail = true, usePermanentSidebar = false),
        )
        assertEquals(
            OrangeResolvedNavKind.PermanentSidebar,
            resolveNavKind(OrangeNavLayoutMode.Auto, OrangeNavStyle.Classic, useRail = true, usePermanentSidebar = true),
        )
        assertEquals(360.dp, resolveExpandedMasterWidth(1280.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = false))
    }
}
