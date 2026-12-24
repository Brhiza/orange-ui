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

/**
 * 复用同一个 [RuntimeShader] 并按几何与材质参数缓存 [ComposeRenderEffect]，避免滚动时逐帧重编译着色器。
 */
@RequiresApi(33)
internal class OrangeGlassEffectCache {
    private val shader by lazy(LazyThreadSafetyMode.NONE) { RuntimeShader(OrangeGlassShader.AGSL_SOURCE) }
    private var lastSpec: OrangeGlassSpec? = null
    private var lastWidthPx: Float = -1f
    private var lastHeightPx: Float = -1f
    private var lastTopRightRadiusPx: Float = -1f
    private var lastBottomRightRadiusPx: Float = -1f
    private var lastTopLeftRadiusPx: Float = -1f
    private var lastBottomLeftRadiusPx: Float = -1f
    private var lastBlurPx: Float = -1f
    private var lastRefractionRangePx: Float = -1f
    private var lastIntensity: Float = -1f
    private var lastRefractionScale: Float = -1f
    private var lastPointerX: Float = -1f
    private var lastPointerY: Float = -1f
    private var lastPointerGlow: Float = -1f
    private var lastStrokeScale: Float = -1f
    private var lastSkipRefraction: Boolean = false
    private var lastBlurOnlyPx: Float = -1f
    private var cachedBlurEffect: RenderEffect? = null
    private var cachedEffect: ComposeRenderEffect? = null

    fun clear() {
        cachedEffect = null
        cachedBlurEffect = null
        lastBlurOnlyPx = -1f
        lastSpec = null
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
        val alpha = intensity.coerceIn(0f, 1f)
        val glow = if (spec.tier == OrangeTexturedTier.SOFT) 0f else pointerGlow.coerceIn(0f, 1f)
        val existing = cachedEffect
        val glowMatches = if (glow == 0f || glow == 1f) {
            lastPointerGlow == glow
        } else {
            abs(lastPointerGlow - glow) < 0.02f
        }
        val pointerMatches = glow <= 0.01f ||
            (abs(lastPointerX - pointerX) < 2f && abs(lastPointerY - pointerY) < 2f)
        if (existing != null &&
            lastSpec == spec &&
            lastSkipRefraction == skipRefraction &&
            abs(lastWidthPx - widthPx) < 0.25f &&
            abs(lastHeightPx - heightPx) < 0.25f &&
            abs(lastTopRightRadiusPx - topRightRadiusPx) < 0.25f &&
            abs(lastBottomRightRadiusPx - bottomRightRadiusPx) < 0.25f &&
            abs(lastTopLeftRadiusPx - topLeftRadiusPx) < 0.25f &&
            abs(lastBottomLeftRadiusPx - bottomLeftRadiusPx) < 0.25f &&
            abs(lastBlurPx - blurPx) < 0.25f &&
            abs(lastRefractionRangePx - refractionRangePx) < 0.25f &&
            abs(lastIntensity - alpha) < 0.01f &&
            abs(lastRefractionScale - refractionScale) < 0.01f &&
            glowMatches &&
            abs(lastStrokeScale - strokeScale) < 0.01f &&
            pointerMatches
        ) {
            return existing
        }

        val effectiveBlur = (blurPx * alpha).coerceAtLeast(1f)
        val effectiveRange = if (skipRefraction) 0f else refractionRangePx
        val effectiveRefraction = if (skipRefraction) {
            0f
        } else {
            spec.refractionIntensity * alpha * refractionScale.coerceAtLeast(0.1f)
        }
        val effectiveLight = spec.innerLightIntensity * alpha
        val blurEffect = cachedBlurEffect?.takeIf { abs(lastBlurOnlyPx - effectiveBlur) < 0.1f }
            ?: RenderEffect.createBlurEffect(effectiveBlur, effectiveBlur, Shader.TileMode.CLAMP).also {
                cachedBlurEffect = it
                lastBlurOnlyPx = effectiveBlur
            }

        val hasVisibleMask = spec.mask1.opacity > 0.001f ||
            spec.mask2.opacity > 0.001f ||
            spec.mask3.opacity > 0.001f
        val rawEffect = if (
            spec.tier == OrangeTexturedTier.SOFT ||
            (!hasVisibleMask && effectiveRefraction <= 0.1f && effectiveLight <= 0.01f && glow <= 0.01f && alpha >= 0.99f)
        ) {
            blurEffect
        } else {
            shader.setFloatUniform("resolution", widthPx, heightPx)
            shader.setFloatUniform(
                "cornerRadii",
                topRightRadiusPx.coerceAtLeast(0f),
                bottomRightRadiusPx.coerceAtLeast(0f),
                topLeftRadiusPx.coerceAtLeast(0f),
                bottomLeftRadiusPx.coerceAtLeast(0f),
            )
            shader.setFloatUniform("refractionRange", effectiveRange)
            shader.setFloatUniform("refractionIntensity", effectiveRefraction)
            shader.setFloatUniform(
                "mask1",
                spec.mask1.color.red,
                spec.mask1.color.green,
                spec.mask1.color.blue,
                spec.mask1.opacity * alpha,
            )
            shader.setFloatUniform(
                "mask2",
                spec.mask2.color.red,
                spec.mask2.color.green,
                spec.mask2.color.blue,
                spec.mask2.opacity * alpha,
            )
            shader.setFloatUniform(
                "mask3",
                spec.mask3.color.red,
                spec.mask3.color.green,
                spec.mask3.color.blue,
                spec.mask3.opacity * alpha,
            )
            shader.setFloatUniform("saturation", spec.saturationBoost * alpha)
            shader.setFloatUniform("innerLightIntensity", effectiveLight)
            shader.setFloatUniform("innerLightStrokePx", (spec.innerLightStrokeWidthPx * strokeScale).coerceAtLeast(1.25f))
            shader.setFloatUniform("isDark", if (spec.isDark) 1f else 0f)
            shader.setFloatUniform("intensity", alpha)
            shader.setFloatUniform("pointerPos", pointerX, pointerY)
            shader.setFloatUniform("pointerGlow", glow * alpha)
            val glassEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
            RenderEffect.createChainEffect(glassEffect, blurEffect)
        }

        val composed = rawEffect.asComposeRenderEffect()
        lastSpec = spec
        lastSkipRefraction = skipRefraction
        lastWidthPx = widthPx
        lastHeightPx = heightPx
        lastTopRightRadiusPx = topRightRadiusPx
        lastBottomRightRadiusPx = bottomRightRadiusPx
        lastTopLeftRadiusPx = topLeftRadiusPx
        lastBottomLeftRadiusPx = bottomLeftRadiusPx
        lastBlurPx = blurPx
        lastRefractionRangePx = refractionRangePx
        lastIntensity = alpha
        lastRefractionScale = refractionScale
        lastPointerX = pointerX
        lastPointerY = pointerY
        lastPointerGlow = glow
        lastStrokeScale = strokeScale
        cachedEffect = composed
        return composed
    }
}
