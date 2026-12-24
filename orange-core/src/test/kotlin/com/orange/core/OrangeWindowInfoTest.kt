package com.orange.core

import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeFormFactor
import com.orange.core.adaptive.OrangeHeightClass
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.adaptive.OrangeWidthClass
import com.orange.core.adaptive.classifyOrangeHeight
import com.orange.core.adaptive.classifyOrangePosture
import com.orange.core.adaptive.classifyOrangeWindow
import com.orange.core.adaptive.resolveOrangeAdaptiveSpec
import com.orange.core.adaptive.resolveOrangeSidePanelWidth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeWindowInfoTest {
    @Test
    fun outerCoverScreenIsCompactSinglePane() {
        val info = classifyOrangeWindow(widthDp = 392.dp, heightDp = 844.dp)
        assertEquals(OrangeWidthClass.COMPACT, info.widthClass)
        assertFalse(info.isFoldInner)
        assertFalse(info.useNavigationRail)
        assertFalse(info.useTwoPaneLayout)
    }

    @Test
    fun fold6UnfoldedInnerScreenTriggersMediumAnd4To6Split() {
        val info = classifyOrangeWindow(widthDp = 640.dp, heightDp = 720.dp)
        assertEquals(OrangeWidthClass.MEDIUM, info.widthClass)
        assertTrue(info.isFoldInner)
        assertTrue(info.useNavigationRail)
        assertTrue(info.useTwoPaneLayout)
        assertEquals(0.4f, info.twoPaneLeftWeight, 0.001f)
        assertEquals(0.6f, info.twoPaneRightWeight, 0.001f)
    }

    @Test
    fun expandedWidthIsClassifiedCorrectly() {
        val foldExpanded = classifyOrangeWindow(widthDp = 841.dp, heightDp = 944.dp)
        assertEquals(OrangeWidthClass.EXPANDED, foldExpanded.widthClass)
        assertTrue(foldExpanded.isFoldInner)
        assertTrue(foldExpanded.isLargeScreen)
        assertTrue(foldExpanded.isExpanded)
        assertTrue(foldExpanded.useNavigationRail)
        assertFalse(foldExpanded.usePermanentSidebar)

        val tabletLandscape = classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp)
        assertEquals(OrangeWidthClass.EXPANDED, tabletLandscape.widthClass)
        assertTrue(tabletLandscape.isLargeScreen)
        assertTrue(tabletLandscape.isExpanded)
        assertTrue(tabletLandscape.useNavigationRail)
        assertTrue(tabletLandscape.usePermanentSidebar)
    }

    @Test
    fun foldablePostureAndHingeBoundsArePreserved() {
        assertEquals(
            OrangeFoldPosture.BOOK,
            classifyOrangePosture(isHalfOpened = true, orientation = OrangeHingeOrientation.VERTICAL),
        )
        assertEquals(
            OrangeFoldPosture.TABLETOP,
            classifyOrangePosture(isHalfOpened = true, orientation = OrangeHingeOrientation.HORIZONTAL),
        )
        assertEquals(
            OrangeFoldPosture.FLAT,
            classifyOrangePosture(isHalfOpened = false, orientation = OrangeHingeOrientation.HORIZONTAL),
        )

        val hinge = OrangeHingeInfo(
            isSeparating = true,
            orientation = OrangeHingeOrientation.HORIZONTAL,
            hingeHeightDp = 24.dp,
        )
        val tabletopInfo = classifyOrangeWindow(
            widthDp = 720.dp,
            heightDp = 640.dp,
            posture = OrangeFoldPosture.TABLETOP,
            hinge = hinge,
        )
        assertEquals(OrangeFoldPosture.TABLETOP, tabletopInfo.posture)
        assertEquals(24.dp, tabletopInfo.hinge.hingeHeightDp)
        assertTrue(tabletopInfo.useTwoPaneLayout)
    }

    @Test
    fun exactWidthBoundariesAndCompactTabletopWorkCorrectly() {
        val w599 = classifyOrangeWindow(widthDp = 599.dp, heightDp = 800.dp)
        assertEquals(OrangeWidthClass.COMPACT, w599.widthClass)
        assertFalse(w599.useNavigationRail)

        val w600 = classifyOrangeWindow(widthDp = 600.dp, heightDp = 800.dp)
        assertEquals(OrangeWidthClass.MEDIUM, w600.widthClass)
        assertTrue(w600.useNavigationRail)
        assertTrue(w600.useHorizontalTwoPane)

        val w840 = classifyOrangeWindow(widthDp = 840.dp, heightDp = 900.dp)
        assertEquals(OrangeWidthClass.EXPANDED, w840.widthClass)
        assertFalse(w840.usePermanentSidebar)

        val w899 = classifyOrangeWindow(widthDp = 899.dp, heightDp = 900.dp)
        assertFalse(w899.usePermanentSidebar)

        val w900 = classifyOrangeWindow(widthDp = 900.dp, heightDp = 900.dp)
        assertTrue(w900.usePermanentSidebar)

        val compactTabletop = classifyOrangeWindow(
            widthDp = 392.dp,
            heightDp = 844.dp,
            posture = OrangeFoldPosture.TABLETOP,
            hinge = OrangeHingeInfo(isSeparating = true, orientation = OrangeHingeOrientation.HORIZONTAL, hingeHeightDp = 20.dp),
        )
        assertTrue(compactTabletop.useTabletopTwoPane)
        assertFalse(compactTabletop.useHorizontalTwoPane)
        assertTrue(compactTabletop.useTwoPaneLayout)
    }

    @Test
    fun multiDeviceFormFactorsAndAdaptiveSpecResolveConsistently() {
        val phonePortrait = classifyOrangeWindow(widthDp = 392.dp, heightDp = 844.dp)
        assertEquals(OrangeFormFactor.PHONE_PORTRAIT, phonePortrait.formFactor)
        assertEquals(OrangeHeightClass.MEDIUM, phonePortrait.heightClass)
        assertFalse(phonePortrait.isCompactHeight)
        assertFalse(phonePortrait.isLandscape)
        assertEquals(14.dp, phonePortrait.adaptiveSpec.horizontalMargin)
        assertEquals(400.dp, phonePortrait.adaptiveSpec.dialogMaxWidth)
        assertEquals(1, phonePortrait.adaptiveSpec.recommendedColumns)
        assertFalse(phonePortrait.adaptiveSpec.useCompactTopBar)

        val phoneLandscape = classifyOrangeWindow(widthDp = 914.dp, heightDp = 411.dp)
        assertEquals(OrangeFormFactor.PHONE_LANDSCAPE, phoneLandscape.formFactor)
        assertEquals(OrangeHeightClass.COMPACT, phoneLandscape.heightClass)
        assertTrue(phoneLandscape.isCompactHeight)
        assertTrue(phoneLandscape.isLandscape)
        assertFalse(phoneLandscape.isFoldInner)
        assertFalse(phoneLandscape.usePermanentSidebar)
        assertTrue(phoneLandscape.useNavigationRail)
        assertTrue(phoneLandscape.adaptiveSpec.useCompactTopBar)
        assertTrue(phoneLandscape.adaptiveSpec.useCompactNavRail)
        assertEquals(520.dp, phoneLandscape.adaptiveSpec.sheetMaxWidth)
        assertEquals(2, phoneLandscape.adaptiveSpec.recommendedColumns)

        val foldInner = classifyOrangeWindow(widthDp = 640.dp, heightDp = 720.dp)
        assertEquals(OrangeFormFactor.FOLDABLE, foldInner.formFactor)
        assertTrue(foldInner.isFoldInner)
        assertEquals(440.dp, foldInner.adaptiveSpec.dialogMaxWidth)
        assertEquals(560.dp, foldInner.adaptiveSpec.sheetMaxWidth)

        val foldExpanded = classifyOrangeWindow(widthDp = 841.dp, heightDp = 944.dp)
        assertEquals(OrangeFormFactor.FOLDABLE, foldExpanded.formFactor)
        assertTrue(foldExpanded.isFoldInner)
        assertFalse(foldExpanded.usePermanentSidebar)

        val tabletPortrait = classifyOrangeWindow(widthDp = 800.dp, heightDp = 1280.dp)
        assertEquals(OrangeFormFactor.TABLET, tabletPortrait.formFactor)
        assertEquals(OrangeHeightClass.EXPANDED, tabletPortrait.heightClass)
        assertFalse(tabletPortrait.usePermanentSidebar)
        assertEquals(480.dp, tabletPortrait.adaptiveSpec.dialogMaxWidth)
        assertEquals(600.dp, tabletPortrait.adaptiveSpec.sheetMaxWidth)
        assertEquals(3, tabletPortrait.adaptiveSpec.recommendedColumns)

        val tabletLandscape = classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp)
        assertEquals(OrangeFormFactor.TABLET, tabletLandscape.formFactor)
        assertTrue(tabletLandscape.usePermanentSidebar)
        assertEquals(24.dp, tabletLandscape.adaptiveSpec.horizontalMargin)
        assertEquals(980.dp, tabletLandscape.adaptiveSpec.contentMaxWidth)

        assertEquals(OrangeHeightClass.COMPACT, classifyOrangeHeight(479.dp))
        assertEquals(OrangeHeightClass.MEDIUM, classifyOrangeHeight(480.dp))
        assertEquals(OrangeHeightClass.EXPANDED, classifyOrangeHeight(900.dp))

        val spec = resolveOrangeAdaptiveSpec(
            widthDp = 1280.dp,
            heightDp = 800.dp,
            widthClass = OrangeWidthClass.EXPANDED,
            heightClass = OrangeHeightClass.MEDIUM,
        )
        assertEquals(400.dp, resolveOrangeSidePanelWidth(availableWidth = 1280.dp, spec = spec))
        assertEquals(
            320.dp,
            resolveOrangeSidePanelWidth(availableWidth = 400.dp, spec = phonePortrait.adaptiveSpec),
        )
        assertEquals(
            300.dp,
            resolveOrangeSidePanelWidth(
                availableWidth = 600.dp,
                spec = foldInner.adaptiveSpec,
                widthFractionOverride = 0.50f,
                maxWidthOverride = 350.dp,
            ),
        )
        assertEquals(
            208.dp,
            resolveOrangeSidePanelWidth(
                availableWidth = 260.dp,
                spec = phonePortrait.adaptiveSpec,
            ),
        )
        assertEquals(
            260.dp,
            resolveOrangeSidePanelWidth(
                availableWidth = 260.dp,
                spec = phonePortrait.adaptiveSpec,
                widthFractionOverride = 1f,
                maxWidthOverride = 500.dp,
            ),
        )
    }

    @Test
    fun adaptiveSpecIsCachedAndHingeOcclusionDefaultsAndPreserves() {
        val window = classifyOrangeWindow(widthDp = 841.dp, heightDp = 944.dp)
        assertTrue(window.adaptiveSpec === window.adaptiveSpec)
        assertEquals(window.adaptiveSpec.formFactor, window.formFactor)
        assertFalse(window.hinge.isOccluding)

        val occludingHinge = OrangeHingeInfo(
            isSeparating = true,
            isOccluding = true,
            orientation = OrangeHingeOrientation.VERTICAL,
            hingeWidthDp = 16.dp,
        )
        val book = classifyOrangeWindow(
            widthDp = 841.dp,
            heightDp = 944.dp,
            posture = OrangeFoldPosture.BOOK,
            hinge = occludingHinge,
        )
        assertTrue(book.hinge.isOccluding)
        assertEquals(16.dp, book.hinge.hingeWidthDp)
    }
}
