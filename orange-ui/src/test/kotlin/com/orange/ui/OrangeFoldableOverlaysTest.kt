package com.orange.ui

import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.classifyOrangeWindow
import org.junit.Assert.assertEquals
import org.junit.Test

class OrangeFoldableOverlaysTest {

    private val phonePortrait = classifyOrangeWindow(widthDp = 412.dp, heightDp = 915.dp)
    private val phoneLandscape = classifyOrangeWindow(widthDp = 915.dp, heightDp = 412.dp)
    private val foldableInner = classifyOrangeWindow(widthDp = 800.dp, heightDp = 760.dp)
    private val tabletLandscape = classifyOrangeWindow(widthDp = 1280.dp, heightDp = 800.dp)

    @Test
    fun resolveAdaptiveSheetPresentationAutoAcrossFormFactors() {
        assertEquals(
            OrangeAdaptiveSheetPresentation.BottomSheet,
            resolveAdaptiveSheetPresentation(phonePortrait, OrangeAdaptiveSheetPresentation.Auto),
        )
        assertEquals(
            OrangeAdaptiveSheetPresentation.BottomSheet,
            resolveAdaptiveSheetPresentation(phoneLandscape, OrangeAdaptiveSheetPresentation.Auto),
        )
        assertEquals(
            OrangeAdaptiveSheetPresentation.SideSheet,
            resolveAdaptiveSheetPresentation(foldableInner, OrangeAdaptiveSheetPresentation.Auto),
        )
        assertEquals(
            OrangeAdaptiveSheetPresentation.SideSheet,
            resolveAdaptiveSheetPresentation(tabletLandscape, OrangeAdaptiveSheetPresentation.Auto),
        )
    }

    @Test
    fun resolveAdaptiveSheetPresentationRespectsPreferBottomSheetOnFoldable() {
        assertEquals(
            OrangeAdaptiveSheetPresentation.BottomSheet,
            resolveAdaptiveSheetPresentation(
                windowInfo = foldableInner,
                presentation = OrangeAdaptiveSheetPresentation.Auto,
                preferBottomSheetOnFoldable = true,
            ),
        )
        assertEquals(
            OrangeAdaptiveSheetPresentation.SideSheet,
            resolveAdaptiveSheetPresentation(
                windowInfo = tabletLandscape,
                presentation = OrangeAdaptiveSheetPresentation.Auto,
                preferBottomSheetOnFoldable = true,
            ),
        )
        assertEquals(
            OrangeAdaptiveSheetPresentation.BottomSheet,
            resolveAdaptiveSheetPresentation(
                windowInfo = phonePortrait,
                presentation = OrangeAdaptiveSheetPresentation.Auto,
                preferBottomSheetOnFoldable = true,
            ),
        )
        assertEquals(
            OrangeAdaptiveSheetPresentation.BottomSheet,
            resolveAdaptiveSheetPresentation(
                windowInfo = phoneLandscape,
                presentation = OrangeAdaptiveSheetPresentation.Auto,
                preferBottomSheetOnFoldable = true,
            ),
        )
    }

    @Test
    fun resolveAdaptiveSheetPresentationRespectsExplicitOverrides() {
        val windows = listOf(phonePortrait, phoneLandscape, foldableInner, tabletLandscape)
        windows.forEach { window ->
            assertEquals(
                OrangeAdaptiveSheetPresentation.BottomSheet,
                resolveAdaptiveSheetPresentation(window, OrangeAdaptiveSheetPresentation.BottomSheet),
            )
            assertEquals(
                OrangeAdaptiveSheetPresentation.SideSheet,
                resolveAdaptiveSheetPresentation(window, OrangeAdaptiveSheetPresentation.SideSheet),
            )
            assertEquals(
                OrangeAdaptiveSheetPresentation.SideSheet,
                resolveAdaptiveSheetPresentation(
                    windowInfo = window,
                    presentation = OrangeAdaptiveSheetPresentation.SideSheet,
                    preferBottomSheetOnFoldable = true,
                ),
            )
        }
    }

    @Test
    fun clampPopupXForVerticalHingeIsNoOpOnFlatScreenOrDisjointHinge() {
        // Flat / non-occluding screen: original x untouched.
        assertEquals(
            320,
            clampPopupXForVerticalHinge(
                x = 320,
                anchorCenterX = 360f,
                menuWidth = 220,
                windowWidth = 800,
                marginPx = 12,
                hingeLeftPx = 390,
                hingeRightPx = 410,
                hasOccludingVerticalHinge = false,
            ),
        )
        // Hinge lies completely outside the container: original x untouched.
        assertEquals(
            260,
            clampPopupXForVerticalHinge(
                x = 260,
                anchorCenterX = 300f,
                menuWidth = 200,
                windowWidth = 500,
                marginPx = 12,
                hingeLeftPx = 600,
                hingeRightPx = 620,
                hasOccludingVerticalHinge = true,
            ),
        )
    }

    @Test
    fun clampPopupXForVerticalHingeKeepsMenuInsideAnchorHalfScreen() {
        // Anchor on left half: menu extending across hinge [390, 410] clamps left of (390 - 12).
        assertEquals(
            158,
            clampPopupXForVerticalHinge(
                x = 260,
                anchorCenterX = 340f,
                menuWidth = 220,
                windowWidth = 800,
                marginPx = 12,
                hingeLeftPx = 390,
                hingeRightPx = 410,
                hasOccludingVerticalHinge = true,
            ),
        )
        // Anchor on left half with left inset pushes past outer edge safely.
        assertEquals(
            32,
            clampPopupXForVerticalHinge(
                x = 0,
                anchorCenterX = 60f,
                menuWidth = 180,
                windowWidth = 800,
                marginPx = 12,
                hingeLeftPx = 390,
                hingeRightPx = 410,
                hasOccludingVerticalHinge = true,
                leftInsetPx = 20,
            ),
        )
        // Anchor on right half: menu crossing hinge [390, 410] clamps right of (410 + 12).
        assertEquals(
            422,
            clampPopupXForVerticalHinge(
                x = 340,
                anchorCenterX = 460f,
                menuWidth = 220,
                windowWidth = 800,
                marginPx = 12,
                hingeLeftPx = 390,
                hingeRightPx = 410,
                hasOccludingVerticalHinge = true,
            ),
        )
        // Anchor on right half respects right inset.
        assertEquals(
            548,
            clampPopupXForVerticalHinge(
                x = 700,
                anchorCenterX = 760f,
                menuWidth = 220,
                windowWidth = 800,
                marginPx = 12,
                hingeLeftPx = 390,
                hingeRightPx = 410,
                hasOccludingVerticalHinge = true,
                rightInsetPx = 20,
            ),
        )
    }

    @Test
    fun clampPopupXForVerticalHingeHandlesNarrowHalfFallbackAndNarrowPopup() {
        // Popup wider than half-screen safe width falls back to original x.
        assertEquals(
            180,
            clampPopupXForVerticalHinge(
                x = 180,
                anchorCenterX = 200f,
                menuWidth = 380,
                windowWidth = 800,
                marginPx = 12,
                hingeLeftPx = 390,
                hingeRightPx = 410,
                hasOccludingVerticalHinge = true,
            ),
        )
        // Narrow popup still fits cleanly inside a tighter half-screen.
        assertEquals(
            68,
            clampPopupXForVerticalHinge(
                x = 120,
                anchorCenterX = 160f,
                menuWidth = 160,
                windowWidth = 500,
                marginPx = 12,
                hingeLeftPx = 240,
                hingeRightPx = 260,
                hasOccludingVerticalHinge = true,
            ),
        )
    }
}
