package com.orange.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.orange.core.theme.OrangeColorScheme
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
    fun baseSchemesMeetWcagContrastRequirements() {
        val light = lightOrangeColorScheme()
        assertTrue("light primary/onPrimary", contrastRatio(light.primary, light.onPrimary) >= 4.5f)
        assertTrue("light primary/card", contrastRatio(light.primary, light.cardSurface) >= 4.5f)
        assertTrue("light primary/page", contrastRatio(light.primary, light.pageBackground) >= 4.5f)
        assertTrue("light actionLink/card", contrastRatio(light.actionLink, light.cardSurface) >= 4.5f)
        assertTrue("light destructive/onDestructive", contrastRatio(light.destructive, light.onDestructive) >= 4.5f)
        assertTrue("light success/onSuccess", contrastRatio(light.success, light.onSuccess) >= 4.5f)
        assertTrue("light warning/onWarning", contrastRatio(light.warning, light.onWarning) >= 4.5f)
        assertTrue("light info/onInfo", contrastRatio(light.info, light.onInfo) >= 4.5f)
        assertTrue("light badge/white", contrastRatio(light.badge, Color.White) >= 4.5f)
        assertTrue(
            "light textSecondary/card",
            contrastRatio(light.textSecondary.compositeOver(light.cardSurface), light.cardSurface) >= 4.5f,
        )
        assertTrue(
            "light textTertiary/card",
            contrastRatio(light.textTertiary.compositeOver(light.cardSurface), light.cardSurface) >= 4.5f,
        )

        val dark = darkOrangeColorScheme()
        assertEquals(Color.White, dark.onPrimary)
        assertEquals(Color.White, dark.onDestructive)
        assertTrue("dark primary/onPrimary", contrastRatio(dark.primary, dark.onPrimary) >= 4.5f)
        assertTrue("dark destructive/onDestructive", contrastRatio(dark.destructive, dark.onDestructive) >= 4.5f)
        assertTrue("dark actionLink/card", contrastRatio(dark.actionLink, dark.cardSurface) >= 4.5f)
        assertTrue("dark success/onSuccess", contrastRatio(dark.success, dark.onSuccess) >= 4.5f)
        assertTrue("dark warning/onWarning", contrastRatio(dark.warning, dark.onWarning) >= 4.5f)
        assertTrue("dark info/onInfo", contrastRatio(dark.info, dark.onInfo) >= 4.5f)
        assertTrue("dark badge/white", contrastRatio(dark.badge, Color.White) >= 4.5f)
        assertEquals(dark.textHint, dark.textDisabled)
        assertEquals(Color(0xFF0066EE), light.primary)
        assertEquals(Color(0xFF1C6FE6), dark.primary)

        // 深色分段栏选中滑块亮度必须高于轨道且具备可读对比度（修复对比度偏低）
        val darkTrackOnCard = dark.segmentedTrack.compositeOver(dark.cardSurface)
        assertTrue(
            "dark segmentedPill should be brighter than track",
            dark.segmentedPill.luminance() > darkTrackOnCard.luminance(),
        )
        assertTrue(
            "dark segmentedPill/track contrast >= 2.2: ${contrastRatio(dark.segmentedPill, darkTrackOnCard)}",
            contrastRatio(dark.segmentedPill, darkTrackOnCard) >= 2.2f,
        )
        assertTrue(
            "dark textPrimary/segmentedPill contrast >= 4.5: ${contrastRatio(dark.textPrimary.compositeOver(dark.segmentedPill), dark.segmentedPill)}",
            contrastRatio(dark.textPrimary.compositeOver(dark.segmentedPill), dark.segmentedPill) >= 4.5f,
        )

        // 深色 OLED 表面层级严格递增（防止弹出底板/Toast 比卡片更暗）
        assertTrue("page < card", dark.pageBackground.luminance() < dark.cardSurface.luminance())
        assertTrue("card < sheet", dark.cardSurface.luminance() < dark.sheetSurface.luminance())
        assertTrue("sheet < bottomNav", dark.sheetSurface.luminance() < dark.bottomNavSurface.luminance())
        assertTrue("bottomNav < dialog", dark.bottomNavSurface.luminance() < dark.dialogSurface.luminance())
        assertTrue("dialog < toast", dark.dialogSurface.luminance() < dark.toastSurface.luminance())
        assertTrue("toast < floating", dark.toastSurface.luminance() < dark.floatingSurface.luminance())

        // 深色激活导航胶囊上的蓝字/图标满足 WCAG AA >= 4.5:1
        val pillOnBottomNav = dark.navSelectionPill.compositeOver(dark.bottomNavSurface)
        val pillOnPage = dark.navSelectionPill.compositeOver(dark.pageBackground)
        val pillOnCard = dark.navSelectionPill.compositeOver(dark.cardSurface)
        assertTrue(
            "dark actionLink on pill/bottomNav < 4.5: ${contrastRatio(dark.actionLink, pillOnBottomNav)}",
            contrastRatio(dark.actionLink, pillOnBottomNav) >= 4.5f,
        )
        assertTrue(
            "dark actionLink on pill/page < 4.5: ${contrastRatio(dark.actionLink, pillOnPage)}",
            contrastRatio(dark.actionLink, pillOnPage) >= 4.5f,
        )
        assertTrue(
            "dark actionLink on pill/card < 4.5: ${contrastRatio(dark.actionLink, pillOnCard)}",
            contrastRatio(dark.actionLink, pillOnCard) >= 4.5f,
        )

        val customDefault = OrangeColorScheme(
            pageBackground = dark.pageBackground,
            cardSurface = dark.cardSurface,
            cardPressed = dark.cardPressed,
            sheetSurface = dark.sheetSurface,
            dialogSurface = dark.dialogSurface,
            floatingSurface = dark.floatingSurface,
            bottomNavSurface = dark.bottomNavSurface,
            inputSurface = dark.inputSurface,
            divider = dark.divider,
            primary = dark.primary,
            onPrimary = dark.onPrimary,
            actionLink = dark.actionLink,
            destructive = dark.destructive,
            badge = dark.badge,
            textPrimary = dark.textPrimary,
            textToolbar = dark.textToolbar,
            textSecondary = dark.textSecondary,
            textTertiary = dark.textTertiary,
            textHint = dark.textHint,
            buttonGrayFill = dark.buttonGrayFill,
            buttonGrayText = dark.buttonGrayText,
            switchTrackOff = dark.switchTrackOff,
            switchTrackOn = dark.switchTrackOn,
            switchRingOff = dark.switchRingOff,
            switchRingOn = dark.switchRingOn,
            switchThumb = dark.switchThumb,
            sliderTrack = dark.sliderTrack,
            sliderActive = dark.sliderActive,
            sliderThumb = dark.sliderThumb,
            checkboxFrame = dark.checkboxFrame,
            navSelectionPill = dark.navSelectionPill,
            navNormalText = dark.navNormalText,
            scrim = dark.scrim,
        )
        assertEquals(dark.textDisabled, customDefault.textDisabled)
    }

    @Test
    fun seedColorGeneratesAccessibleOnPrimaryAndTrackColors() {
        val brightYellow = Color(0xFFFFEE33)
        val lightYellowScheme = orangeColorSchemeFromSeed(brightYellow, darkTheme = false)
        assertTrue(contrastRatio(lightYellowScheme.primary, lightYellowScheme.onPrimary) >= 4.5f)
        assertTrue(contrastRatio(lightYellowScheme.primary, lightYellowScheme.cardSurface) >= 4.5f)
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
    fun allSeedsAndPresetsGuaranteeWcagContrastInLightAndDark() {
        val seeds = buildList {
            addAll(OrangeColorSeedPreset.entries.filter { it.seedColor != null }.map { it.name to it.seedColor!! })
            add("Yellow" to Color(0xFFFFEE33))
            add("Purple" to Color(0xFF6750A4))
            add("OriginBlueLight" to Color(0xFF0066EE))
            add("OriginBlueDark" to Color(0xFF1C6FE6))
        }
        seeds.forEach { (name, seed) ->
            listOf(false, true).forEach { dark ->
                val scheme = orangeColorSchemeFromSeed(seed, darkTheme = dark)
                val minCardContrast = if (dark) 3.0f else 4.5f
                assertEquals(scheme.primary, scheme.focusRing)
                assertTrue(
                    "$name (dark=$dark) primary/onPrimary < 4.5: ${contrastRatio(scheme.primary, scheme.onPrimary)}",
                    contrastRatio(scheme.primary, scheme.onPrimary) >= 4.5f,
                )
                assertTrue(
                    "$name (dark=$dark) primary/cardSurface < $minCardContrast: ${contrastRatio(scheme.primary, scheme.cardSurface)}",
                    contrastRatio(scheme.primary, scheme.cardSurface) >= minCardContrast,
                )
                assertTrue(
                    "$name (dark=$dark) actionLink/cardSurface < 4.5: ${contrastRatio(scheme.actionLink, scheme.cardSurface)}",
                    contrastRatio(scheme.actionLink, scheme.cardSurface) >= 4.5f,
                )
                assertTrue(
                    "$name (dark=$dark) info/onInfo < 4.5: ${contrastRatio(scheme.info, scheme.onInfo)}",
                    contrastRatio(scheme.info, scheme.onInfo) >= 4.5f,
                )
                assertTrue(
                    "$name (dark=$dark) info/cardSurface < $minCardContrast: ${contrastRatio(scheme.info, scheme.cardSurface)}",
                    contrastRatio(scheme.info, scheme.cardSurface) >= minCardContrast,
                )
            }
        }
        // Saturated brand seeds keep crisp white ink in both light and dark modes (orange-ui-web v0.4.0 parity).
        listOf(
            OrangeColorSeedPreset.Tangerine.seedColor!!,
            OrangeColorSeedPreset.Crimson.seedColor!!,
            OrangeColorSeedPreset.Emerald.seedColor!!,
            OrangeColorSeedPreset.Amber.seedColor!!,
            Color(0xFF6750A4),
            Color(0xFF0066EE),
            Color(0xFF1C6FE6),
        ).forEach { seed ->
            assertEquals(Color.White, orangeColorSchemeFromSeed(seed, darkTheme = false).onPrimary)
            assertEquals(Color.White, orangeColorSchemeFromSeed(seed, darkTheme = true).onPrimary)
        }
        // Genuinely bright yellow keeps dark ink in dark mode.
        assertEquals(Color(0xFF0A0A0A), orangeColorSchemeFromSeed(Color(0xFFFFEE33), darkTheme = true).onPrimary)
    }
}
