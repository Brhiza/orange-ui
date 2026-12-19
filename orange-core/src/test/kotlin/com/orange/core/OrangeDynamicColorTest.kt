package com.orange.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.orange.core.theme.OrangeColorSeedPreset
import com.orange.core.theme.darkOrangeColorScheme
import com.orange.core.theme.lightOrangeColorScheme
import com.orange.core.theme.orangeColorSchemeFromSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private fun contrastRatio(a: Color, b: Color): Float {
    val l1 = maxOf(a.luminance(), b.luminance())
    val l2 = minOf(a.luminance(), b.luminance())
    return (l1 + 0.05f) / (l2 + 0.05f)
}

class OrangeDynamicColorTest {

    @Test
    fun seedColorGeneratesAccessibleOnPrimaryAndTrackColors() {
        val brightYellow = Color(0xFFFFEE33)
        val lightYellowScheme = orangeColorSchemeFromSeed(brightYellow, darkTheme = false)
        assertEquals(Color(0xFF0A0A0A), lightYellowScheme.onPrimary)
        assertEquals(lightYellowScheme.primary, lightYellowScheme.sliderActive)
        assertEquals(lightYellowScheme.primary, lightYellowScheme.switchRingOn)
        assertEquals(0.20f, lightYellowScheme.switchTrackOn.alpha, 0.01f)

        val deepNavy = Color(0xFF0D2B8C)
        val lightNavyScheme = orangeColorSchemeFromSeed(deepNavy, darkTheme = false)
        assertEquals(Color.White, lightNavyScheme.onPrimary)

        val darkEmeraldScheme = orangeColorSchemeFromSeed(Color(0xFF10A86B), darkTheme = true)
        assertEquals(0.30f, darkEmeraldScheme.switchTrackOn.alpha, 0.01f)
    }

    @Test
    fun tintSurfacesSubtlyAdjustsBackgroundWithoutBreakingDefaults() {
        val emerald = Color(0xFF10A86B)
        val neutral = orangeColorSchemeFromSeed(emerald, darkTheme = false, tintSurfaces = false)
        val tinted = orangeColorSchemeFromSeed(emerald, darkTheme = false, tintSurfaces = true)
        val baseLight = lightOrangeColorScheme()

        assertEquals(baseLight.pageBackground, neutral.pageBackground)
        assertNotEquals(baseLight.pageBackground, tinted.pageBackground)
        assertTrue(tinted.pageBackground.green >= baseLight.pageBackground.green - 0.02f)
    }

    @Test
    fun allSeedPresetsProduceAccessibleContrastAndFocusRing() {
        val presets = OrangeColorSeedPreset.entries.filter { it.seedColor != null }
        assertTrue(presets.isNotEmpty())
        presets.forEach { preset ->
            listOf(false, true).forEach { dark ->
                val scheme = orangeColorSchemeFromSeed(preset.seedColor!!, darkTheme = dark)
                assertEquals(scheme.primary, scheme.focusRing)
                val actual = contrastRatio(scheme.primary, scheme.onPrimary)
                val vsWhite = contrastRatio(scheme.primary, Color.White)
                val vsDark = contrastRatio(scheme.primary, Color(0xFF0A0A0A))
                assertTrue(
                    "Preset ${preset.name} (dark=$dark) chose suboptimal onPrimary: $actual vs max(${maxOf(vsWhite, vsDark)})",
                    actual >= maxOf(vsWhite, vsDark) - 0.05f && actual >= 3.0f,
                )
            }
        }

        val light = lightOrangeColorScheme()
        val dark = darkOrangeColorScheme()
        assertTrue(contrastRatio(light.warning, light.onWarning) >= 4.5f)
        assertTrue(contrastRatio(dark.warning, dark.onWarning) >= 4.5f)
    }
}
