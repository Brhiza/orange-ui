package com.origix.glass

import android.os.Build
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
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
 * - API 33+ 且存在 [backdropState] 时：实时截取背景层并执行模糊 + AGSL 折射 + 三层透彩混合 + 双光内描边。
 * - [OrigixTexturedTier.SOFT]：关闭折射，保留实时模糊与遮罩。
 * - `< API 33` 或无背景源 / [OrigixTexturedTier.OFF]：自动降级为半透明磨砂底色 + 高光边框。
 */
fun Modifier.origixGlass(
    level: OrigixGlassLevel = OrigixGlassLevel.L1,
    shape: Shape,
    cornerRadius: Dp = 12.dp,
    backdropState: OrigixGlassBackdropState? = null,
    tier: OrigixTexturedTier? = null,
): Modifier = composed {
    val activeBackdrop = backdropState ?: LocalOrigixGlassBackdrop.current
    val activeTier = tier ?: OrigixTheme.texturedTier
    val isDark = OrigixTheme.isDark
    val spec = remember(level, activeTier, isDark) {
        OrigixGlassSpecs.resolve(level, activeTier, isDark)
    }
    var widgetOffsetInWindow by remember { mutableStateOf(Offset.Zero) }
    val captureLayer = rememberGraphicsLayer()

    this
        .clip(shape)
        .onGloballyPositioned { coords ->
            widgetOffsetInWindow = coords.positionInWindow()
        }
        .drawWithContent {
            val canUseShader = Build.VERSION.SDK_INT >= 33 &&
                activeBackdrop != null &&
                activeTier != OrigixTexturedTier.OFF &&
                size.width > 2f &&
                size.height > 2f

            if (canUseShader) {
                val backdrop = requireNotNull(activeBackdrop)
                val dx = widgetOffsetInWindow.x - backdrop.sourceOffsetInWindow.x
                val dy = widgetOffsetInWindow.y - backdrop.sourceOffsetInWindow.y
                val w = size.width.roundToInt().coerceAtLeast(1)
                val h = size.height.roundToInt().coerceAtLeast(1)
                captureLayer.record(size = IntSize(w, h)) {
                    translate(-dx, -dy) {
                        drawLayer(backdrop.graphicsLayer)
                    }
                }
                val blurPx = spec.blurRadiusDp.dp.toPx().coerceAtLeast(1f)
                val rangePx = spec.refractionRangeDp.dp.toPx()
                val radiusPx = cornerRadius.toPx()
                captureLayer.renderEffect = OrigixGlassShader.createRenderEffect(
                    spec = spec,
                    widthPx = size.width,
                    heightPx = size.height,
                    cornerRadiusPx = radiusPx,
                    blurPx = blurPx,
                    refractionRangePx = rangePx,
                ).asComposeRenderEffect()
                drawLayer(captureLayer)
                if (activeTier == OrigixTexturedTier.SOFT) {
                    drawRect(spec.mask1.color.copy(alpha = spec.mask1.opacity))
                    drawRect(spec.mask2.color.copy(alpha = spec.mask2.opacity * 0.45f))
                }
            } else {
                drawRect(spec.mask1.color.copy(alpha = spec.mask1.opacity.coerceAtLeast(0.75f)))
                if (spec.mask2.opacity > 0f) {
                    drawRect(spec.mask2.color.copy(alpha = spec.mask2.opacity * 0.35f))
                }
                val outline = shape.createOutline(size, layoutDirection, this)
                val topAlpha = (spec.innerLightIntensity * 0.65f).coerceIn(0.08f, 0.45f)
                drawOutline(
                    outline = outline,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = topAlpha),
                            Color.White.copy(alpha = topAlpha * 0.25f),
                        ),
                    ),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            drawContent()
        }
}
