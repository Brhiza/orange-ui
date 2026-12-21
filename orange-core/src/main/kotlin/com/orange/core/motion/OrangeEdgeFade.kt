package com.orange.core.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 横向滚动容器首尾平滑透明度渐隐修饰符（基于 `Modifier.Node` + 离屏合成 `DstIn` 遮罩，零重组开销）。
 */
fun Modifier.orangeEdgeFade(
    fadeStart: Boolean,
    fadeEnd: Boolean,
    fadeWidth: Dp = 20.dp,
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .then(OrangeEdgeFadeElement(fadeStart = fadeStart, fadeEnd = fadeEnd, fadeWidth = fadeWidth))

private data class OrangeEdgeFadeElement(
    val fadeStart: Boolean,
    val fadeEnd: Boolean,
    val fadeWidth: Dp,
) : ModifierNodeElement<OrangeEdgeFadeNode>() {
    override fun create(): OrangeEdgeFadeNode = OrangeEdgeFadeNode(fadeStart, fadeEnd, fadeWidth)

    override fun update(node: OrangeEdgeFadeNode) {
        node.updateParams(fadeStart, fadeEnd, fadeWidth)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "orangeEdgeFade"
        properties["fadeStart"] = fadeStart
        properties["fadeEnd"] = fadeEnd
        properties["fadeWidth"] = fadeWidth
    }
}

private class OrangeEdgeFadeNode(
    private var fadeStart: Boolean,
    private var fadeEnd: Boolean,
    private var fadeWidth: Dp,
) : Modifier.Node(), DrawModifierNode {

    private val startFactor = Animatable(if (fadeStart) 1f else 0f)
    private val endFactor = Animatable(if (fadeEnd) 1f else 0f)
    private var startJob: Job? = null
    private var endJob: Job? = null

    fun updateParams(newFadeStart: Boolean, newFadeEnd: Boolean, newFadeWidth: Dp) {
        val startChanged = fadeStart != newFadeStart
        val endChanged = fadeEnd != newFadeEnd
        val widthChanged = fadeWidth != newFadeWidth
        fadeStart = newFadeStart
        fadeEnd = newFadeEnd
        fadeWidth = newFadeWidth
        if (startChanged && isAttached) {
            startJob?.cancel()
            startJob = coroutineScope.launch {
                startFactor.animateTo(if (newFadeStart) 1f else 0f, tween(160))
            }
        }
        if (endChanged && isAttached) {
            endJob?.cancel()
            endJob = coroutineScope.launch {
                endFactor.animateTo(if (newFadeEnd) 1f else 0f, tween(160))
            }
        }
        if (widthChanged) invalidateDraw()
    }

    override fun onAttach() {
        coroutineScope.launch {
            startFactor.snapTo(if (fadeStart) 1f else 0f)
            endFactor.snapTo(if (fadeEnd) 1f else 0f)
        }
    }

    override fun onDetach() {
        startJob?.cancel()
        endJob?.cancel()
        startJob = null
        endJob = null
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val maxFadePx = fadeWidth.toPx().coerceAtLeast(0f)
        if (maxFadePx <= 0.5f || size.width <= 1f || size.height <= 1f) return
        val w = size.width
        val h = size.height
        val rtl = layoutDirection == LayoutDirection.Rtl
        val startPx = (maxFadePx * startFactor.value).coerceAtMost(w * 0.45f)
        val endPx = (maxFadePx * endFactor.value).coerceAtMost(w * 0.45f)
        val leftPx = if (rtl) endPx else startPx
        val rightPx = if (rtl) startPx else endPx
        if (leftPx > 1f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.28f to Color.Black.copy(alpha = 0.18f),
                    0.65f to Color.Black.copy(alpha = 0.72f),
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
                    0.35f to Color.Black.copy(alpha = 0.72f),
                    0.72f to Color.Black.copy(alpha = 0.18f),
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
