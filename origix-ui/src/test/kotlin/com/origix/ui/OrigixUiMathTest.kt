package com.origix.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class OrigixUiMathTest {

    @Test
    fun daysInMonthHandlesLeapYearsAndMonthLengths() {
        assertEquals(31, origixDaysInMonth(2025, 1))
        assertEquals(28, origixDaysInMonth(2025, 2))
        assertEquals(29, origixDaysInMonth(2024, 2))
        assertEquals(29, origixDaysInMonth(2000, 2))
        assertEquals(28, origixDaysInMonth(1900, 2))
        assertEquals(30, origixDaysInMonth(2025, 4))
        assertEquals(31, origixDaysInMonth(2025, 12))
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
}
