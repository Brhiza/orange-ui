package com.orange.core.motion

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * 横向滚动容器首尾平滑透明度渐隐修饰符（使用离屏合成 `DstIn` 遮罩）。
 */
@Composable
fun Modifier.orangeEdgeFade(
    fadeStart: Boolean,
    fadeEnd: Boolean,
    fadeWidth: Dp = 20.dp,
): Modifier {
    val startWidth by animateDpAsState(
        targetValue = if (fadeStart) fadeWidth else 0.dp,
        animationSpec = tween(160),
        label = "orange_edge_fade_start",
    )
    val endWidth by animateDpAsState(
        targetValue = if (fadeEnd) fadeWidth else 0.dp,
        animationSpec = tween(160),
        label = "orange_edge_fade_end",
    )
    if (startWidth <= 0.5.dp && endWidth <= 0.5.dp) return this
    return this
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            val w = size.width
            val h = size.height
            val rtl = layoutDirection == LayoutDirection.Rtl
            val leftPx = (if (rtl) endWidth else startWidth).toPx().coerceAtMost(w * 0.45f)
            val rightPx = (if (rtl) startWidth else endWidth).toPx().coerceAtMost(w * 0.45f)
            if (leftPx > 1f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Transparent,
                        1f to Color.Black,
                        startX = 0f,
                        endX = leftPx,
                    ),
                    topLeft = Offset.Zero,
                    size = Size(leftPx, h),
                    blendMode = BlendMode.DstIn,
                )
            }
            if (rightPx > 1f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.Black,
                        1f to Color.Transparent,
                        startX = w - rightPx,
                        endX = w,
                    ),
                    topLeft = Offset(w - rightPx, 0f),
                    size = Size(rightPx, h),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
}
