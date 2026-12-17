package com.orange.ui

import androidx.compose.animation.core.MutableTransitionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeNewComponentsTest {

    @Test
    fun calendarMonthCellsRespectLeapYearAndOffsets() {
        // 2024-02 是闰年 29 天，2024-02-01 是星期四 (Sunday=0 -> 4)
        val feb2024 = buildCalendarMonthCells(2024, 2)
        assertEquals(35, feb2024.size)
        assertNull(feb2024[0])
        assertNull(feb2024[3])
        assertEquals(OrangeCalendarDate(2024, 2, 1), feb2024[4])
        assertEquals(OrangeCalendarDate(2024, 2, 29), feb2024[4 + 28])

        // 2026-02 平年 28 天，2026-02-01 是星期日 (offset=0)
        val feb2026 = buildCalendarMonthCells(2026, 2)
        assertEquals(28, feb2026.size)
        assertEquals(OrangeCalendarDate(2026, 2, 1), feb2026.first())
        assertEquals(OrangeCalendarDate(2026, 2, 28), feb2026.last())
    }

    @Test
    fun indexBarSlotClampsBoundariesCleanly() {
        assertEquals(-1, resolveIndexBarSlot(10f, 100f, 0))
        assertEquals(0, resolveIndexBarSlot(-20f, 260f, 26))
        assertEquals(0, resolveIndexBarSlot(5f, 260f, 26))
        assertEquals(25, resolveIndexBarSlot(999f, 260f, 26))
        assertEquals(13, resolveIndexBarSlot(135f, 260f, 26))
    }

    @Test
    fun ratingBarSupportsHalfAndWholeStepsSafely() {
        assertEquals(0f, resolveRatingValue(0f, 200f, 5, allowHalf = true), 0.001f)
        assertEquals(2.5f, resolveRatingValue(100f, 200f, 5, allowHalf = true), 0.001f)
        assertEquals(5.0f, resolveRatingValue(240f, 200f, 5, allowHalf = true), 0.001f)
        assertEquals(3.0f, resolveRatingValue(110f, 200f, 5, allowHalf = false), 0.001f)
    }

    @Test
    fun sparklineNormalizesEdgeCasesGracefully() {
        assertEquals(emptyList<Float>(), normalizeSparklinePoints(emptyList()))
        assertEquals(listOf(0.5f), normalizeSparklinePoints(listOf(42f)))
        assertEquals(listOf(0.5f, 0.5f, 0.5f), normalizeSparklinePoints(listOf(10f, 10f, 10f)))
        val norm = normalizeSparklinePoints(listOf(10f, 20f, 30f))
        assertEquals(0f, norm[0], 0.001f)
        assertEquals(0.5f, norm[1], 0.001f)
        assertEquals(1f, norm[2], 0.001f)
    }
    @Test
    fun anchoredMenuFlipsWithinVerticalInsets() {
        val placement = calculateAnchoredMenuPlacement(
            anchorLeft = 30, anchorTop = 180, anchorRight = 60, anchorBottom = 200,
            menuWidth = 100, menuHeight = 140, windowWidth = 320, windowHeight = 300,
            marginPx = 12, gapPx = 6, topInsetPx = 32, bottomInsetPx = 80,
        )

        assertTrue(placement.flippedAbove)
        assertEquals(44, placement.offset.y)
    }

    @Test
    fun overlayConsumesDismissOnlyWhileItIsVisibleOrEntering() {
        val host = OrangeOverlayHostState()
        val transition = MutableTransitionState(true)
        val id = Any()
        var dismissals = 0
        host.upsert(id, { dismissals++ }, transition) {}
        val entry = host.entries.single()

        entry.requestDismiss()
        transition.targetState = false
        entry.requestDismiss()
        assertEquals(1, dismissals)
        assertTrue(host.hasActiveOverlays)

        transition.targetState = true
        host.upsert(id, { dismissals += 10 }, transition) {}
        entry.requestDismiss()
        assertEquals(11, dismissals)
    }

    @Test
    fun menuItemRetainsLegacyPositionalConstructionAndDestructuring() {
        val onClick: () -> Unit = {}
        val item = OrangeMenuItem("剪切", null, true, null, onClick)
        val (_, _, _, _, action) = item

        assertSame(onClick, action)
        assertTrue(item.enabled)
        assertTrue(item.copy(selected = true).copy(title = "复制").selected)
    }
}
