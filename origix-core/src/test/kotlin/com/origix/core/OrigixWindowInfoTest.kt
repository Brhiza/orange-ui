package com.origix.core

import androidx.compose.ui.unit.dp
import com.origix.core.adaptive.OrigixFoldPosture
import com.origix.core.adaptive.OrigixHingeInfo
import com.origix.core.adaptive.OrigixHingeOrientation
import com.origix.core.adaptive.OrigixWidthClass
import com.origix.core.adaptive.classifyOrigixPosture
import com.origix.core.adaptive.classifyOrigixWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrigixWindowInfoTest {
    @Test
    fun outerCoverScreenIsCompactSinglePane() {
        val info = classifyOrigixWindow(widthDp = 392.dp, heightDp = 844.dp)
        assertEquals(OrigixWidthClass.COMPACT, info.widthClass)
        assertFalse(info.isFoldInner)
        assertFalse(info.useNavigationRail)
        assertFalse(info.useTwoPaneLayout)
    }

    @Test
    fun fold6UnfoldedInnerScreenTriggersMediumAnd4To6Split() {
        val info = classifyOrigixWindow(widthDp = 640.dp, heightDp = 720.dp)
        assertEquals(OrigixWidthClass.MEDIUM, info.widthClass)
        assertTrue(info.isFoldInner)
        assertFalse(info.useNavigationRail)
        assertTrue(info.useTwoPaneLayout)
        assertEquals(0.4f, info.twoPaneLeftWeight, 0.001f)
        assertEquals(0.6f, info.twoPaneRightWeight, 0.001f)
    }

    @Test
    fun expandedWidthIsClassifiedCorrectly() {
        val info = classifyOrigixWindow(widthDp = 900.dp, heightDp = 700.dp)
        assertEquals(OrigixWidthClass.EXPANDED, info.widthClass)
        assertTrue(info.isFoldInner)
        assertTrue(info.useNavigationRail)
    }

    @Test
    fun foldablePostureAndHingeBoundsArePreserved() {
        assertEquals(
            OrigixFoldPosture.BOOK,
            classifyOrigixPosture(isHalfOpened = true, orientation = OrigixHingeOrientation.VERTICAL),
        )
        assertEquals(
            OrigixFoldPosture.TABLETOP,
            classifyOrigixPosture(isHalfOpened = true, orientation = OrigixHingeOrientation.HORIZONTAL),
        )
        assertEquals(
            OrigixFoldPosture.FLAT,
            classifyOrigixPosture(isHalfOpened = false, orientation = OrigixHingeOrientation.HORIZONTAL),
        )

        val hinge = OrigixHingeInfo(
            isSeparating = true,
            orientation = OrigixHingeOrientation.HORIZONTAL,
            hingeHeightDp = 24.dp,
        )
        val tabletopInfo = classifyOrigixWindow(
            widthDp = 720.dp,
            heightDp = 640.dp,
            posture = OrigixFoldPosture.TABLETOP,
            hinge = hinge,
        )
        assertEquals(OrigixFoldPosture.TABLETOP, tabletopInfo.posture)
        assertEquals(24.dp, tabletopInfo.hinge.hingeHeightDp)
        assertTrue(tabletopInfo.useTwoPaneLayout)
    }
}
