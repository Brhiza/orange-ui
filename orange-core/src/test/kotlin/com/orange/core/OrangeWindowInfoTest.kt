package com.orange.core

import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.adaptive.OrangeWidthClass
import com.orange.core.adaptive.classifyOrangePosture
import com.orange.core.adaptive.classifyOrangeWindow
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
}
