package com.orange.navigation

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.theme.OrangeStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeFoldableLayoutTest {

    private val allowAllScope = object : SaverScope {
        override fun canBeSaved(value: Any): Boolean = true
    }

    @Test
    fun twoPaneStateHandlesClampFocusResetAndSaverRoundTrip() {
        val state = OrangeTwoPaneState(initialSplitFraction = 0.38f, initialDetailExpanded = false)
        assertEquals(0.38f, state.splitFraction, 1e-4f)
        assertFalse(state.isDetailExpanded)

        state.expandDetail()
        assertTrue(state.isDetailExpanded)
        state.toggleDetailExpanded()
        assertFalse(state.isDetailExpanded)
        state.toggleDetailExpanded()
        assertTrue(state.isDetailExpanded)
        state.restoreSplit()
        assertFalse(state.isDetailExpanded)

        // Clamp & non-finite guard
        state.updateSplitFraction(0.10f)
        assertEquals(0.28f, state.splitFraction, 1e-4f)
        state.updateSplitFraction(0.90f)
        assertEquals(0.55f, state.splitFraction, 1e-4f)
        state.updateSplitFraction(0.47f)
        assertEquals(0.47f, state.splitFraction, 1e-4f)
        state.updateSplitFraction(Float.NaN)
        assertEquals(0.47f, state.splitFraction, 1e-4f)
        state.updateSplitFraction(Float.POSITIVE_INFINITY)
        assertEquals(0.47f, state.splitFraction, 1e-4f)

        state.userResized = true
        state.expandDetail()
        val saved = with(OrangeTwoPaneState.Saver) { allowAllScope.save(state) }
        assertNotNull(saved)
        val restored = OrangeTwoPaneState.Saver.restore(saved!!)
        assertNotNull(restored)
        assertEquals(0.47f, restored!!.splitFraction, 1e-4f)
        assertTrue(restored.isDetailExpanded)
        assertTrue(restored.userResized)

        // reset restores original initialSplitFraction (0.38f) and clears userResized, even after Saver round-trip
        restored.resetSplitFraction()
        assertEquals(0.38f, restored.splitFraction, 1e-4f)
        assertFalse(restored.userResized)

        // Legacy 3-element saved list remains backward-compatible with userResized=false
        val legacyRestored = OrangeTwoPaneState.Saver.restore(listOf(0.45f, false, 0.4f))
        assertNotNull(legacyRestored)
        assertEquals(0.45f, legacyRestored!!.splitFraction, 1e-4f)
        assertFalse(legacyRestored.userResized)

        // Defensive empty list restore & NaN constructor guard
        val fallback = OrangeTwoPaneState.Saver.restore(emptyList<Any>())
        assertNotNull(fallback)
        assertEquals(0.4f, fallback!!.splitFraction, 1e-4f)
        assertFalse(fallback.isDetailExpanded)
        assertFalse(fallback.userResized)
        assertEquals(0.4f, OrangeTwoPaneState(initialSplitFraction = Float.NaN).splitFraction, 1e-4f)
    }

    @Test
    fun resolveShouldUseHorizontalTwoPaneRespectsContentThresholdsStrategyFocusAndHinge() {
        // 600dp < 280 + 360 + 1 -> single pane (no cramped split)
        assertFalse(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 600.dp,
                verticalGap = 1.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = null,
                strategy = OrangeTwoPaneStrategy.Auto,
                isDetailExpanded = false,
                useContainerWidth = true,
                windowAllowsHorizontalTwoPane = true,
            ),
        )
        // Exact threshold 641dp -> horizontal two-pane
        assertTrue(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 641.dp,
                verticalGap = 1.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = null,
                strategy = OrangeTwoPaneStrategy.Auto,
                isDetailExpanded = false,
                useContainerWidth = true,
                windowAllowsHorizontalTwoPane = true,
            ),
        )
        // ForceSinglePane overrides wide screen
        assertFalse(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 1000.dp,
                verticalGap = 1.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = null,
                strategy = OrangeTwoPaneStrategy.ForceSinglePane,
                isDetailExpanded = false,
                useContainerWidth = true,
                windowAllowsHorizontalTwoPane = true,
            ),
        )
        // Detail focus overrides wide screen
        assertFalse(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 1000.dp,
                verticalGap = 1.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = null,
                strategy = OrangeTwoPaneStrategy.Auto,
                isDetailExpanded = true,
                useContainerWidth = true,
                windowAllowsHorizontalTwoPane = true,
            ),
        )
        // Valid vertical hinge fitting coerced 240/260 thresholds splits even below 641dp
        assertTrue(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 540.dp,
                verticalGap = 20.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = 250.dp,
                strategy = OrangeTwoPaneStrategy.Auto,
                isDetailExpanded = false,
                useContainerWidth = true,
                windowAllowsHorizontalTwoPane = true,
            ),
        )
        // Cramped vertical hinge refuses two-pane
        assertFalse(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 540.dp,
                verticalGap = 20.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = 200.dp,
                strategy = OrangeTwoPaneStrategy.Auto,
                isDetailExpanded = false,
                useContainerWidth = true,
                windowAllowsHorizontalTwoPane = true,
            ),
        )
        // useContainerWidth = false requires windowAllowsHorizontalTwoPane
        assertFalse(
            resolveShouldUseHorizontalTwoPane(
                localWidth = 700.dp,
                verticalGap = 1.dp,
                minMasterWidth = 280.dp,
                minDetailWidth = 360.dp,
                hingeAlignedMasterWidth = null,
                strategy = OrangeTwoPaneStrategy.Auto,
                isDetailExpanded = false,
                useContainerWidth = false,
                windowAllowsHorizontalTwoPane = false,
            ),
        )
    }

    @Test
    fun resolveSupportingPaneModeHandlesWidthAndCompactHeight() {
        assertEquals(
            OrangeSupportingPaneMode.SideBySide,
            resolveSupportingPaneMode(availableWidth = 741.dp, isCompactHeight = false),
        )
        assertEquals(
            OrangeSupportingPaneMode.SideSheet,
            resolveSupportingPaneMode(availableWidth = 740.dp, isCompactHeight = false),
        )
        assertEquals(
            OrangeSupportingPaneMode.SideSheet,
            resolveSupportingPaneMode(availableWidth = 600.dp, isCompactHeight = false),
        )
        assertEquals(
            OrangeSupportingPaneMode.BottomSheet,
            resolveSupportingPaneMode(availableWidth = 599.dp, isCompactHeight = false),
        )
        assertEquals(
            OrangeSupportingPaneMode.BottomSheet,
            resolveSupportingPaneMode(availableWidth = 900.dp, isCompactHeight = true),
        )
        assertEquals(
            OrangeSupportingPaneMode.SideBySide,
            resolveSupportingPaneMode(
                availableWidth = 682.dp,
                isCompactHeight = false,
                minMainWidth = 380.dp,
                supportingWidth = 300.dp,
                dividerWidth = 2.dp,
            ),
        )
    }

    @Test
    fun shouldActivateTabletopRequiresOptInPostureAndMinimumPaneHeights() {
        val horizontalHinge = OrangeHingeInfo(
            isSeparating = true,
            orientation = OrangeHingeOrientation.HORIZONTAL,
            hingeHeightDp = 20.dp,
            boundsTopDp = 320.dp,
        )
        // Disabled by opt-in flag
        assertNull(
            shouldActivateTabletop(
                posture = OrangeFoldPosture.TABLETOP,
                hinge = horizontalHinge,
                localHeight = 600.dp,
                containerTopDp = 40.dp,
                minPaneHeight = 180.dp,
                enableTabletop = false,
            ),
        )
        // Flat with no hinge
        assertNull(
            shouldActivateTabletop(
                posture = OrangeFoldPosture.FLAT,
                hinge = OrangeHingeInfo(),
                localHeight = 800.dp,
                containerTopDp = 0.dp,
                minPaneHeight = 180.dp,
                enableTabletop = true,
            ),
        )
        // Book vertical hinge
        assertNull(
            shouldActivateTabletop(
                posture = OrangeFoldPosture.BOOK,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 16.dp,
                    boundsLeftDp = 300.dp,
                ),
                localHeight = 800.dp,
                containerTopDp = 0.dp,
                minPaneHeight = 180.dp,
                enableTabletop = true,
            ),
        )
        // Valid TABLETOP: top = 320 - 40 = 280dp, bottom = 600 - 280 - 20 = 300dp
        assertEquals(
            280.dp,
            shouldActivateTabletop(
                posture = OrangeFoldPosture.TABLETOP,
                hinge = horizontalHinge,
                localHeight = 600.dp,
                containerTopDp = 40.dp,
                minPaneHeight = 180.dp,
                enableTabletop = true,
            ),
        )
        // Horizontal separating hinge while posture is FLAT must NOT activate tabletop mode
        assertNull(
            shouldActivateTabletop(
                posture = OrangeFoldPosture.FLAT,
                hinge = horizontalHinge,
                localHeight = 600.dp,
                containerTopDp = 0.dp,
                minPaneHeight = 180.dp,
                enableTabletop = true,
            ),
        )
        // Non-separating TABLETOP posture must NOT split
        assertNull(
            shouldActivateTabletop(
                posture = OrangeFoldPosture.TABLETOP,
                hinge = horizontalHinge.copy(isSeparating = false),
                localHeight = 600.dp,
                containerTopDp = 0.dp,
                minPaneHeight = 180.dp,
                enableTabletop = true,
            ),
        )
        // Too short bottom pane (bottom = 480 - 320 - 20 = 140dp < 180dp)
        assertNull(
            shouldActivateTabletop(
                posture = OrangeFoldPosture.TABLETOP,
                hinge = horizontalHinge,
                localHeight = 480.dp,
                containerTopDp = 0.dp,
                minPaneHeight = 180.dp,
                enableTabletop = true,
            ),
        )
    }

    @Test
    fun resolveContentDrivenColumnsCalculatesAndClampsCorrectly() {
        // Exact boundary: 3 * 112 + 2 * 12 = 360dp -> 3 columns
        assertEquals(
            3,
            resolveContentDrivenColumns(
                availableWidth = 360.dp,
                minItemWidth = 112.dp,
                spacing = 12.dp,
                minColumns = 1,
                maxColumns = 6,
            ),
        )
        // Slightly below boundary -> 2 columns
        assertEquals(
            2,
            resolveContentDrivenColumns(
                availableWidth = 359.dp,
                minItemWidth = 112.dp,
                spacing = 12.dp,
                minColumns = 1,
                maxColumns = 6,
            ),
        )
        // Clamped to maxColumns
        assertEquals(
            4,
            resolveContentDrivenColumns(
                availableWidth = 1200.dp,
                minItemWidth = 120.dp,
                spacing = 12.dp,
                minColumns = 1,
                maxColumns = 4,
            ),
        )
        // Clamped to minColumns and invalid inputs fall back to safeMin
        assertEquals(
            2,
            resolveContentDrivenColumns(
                availableWidth = 150.dp,
                minItemWidth = 200.dp,
                spacing = 12.dp,
                minColumns = 2,
                maxColumns = 1,
            ),
        )
        assertEquals(
            1,
            resolveContentDrivenColumns(
                availableWidth = 600.dp,
                minItemWidth = Dp.Unspecified,
                spacing = 12.dp,
                minColumns = 1,
                maxColumns = 6,
            ),
        )
        assertEquals(
            1,
            resolveContentDrivenColumns(
                availableWidth = 0.dp,
                minItemWidth = 120.dp,
                spacing = 12.dp,
                minColumns = 1,
                maxColumns = 6,
            ),
        )
    }

    @Test
    fun distributeMasonryColumnsHandlesRoundRobinWeightsAndEdgeCases() {
        assertEquals(emptyList<List<Int>>(), distributeMasonryColumns(itemCount = 0, columnCount = 3))
        assertEquals(listOf(listOf(0, 1, 2)), distributeMasonryColumns(itemCount = 3, columnCount = 1))
        assertEquals(
            listOf(listOf(0, 3), listOf(1, 4), listOf(2)),
            distributeMasonryColumns(itemCount = 5, columnCount = 3),
        )
        // Trace 2 cols with weights [5, 1, 2, 1]: 0->col0(5), 1->col1(1), 2->col1(3), 3->col1(4)
        assertEquals(
            listOf(listOf(0), listOf(1, 2, 3)),
            distributeMasonryColumns(itemCount = 4, columnCount = 2) { idx ->
                listOf(5f, 1f, 2f, 1f)[idx]
            },
        )
        // Invalid weights (NaN, <= 0) fall back to 1f
        assertEquals(
            listOf(listOf(0, 2), listOf(1, 3)),
            distributeMasonryColumns(itemCount = 4, columnCount = 2) { idx ->
                when (idx) {
                    0 -> Float.NaN
                    1 -> -3f
                    else -> 0f
                }
            },
        )
    }

    @Test
    fun normalizeDetailExpandedForWidthClearsExpandedWhenLeavingSplitWidth() {
        assertTrue(normalizeDetailExpandedForWidth(isDetailExpanded = true, canSplit = true))
        assertFalse(normalizeDetailExpandedForWidth(isDetailExpanded = true, canSplit = false))
        assertFalse(normalizeDetailExpandedForWidth(isDetailExpanded = false, canSplit = true))
        assertFalse(normalizeDetailExpandedForWidth(isDetailExpanded = false, canSplit = false))
    }

    @Test
    fun paneFocusToggleVisibleUsesContainerCanSplitAndFallsBackToWindow() {
        // Inside narrow container even when window can fit two-pane -> hidden
        assertFalse(
            resolvePaneFocusToggleVisible(
                containerCanSplit = false,
                windowCanFitTwoPane = true,
                isDetailExpanded = false,
                showWhenCompact = false,
            ),
        )
        // Inside split-capable container even when window flag is false -> visible
        assertTrue(
            resolvePaneFocusToggleVisible(
                containerCanSplit = true,
                windowCanFitTwoPane = false,
                isDetailExpanded = false,
                showWhenCompact = false,
            ),
        )
        // Outside OrangeTwoPaneLayout (null) -> falls back to windowInfo.canFitTwoPane()
        assertTrue(
            resolvePaneFocusToggleVisible(
                containerCanSplit = null,
                windowCanFitTwoPane = true,
                isDetailExpanded = false,
                showWhenCompact = false,
            ),
        )
        assertFalse(
            resolvePaneFocusToggleVisible(
                containerCanSplit = null,
                windowCanFitTwoPane = false,
                isDetailExpanded = false,
                showWhenCompact = false,
            ),
        )
        // Still visible while expanded or showWhenCompact=true
        assertTrue(
            resolvePaneFocusToggleVisible(
                containerCanSplit = false,
                windowCanFitTwoPane = false,
                isDetailExpanded = true,
                showWhenCompact = false,
            ),
        )
        assertTrue(
            resolvePaneFocusToggleVisible(
                containerCanSplit = false,
                windowCanFitTwoPane = false,
                isDetailExpanded = false,
                showWhenCompact = true,
            ),
        )
    }

    @Test
    fun buildNavItemSemanticsDescriptionSupportsChineseAndEnglishStrings() {
        val zhItem = OrangeNavItem(id = "inbox", label = "消息", icon = {})
        assertEquals("消息", buildNavItemSemanticsDescription(zhItem, OrangeStrings.Chinese))
        assertEquals("消息，3 条未读", buildNavItemSemanticsDescription(zhItem.copy(badgeCount = 3), OrangeStrings.Chinese))
        assertEquals("收件箱，有新消息", buildNavItemSemanticsDescription(zhItem.copy(showBadgeDot = true, contentDescription = "收件箱"), OrangeStrings.Chinese))

        val enItem = OrangeNavItem(id = "inbox", label = "Inbox", icon = {})
        assertEquals("Inbox", buildNavItemSemanticsDescription(enItem, OrangeStrings.English))
        assertEquals("Inbox, 3 unread", buildNavItemSemanticsDescription(enItem.copy(badgeCount = 3), OrangeStrings.English))
        assertEquals("Messages, Unread messages", buildNavItemSemanticsDescription(enItem.copy(showBadgeDot = true, contentDescription = "Messages"), OrangeStrings.English))

        assertEquals("侧边导航抽屉", OrangeStrings.Chinese.sideNavDrawer)
        assertEquals("重置分栏比例", OrangeStrings.Chinese.resetSplitRatio)
        assertEquals("Navigation drawer", OrangeStrings.English.sideNavDrawer)
        assertEquals("Reset split ratio", OrangeStrings.English.resetSplitRatio)
    }
}
