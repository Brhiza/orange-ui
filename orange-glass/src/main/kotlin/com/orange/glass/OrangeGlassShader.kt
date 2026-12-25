package com.orange.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import com.orange.core.theme.OrangeTexturedTier
import kotlin.math.abs

/**
 * OriginOS 7 液态玻璃 clean-room AGSL 着色器。
 * 结合 Rounded-Rect SDF 边缘法线折射、色散微偏移、饱和度增强、三层 Mask 融合、
 * 局部亮度对比度保护与双光源顶部/底部高光内描边。
 */
@RequiresApi(33)
internal object OrangeGlassShader {

    internal const val AGSL_SOURCE = """
        uniform shader content;
        uniform float2 resolution;
        uniform float4 cornerRadii;
        uniform float refractionRange;
        uniform float refractionIntensity;
        uniform float4 mask1;
        uniform float4 mask2;
        uniform float4 mask3;
        uniform float saturation;
        uniform float innerLightIntensity;
        uniform float innerLightStrokePx;
        uniform float isDark;
        uniform float intensity;
        uniform float2 pointerPos;
        uniform float pointerGlow;

        float sdRoundBox(float2 p, float2 b, float4 r) {
            r.xy = (p.x > 0.0) ? r.xy : r.zw;
            r.x  = (p.y > 0.0) ? r.y  : r.x;
            float2 q = abs(p) - b + float2(r.x);
            return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
        }

        half3 adjustSaturation(half3 rgb, float satBoost) {
            half luma = dot(rgb, half3(0.2126, 0.7152, 0.0722));
            half factor = half(1.0 + satBoost * 0.01);
            return clamp(mix(half3(luma), rgb, factor), half3(0.0), half3(1.0));
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = max(resolution * 0.5, float2(1.0));
            float maxR = min(halfSize.x, halfSize.y);
            float4 clampedR = clamp(cornerRadii, float4(0.0), float4(maxR));
            float2 p = fragCoord - halfSize;

            float d = sdRoundBox(p, halfSize, clampedR);
            float distInside = -d;

            // 1. 边缘光学折射（仅在梯度有效时弯折采样坐标，避免小型组件中心 normalize(0) 产生 NaN/45° 伪影）
            float2 sampleCoord = fragCoord;
            float dispersion = 0.0;
            if (refractionRange > 0.5 && refractionIntensity > 0.5 && distInside > 0.0 && distInside < refractionRange) {
                float eps = 1.5;
                float gx = sdRoundBox(p + float2(eps, 0.0), halfSize, clampedR) -
                           sdRoundBox(p - float2(eps, 0.0), halfSize, clampedR);
                float gy = sdRoundBox(p + float2(0.0, eps), halfSize, clampedR) -
                           sdRoundBox(p - float2(0.0, eps), halfSize, clampedR);
                float2 grad = float2(gx, gy);
                float gradLen = length(grad);
                if (gradLen > 1e-4) {
                    float2 normal = grad / gradLen;
                    float t = 1.0 - clamp(distInside / refractionRange, 0.0, 1.0);
                    float bend = (t * t) * (refractionIntensity * 0.16);
                    sampleCoord = fragCoord - normal * bend;
                    dispersion = t * (refractionIntensity * 0.008);
                }
            }

            float2 minUv = float2(0.5);
            float2 maxUv = max(resolution - float2(0.5), minUv);
            half4 base = content.eval(clamp(sampleCoord, minUv, maxUv));
            if (dispersion > 0.05) {
                half rSample = content.eval(clamp(sampleCoord + float2(dispersion, 0.0), minUv, maxUv)).r;
                half bSample = content.eval(clamp(sampleCoord - float2(dispersion, 0.0), minUv, maxUv)).b;
                base = half4(mix(base.r, rSample, half(0.45)), base.g, mix(base.b, bSample, half(0.45)), base.a);
            }

            half alpha = half(clamp(intensity, 0.0, 1.0));
            // 背景透明像素兜底预合成（低 progress 下随 intensity 平滑过渡，防止突然闪白/闪黑）
            half3 canvasFallback = isDark > 0.5 ? half3(0.0) : half3(0.95);
            half fallbackMix = smoothstep(half(0.0), half(0.15), alpha);
            half3 opaqueRgb = base.rgb + canvasFallback * ((half(1.0) - base.a) * fallbackMix);

            // 2. 饱和度增强与随 intensity 缩放的可读性防干扰保护（消除 progressive glass 跃变）
            half3 rgb = adjustSaturation(opaqueRgb, saturation);
            half luma = dot(rgb, half3(0.2126, 0.7152, 0.0722));
            if (isDark < 0.5) {
                half darkLift = (half(1.0) - smoothstep(half(0.10), half(0.45), luma)) * half(0.24) * alpha;
                rgb = mix(rgb, half3(0.96), darkLift);
            } else {
                half brightTame = smoothstep(half(0.55), half(0.88), luma) * half(0.24) * alpha;
                rgb = mix(rgb, half3(0.10), brightTame);
            }

            // 3. 三层透彩 Mask 融合
            rgb = mix(rgb, half3(mask1.rgb), half(mask1.a));
            rgb = mix(rgb, half3(mask2.rgb), half(mask2.a * 0.45));
            rgb = mix(rgb, half3(mask3.rgb), half(mask3.a * 0.35));

            // 4. 双光高光内描边（上强下弱模拟真实环境光反射）
            if (innerLightIntensity > 0.01 && distInside >= 0.0 && distInside <= innerLightStrokePx + 1.0) {
                float strokeAlpha = 1.0 - smoothstep(0.0, innerLightStrokePx + 0.75, distInside);
                float ny = clamp(p.y / max(halfSize.y, 1.0), -1.0, 1.0);
                float topBottomBias = mix(1.0, 0.42, (ny + 1.0) * 0.5);
                float edgeFactor = strokeAlpha * innerLightIntensity * topBottomBias;
                rgb = mix(rgb, half3(1.0), half(clamp(edgeFactor * 0.65, 0.0, 0.85)));
            }

            // 5. 跟手边缘镜面高光（仅触控激活时生效，按径向热度点亮胶囊内缘）
            if (pointerGlow > 0.01 && distInside >= 0.0 && distInside <= innerLightStrokePx * 2.4 + 4.0) {
                float rimBand = 1.0 - smoothstep(0.0, innerLightStrokePx * 2.2 + 3.0, distInside);
                float distToPtr = length(fragCoord - pointerPos);
                float radius = max(min(resolution.x, resolution.y) * 0.85, 64.0);
                float hotspot = 1.0 - smoothstep(0.0, radius, distToPtr);
                float glow = rimBand * (hotspot * hotspot) * pointerGlow * (isDark > 0.5 ? 0.55 : 0.72);
                rgb = mix(rgb, half3(1.0), half(clamp(glow, 0.0, 0.75)));
            }

            return half4(rgb, half(1.0));
        }
    """
}

internal fun sanitizeFiniteFloat(value: Float, fallback: Float = 0f): Float =
    if (value.isFinite()) value else fallback

internal fun sanitizePositiveSizePx(value: Float, fallback: Float = 1f): Float =
    if (value.isFinite()) value.coerceAtLeast(1f) else fallback

internal fun sanitizeNonNegativeFinite(value: Float): Float =
    if (value.isFinite()) value.coerceAtLeast(0f) else 0f

internal fun sanitizeClampedUnit(value: Float): Float =
    if (value.isFinite()) value.coerceIn(0f, 1f) else 0f

internal fun clampCornerRadiusPx(radiusPx: Float, widthPx: Float, heightPx: Float): Float {
    val maxRadius = (minOf(sanitizePositiveSizePx(widthPx), sanitizePositiveSizePx(heightPx)) * 0.5f)
        .coerceAtLeast(0f)
    return sanitizeNonNegativeFinite(radiusPx).coerceAtMost(maxRadius)
}

internal data class OrangeGlassUniforms(
    val widthPx: Float,
    val heightPx: Float,
    val topRightRadiusPx: Float,
    val bottomRightRadiusPx: Float,
    val topLeftRadiusPx: Float,
    val bottomLeftRadiusPx: Float,
    val blurPx: Float,
    val refractionRangePx: Float,
    val refractionIntensity: Float,
    val saturation: Float,
    val innerLightIntensity: Float,
    val innerLightStrokePx: Float,
    val intensity: Float,
    val pointerX: Float,
    val pointerY: Float,
    val pointerGlow: Float,
    val mask1R: Float,
    val mask1G: Float,
    val mask1B: Float,
    val mask1A: Float,
    val mask2R: Float,
    val mask2G: Float,
    val mask2B: Float,
    val mask2A: Float,
    val mask3R: Float,
    val mask3G: Float,
    val mask3B: Float,
    val mask3A: Float,
    val isDark: Float,
)

internal fun sanitizeGlassUniforms(
    spec: OrangeGlassSpec,
    widthPx: Float,
    heightPx: Float,
    topRightRadiusPx: Float,
    bottomRightRadiusPx: Float,
    topLeftRadiusPx: Float,
    bottomLeftRadiusPx: Float,
    blurPx: Float,
    refractionRangePx: Float,
    intensity: Float,
    pointerX: Float,
    pointerY: Float,
    pointerGlow: Float,
    strokeScale: Float,
    refractionScale: Float,
    skipRefraction: Boolean,
): OrangeGlassUniforms {
    val safeW = sanitizePositiveSizePx(widthPx)
    val safeH = sanitizePositiveSizePx(heightPx)
    val alpha = sanitizeClampedUnit(intensity)
    val safeGlow = if (spec.tier == OrangeTexturedTier.SOFT) 0f else sanitizeClampedUnit(pointerGlow)
    val effectiveBlur = (sanitizeNonNegativeFinite(blurPx) * alpha).coerceAtLeast(1f)
    val effectiveRange = if (skipRefraction) 0f else sanitizeNonNegativeFinite(refractionRangePx)
    val safeRefractionScale = sanitizeFiniteFloat(refractionScale, 1f).coerceAtLeast(0.1f)
    val safeStrokeScale = sanitizeFiniteFloat(strokeScale, 1f).coerceAtLeast(0.1f)
    val effectiveRefraction = if (skipRefraction) {
        0f
    } else {
        sanitizeNonNegativeFinite(spec.refractionIntensity) * alpha * safeRefractionScale
    }
    val effectiveLight = sanitizeNonNegativeFinite(spec.innerLightIntensity) * alpha
    val effectiveStroke = (sanitizeNonNegativeFinite(spec.innerLightStrokeWidthPx) * safeStrokeScale)
        .coerceAtLeast(1.25f)
    return OrangeGlassUniforms(
        widthPx = safeW,
        heightPx = safeH,
        topRightRadiusPx = clampCornerRadiusPx(topRightRadiusPx, safeW, safeH),
        bottomRightRadiusPx = clampCornerRadiusPx(bottomRightRadiusPx, safeW, safeH),
        topLeftRadiusPx = clampCornerRadiusPx(topLeftRadiusPx, safeW, safeH),
        bottomLeftRadiusPx = clampCornerRadiusPx(bottomLeftRadiusPx, safeW, safeH),
        blurPx = effectiveBlur,
        refractionRangePx = effectiveRange,
        refractionIntensity = sanitizeNonNegativeFinite(effectiveRefraction),
        saturation = sanitizeFiniteFloat(spec.saturationBoost, 0f) * alpha,
        innerLightIntensity = sanitizeNonNegativeFinite(effectiveLight),
        innerLightStrokePx = sanitizePositiveSizePx(effectiveStroke, 1.25f),
        intensity = alpha,
        pointerX = sanitizeFiniteFloat(pointerX, 0f),
        pointerY = sanitizeFiniteFloat(pointerY, 0f),
        pointerGlow = sanitizeClampedUnit(safeGlow * alpha),
        mask1R = sanitizeClampedUnit(spec.mask1.color.red),
        mask1G = sanitizeClampedUnit(spec.mask1.color.green),
        mask1B = sanitizeClampedUnit(spec.mask1.color.blue),
        mask1A = sanitizeClampedUnit(sanitizeNonNegativeFinite(spec.mask1.opacity) * alpha),
        mask2R = sanitizeClampedUnit(spec.mask2.color.red),
        mask2G = sanitizeClampedUnit(spec.mask2.color.green),
        mask2B = sanitizeClampedUnit(spec.mask2.color.blue),
        mask2A = sanitizeClampedUnit(sanitizeNonNegativeFinite(spec.mask2.opacity) * alpha),
        mask3R = sanitizeClampedUnit(spec.mask3.color.red),
        mask3G = sanitizeClampedUnit(spec.mask3.color.green),
        mask3B = sanitizeClampedUnit(spec.mask3.color.blue),
        mask3A = sanitizeClampedUnit(sanitizeNonNegativeFinite(spec.mask3.opacity) * alpha),
        isDark = if (spec.isDark) 1f else 0f,
    )
}

/**
 * 线程隔离的共享 [RuntimeShader] 缓存池。
 * UI 主线程上的所有玻璃节点共享同一份按 AGSL 源码编译的着色器实例，避免列表滚动时逐节点重复编译；
 * `RenderEffect.createRuntimeShaderEffect` 会在创建时立即快照 uniform 参数，因此按线程隔离即可安全复用。
 */
@RequiresApi(33)
internal object OrangeGlassShaderPool {
    private val threadShaders = object : ThreadLocal<HashMap<String, RuntimeShader>>() {
        override fun initialValue(): HashMap<String, RuntimeShader> = HashMap(2)
    }

    fun acquire(source: String = OrangeGlassShader.AGSL_SOURCE): RuntimeShader {
        val map = threadShaders.get() ?: HashMap<String, RuntimeShader>(2).also { threadShaders.set(it) }
        return map.getOrPut(source) { RuntimeShader(source) }
    }
}

/**
 * 复用 [OrangeGlassShaderPool] 中的共享 [RuntimeShader] 并按几何与材质参数缓存 [ComposeRenderEffect]，
 * 避免滚动时逐帧重编译着色器。
 */
@RequiresApi(33)
internal class OrangeGlassEffectCache {
    private var lastSpec: OrangeGlassSpec? = null
    private var lastSkipRefraction: Boolean = false
    private var lastUniforms: OrangeGlassUniforms? = null
    private var lastBlurOnlyPx: Float = -1f
    private var cachedBlurEffect: RenderEffect? = null
    private var cachedEffect: ComposeRenderEffect? = null

    fun clear() {
        cachedEffect = null
        cachedBlurEffect = null
        lastBlurOnlyPx = -1f
        lastSpec = null
        lastUniforms = null
    }

    fun getOrCreate(
        spec: OrangeGlassSpec,
        widthPx: Float,
        heightPx: Float,
        topRightRadiusPx: Float,
        bottomRightRadiusPx: Float,
        topLeftRadiusPx: Float,
        bottomLeftRadiusPx: Float,
        blurPx: Float,
        refractionRangePx: Float,
        intensity: Float = 1f,
        pointerX: Float = 0f,
        pointerY: Float = 0f,
        pointerGlow: Float = 0f,
        strokeScale: Float = 1f,
        refractionScale: Float = 1f,
        skipRefraction: Boolean = false,
    ): ComposeRenderEffect {
        val u = sanitizeGlassUniforms(
            spec = spec,
            widthPx = widthPx,
            heightPx = heightPx,
            topRightRadiusPx = topRightRadiusPx,
            bottomRightRadiusPx = bottomRightRadiusPx,
            topLeftRadiusPx = topLeftRadiusPx,
            bottomLeftRadiusPx = bottomLeftRadiusPx,
            blurPx = blurPx,
            refractionRangePx = refractionRangePx,
            intensity = intensity,
            pointerX = pointerX,
            pointerY = pointerY,
            pointerGlow = pointerGlow,
            strokeScale = strokeScale,
            refractionScale = refractionScale,
            skipRefraction = skipRefraction,
        )
        val existing = cachedEffect
        val prev = lastUniforms
        if (existing != null &&
            prev != null &&
            lastSpec == spec &&
            lastSkipRefraction == skipRefraction &&
            matchesCachedUniforms(prev, u)
        ) {
            return existing
        }

        val blurEffect = cachedBlurEffect?.takeIf { abs(lastBlurOnlyPx - u.blurPx) < 0.1f }
            ?: RenderEffect.createBlurEffect(u.blurPx, u.blurPx, Shader.TileMode.CLAMP).also {
                cachedBlurEffect = it
                lastBlurOnlyPx = u.blurPx
            }

        val hasVisibleMask = spec.mask1.opacity > 0.001f ||
            spec.mask2.opacity > 0.001f ||
            spec.mask3.opacity > 0.001f
        val rawEffect = if (
            spec.tier == OrangeTexturedTier.SOFT ||
            (!hasVisibleMask && u.refractionIntensity <= 0.1f && u.innerLightIntensity <= 0.01f &&
                u.pointerGlow <= 0.01f && u.intensity >= 0.99f)
        ) {
            blurEffect
        } else {
            val shader = OrangeGlassShaderPool.acquire()
            shader.setFloatUniform("resolution", u.widthPx, u.heightPx)
            shader.setFloatUniform(
                "cornerRadii",
                u.topRightRadiusPx,
                u.bottomRightRadiusPx,
                u.topLeftRadiusPx,
                u.bottomLeftRadiusPx,
            )
            shader.setFloatUniform("refractionRange", u.refractionRangePx)
            shader.setFloatUniform("refractionIntensity", u.refractionIntensity)
            shader.setFloatUniform("mask1", u.mask1R, u.mask1G, u.mask1B, u.mask1A)
            shader.setFloatUniform("mask2", u.mask2R, u.mask2G, u.mask2B, u.mask2A)
            shader.setFloatUniform("mask3", u.mask3R, u.mask3G, u.mask3B, u.mask3A)
            shader.setFloatUniform("saturation", u.saturation)
            shader.setFloatUniform("innerLightIntensity", u.innerLightIntensity)
            shader.setFloatUniform("innerLightStrokePx", u.innerLightStrokePx)
            shader.setFloatUniform("isDark", u.isDark)
            shader.setFloatUniform("intensity", u.intensity)
            shader.setFloatUniform("pointerPos", u.pointerX, u.pointerY)
            shader.setFloatUniform("pointerGlow", u.pointerGlow)
            val glassEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
            RenderEffect.createChainEffect(glassEffect, blurEffect)
        }

        val composed = rawEffect.asComposeRenderEffect()
        lastSpec = spec
        lastSkipRefraction = skipRefraction
        lastUniforms = u
        cachedEffect = composed
        return composed
    }

    private fun matchesCachedUniforms(prev: OrangeGlassUniforms, next: OrangeGlassUniforms): Boolean {
        val glowMatches = if (next.pointerGlow == 0f || next.pointerGlow == 1f) {
            prev.pointerGlow == next.pointerGlow
        } else {
            abs(prev.pointerGlow - next.pointerGlow) < 0.02f
        }
        val pointerMatches = next.pointerGlow <= 0.01f ||
            (abs(prev.pointerX - next.pointerX) < 2f && abs(prev.pointerY - next.pointerY) < 2f)
        return abs(prev.widthPx - next.widthPx) < 0.25f &&
            abs(prev.heightPx - next.heightPx) < 0.25f &&
            abs(prev.topRightRadiusPx - next.topRightRadiusPx) < 0.25f &&
            abs(prev.bottomRightRadiusPx - next.bottomRightRadiusPx) < 0.25f &&
            abs(prev.topLeftRadiusPx - next.topLeftRadiusPx) < 0.25f &&
            abs(prev.bottomLeftRadiusPx - next.bottomLeftRadiusPx) < 0.25f &&
            abs(prev.blurPx - next.blurPx) < 0.25f &&
            abs(prev.refractionRangePx - next.refractionRangePx) < 0.25f &&
            abs(prev.refractionIntensity - next.refractionIntensity) < 0.05f &&
            abs(prev.intensity - next.intensity) < 0.01f &&
            abs(prev.innerLightStrokePx - next.innerLightStrokePx) < 0.05f &&
            glowMatches &&
            pointerMatches
    }
}
