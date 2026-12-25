package com.orange.navigation

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.adaptive.OrangeWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeNavigationStateTest {

    private val allowAllScope = object : SaverScope {
        override fun canBeSaved(value: Any): Boolean = true
    }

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

        // inclusive=true 命中根节点时仍保留根节点防止空栈
        assertTrue(stack.popUpTo(inclusive = true) { it == "home" })
        assertEquals(listOf("home"), stack.backStack)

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
    fun navStackSaverRoundTripsEntriesIdsAndFallsBackSafely() {
        val stack = OrangeNavStackState("home")
        stack.push("detail")
        stack.push("settings")
        stack.pop()
        val expectedIds = stack.entryStack.map { it.id }
        val expectedNextId = stack.nextEntryId
        val expectedDirection = stack.lastNavDirection

        val autoSaver = OrangeNavStackState.autoSaver(fallbackRoute = "home")
        val saved = with(autoSaver) { allowAllScope.save(stack) }
        assertNotNull(saved)
        val restored = autoSaver.restore(saved!!)
        assertNotNull(restored)
        assertEquals(listOf("home", "detail"), restored!!.backStack)
        assertEquals(expectedIds, restored.entryStack.map { it.id })
        assertEquals(expectedNextId, restored.nextEntryId)
        assertEquals(expectedDirection, restored.lastNavDirection)

        // 不可序列化路由时 listSaver 返回 null（跳过写入 Bundle），且空列表也安全回退至 fallbackRoute
        val unsaveableSaver = OrangeNavStackState.autoSaver(
            fallbackRoute = "home",
            canSave = { false },
        )
        val emptySaved = with(unsaveableSaver) { allowAllScope.save(stack) }
        assertNull(emptySaved)
        assertEquals("home", unsaveableSaver.restore(emptyList<Any>())!!.currentRoute)

        // 自定义 Saver
        val routeSaver = Saver<Pair<String, Int>, String>(
            save = { "${it.first}:${it.second}" },
            restore = {
                val parts = it.split(":")
                if (parts.size == 2) parts[0] to parts[1].toInt() else null
            },
        )
        val customStack = OrangeNavStackState("tab" to 1)
        customStack.push("item" to 42)
        val customSaver = OrangeNavStackState.saver(routeSaver, fallbackRoute = "fallback" to 0)
        val customSaved = with(customSaver) { allowAllScope.save(customStack) }
        val customRestored = customSaver.restore(customSaved!!)!!
        assertEquals(listOf("tab" to 1, "item" to 42), customRestored.backStack)
    }

    @Test
    fun removableStateIdsDiffMatchesPoppedEntriesOnly() {
        val seen = setOf(1L, 2L, 3L, 4L)
        val keep = setOf(1L, 4L)
        assertEquals(setOf(2L, 3L), findRemovableStateIds(seen, keep))
        assertEquals(emptySet<Long>(), findRemovableStateIds(setOf(1L), setOf(1L, 2L)))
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

        // Fold6 内屏 841dp 仍归入 MEDIUM（2 列），>=900dp 才进入 EXPANDED（3 列）
        assertEquals(OrangeWidthClass.COMPACT, resolveContainerWidthClass(599.dp))
        assertEquals(OrangeWidthClass.MEDIUM, resolveContainerWidthClass(841.dp))
        assertEquals(OrangeWidthClass.EXPANDED, resolveContainerWidthClass(900.dp))

        assertEquals(1, resolveAdaptiveColumnCount(OrangeWidthClass.COMPACT))
        assertEquals(2, resolveAdaptiveColumnCount(OrangeWidthClass.MEDIUM))
        assertEquals(3, resolveAdaptiveColumnCount(OrangeWidthClass.EXPANDED))
        assertEquals(1, resolveAdaptiveColumnCount(OrangeWidthClass.COMPACT, compactColumns = 0))

        assertNull(resolveExpandedMasterWidth(1000.dp, 0.4f, 360.dp, useExpandedCap = false, hasVerticalHinge = false))
        assertNull(resolveExpandedMasterWidth(1000.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = true))
        assertEquals(360.dp, resolveExpandedMasterWidth(1200.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = false))
        assertEquals(320.dp, resolveExpandedMasterWidth(800.dp, 0.4f, 360.dp, useExpandedCap = true, hasVerticalHinge = false))
    }

    @Test
    fun scaffoldRailReserveAndBottomFallbackMatchActualBarSizes() {
        assertEquals(0.dp, resolveFloatingRailReserve(hasNavItems = false, hasHotCornerAction = false, railMinimized = false, hasScrollBehavior = false, compactRail = false))
        assertEquals(66.dp, resolveFloatingRailReserve(hasNavItems = true, hasHotCornerAction = false, railMinimized = true, hasScrollBehavior = false, compactRail = false))
        assertEquals(66.dp, resolveFloatingRailReserve(hasNavItems = true, hasHotCornerAction = false, railMinimized = false, hasScrollBehavior = true, compactRail = false, autoMinimizedByPane = true))
        assertEquals(70.dp, resolveFloatingRailReserve(hasNavItems = true, hasHotCornerAction = false, railMinimized = false, hasScrollBehavior = false, compactRail = true))
        assertEquals(96.dp, resolveFloatingRailReserve(hasNavItems = true, hasHotCornerAction = false, railMinimized = false, hasScrollBehavior = false, compactRail = false))

        val host = OrangeRailMinimizeRequestHost()
        val paneA = Any()
        val paneB = Any()
        assertFalse(host.hasRequests)
        host.acquire(paneA)
        host.acquire(paneB)
        assertTrue(host.hasRequests)
        host.release(paneA)
        assertTrue(host.hasRequests)
        host.release(paneB)
        assertFalse(host.hasRequests)

        val density = Density(1f)
        val horizHinge = OrangeHingeInfo(
            isSeparating = true,
            orientation = OrangeHingeOrientation.HORIZONTAL,
            hingeHeightDp = 20.dp,
            boundsTopDp = 300.dp,
        )
        assertEquals(
            320,
            resolveTabletopRailTopBoundPx(
                posture = OrangeFoldPosture.TABLETOP,
                hinge = horizHinge,
                containerTopDp = 0.dp,
                containerHeightPx = 640,
                defaultTopPx = 40,
                density = density,
            ),
        )
        assertEquals(
            40,
            resolveTabletopRailTopBoundPx(
                posture = OrangeFoldPosture.FLAT,
                hinge = horizHinge,
                containerTopDp = 0.dp,
                containerHeightPx = 640,
                defaultTopPx = 40,
                density = density,
            ),
        )
        // Guard against degenerate hinge leaving less than FloatingBarHeight + 16dp for the rail
        assertEquals(
            40,
            resolveTabletopRailTopBoundPx(
                posture = OrangeFoldPosture.TABLETOP,
                hinge = horizHinge,
                containerTopDp = 0.dp,
                containerHeightPx = 360,
                defaultTopPx = 40,
                density = density,
            ),
        )
        assertEquals(128, resolveSnackbarBottomOffsetPx(barHeightPx = 120, imeBottomPx = 0, gapPx = 8))
        assertEquals(308, resolveSnackbarBottomOffsetPx(barHeightPx = 120, imeBottomPx = 300, gapPx = 8))

        assertEquals(74.dp, resolveFallbackBottomBarHeight(hasNavItems = true, navKind = OrangeResolvedNavKind.FloatingBottomBar, isFoldInner = false))
        assertEquals(78.dp, resolveFallbackBottomBarHeight(hasNavItems = true, navKind = OrangeResolvedNavKind.FloatingBottomBar, isFoldInner = true))
        assertEquals(0.dp, resolveFallbackBottomBarHeight(hasNavItems = false, navKind = OrangeResolvedNavKind.FloatingBottomBar, isFoldInner = false))
    }

    @Test
    fun hingeMathHandlesLtrRtlTabletopAndNarrowSplitScreen() {
        // LTR：容器从 100dp 开始，宽 700dp，铰链位于 [420, 440] -> 主栏 320dp
        assertEquals(
            320.dp,
            resolveHorizontalHingeMasterWidth(
                localWidth = 700.dp,
                containerLeftDp = 100.dp,
                hingeBoundsLeftDp = 420.dp,
                hingeWidthDp = 20.dp,
                isRtl = false,
            ),
        )
        // RTL：主栏在视觉右侧，距容器右边缘 (100+700)-(420+20) = 360dp
        assertEquals(
            360.dp,
            resolveHorizontalHingeMasterWidth(
                localWidth = 700.dp,
                containerLeftDp = 100.dp,
                hingeBoundsLeftDp = 420.dp,
                hingeWidthDp = 20.dp,
                isRtl = true,
            ),
        )
        // 窄分屏容器与越界铰链应返回 null
        assertNull(
            resolveHorizontalHingeMasterWidth(
                localWidth = 300.dp,
                containerLeftDp = 0.dp,
                hingeBoundsLeftDp = 150.dp,
                hingeWidthDp = 8.dp,
                isRtl = false,
            ),
        )
        assertNull(
            resolveHorizontalHingeMasterWidth(
                localWidth = 600.dp,
                containerLeftDp = 0.dp,
                hingeBoundsLeftDp = 50.dp,
                hingeWidthDp = 8.dp,
                isRtl = false,
            ),
        )

        // TABLETOP 悬停高度避让顶栏偏移
        assertEquals(
            260.dp,
            resolveTabletopDetailHeight(
                localHeight = 600.dp,
                containerTopDp = 60.dp,
                hingeBoundsTopDp = 320.dp,
                hingeGap = 16.dp,
            ),
        )
        assertNull(
            resolveTabletopDetailHeight(
                localHeight = 320.dp,
                containerTopDp = 0.dp,
                hingeBoundsTopDp = 160.dp,
                hingeGap = 16.dp,
            ),
        )
    }

    @Test
    fun canvasSidePanelCapsWidthOnNarrowWindowsAndSemanticsAnnouncesBadges() {
        assertEquals(280.dp, resolveSidePanelWidth(sidePanelWidth = 280.dp, availableWidth = 800.dp, hasRail = true))
        // 400 - 120 (minCanvas) - 64 (rail) = 216dp < 220dp (softCap 55%) -> minOf preserves 120dp canvas
        assertEquals(216.dp, resolveSidePanelWidth(sidePanelWidth = 320.dp, availableWidth = 400.dp, hasRail = true))
        // 300 - 120 - 64 = 116dp < 165dp (softCap 55%) -> minOf prevents canvas collapse
        assertEquals(116.dp, resolveSidePanelWidth(sidePanelWidth = 260.dp, availableWidth = 300.dp, hasRail = true))
        // Extremely narrow 180dp with rail -> maxForPanel = 0dp
        assertEquals(0.dp, resolveSidePanelWidth(sidePanelWidth = 260.dp, availableWidth = 180.dp, hasRail = true))

        val plain = OrangeNavItem(id = "home", label = "首页", icon = {})
        assertEquals("首页", buildNavItemSemanticsDescription(plain))

        val withCount = plain.copy(badgeCount = 5)
        assertEquals("首页，5 条未读", buildNavItemSemanticsDescription(withCount))

        val withDot = plain.copy(showBadgeDot = true, contentDescription = "消息中心")
        assertEquals("消息中心，有新消息", buildNavItemSemanticsDescription(withDot))
    }
}
