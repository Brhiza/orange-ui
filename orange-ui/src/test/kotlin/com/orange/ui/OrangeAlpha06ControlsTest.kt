package com.orange.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class OrangeAlpha06ControlsTest {

    @Test
    fun buttonSizeEnumDefinesStandardLadder() {
        assertEquals(32.dp, OrangeButtonSize.Small.minHeight)
        assertEquals(40.dp, OrangeButtonSize.Medium.minHeight)
        assertEquals(46.dp, OrangeButtonSize.Large.minHeight)
    }

    @Test
    fun chipStyleAndFieldSurfaceEnumsExposeExpectedVariants() {
        assertEquals(listOf(OrangeChipStyle.Tonal, OrangeChipStyle.Surface, OrangeChipStyle.Outlined), OrangeChipStyle.entries)
        assertEquals(listOf(OrangeFieldSurface.Recessed, OrangeFieldSurface.Elevated), OrangeFieldSurface.entries)
    }
}
