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
    }
}
