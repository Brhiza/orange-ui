package com.orange.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.orange.core.theme.OrangeTexturedTier

/**
 * 单层 Mask 混合参数。
 */
@Immutable
data class OrangeGlassMask(
    val color: Color,
    val opacity: Float,
)

/**
 * 液态玻璃材质完整数值规格（对齐 Fold6 OriginOS 7 `BlurMaterial` 与 `InnerStrokeLight`）。
 */
@Immutable
data class OrangeGlassSpec(
    val level: OrangeGlassLevel,
    val tier: OrangeTexturedTier,
    val isDark: Boolean,
    val blurRadiusNormalized: Float,
    val blurRadiusDp: Float,
    val refractionRangeDp: Float,
    val refractionIntensity: Float,
    val saturationBoost: Float,
    val mask1: OrangeGlassMask,
    val mask2: OrangeGlassMask,
    val mask3: OrangeGlassMask,
    val innerLightIntensity: Float,
    val innerLightStrokeWidthPx: Float,
    val contrastThresholdL1: Float,
    val contrastThresholdL2: Float,
)

/**
 * 根据 [OrangeGlassLevel]、[OrangeTexturedTier] 与深浅色状态解析 Fold6 实测参数。
 */
object OrangeGlassSpecs {
    private const val MAX_BLUR_DP = 48f

    private data class RawPreset(
        val blurNorm: Float,
        val sat: Float,
        val refractRangeDp: Float,
        val refractIntensity: Float,
        val m1Color: Long,
        val m1Alpha: Float,
        val m2Color: Long,
        val m2Alpha: Float,
        val m3Color: Long,
        val m3Alpha: Float,
        val lightIntensity: Float,
    )

    private val table: Map<Triple<OrangeGlassLevel, OrangeTexturedTier, Boolean>, RawPreset> = mapOf(
        // L0
        Triple(OrangeGlassLevel.L0, OrangeTexturedTier.REAL, false) to RawPreset(0.005f, 0f, 32f, 50f, 0xFFFFFFFF, 0.07f, 0xFF262626, 0.12f, 0xFFFFFFFF, 0f, 0.64f),
        Triple(OrangeGlassLevel.L0, OrangeTexturedTier.NATURAL, false) to RawPreset(0.040f, 0f, 48f, 50f, 0xFFFFFFFF, 0.10f, 0xFF262626, 0.12f, 0xFFFFFFFF, 0f, 0.32f),
        Triple(OrangeGlassLevel.L0, OrangeTexturedTier.REAL, true) to RawPreset(0.005f, 20f, 32f, 50f, 0xFF000000, 0.16f, 0xFFBFBFBF, 0.08f, 0xFFFFFFFF, 0f, 0.64f),
        Triple(OrangeGlassLevel.L0, OrangeTexturedTier.NATURAL, true) to RawPreset(0.040f, 20f, 32f, 50f, 0xFF000000, 0.30f, 0xFFBFBFBF, 0.08f, 0xFFFFFFFF, 0f, 0.64f),
        // L1 (Toolbar / Search / BottomNav / FAB)
        Triple(OrangeGlassLevel.L1, OrangeTexturedTier.REAL, false) to RawPreset(0.058f, 24f, 28f, 96f, 0xFFFBFBFC, 0.72f, 0xFF000000, 0.02f, 0xFFFFFFFF, 0.06f, 0.42f),
        Triple(OrangeGlassLevel.L1, OrangeTexturedTier.NATURAL, false) to RawPreset(0.088f, 24f, 28f, 96f, 0xFFFBFBFC, 0.78f, 0xFF000000, 0.02f, 0xFFFFFFFF, 0.06f, 0.42f),
        Triple(OrangeGlassLevel.L1, OrangeTexturedTier.REAL, true) to RawPreset(0.058f, 20f, 28f, 96f, 0xFF18181C, 0.74f, 0xFFFFFFFF, 0.05f, 0xFFFFFFFF, 0f, 0.34f),
        Triple(OrangeGlassLevel.L1, OrangeTexturedTier.NATURAL, true) to RawPreset(0.088f, 20f, 28f, 96f, 0xFF18181C, 0.78f, 0xFFFFFFFF, 0.05f, 0xFFFFFFFF, 0f, 0.34f),
        // L2 (Panels)
        Triple(OrangeGlassLevel.L2, OrangeTexturedTier.REAL, false) to RawPreset(0.110f, 20f, 56f, 160f, 0xFFF2F2F2, 0.16f, 0xFF262626, 0.16f, 0xFFFFFFFF, 0f, 0.48f),
        Triple(OrangeGlassLevel.L2, OrangeTexturedTier.NATURAL, false) to RawPreset(0.210f, 20f, 48f, 170f, 0xFFF2F2F2, 0.18f, 0xFF262626, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        Triple(OrangeGlassLevel.L2, OrangeTexturedTier.REAL, true) to RawPreset(0.110f, 20f, 56f, 160f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.40f, 0xFFFFFFFF, 0f, 0.48f),
        Triple(OrangeGlassLevel.L2, OrangeTexturedTier.NATURAL, true) to RawPreset(0.210f, 20f, 48f, 170f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        // L3 (Dark-tinted Overlay)
        Triple(OrangeGlassLevel.L3, OrangeTexturedTier.REAL, false) to RawPreset(0.150f, 18f, 52f, 100f, 0xFFF2F2F5, 0.26f, 0xFFFFFFFF, 0.18f, 0xFFFFFFFF, 0.10f, 0.48f),
        Triple(OrangeGlassLevel.L3, OrangeTexturedTier.NATURAL, false) to RawPreset(0.250f, 24f, 47f, 142f, 0xFFF2F2F5, 0.30f, 0xFFFFFFFF, 0.22f, 0xFFFFFFFF, 0.16f, 0.30f),
        Triple(OrangeGlassLevel.L3, OrangeTexturedTier.REAL, true) to RawPreset(0.150f, 0f, 60f, 120f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.50f, 0xFFFFFFFF, 0f, 0.40f),
        Triple(OrangeGlassLevel.L3, OrangeTexturedTier.NATURAL, true) to RawPreset(0.250f, 30f, 47f, 142f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        // L4 (Dialogs / Sheets / Menus): 高半径柔和磨砂，严格满足 REAL < NATURAL < SOFT 单调递进
        Triple(OrangeGlassLevel.L4, OrangeTexturedTier.REAL, false) to RawPreset(0.460f, 8f, 18f, 24f, 0xFFFAFBFD, 0.95f, 0xFFFFFFFF, 0.06f, 0xFFFFFFFF, 0.04f, 0.26f),
        Triple(OrangeGlassLevel.L4, OrangeTexturedTier.NATURAL, false) to RawPreset(0.560f, 8f, 22f, 28f, 0xFFFAFBFD, 0.97f, 0xFFFFFFFF, 0.06f, 0xFFFFFFFF, 0.04f, 0.28f),
        Triple(OrangeGlassLevel.L4, OrangeTexturedTier.REAL, true) to RawPreset(0.460f, 10f, 18f, 24f, 0xFF1B1C21, 0.95f, 0xFF000000, 0.14f, 0xFFFFFFFF, 0.04f, 0.24f),
        Triple(OrangeGlassLevel.L4, OrangeTexturedTier.NATURAL, true) to RawPreset(0.560f, 10f, 22f, 28f, 0xFF1B1C21, 0.97f, 0xFF000000, 0.14f, 0xFFFFFFFF, 0.04f, 0.26f),
        // L5 (Compact Floating)
        Triple(OrangeGlassLevel.L5, OrangeTexturedTier.REAL, false) to RawPreset(0.110f, 32f, 30f, 160f, 0xFFF2F2F2, 0.16f, 0xFF262626, 0.16f, 0xFFFFFFFF, 0f, 0.48f),
        Triple(OrangeGlassLevel.L5, OrangeTexturedTier.NATURAL, false) to RawPreset(0.150f, 32f, 48f, 170f, 0xFFF2F2F2, 0.18f, 0xFF262626, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        Triple(OrangeGlassLevel.L5, OrangeTexturedTier.REAL, true) to RawPreset(0.110f, 32f, 30f, 160f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.45f, 0xFFFFFFFF, 0f, 0.40f),
        Triple(OrangeGlassLevel.L5, OrangeTexturedTier.NATURAL, true) to RawPreset(0.150f, 32f, 48f, 170f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.45f, 0xFFFFFFFF, 0f, 0.24f),
    )

    fun resolve(
        level: OrangeGlassLevel,
        tier: OrangeTexturedTier,
        isDark: Boolean,
    ): OrangeGlassSpec {
        if (tier == OrangeTexturedTier.OFF) {
            val baseColor = if (isDark) Color(0xFF242426) else Color(0xFFF7F7FA)
            return OrangeGlassSpec(
                level = level,
                tier = tier,
                isDark = isDark,
                blurRadiusNormalized = 0f,
                blurRadiusDp = 0f,
                refractionRangeDp = 0f,
                refractionIntensity = 0f,
                saturationBoost = 0f,
                mask1 = OrangeGlassMask(baseColor, 0.94f),
                mask2 = OrangeGlassMask(Color.Transparent, 0f),
                mask3 = OrangeGlassMask(Color.Transparent, 0f),
                innerLightIntensity = 0.08f,
                innerLightStrokeWidthPx = 2f,
                contrastThresholdL1 = if (isDark) 43f else 221f,
                contrastThresholdL2 = if (isDark) 242f else 0f,
            )
        }

        if (tier == OrangeTexturedTier.SOFT) {
            val blurNorm = when (level) {
                OrangeGlassLevel.L0 -> 0.25f
                OrangeGlassLevel.L1 -> 0.38f
                OrangeGlassLevel.L2 -> 0.45f
                OrangeGlassLevel.L3 -> 0.55f
                OrangeGlassLevel.L4 -> 0.75f
                OrangeGlassLevel.L5 -> 0.40f
            }
            val mask1Color = if (isDark) Color(0xFF141416) else Color(0xFFF6F6F9)
            val mask1Alpha = if (level == OrangeGlassLevel.L4) 0.92f else 0.62f
            val mask2Color = if (isDark) Color(0xFF000000) else Color(0xFFFFFFFF)
            return OrangeGlassSpec(
                level = level,
                tier = tier,
                isDark = isDark,
                blurRadiusNormalized = blurNorm,
                blurRadiusDp = (blurNorm * MAX_BLUR_DP).coerceIn(8f, 44f),
                refractionRangeDp = 0f,
                refractionIntensity = 0f,
                saturationBoost = if (isDark) 15f else 35f,
                mask1 = OrangeGlassMask(mask1Color, mask1Alpha),
                mask2 = OrangeGlassMask(mask2Color, if (isDark) 0.14f else 0.10f),
                mask3 = OrangeGlassMask(Color.Transparent, 0f),
                innerLightIntensity = if (isDark) 0.16f else 0.28f,
                innerLightStrokeWidthPx = 3f,
                contrastThresholdL1 = if (isDark) 43f else 221f,
                contrastThresholdL2 = if (isDark) 242f else 0f,
            )
        }

        val raw = table[Triple(level, tier, isDark)]
            ?: table.getValue(Triple(OrangeGlassLevel.L1, OrangeTexturedTier.NATURAL, isDark))

        return OrangeGlassSpec(
            level = level,
            tier = tier,
            isDark = isDark,
            blurRadiusNormalized = raw.blurNorm,
            blurRadiusDp = (raw.blurNorm * MAX_BLUR_DP + 6f).coerceIn(6f, 44f),
            refractionRangeDp = raw.refractRangeDp,
            refractionIntensity = raw.refractIntensity,
            saturationBoost = raw.sat,
            mask1 = OrangeGlassMask(Color(raw.m1Color), raw.m1Alpha),
            mask2 = OrangeGlassMask(Color(raw.m2Color), raw.m2Alpha),
            mask3 = OrangeGlassMask(Color(raw.m3Color), raw.m3Alpha),
            innerLightIntensity = raw.lightIntensity,
            innerLightStrokeWidthPx = 4f,
            contrastThresholdL1 = if (isDark) 43f else 221f,
            contrastThresholdL2 = if (isDark) 242f else 0f,
        )
    }
}
