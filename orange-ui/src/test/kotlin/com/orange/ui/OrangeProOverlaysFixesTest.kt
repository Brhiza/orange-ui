package com.orange.ui

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeStrings
import java.util.Locale
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeProOverlaysFixesTest {

    @Test
    fun snackbarQueueFollowsFifoAndInteroperatesWithShowAndShowSnackbar() = runBlocking {
        val state = OrangeSnackbarHostState()
        val deferred1 = async(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("first", actionLabel = "undo")
        }
        state.show("second")
        val deferred3 = async(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("third")
        }

        assertEquals("first", state.currentData?.message)
        assertEquals(2, state.pendingCount)

        state.performAction()
        assertEquals(OrangeSnackbarResult.ActionPerformed, deferred1.await())
        assertEquals("second", state.currentData?.message)

        state.dismiss()
        assertEquals("third", state.currentData?.message)

        state.dismiss()
        assertEquals(OrangeSnackbarResult.Dismissed, deferred3.await())
        assertNull(state.currentData)
        assertEquals(0, state.pendingCount)
    }

    @Test
    fun snackbarPerformActionIsSafeUnderReentrantShowAndDismiss() = runBlocking {
        val state = OrangeSnackbarHostState()
        var callbackRan = false
        val first = async(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("first", actionLabel = "go") {
                callbackRan = true
                // Calling show() and dismiss() inside onAction must act on the post-first queue state.
                state.show("pushed-from-callback")
                state.dismiss()
            }
        }
        val second = async(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("second")
        }

        state.performAction()
        assertTrue(callbackRan)
        assertEquals(OrangeSnackbarResult.ActionPerformed, first.await())
        // Re-entrant dismiss() dismissed "second", leaving "pushed-from-callback" active cleanly.
        assertEquals(OrangeSnackbarResult.Dismissed, second.await())
        assertEquals("pushed-from-callback", state.currentData?.message)
        assertEquals(0, state.pendingCount)

        state.dismiss()
        assertNull(state.currentData)
    }

    @Test
    fun snackbarCancellationRemovesQueuedAndActiveEntriesCleanly() = runBlocking {
        val state = OrangeSnackbarHostState()
        val activeJob = launch(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("active")
        }
        val queuedJob = launch(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("queued")
        }
        val surviving = async(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("surviving")
        }

        assertEquals("active", state.currentData?.message)
        assertEquals(2, state.pendingCount)

        // Cancel middle queued entry first: active stays, queue shrinks to 1.
        queuedJob.cancelAndJoin()
        assertEquals("active", state.currentData?.message)
        assertEquals(1, state.pendingCount)

        // Cancel active entry: surviving advances immediately without needing dismiss().
        activeJob.cancelAndJoin()
        assertEquals("surviving", state.currentData?.message)
        assertEquals(0, state.pendingCount)

        state.dismiss()
        assertEquals(OrangeSnackbarResult.Dismissed, surviving.await())
        assertNull(state.currentData)
    }

    @Test
    fun snackbarQueueCapDropsOldestAndCompletesDeferredAsDismissed() = runBlocking {
        val state = OrangeSnackbarHostState()
        state.show("head")
        val dropped = async(start = CoroutineStart.UNDISPATCHED) {
            state.showSnackbar("drop-me")
        }
        repeat(OrangeSnackbarHostState.MAX_QUEUE_SIZE) { i ->
            state.show("item-$i")
        }

        assertEquals(OrangeSnackbarHostState.MAX_QUEUE_SIZE, state.pendingCount)
        assertEquals(OrangeSnackbarResult.Dismissed, dropped.await())
        assertEquals("head", state.currentData?.message)

        state.dismiss()
        assertEquals("item-0", state.currentData?.message)
    }

    @Test
    fun clampDateTupleHandlesLeapYearMinMaxAndYearRange() {
        assertEquals(
            Triple(2025, 2, 28),
            clampDateTuple(2025, 2, 29, 2000..2030, minDate = null, maxDate = null),
        )
        assertEquals(
            Triple(2024, 2, 29),
            clampDateTuple(2024, 2, 31, 2000..2030, minDate = null, maxDate = null),
        )
        assertEquals(
            Triple(2026, 3, 15),
            clampDateTuple(
                2026, 1, 1,
                2020..2030,
                minDate = Triple(2026, 3, 15),
                maxDate = Triple(2026, 12, 31),
            ),
        )
        assertEquals(
            Triple(2026, 12, 31),
            clampDateTuple(
                2035, 13, 40,
                2020..2030,
                minDate = Triple(2026, 3, 15),
                maxDate = Triple(2026, 12, 31),
            ),
        )
        assertEquals(
            Triple(2020, 1, 1),
            clampDateTuple(1990, 0, -5, 2020..2030, minDate = null, maxDate = null),
        )
    }

    @Test
    fun dayOfWeekSundayZeroHandlesCenturyAndYearBoundaries() {
        assertEquals(6, dayOfWeekSundayZero(2000, 1, 1)) // Saturday
        assertEquals(4, dayOfWeekSundayZero(2024, 2, 29)) // Thursday
        assertEquals(0, dayOfWeekSundayZero(2026, 2, 1)) // Sunday
        assertEquals(4, dayOfWeekSundayZero(2026, 12, 24)) // Thursday
        assertEquals(5, dayOfWeekSundayZero(2027, 1, 1)) // Friday
    }

    @Test
    fun normalizeCalendarRangeHandlesNullEndpointsAndReversedRange() {
        val d1 = OrangeCalendarDate(2026, 5, 1)
        val d2 = OrangeCalendarDate(2026, 5, 10)
        assertEquals(null to null, normalizeCalendarRange(null, null))
        assertEquals(d1 to null, normalizeCalendarRange(d1, null))
        assertEquals(null to d2, normalizeCalendarRange(null, d2))
        assertEquals(d1 to d1, normalizeCalendarRange(d1, d1))
        assertEquals(d1 to d2, normalizeCalendarRange(d2, d1))
    }

    @Test
    fun colorPickerHsvHandlesNonFiniteExtremeHueAndAlphaClamping() {
        val nanColor = orangeHsvToArgb(Float.NaN, Float.NaN, Float.POSITIVE_INFINITY, Float.NaN)
        assertEquals(0x00000000, nanColor)

        val negativeHue = orangeHsvToArgb(-120f, 1f, 1f, 1f)
        assertEquals(orangeHsvToArgb(240f, 1f, 1f, 1f), negativeHue)

        val wrappedHue = orangeHsvToArgb(720f + 60f, 1f, 1f, 1f)
        assertEquals(orangeHsvToArgb(60f, 1f, 1f, 1f), wrappedHue)

        val alphaClamped = orangeHsvToArgb(0f, 0f, 1f, 2.5f)
        assertEquals(0xFFFFFFFF.toInt(), alphaClamped)

        val grayHsv = orangeRgbToHsv(0xFF808080.toInt())
        assertEquals(0f, grayHsv[1], 1e-4f)
        assertEquals(0xFF808080.toInt(), orangeHsvToArgb(grayHsv[0], grayHsv[1], grayHsv[2], 1f))
    }

    @Test
    fun chartsZeroNegativeRatiosAndRootLocaleFormatting() {
        val ratios = normalizeBarRatios(listOf(-10f, 0f, 25f, 100f))
        assertEquals(listOf(0f, 0f, 0.25f, 1f), ratios)
        assertEquals("0", formatBarValue(Float.NaN))
        assertEquals("0", formatBarValue(Float.NEGATIVE_INFINITY))
        assertEquals("12", formatBarValue(12f))
        assertEquals("12.3", formatBarValue(12.34f))
    }

    @Test
    fun viewerFocusedZoomPanPreservesCentroidAndClampsBounds() {
        // Pure pan at scale 2x
        val panned = computeFocusedZoomPan(
            pan = Offset(0f, 0f),
            panChange = Offset(40f, -30f),
            centroid = Offset(500f, 500f),
            containerWidth = 1000f,
            containerHeight = 1000f,
            currentScale = 2f,
            nextScale = 2f,
        )
        assertEquals(40f, panned.x, 0.01f)
        assertEquals(-30f, panned.y, 0.01f)

        // Zooming into the right side shifts pan left so the touched point stays anchored.
        val rightZoom = computeFocusedZoomPan(
            pan = Offset.Zero,
            panChange = Offset.Zero,
            centroid = Offset(750f, 500f), // +250 from center
            containerWidth = 1000f,
            containerHeight = 1000f,
            currentScale = 1f,
            nextScale = 2f,
        )
        assertEquals(-250f, rightZoom.x, 0.01f)
        assertEquals(0f, rightZoom.y, 0.01f)

        // Zooming back to 1x resets pan to zero.
        assertEquals(
            Offset.Zero,
            computeFocusedZoomPan(
                pan = Offset(-200f, 150f),
                panChange = Offset.Zero,
                centroid = Offset(800f, 200f),
                containerWidth = 1000f,
                containerHeight = 1000f,
                currentScale = 2f,
                nextScale = 1f,
            ),
        )
    }

    @Test
    fun feedbackReadableTextColorEnforcesContrast() {
        val darkBg = Color(0xFF141820)
        val chosen = resolveReadableTextColor(darkBg, preferred = Color(0xFF1E2230), fallback = Color.White)
        assertEquals(Color.White, chosen)

        val lightBg = Color(0xFFF6F7F9)
        val chosenLight = resolveReadableTextColor(lightBg, preferred = Color(0xFFFFE680), fallback = Color(0xFF111111))
        assertEquals(Color(0xFF111111), chosenLight)
    }

    @Test
    fun overlayPrioritySortsPopupAboveDialogAboveDrawerAboveSheetStably() {
        val state = OrangeOverlayHostState()
        val sheet1 = Any()
        val dialog1 = Any()
        val drawer1 = Any()
        val popup1 = Any()
        val sheet2 = Any()
        val critical1 = Any()

        // Insert out of semantic z-order (Dialog before Sheet, Sheet before Drawer, etc.)
        state.upsert(dialog1, {}, MutableTransitionState(true), OrangeOverlayPriority.Dialog) {}
        state.upsert(sheet1, {}, MutableTransitionState(true), OrangeOverlayPriority.Sheet) {}
        state.upsert(critical1, {}, MutableTransitionState(true), OrangeOverlayPriority.Critical) {}
        state.upsert(drawer1, {}, MutableTransitionState(true), OrangeOverlayPriority.Drawer) {}
        state.upsert(sheet2, {}, MutableTransitionState(true), OrangeOverlayPriority.Sheet) {}
        state.upsert(popup1, {}, MutableTransitionState(true), OrangeOverlayPriority.Popup) {}

        val orderedIds = state.sortedEntries().map { it.id }
        assertEquals(
            listOf(sheet1, sheet2, drawer1, dialog1, popup1, critical1),
            orderedIds,
        )

        // Updating an existing entry preserves insertionOrder while updating priority if changed.
        state.upsert(sheet1, {}, MutableTransitionState(true), OrangeOverlayPriority.Dialog) {}
        val reordered = state.sortedEntries().map { it.id }
        assertEquals(
            listOf(sheet2, drawer1, dialog1, sheet1, popup1, critical1),
            reordered,
        )
    }

    @Test
    fun warningTagColorsMeetWcagAaContrastInLightAndDarkModes() {
        fun contrast(a: Color, b: Color): Float {
            val l1 = maxOf(a.luminance(), b.luminance())
            val l2 = minOf(a.luminance(), b.luminance())
            return (l1 + 0.05f) / (l2 + 0.05f)
        }
        val (lightBg, lightFg) = resolveWarningTagColors(isDark = false)
        val (darkBg, darkFg) = resolveWarningTagColors(isDark = true)
        assertTrue("Light Warning contrast must be >= 4.5:1", contrast(lightFg, lightBg) >= 4.5f)
        assertTrue("Dark Warning contrast must be >= 4.5:1", contrast(darkFg, darkBg) >= 4.5f)
    }

    @Test
    fun wheelPickerEffectiveItemHeightEnforcesMinTouchRatio() {
        assertEquals(38.4f, resolveEffectiveWheelItemHeight(24.dp).value, 0.01f)
        assertEquals(38.4f, resolveEffectiveWheelItemHeight(38.4.dp).value, 0.01f)
        assertEquals(48f, resolveEffectiveWheelItemHeight(48.dp).value, 0.01f)
    }

    @Test
    fun englishStringsPresetHasNoChineseLocaleAndFormatsCleanly() {
        val cjk = Regex("[\\u4e00-\\u9fff]")
        assertTrue(OrangeStrings.Chinese.isChineseLocale())
        assertFalse(OrangeStrings.English.isChineseLocale())

        val en = OrangeStrings.English
        val formatted = listOf(
            en.swipeDownToClosePanel,
            en.expandedState,
            en.collapsedState,
            en.generatingReply,
            en.inputPlaceholder,
            en.expandFullText,
            en.getVerificationCode,
            en.noOptions,
            en.notice,
            en.processing,
            en.decimalPoint,
            en.backspace,
            en.indeterminateState,
            en.addTagPlaceholder,
            en.add,
            en.invalidFormat,
            en.invalidInput,
            en.invalidCode,
            en.hour,
            en.minute,
            String.format(Locale.ROOT, en.monthHeaderTemplate, 2026, 12),
            String.format(Locale.ROOT, en.dayAccessibilityTemplate, 2026, 12, 25),
            String.format(Locale.ROOT, en.ratingStarsTemplate, "4.5/5"),
            String.format(Locale.ROOT, en.pageIndicator, 1, 5),
            en.weekdaysShort.joinToString(""),
        )
        formatted.forEach { sample ->
            assertFalse("Unexpected CJK in English string: $sample", cjk.containsMatchIn(sample))
        }
    }
}
