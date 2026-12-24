package com.orange.preference

import org.junit.Assert.assertEquals
import org.junit.Test

class OrangePreferenceLogicTest {

    @Test
    fun resolvePreferenceOptionLabelHandlesBoundsAndEmptyList() {
        val options = listOf("真实", "自然", "柔和")
        assertEquals("", resolvePreferenceOptionLabel(emptyList(), 0))
        assertEquals("真实", resolvePreferenceOptionLabel(options, -1))
        assertEquals("柔和", resolvePreferenceOptionLabel(options, 3))
        assertEquals("真实", resolvePreferenceOptionLabel(options, 0))
        assertEquals("柔和", resolvePreferenceOptionLabel(options, 2))
        assertEquals("唯一", resolvePreferenceOptionLabel(listOf("唯一"), 5))
    }

    @Test
    fun clampPreferenceOptionIndexHandlesEmptyAndOutOfBounds() {
        assertEquals(-1, clampPreferenceOptionIndex(optionCount = 0, selectedIndex = 0))
        assertEquals(-1, clampPreferenceOptionIndex(optionCount = -3, selectedIndex = 2))
        assertEquals(0, clampPreferenceOptionIndex(optionCount = 3, selectedIndex = -2))
        assertEquals(1, clampPreferenceOptionIndex(optionCount = 3, selectedIndex = 1))
        assertEquals(2, clampPreferenceOptionIndex(optionCount = 3, selectedIndex = 99))
    }
}
