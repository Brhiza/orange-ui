package com.origix.glass

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTexturedTier
import com.origix.core.theme.OrigixTheme
import kotlin.math.roundToInt

/**
 * 为组件应用 OriginOS 7 液态玻璃材质。
 * - API 33+、同窗背景源存在且 [useLiveBackdrop] 为 true：实时截取背景层并执行模糊 + 缓存的 AGSL 折射。
 * - [OrigixTexturedTier.SOFT]：关闭折射，保留实时模糊与遮罩。
 * - 独立窗口（`useLiveBackdrop = false`）、`< API 33` 或 [OrigixTexturedTier.OFF]：自动降级为半透明磨砂底色 + 高光边框。
 */
fun Modifier.origixGlass(
    level: OrigixGlassLevel = OrigixGlassLevel.L1,
    shape: Shape,
    cornerRadius: Dp = 12.dp,
    backdropState: OrigixGlassBackdropState? = null,
    tier: OrigixTexturedTier? = null,
    enabled: Boolean = true,
    useLiveBackdrop: Boolean = true,
    intensity: Float = 1f,
): Modifier = composed {
    if (!enabled) return@composed this.clip(shape)

    val activeBackdrop = if (useLiveBackdrop) backdropState ?: LocalOrigixGlassBackdrop.current else null
    val activeTier = tier ?: OrigixTheme.texturedTier
    val isDark = OrigixTheme.isDark
    val spec = remember(level, activeTier, isDark) {
        OrigixGlassSpecs.resolve(level, activeTier, isDark)
    }
    var widgetOffsetInWindow by remember { mutableStateOf(Offset.Zero) }
    val captureLayer = rememberGraphicsLayer()
    val effectCache = remember {
        if (Build.VERSION.SDK_INT >= 33) OrigixGlassEffectCache() else null
    }

    this
        .clip(shape)
        .onGloballyPositioned { coords ->
            widgetOffsetInWindow = coords.positionInWindow()
        }
        .drawWithContent {
            val alpha = intensity.coerceIn(0f, 1f)
            if (alpha <= 0.01f) {
                drawContent()
                return@drawWithContent
            }

            if (Build.VERSION.SDK_INT >= 33 &&
                effectCache != null &&
                activeBackdrop != null &&
                activeBackdrop.recordingDepth == 0 &&
                activeTier != OrigixTexturedTier.OFF &&
                size.width > 2f &&
                size.height > 2f
            ) {
                val dx = widgetOffsetInWindow.x - activeBackdrop.sourceOffsetInWindow.x
                val dy = widgetOffsetInWindow.y - activeBackdrop.sourceOffsetInWindow.y
                val w = size.width.roundToInt().coerceAtLeast(1)
                val h = size.height.roundToInt().coerceAtLeast(1)
                captureLayer.record(size = IntSize(w, h)) {
                    translate(-dx, -dy) {
                        drawLayer(activeBackdrop.graphicsLayer)
                    }
                }
                val blurPx = spec.blurRadiusDp.dp.toPx().coerceAtLeast(1f)
                val rangePx = spec.refractionRangeDp.dp.toPx()
                val radiusPx = cornerRadius.toPx()
                val targetEffect = effectCache.getOrCreate(
                    spec = spec,
                    widthPx = size.width,
                    heightPx = size.height,
                    cornerRadiusPx = radiusPx,
                    blurPx = blurPx,
                    refractionRangePx = rangePx,
                    intensity = alpha,
                )
                if (captureLayer.renderEffect !== targetEffect) {
                    captureLayer.renderEffect = targetEffect
                }
                drawLayer(captureLayer)
                if (activeTier == OrigixTexturedTier.SOFT) {
                    drawRect(spec.mask1.color.copy(alpha = spec.mask1.opacity * alpha))
                    drawRect(spec.mask2.color.copy(alpha = spec.mask2.opacity * 0.45f * alpha))
                }
            } else {
                val baseSurface = if (isDark) Color(0xD92C2C2E) else Color(0xD9F7F7FA)
                drawRect(baseSurface.copy(alpha = baseSurface.alpha * alpha))
                val outline = shape.createOutline(size, layoutDirection, this)
                val sheenAlpha = (if (isDark) 0.16f else 0.42f) * alpha
                drawOutline(
                    outline = outline,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = sheenAlpha),
                            Color.Transparent,
                        ),
                    ),
                )
                val borderColor = if (isDark) Color(0x26FFFFFF) else Color(0x14000000)
                drawOutline(
                    outline = outline,
                    color = borderColor.copy(alpha = borderColor.alpha * alpha),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            drawContent()
        }
}

/**
 * 随滚动进度 [progress]（`0f..1f`）渐显的液态玻璃材质，适用于顶栏等滚动吸顶容器。
 */
fun Modifier.origixProgressiveGlass(
    progress: Float,
    level: OrigixGlassLevel = OrigixGlassLevel.L1,
    shape: Shape = RectangleShape,
    cornerRadius: Dp = 0.dp,
    backdropState: OrigixGlassBackdropState? = null,
    tier: OrigixTexturedTier? = null,
): Modifier = origixGlass(
    level = level,
    shape = shape,
    cornerRadius = cornerRadius,
    backdropState = backdropState,
    tier = tier,
    enabled = true,
    useLiveBackdrop = true,
    intensity = progress.coerceIn(0f, 1f),
)
