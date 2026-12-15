package com.origix.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.origix.core.theme.OrigixTexturedTier

/**
 * 单层 Mask 混合参数。
 */
@Immutable
data class OrigixGlassMask(
    val color: Color,
    val opacity: Float,
)

/**
 * 液态玻璃材质完整数值规格（对齐 Fold6 OriginOS 7 `BlurMaterial` 与 `InnerStrokeLight`）。
 */
@Immutable
data class OrigixGlassSpec(
    val level: OrigixGlassLevel,
    val tier: OrigixTexturedTier,
    val isDark: Boolean,
    val blurRadiusNormalized: Float,
    val blurRadiusDp: Float,
    val refractionRangeDp: Float,
    val refractionIntensity: Float,
    val saturationBoost: Float,
    val mask1: OrigixGlassMask,
    val mask2: OrigixGlassMask,
    val mask3: OrigixGlassMask,
    val innerLightIntensity: Float,
    val innerLightStrokeWidthPx: Float,
    val contrastThresholdL1: Float,
    val contrastThresholdL2: Float,
)

/**
 * 根据 [OrigixGlassLevel]、[OrigixTexturedTier] 与深浅色状态解析 Fold6 实测参数。
 */
object OrigixGlassSpecs {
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

    private val table: Map<Triple<OrigixGlassLevel, OrigixTexturedTier, Boolean>, RawPreset> = mapOf(
        // L0
        Triple(OrigixGlassLevel.L0, OrigixTexturedTier.REAL, false) to RawPreset(0.005f, 0f, 32f, 50f, 0xFFFFFFFF, 0.07f, 0xFF262626, 0.12f, 0xFFFFFFFF, 0f, 0.64f),
        Triple(OrigixGlassLevel.L0, OrigixTexturedTier.NATURAL, false) to RawPreset(0.040f, 0f, 48f, 50f, 0xFFFFFFFF, 0.10f, 0xFF262626, 0.12f, 0xFFFFFFFF, 0f, 0.32f),
        Triple(OrigixGlassLevel.L0, OrigixTexturedTier.REAL, true) to RawPreset(0.005f, 20f, 32f, 50f, 0xFF000000, 0.16f, 0xFFBFBFBF, 0.08f, 0xFFFFFFFF, 0f, 0.64f),
        Triple(OrigixGlassLevel.L0, OrigixTexturedTier.NATURAL, true) to RawPreset(0.040f, 20f, 32f, 50f, 0xFF000000, 0.30f, 0xFFBFBFBF, 0.08f, 0xFFFFFFFF, 0f, 0.64f),
        // L1 (Toolbar / Search / BottomNav / FAB)
        Triple(OrigixGlassLevel.L1, OrigixTexturedTier.REAL, false) to RawPreset(0.058f, 32f, 32f, 120f, 0xFFE6E6E6, 0.32f, 0xFF262626, 0.12f, 0xFFFFFFFF, 0f, 0.60f),
        Triple(OrigixGlassLevel.L1, OrigixTexturedTier.NATURAL, false) to RawPreset(0.074f, 32f, 32f, 120f, 0xFFE6E6E6, 0.32f, 0xFF262626, 0.12f, 0xFFFFFFFF, 0f, 0.60f),
        Triple(OrigixGlassLevel.L1, OrigixTexturedTier.REAL, true) to RawPreset(0.058f, 32f, 32f, 120f, 0xFF000000, 0.48f, 0xFFBFBFBF, 0.20f, 0xFFFFFFFF, 0f, 0.98f),
        Triple(OrigixGlassLevel.L1, OrigixTexturedTier.NATURAL, true) to RawPreset(0.074f, 32f, 32f, 120f, 0xFF000000, 0.48f, 0xFFBFBFBF, 0.20f, 0xFFFFFFFF, 0f, 0.98f),
        // L2 (Panels)
        Triple(OrigixGlassLevel.L2, OrigixTexturedTier.REAL, false) to RawPreset(0.110f, 20f, 56f, 160f, 0xFFF2F2F2, 0.16f, 0xFF262626, 0.16f, 0xFFFFFFFF, 0f, 0.48f),
        Triple(OrigixGlassLevel.L2, OrigixTexturedTier.NATURAL, false) to RawPreset(0.210f, 20f, 48f, 170f, 0xFFF2F2F2, 0.18f, 0xFF262626, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        Triple(OrigixGlassLevel.L2, OrigixTexturedTier.REAL, true) to RawPreset(0.110f, 20f, 56f, 160f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.40f, 0xFFFFFFFF, 0f, 0.48f),
        Triple(OrigixGlassLevel.L2, OrigixTexturedTier.NATURAL, true) to RawPreset(0.210f, 20f, 48f, 170f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        // L3 (Dark-tinted Overlay)
        Triple(OrigixGlassLevel.L3, OrigixTexturedTier.REAL, false) to RawPreset(0.150f, 0f, 60f, 100f, 0xFF2A2A2A, 0.20f, 0xFF262626, 0.32f, 0xFF000000, 0.10f, 0.56f),
        Triple(OrigixGlassLevel.L3, OrigixTexturedTier.NATURAL, false) to RawPreset(0.250f, 30f, 47f, 142f, 0xFFF2F2F2, 0.18f, 0xFF262626, 0.30f, 0xFFFFFFFF, 0.30f, 0.24f),
        Triple(OrigixGlassLevel.L3, OrigixTexturedTier.REAL, true) to RawPreset(0.150f, 0f, 60f, 120f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.50f, 0xFFFFFFFF, 0f, 0.40f),
        Triple(OrigixGlassLevel.L3, OrigixTexturedTier.NATURAL, true) to RawPreset(0.250f, 30f, 47f, 142f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        // L4 (Dialogs / Sheets / Menus)
        Triple(OrigixGlassLevel.L4, OrigixTexturedTier.REAL, false) to RawPreset(0.110f, 35f, 90f, 200f, 0xFFF2F2F2, 0.60f, 0xFF262626, 0.32f, 0xFFFFFFFF, 0.30f, 0.30f),
        Triple(OrigixGlassLevel.L4, OrigixTexturedTier.NATURAL, false) to RawPreset(0.170f, 35f, 60f, 170f, 0xFFF2F2F2, 0.60f, 0xFF262626, 0.32f, 0xFFFFFFFF, 0.30f, 0.40f),
        Triple(OrigixGlassLevel.L4, OrigixTexturedTier.REAL, true) to RawPreset(0.110f, 35f, 90f, 200f, 0xFFCCCCCC, 0.30f, 0xFF000000, 0.70f, 0xFFFFFFFF, 0.30f, 0.30f),
        Triple(OrigixGlassLevel.L4, OrigixTexturedTier.NATURAL, true) to RawPreset(0.170f, 35f, 60f, 170f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.64f, 0xFFFFFFFF, 0.30f, 0.40f),
        // L5 (Compact Floating)
        Triple(OrigixGlassLevel.L5, OrigixTexturedTier.REAL, false) to RawPreset(0.110f, 32f, 30f, 160f, 0xFFF2F2F2, 0.16f, 0xFF262626, 0.16f, 0xFFFFFFFF, 0f, 0.48f),
        Triple(OrigixGlassLevel.L5, OrigixTexturedTier.NATURAL, false) to RawPreset(0.150f, 32f, 48f, 170f, 0xFFF2F2F2, 0.18f, 0xFF262626, 0.40f, 0xFFFFFFFF, 0f, 0.24f),
        Triple(OrigixGlassLevel.L5, OrigixTexturedTier.REAL, true) to RawPreset(0.110f, 32f, 30f, 160f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.45f, 0xFFFFFFFF, 0f, 0.40f),
        Triple(OrigixGlassLevel.L5, OrigixTexturedTier.NATURAL, true) to RawPreset(0.150f, 32f, 48f, 170f, 0xFFCCCCCC, 0.10f, 0xFF000000, 0.45f, 0xFFFFFFFF, 0f, 0.24f),
    )

    fun resolve(
        level: OrigixGlassLevel,
        tier: OrigixTexturedTier,
        isDark: Boolean,
    ): OrigixGlassSpec {
        if (tier == OrigixTexturedTier.OFF) {
            val baseColor = if (isDark) Color(0xFF242426) else Color(0xFFF7F7FA)
            return OrigixGlassSpec(
                level = level,
                tier = tier,
                isDark = isDark,
                blurRadiusNormalized = 0f,
                blurRadiusDp = 0f,
                refractionRangeDp = 0f,
                refractionIntensity = 0f,
                saturationBoost = 0f,
                mask1 = OrigixGlassMask(baseColor, 0.94f),
                mask2 = OrigixGlassMask(Color.Transparent, 0f),
                mask3 = OrigixGlassMask(Color.Transparent, 0f),
                innerLightIntensity = 0.08f,
                innerLightStrokeWidthPx = 2f,
                contrastThresholdL1 = if (isDark) 43f else 221f,
                contrastThresholdL2 = if (isDark) 242f else 0f,
            )
        }

        if (tier == OrigixTexturedTier.SOFT) {
            val blurNorm = when (level) {
                OrigixGlassLevel.L0 -> 0.25f
                OrigixGlassLevel.L1 -> 0.38f
                OrigixGlassLevel.L2 -> 0.45f
                OrigixGlassLevel.L3 -> 0.55f
                OrigixGlassLevel.L4 -> 0.305f
                OrigixGlassLevel.L5 -> 0.40f
            }
            val mask1Color = if (isDark) Color(0xFF1D1D1D) else Color(0xFFF5F5F7)
            val mask1Alpha = if (level == OrigixGlassLevel.L4) 0.80f else 0.68f
            val mask2Color = if (isDark) Color(0xFF000000) else Color(0xFFFFFFFF)
            return OrigixGlassSpec(
                level = level,
                tier = tier,
                isDark = isDark,
                blurRadiusNormalized = blurNorm,
                blurRadiusDp = (blurNorm * MAX_BLUR_DP).coerceIn(8f, 36f),
                refractionRangeDp = 0f,
                refractionIntensity = 0f,
                saturationBoost = if (isDark) 15f else 35f,
                mask1 = OrigixGlassMask(mask1Color, mask1Alpha),
                mask2 = OrigixGlassMask(mask2Color, if (isDark) 0.20f else 0.14f),
                mask3 = OrigixGlassMask(Color.Transparent, 0f),
                innerLightIntensity = if (isDark) 0.16f else 0.28f,
                innerLightStrokeWidthPx = 3f,
                contrastThresholdL1 = if (isDark) 43f else 221f,
                contrastThresholdL2 = if (isDark) 242f else 0f,
            )
        }

        val raw = table[Triple(level, tier, isDark)]
            ?: table.getValue(Triple(OrigixGlassLevel.L1, OrigixTexturedTier.NATURAL, isDark))

        return OrigixGlassSpec(
            level = level,
            tier = tier,
            isDark = isDark,
            blurRadiusNormalized = raw.blurNorm,
            blurRadiusDp = (raw.blurNorm * MAX_BLUR_DP + 6f).coerceIn(6f, 32f),
            refractionRangeDp = raw.refractRangeDp,
            refractionIntensity = raw.refractIntensity,
            saturationBoost = raw.sat,
            mask1 = OrigixGlassMask(Color(raw.m1Color), raw.m1Alpha),
            mask2 = OrigixGlassMask(Color(raw.m2Color), raw.m2Alpha),
            mask3 = OrigixGlassMask(Color(raw.m3Color), raw.m3Alpha),
            innerLightIntensity = raw.lightIntensity,
            innerLightStrokeWidthPx = 4f,
            contrastThresholdL1 = if (isDark) 43f else 221f,
            contrastThresholdL2 = if (isDark) 242f else 0f,
        )
    }
}
