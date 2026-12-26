package com.orange.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeShapes
import com.orange.core.theme.darkOrangeColorScheme
import com.orange.core.theme.lightOrangeColorScheme
import com.orange.core.theme.orangeAccessibleOnColor
import com.orange.core.theme.orangeColorSchemeFromSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeShapesAndTokensTest {

    @Test
    fun colorSchemesExposeHairlineAndSoftSemantics() {
        val light = lightOrangeColorScheme()
        val dark = darkOrangeColorScheme()

        assertTrue("light hairline alpha should be <= 0.14", light.hairline.alpha in 0.05f..0.14f)
        assertTrue("dark hairline alpha should be <= 0.16", dark.hairline.alpha in 0.05f..0.16f)
        assertTrue(light.primarySoft.alpha in 0.08f..0.2f)
        assertTrue(light.successSoft.alpha in 0.08f..0.2f)
        assertTrue(light.warningSoft.alpha in 0.08f..0.2f)
        assertTrue(light.destructiveSoft.alpha in 0.08f..0.2f)

        val seededDark = orangeColorSchemeFromSeed(Color(0xFF8368AB), darkTheme = true)
        assertEquals(0.18f, seededDark.primarySoft.alpha, 0.01f)
    }

    @Test
    fun accessibleOnColorSwitchesToDarkInkForLightBackgrounds() {
        val darkInk = Color(0xFF1A1522)
        assertEquals(darkInk, orangeAccessibleOnColor(Color(0xFFA68CE0), darkInk = darkInk))
        assertEquals(darkInk, orangeAccessibleOnColor(Color(0xFFFFEE58), darkInk = darkInk))
        assertEquals(Color.White, orangeAccessibleOnColor(Color(0xFF5D3FD3), darkInk = darkInk))
        assertEquals(Color.White, orangeAccessibleOnColor(Color(0xFF0066EE), darkInk = darkInk))
    }

    @Test
    fun shapePresetsPreserveDefaultAndProvideSoftRoundedFamily() {
        assertEquals(22.dp, OrangeShapes.Default.button)
        assertEquals(14.dp, OrangeShapes.Default.input)
        assertNull(OrangeShapes.Default.segmented)
        assertEquals(12.dp, OrangeShapes.Default.card)

        assertEquals(12.dp, OrangeShapes.SoftRounded.button)
        assertEquals(12.dp, OrangeShapes.SoftRounded.input)
        assertEquals(12.dp, OrangeShapes.SoftRounded.segmented)
        assertEquals(16.dp, OrangeShapes.SoftRounded.card)
    }
}
