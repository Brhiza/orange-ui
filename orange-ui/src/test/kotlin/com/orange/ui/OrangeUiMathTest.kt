package com.orange.ui

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeUiMathTest {

    @Test
    fun daysInMonthHandlesLeapYearsAndMonthLengths() {
        assertEquals(31, orangeDaysInMonth(2025, 1))
        assertEquals(28, orangeDaysInMonth(2025, 2))
        assertEquals(29, orangeDaysInMonth(2024, 2))
        assertEquals(29, orangeDaysInMonth(2000, 2))
        assertEquals(28, orangeDaysInMonth(1900, 2))
        assertEquals(30, orangeDaysInMonth(2025, 4))
        assertEquals(31, orangeDaysInMonth(2025, 12))
    }

    @Test
    fun anchoredMenuOffsetFlipsAboveAndClampsEdges() {
        val windowW = 1080
        val windowH = 2400
        val margin = 24
        val gap = 12

        // 1. 常规场景：锚点靠上，菜单在下方展开
        val normal = calculateAnchoredMenuOffset(
            anchorLeft = 100,
            anchorTop = 300,
            anchorRight = 300,
            anchorBottom = 380,
            menuWidth = 360,
            menuHeight = 420,
            windowWidth = windowW,
            windowHeight = windowH,
            marginPx = margin,
            gapPx = gap,
            preferEndAlignment = false,
        )
        assertEquals(100, normal.x)
        assertEquals(392, normal.y)

        // 2. 底部溢出场景：锚点贴近底边，自动上翻到锚点上方
        val flipped = calculateAnchoredMenuOffset(
            anchorLeft = 700,
            anchorTop = 2150,
            anchorRight = 1040,
            anchorBottom = 2240,
            menuWidth = 360,
            menuHeight = 420,
            windowWidth = windowW,
            windowHeight = windowH,
            marginPx = margin,
            gapPx = gap,
            preferEndAlignment = true,
        )
        assertEquals(1040 - 360, flipped.x)
        assertEquals(2150 - 12 - 420, flipped.y)

        // 3. 右侧边缘溢出：左对齐时仍保证不越出右边界
        val clampedRight = calculateAnchoredMenuOffset(
            anchorLeft = 900,
            anchorTop = 300,
            anchorRight = 1060,
            anchorBottom = 380,
            menuWidth = 360,
            menuHeight = 300,
            windowWidth = windowW,
            windowHeight = windowH,
            marginPx = margin,
            gapPx = gap,
            preferEndAlignment = false,
        )
        assertEquals(windowW - 360 - margin, clampedRight.x)
    }

    @Test
    fun anchoredMenuPlacementComputesQuadrantTransformOrigin() {
        val topRightMenu = calculateAnchoredMenuPlacement(
            anchorLeft = 940,
            anchorTop = 80,
            anchorRight = 1040,
            anchorBottom = 160,
            menuWidth = 360,
            menuHeight = 400,
            windowWidth = 1080,
            windowHeight = 2400,
            marginPx = 24,
            gapPx = 12,
            preferEndAlignment = true,
        )
        assertFalse(topRightMenu.flippedAbove)
        assertTrue(topRightMenu.transformOrigin.pivotFractionX > 0.7f)
        assertEquals(0f, topRightMenu.transformOrigin.pivotFractionY, 0.01f)

        val bottomRightFlipped = calculateAnchoredMenuPlacement(
            anchorLeft = 920,
            anchorTop = 2160,
            anchorRight = 1040,
            anchorBottom = 2240,
            menuWidth = 360,
            menuHeight = 400,
            windowWidth = 1080,
            windowHeight = 2400,
            marginPx = 24,
            gapPx = 12,
            preferEndAlignment = true,
        )
        assertTrue(bottomRightFlipped.flippedAbove)
        assertTrue(bottomRightFlipped.transformOrigin.pivotFractionX > 0.7f)
        assertEquals(1f, bottomRightFlipped.transformOrigin.pivotFractionY, 0.01f)
    }

    @Test
    fun avatarStepperOtpAndImageViewerMathWorkCleanly() {
        assertEquals("NA", resolveAvatarMonogram("nas"))
        assertEquals("AL", resolveAvatarMonogram("alice"))
        assertEquals("AB", resolveAvatarMonogram("Alice Bob"))
        assertEquals("小明", resolveAvatarMonogram("张小明"))
        assertEquals("张三", resolveAvatarMonogram("Dr. 张三"))
        assertEquals("ÉM", resolveAvatarMonogram("Élodie Martin"))
        assertEquals("?", resolveAvatarMonogram("   "))

        assertEquals(10, stepOrangeValue(9, +1, 1..10))
        assertEquals(10, stepOrangeValue(10, +1, 1..10))
        assertEquals(1, stepOrangeValue(2, -5, 1..10))

        assertEquals("123456", sanitizeOtpInput("12a34b5678", length = 6))
        assertEquals("AB90", sanitizeOtpInput("A B 9 0 1", length = 4, digitsOnly = false))

        assertEquals(Offset.Zero, clampViewerPan(Offset(50f, 50f), 1000f, 2000f, zoom = 1f))
        val zoomed = clampViewerPan(Offset(999f, -1500f), 1000f, 2000f, zoom = 2f)
        assertEquals(500f, zoomed.x, 0.01f)
        assertEquals(-1000f, zoomed.y, 0.01f)
    }

    @Test
    fun avatarHashEmojiMonogramAndCodePointTruncationAreSafe() {
        // hashCode == Int.MIN_VALUE previously crashed abs()
        val minHashColor = resolveAvatarColor("polygenelubricants")
        assertTrue(minHashColor.alpha > 0f)
        assertEquals("😀", resolveAvatarMonogram("😀"))
        assertEquals("AL", resolveAvatarMonogram("😀 Alice"))
        assertEquals("AB", resolveAvatarMonogram("Alice\t  Bob"))
        assertEquals("A😀", "A😀B".takeCodePoints(2))
        assertEquals("", "😀".takeCodePoints(0))
        assertEquals(31, orangeDaysInMonth(2025, 0))
        assertEquals(31, orangeDaysInMonth(2025, 13))
    }

    @Test
    fun colorPickerHsvRoundTripWheelCenterRatingAndStepperOverflow() {
        val samples = listOf(0xFFFF0000.toInt(), 0xFF00FF00.toInt(), 0xFF0000FF.toInt(), 0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0x800F77FF.toInt())
        samples.forEach { argb ->
            val hsv = orangeRgbToHsv(argb)
            val a = ((argb ushr 24) and 0xFF) / 255f
            val rebuilt = orangeHsvToArgb(hsv[0], hsv[1], hsv[2], a)
            assertEquals("RGB round-trip failed for 0x${argb.toUInt().toString(16)}", argb, rebuilt)
        }
        assertEquals(orangeHsvToArgb(0f, 1f, 1f), orangeHsvToArgb(360f, 1f, 1f))

        val (normStart, normEnd) = normalizeCalendarRange(
            OrangeCalendarDate(2026, 12, 20),
            OrangeCalendarDate(2026, 12, 10),
        )
        assertEquals(OrangeCalendarDate(2026, 12, 10), normStart)
        assertEquals(OrangeCalendarDate(2026, 12, 20), normEnd)
        val mondayCells = buildCalendarMonthCells(2026, 12, firstDayOfWeekMonday = true, fixedSixRows = true)
        assertEquals(42, mondayCells.size)
        val clampedCells = buildCalendarMonthCells(2026, 13, firstDayOfWeekMonday = false, fixedSixRows = false)
        assertEquals(31, clampedCells.count { it != null })

        assertEquals(0, resolveWheelCenterIndex(0, 10, 40f, 10))
        assertEquals(1, resolveWheelCenterIndex(0, 25, 40f, 10))
        assertEquals(9, resolveWheelCenterIndex(9, 30, 40f, 10))
        assertEquals(Int.MAX_VALUE, stepOrangeValue(Int.MAX_VALUE, +1, 0..Int.MAX_VALUE))
        assertEquals(1f, resolveRatingValue(10f, 100f, maxStars = 5, allowHalf = false), 1e-4f)
        assertEquals(2f, resolveRatingValue(22f, 100f, maxStars = 5, allowHalf = false), 1e-4f)
    }
}
