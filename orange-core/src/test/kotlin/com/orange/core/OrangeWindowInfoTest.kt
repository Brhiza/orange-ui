package com.orange.core

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeAdaptiveSpec
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeFormFactor
import com.orange.core.adaptive.OrangeHeightClass
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.adaptive.OrangeSafePaneRegion
import com.orange.core.adaptive.OrangeWidthClass
import com.orange.core.adaptive.classifyOrangeHeight
import com.orange.core.adaptive.classifyOrangePosture
import com.orange.core.adaptive.classifyOrangeWindow
import com.orange.core.adaptive.resolveOrangeAdaptiveSpec
import com.orange.core.adaptive.resolveOrangeSidePanelWidth
import com.orange.core.adaptive.resolveOrangeVerticalHingeSafeRegion
import com.orange.core.adaptive.resolveWindowDensityScale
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
        assertFalse(tabletLandscape.isFoldInner)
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
        assertFalse(tabletPortrait.isFoldInner)
        assertEquals(OrangeHeightClass.EXPANDED, tabletPortrait.heightClass)
        assertFalse(tabletPortrait.usePermanentSidebar)
        assertEquals(480.dp, tabletPortrait.adaptiveSpec.dialogMaxWidth)
        assertEquals(600.dp, tabletPortrait.adaptiveSpec.sheetMaxWidth)
        assertEquals(3, tabletPortrait.adaptiveSpec.recommendedColumns)

        val tabletLandscape = classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp)
        assertEquals(OrangeFormFactor.TABLET, tabletLandscape.formFactor)
        assertFalse(tabletLandscape.isFoldInner)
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

    @Test
    fun contentWidthPolicyAndReadingMaxWidthResolvePerFormFactor() {
        val phonePortrait = classifyOrangeWindow(widthDp = 392.dp, heightDp = 844.dp).adaptiveSpec
        assertEquals(Dp.Unspecified, phonePortrait.readingMaxWidth)
        assertEquals(Dp.Unspecified, phonePortrait.maxWidthFor(OrangeContentWidthPolicy.Form))
        assertEquals(Dp.Unspecified, phonePortrait.maxWidthFor(OrangeContentWidthPolicy.Reading))
        assertEquals(Dp.Unspecified, phonePortrait.maxWidthFor(OrangeContentWidthPolicy.Content))
        assertEquals(Dp.Unspecified, phonePortrait.maxWidthFor(OrangeContentWidthPolicy.FullBleed))

        val phoneLandscape = classifyOrangeWindow(widthDp = 914.dp, heightDp = 411.dp).adaptiveSpec
        assertEquals(640.dp, phoneLandscape.readingMaxWidth)
        assertEquals(560.dp, phoneLandscape.maxWidthFor(OrangeContentWidthPolicy.Form))
        assertEquals(640.dp, phoneLandscape.maxWidthFor(OrangeContentWidthPolicy.Reading))
        assertEquals(760.dp, phoneLandscape.maxWidthFor(OrangeContentWidthPolicy.Content))
        assertEquals(Dp.Unspecified, phoneLandscape.maxWidthFor(OrangeContentWidthPolicy.FullBleed))

        val foldable = classifyOrangeWindow(widthDp = 841.dp, heightDp = 944.dp).adaptiveSpec
        assertEquals(680.dp, foldable.readingMaxWidth)
        assertEquals(560.dp, foldable.maxWidthFor(OrangeContentWidthPolicy.Form))
        assertEquals(680.dp, foldable.maxWidthFor(OrangeContentWidthPolicy.Reading))
        assertEquals(840.dp, foldable.maxWidthFor(OrangeContentWidthPolicy.Content))
        assertEquals(Dp.Unspecified, foldable.maxWidthFor(OrangeContentWidthPolicy.FullBleed))

        val tablet = classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp).adaptiveSpec
        assertEquals(720.dp, tablet.readingMaxWidth)
        assertEquals(560.dp, tablet.maxWidthFor(OrangeContentWidthPolicy.Form))
        assertEquals(720.dp, tablet.maxWidthFor(OrangeContentWidthPolicy.Reading))
        assertEquals(980.dp, tablet.maxWidthFor(OrangeContentWidthPolicy.Content))
        assertEquals(Dp.Unspecified, tablet.maxWidthFor(OrangeContentWidthPolicy.FullBleed))

        val defaultSpec = OrangeAdaptiveSpec(
            formFactor = OrangeFormFactor.FOLDABLE,
            horizontalMargin = 18.dp,
            contentMaxWidth = 840.dp,
            formMaxWidth = 560.dp,
            dialogMargin = 28.dp,
            dialogMaxWidth = 440.dp,
            sheetMaxWidth = 560.dp,
            actionSheetMaxWidth = 420.dp,
            sidePanelWidthFraction = 0.56f,
            sidePanelMaxWidth = 360.dp,
            snackbarMaxWidth = 440.dp,
            toastMaxWidth = 360.dp,
            recommendedColumns = 2,
            useCompactTopBar = false,
            useCompactNavRail = false,
        )
        assertEquals(680.dp, defaultSpec.readingMaxWidth)
    }

    @Test
    fun isSquareLikeAndPreferSideSheetRespectSizeAndAspectBoundaries() {
        assertFalse(classifyOrangeWindow(widthDp = 599.dp, heightDp = 600.dp).isSquareLike)
        assertFalse(classifyOrangeWindow(widthDp = 600.dp, heightDp = 599.dp).isSquareLike)
        assertTrue(classifyOrangeWindow(widthDp = 780.dp, heightDp = 1000.dp).isSquareLike)
        assertFalse(classifyOrangeWindow(widthDp = 779.dp, heightDp = 1000.dp).isSquareLike)
        assertTrue(classifyOrangeWindow(widthDp = 1280.dp, heightDp = 1000.dp).isSquareLike)
        assertFalse(classifyOrangeWindow(widthDp = 1281.dp, heightDp = 1000.dp).isSquareLike)
        assertTrue(classifyOrangeWindow(widthDp = 841.dp, heightDp = 944.dp).isSquareLike)
        assertFalse(classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp).isSquareLike)

        assertFalse(classifyOrangeWindow(widthDp = 392.dp, heightDp = 844.dp).preferSideSheet)
        assertFalse(classifyOrangeWindow(widthDp = 599.dp, heightDp = 800.dp).preferSideSheet)
        assertFalse(classifyOrangeWindow(widthDp = 914.dp, heightDp = 411.dp).preferSideSheet)
        assertFalse(classifyOrangeWindow(widthDp = 600.dp, heightDp = 479.dp).preferSideSheet)
        assertTrue(classifyOrangeWindow(widthDp = 600.dp, heightDp = 480.dp).preferSideSheet)
        assertTrue(classifyOrangeWindow(widthDp = 640.dp, heightDp = 720.dp).preferSideSheet)
        assertTrue(classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp).preferSideSheet)
    }

    @Test
    fun hasOccludingHingeDetectsSeparatingOccludingAndSizedHinges() {
        assertFalse(classifyOrangeWindow(840.dp, 900.dp).hasOccludingHinge)
        assertFalse(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = false,
                    isOccluding = true,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 24.dp,
                ),
            ).hasOccludingHinge,
        )
        assertFalse(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 0.dp,
                ),
            ).hasOccludingHinge,
        )
        assertFalse(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.HORIZONTAL,
                    hingeWidthDp = 20.dp,
                    hingeHeightDp = 0.dp,
                ),
            ).hasOccludingHinge,
        )
        assertFalse(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.NONE,
                    hingeWidthDp = 20.dp,
                    hingeHeightDp = 20.dp,
                ),
            ).hasOccludingHinge,
        )
        assertTrue(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = true,
                    orientation = OrangeHingeOrientation.NONE,
                ),
            ).hasOccludingHinge,
        )
        assertTrue(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 12.dp,
                ),
            ).hasOccludingHinge,
        )
        assertTrue(
            classifyOrangeWindow(
                widthDp = 840.dp,
                heightDp = 900.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.HORIZONTAL,
                    hingeHeightDp = 18.dp,
                ),
            ).hasOccludingHinge,
        )
    }

    @Test
    fun canFitTwoPaneAndSupportingPaneUseThresholdsAndGaps() {
        assertFalse(classifyOrangeWindow(640.dp, 800.dp).canFitTwoPane())
        assertTrue(classifyOrangeWindow(641.dp, 800.dp).canFitTwoPane())
        assertFalse(
            classifyOrangeWindow(699.dp, 800.dp).canFitTwoPane(
                minMasterWidth = 300.dp,
                minDetailWidth = 380.dp,
                gap = 20.dp,
            ),
        )
        assertTrue(
            classifyOrangeWindow(700.dp, 800.dp).canFitTwoPane(
                minMasterWidth = 300.dp,
                minDetailWidth = 380.dp,
                gap = 20.dp,
            ),
        )

        assertFalse(classifyOrangeWindow(720.dp, 800.dp).canFitSupportingPane())
        assertTrue(classifyOrangeWindow(721.dp, 800.dp).canFitSupportingPane())
        assertFalse(
            classifyOrangeWindow(799.dp, 800.dp).canFitSupportingPane(
                minMainWidth = 480.dp,
                supportingWidth = 308.dp,
                gap = 12.dp,
            ),
        )
        assertTrue(
            classifyOrangeWindow(800.dp, 800.dp).canFitSupportingPane(
                minMainWidth = 480.dp,
                supportingWidth = 308.dp,
                gap = 12.dp,
            ),
        )
    }

    @Test
    fun resolveOrangeVerticalHingeSafeRegionHandlesAllPostureAndFallbackCases() {
        // Flat / non-separating hinge -> unconstrained
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 800.dp, isConstrained = false),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = false,
                    isOccluding = true,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 24.dp,
                    boundsLeftDp = 388.dp,
                ),
            ),
        )

        // Horizontal separating hinge -> unconstrained
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 800.dp, isConstrained = false),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = true,
                    orientation = OrangeHingeOrientation.HORIZONTAL,
                    hingeHeightDp = 24.dp,
                    boundsTopDp = 388.dp,
                ),
            ),
        )

        // Zero-width non-occluding vertical hinge -> unconstrained
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 800.dp, isConstrained = false),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 0.dp,
                    boundsLeftDp = 400.dp,
                ),
            ),
        )

        // Active vertical hinge with non-zero containerLeftDp, preferEndSide true & false
        val centeredHinge = OrangeHingeInfo(
            isSeparating = true,
            isOccluding = true,
            orientation = OrangeHingeOrientation.VERTICAL,
            hingeWidthDp = 24.dp,
            boundsLeftDp = 468.dp,
        )
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 412.dp, widthDp = 388.dp, isConstrained = true),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 80.dp,
                hinge = centeredHinge,
                preferEndSide = true,
            ),
        )
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 388.dp, isConstrained = true),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 80.dp,
                hinge = centeredHinge,
                preferEndSide = false,
            ),
        )

        // Non-occluding vertical hinge with positive width is still active
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 408.dp, widthDp = 392.dp, isConstrained = true),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = false,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 16.dp,
                    boundsLeftDp = 392.dp,
                ),
            ),
        )

        // Occluding zero-width vertical hinge splits at boundsLeftDp
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 400.dp, widthDp = 400.dp, isConstrained = true),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = true,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 0.dp,
                    boundsLeftDp = 400.dp,
                ),
            ),
        )

        // Fallback to opposite side when preferred end side is too narrow
        val rightShiftedHinge = OrangeHingeInfo(
            isSeparating = true,
            isOccluding = true,
            orientation = OrangeHingeOrientation.VERTICAL,
            hingeWidthDp = 24.dp,
            boundsLeftDp = 580.dp,
        )
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 580.dp, isConstrained = true),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = rightShiftedHinge,
                preferEndSide = true,
                minRegionWidthDp = 280.dp,
            ),
        )

        // Fallback to end side when preferred start side is too narrow
        val leftShiftedHinge = OrangeHingeInfo(
            isSeparating = true,
            isOccluding = true,
            orientation = OrangeHingeOrientation.VERTICAL,
            hingeWidthDp = 24.dp,
            boundsLeftDp = 200.dp,
        )
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 224.dp, widthDp = 576.dp, isConstrained = true),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 800.dp,
                containerLeftDp = 0.dp,
                hinge = leftShiftedHinge,
                preferEndSide = false,
                minRegionWidthDp = 280.dp,
            ),
        )

        // Neither side meets minRegionWidthDp -> fallback to unconstrained full container
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 520.dp, isConstrained = false),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = 520.dp,
                containerLeftDp = 0.dp,
                hinge = OrangeHingeInfo(
                    isSeparating = true,
                    isOccluding = true,
                    orientation = OrangeHingeOrientation.VERTICAL,
                    hingeWidthDp = 24.dp,
                    boundsLeftDp = 248.dp,
                ),
                minRegionWidthDp = 280.dp,
            ),
        )

        // Negative containerWidthDp clamps safely to 0.dp
        assertEquals(
            OrangeSafePaneRegion(startOffsetDp = 0.dp, widthDp = 0.dp, isConstrained = false),
            resolveOrangeVerticalHingeSafeRegion(
                containerWidthDp = (-100).dp,
                containerLeftDp = 0.dp,
                hinge = centeredHinge,
            ),
        )
    }

    @Test
    fun windowDensityScaleUsesLocalDensityWithSafeFallback() {
        assertEquals(3.25f, resolveWindowDensityScale(localDensity = 3.25f, configDensityDpi = 480), 1e-4f)
        assertEquals(3.0f, resolveWindowDensityScale(localDensity = Float.NaN, configDensityDpi = 480), 1e-4f)
        assertEquals(2.5f, resolveWindowDensityScale(localDensity = 0f, configDensityDpi = 400), 1e-4f)
        assertEquals(1.0f, resolveWindowDensityScale(localDensity = Float.POSITIVE_INFINITY, configDensityDpi = 0), 1e-4f)
        assertEquals(0.5f, resolveWindowDensityScale(localDensity = 0.1f, configDensityDpi = 160), 1e-4f)
    }
}
