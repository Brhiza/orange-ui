package com.orange.core.theme

import android.content.Context
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * 内置主题强调色预设（保留 OriginOS 7 默认蓝，并支持多套品牌色与 Android 12+ 系统动态取色）。
 */
@Immutable
enum class OrangeColorSeedPreset(
    val displayName: String,
    val seedColor: Color?,
) {
    OriginBlue("OriginOS 蓝", null),
    Tangerine("橘子橙", Color(0xFFFF6A1A)),
    Crimson("绯红", Color(0xFFE53955)),
    Emerald("翠绿", Color(0xFF10A86B)),
    Amber("琥珀", Color(0xFFE68A00)),
    Dynamic("动态取色", null),
}

/**
 * 基于任意种子色 [seedColor] 生成兼容 OriginOS 7 视觉规范的明暗色板。
 * - 自动在 HSL 空间规范主色亮度与饱和度，确保在浅底/纯黑 OLED 底面清晰易读；
 * - 按 WCAG 相对亮度自动决定 [OrangeColorScheme.onPrimary] 为深黑或纯白；
 * - [tintSurfaces] 为 true 时给页面/悬浮底面叠加极淡的主色氛围，默认 false 保持原生中性灰与纯黑 OLED。
 */
fun orangeColorSchemeFromSeed(
    seedColor: Color,
    darkTheme: Boolean,
    tintSurfaces: Boolean = false,
): OrangeColorScheme {
    val base = if (darkTheme) darkOrangeColorScheme() else lightOrangeColorScheme()
    val roughPrimary = normalizePrimaryForMode(seedColor, base.cardSurface, darkTheme)
    val tintedPageBg = if (tintSurfaces && !darkTheme) {
        lerp(base.pageBackground, roughPrimary, 0.03f)
    } else {
        base.pageBackground
    }
    val tintedCardSurface = if (tintSurfaces && darkTheme) {
        lerp(base.cardSurface, roughPrimary, 0.04f)
    } else {
        base.cardSurface
    }
    val tintedBannerSurface = if (tintSurfaces) {
        lerp(base.bannerSurface, roughPrimary, if (darkTheme) 0.06f else 0.04f)
    } else {
        base.bannerSurface
    }

    val primary = normalizePrimaryForMode(seedColor, tintedCardSurface, darkTheme)
    val onPrimary = accessibleOnColor(primary)
    val actionLink = shiftHueAndClamp(primary, hueDelta = 10f, surface = tintedCardSurface, darkTheme = darkTheme)
    val infoBase = if (darkTheme) Color(0xFF4797FF) else Color(0xFF0066EE)
    val info = ensureWcagContrast(
        color = infoBase,
        surface = tintedCardSurface,
        darkTheme = darkTheme,
        minSurfaceContrast = if (darkTheme) 3.0f else 4.5f,
        minOnColorContrast = 4.5f,
        preferWhite = true,
    )
    val onInfo = accessibleOnColor(info)

    return base.copy(
        pageBackground = tintedPageBg,
        cardSurface = tintedCardSurface,
        bannerSurface = tintedBannerSurface,
        primary = primary,
        primarySoft = primary.copy(alpha = if (darkTheme) 0.18f else 0.12f),
        onPrimary = onPrimary,
        actionLink = actionLink,
        info = info,
        onInfo = onInfo,
        switchTrackOn = primary.copy(alpha = if (darkTheme) 0.30f else 0.20f),
        switchRingOn = primary,
        sliderActive = primary,
        focusRing = primary,
    )
}

internal fun resolveSystemAccentColorInt(
    context: Context,
    darkTheme: Boolean,
): Int? {
    if (Build.VERSION.SDK_INT < 31) return null
    return runCatching {
        val resId = if (darkTheme) {
            android.R.color.system_accent1_300
        } else {
            android.R.color.system_accent1_600
        }
        context.getColor(resId)
    }.getOrNull()
}

/**
 * 读取系统动态强调色（Android 12+ `system_accent1`），低版本或读取失败时回退为 OriginOS 7 默认色板。
 */
fun dynamicOrangeColorScheme(
    context: Context,
    darkTheme: Boolean,
    tintSurfaces: Boolean = false,
    fallbackSeed: Color = if (darkTheme) Color(0xFF1C6FE6) else Color(0xFF0066EE),
): OrangeColorScheme {
    val resolvedSeed = resolveSystemAccentColorInt(context, darkTheme)?.let(::Color) ?: fallbackSeed
    return orangeColorSchemeFromSeed(
        seedColor = resolvedSeed,
        darkTheme = darkTheme,
        tintSurfaces = tintSurfaces,
    )
}

private fun normalizePrimaryForMode(
    seedColor: Color,
    surface: Color,
    darkTheme: Boolean,
): Color {
    val hsl = colorToHsl(seedColor)
    val seedLum = seedColor.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    // Prefer crisp white text on saturated brand colors (aligned with orange-ui-web v0.4.0);
    // only bright yellow/pastel cyan seeds switch to dark ink when remaining bright on dark surfaces.
    val preferWhite = seedLum <= 0.45f
    val saturation = if (hsl[1] < 0.08f) hsl[1] else max(hsl[1], 0.55f)
    val initialLightness = if (darkTheme) {
        if (preferWhite) hsl[2].coerceIn(0.32f, 0.54f) else hsl[2].coerceIn(0.45f, 0.72f)
    } else {
        hsl[2].coerceIn(0.32f, 0.50f)
    }
    return ensureHslWcagContrast(
        hue = hsl[0],
        saturation = saturation,
        initialLightness = initialLightness,
        surface = surface,
        darkTheme = darkTheme,
        minSurfaceContrast = if (darkTheme) 3.0f else 4.5f,
        minOnColorContrast = 4.5f,
        preferWhite = preferWhite,
    )
}

private fun shiftHueAndClamp(
    primary: Color,
    hueDelta: Float,
    surface: Color,
    darkTheme: Boolean,
): Color {
    val hsl = colorToHsl(primary)
    val hue = ((hsl[0] + hueDelta) % 360f + 360f) % 360f
    val saturation = if (hsl[1] < 0.08f) hsl[1] else hsl[1].coerceIn(0.45f, 0.85f)
    val initialLightness = if (darkTheme) hsl[2].coerceIn(0.56f, 0.76f) else hsl[2].coerceIn(0.30f, 0.50f)
    return ensureHslWcagContrast(
        hue = hue,
        saturation = saturation,
        initialLightness = initialLightness,
        surface = surface,
        darkTheme = darkTheme,
        minSurfaceContrast = 4.5f,
        minOnColorContrast = 1.0f,
        preferWhite = false,
    )
}

private fun ensureWcagContrast(
    color: Color,
    surface: Color,
    darkTheme: Boolean,
    minSurfaceContrast: Float,
    minOnColorContrast: Float = 4.5f,
    preferWhite: Boolean = false,
): Color {
    val hsl = colorToHsl(color)
    return ensureHslWcagContrast(
        hue = hsl[0],
        saturation = hsl[1],
        initialLightness = hsl[2],
        surface = surface,
        darkTheme = darkTheme,
        minSurfaceContrast = minSurfaceContrast,
        minOnColorContrast = minOnColorContrast,
        preferWhite = preferWhite,
    )
}

private fun ensureHslWcagContrast(
    hue: Float,
    saturation: Float,
    initialLightness: Float,
    surface: Color,
    darkTheme: Boolean,
    minSurfaceContrast: Float,
    minOnColorContrast: Float,
    preferWhite: Boolean,
): Color {
    fun matches(candidate: Color, requireWhite: Boolean): Boolean {
        val on = accessibleOnColor(candidate)
        if (requireWhite && on != Color.White) return false
        return contrastBetween(candidate, surface) >= minSurfaceContrast &&
            contrastBetween(candidate, on) >= minOnColorContrast
    }

    val initial = hslToColor(hue, saturation, initialLightness)
    if (matches(initial, requireWhite = preferWhite)) {
        return initial
    }

    fun findClosestLightness(requireWhite: Boolean): Color? {
        var best: Color? = null
        var bestDist = Float.POSITIVE_INFINITY
        // Dense scan guarantees finding the closest feasible band when dark-mode white-ink window is narrow.
        for (step in 1..199) {
            val l = step / 200f
            val candidate = hslToColor(hue, saturation, l)
            if (matches(candidate, requireWhite)) {
                val dist = abs(l - initialLightness)
                if (dist < bestDist) {
                    bestDist = dist
                    best = candidate
                }
            }
        }
        return best
    }

    if (preferWhite) {
        findClosestLightness(requireWhite = true)?.let { return it }
    }
    findClosestLightness(requireWhite = false)?.let { return it }
    return hslToColor(hue, saturation, if (darkTheme) 0.85f else 0.25f)
}

private fun contrastBetween(a: Color, b: Color): Float {
    val la = a.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    val lb = b.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

private fun colorToHsl(color: Color): FloatArray {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC
    val l = (maxC + minC) * 0.5f
    val s = if (delta == 0f) 0f else delta / (1f - abs(2f * l - 1f)).coerceAtLeast(1e-5f)
    val h = when {
        delta == 0f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * ((b - r) / delta + 2f)
        else -> 60f * ((r - g) / delta + 4f)
    }
    return floatArrayOf((h + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

private fun hslToColor(hue: Float, saturation: Float, lightness: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c * 0.5f
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}

private fun accessibleOnColor(background: Color): Color {
    val bgLum = background.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    // Only genuinely bright colors (yellow, bright gold, pastel cyan) switch to dark ink;
    // keep crisp pure white on standard saturated brand colors (blue, orange, red, green, amber, purple).
    return if (bgLum > 0.45f) Color(0xFF0A0A0A) else Color.White
}
