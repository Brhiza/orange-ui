package com.origix.core

import androidx.compose.ui.graphics.Color
import com.origix.core.theme.lightOrigixColorScheme
import com.origix.core.theme.origixColorSchemeFromSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrigixDynamicColorTest {

    @Test
    fun seedColorGeneratesAccessibleOnPrimaryAndTrackColors() {
        val brightYellow = Color(0xFFFFEE33)
        val lightYellowScheme = origixColorSchemeFromSeed(brightYellow, darkTheme = false)
        assertEquals(Color(0xFF0A0A0A), lightYellowScheme.onPrimary)
        assertEquals(lightYellowScheme.primary, lightYellowScheme.sliderActive)
        assertEquals(lightYellowScheme.primary, lightYellowScheme.switchRingOn)
        assertEquals(0.20f, lightYellowScheme.switchTrackOn.alpha, 0.01f)

        val deepNavy = Color(0xFF0D2B8C)
        val lightNavyScheme = origixColorSchemeFromSeed(deepNavy, darkTheme = false)
        assertEquals(Color.White, lightNavyScheme.onPrimary)

        val darkEmeraldScheme = origixColorSchemeFromSeed(Color(0xFF10A86B), darkTheme = true)
        assertEquals(0.30f, darkEmeraldScheme.switchTrackOn.alpha, 0.01f)
    }

    @Test
    fun tintSurfacesSubtlyAdjustsBackgroundWithoutBreakingDefaults() {
        val emerald = Color(0xFF10A86B)
        val neutral = origixColorSchemeFromSeed(emerald, darkTheme = false, tintSurfaces = false)
        val tinted = origixColorSchemeFromSeed(emerald, darkTheme = false, tintSurfaces = true)
        val baseLight = lightOrigixColorScheme()

        assertEquals(baseLight.pageBackground, neutral.pageBackground)
        assertNotEquals(baseLight.pageBackground, tinted.pageBackground)
        assertTrue(tinted.pageBackground.green >= baseLight.pageBackground.green - 0.02f)
    }
}
