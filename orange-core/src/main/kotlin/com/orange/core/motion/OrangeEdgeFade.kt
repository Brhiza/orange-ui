package com.orange.core.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 横向滚动容器首尾平滑透明度渐隐修饰符（基于 `Modifier.Node` + 按需离屏合成 `DstIn` 遮罩，零重组开销）。
 * 仅当存在可见渐隐宽度时创建离屏 `saveLayer` 并缓存渐变画刷，无渐隐时零 GPU 离屏开销。
 */
fun Modifier.orangeEdgeFade(
    fadeStart: Boolean,
    fadeEnd: Boolean,
    fadeWidth: Dp = 20.dp,
): Modifier = this.then(OrangeEdgeFadeElement(fadeStart = fadeStart, fadeEnd = fadeEnd, fadeWidth = fadeWidth))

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

private val EdgeFadeLeftStops = arrayOf(
    0f to Color.Transparent,
    0.28f to Color.Black.copy(alpha = 0.18f),
    0.65f to Color.Black.copy(alpha = 0.72f),
    1f to Color.Black,
)

private val EdgeFadeRightStops = arrayOf(
    0f to Color.Black,
    0.35f to Color.Black.copy(alpha = 0.72f),
    0.72f to Color.Black.copy(alpha = 0.18f),
    1f to Color.Transparent,
)

private class OrangeEdgeFadeNode(
    private var fadeStart: Boolean,
    private var fadeEnd: Boolean,
    private var fadeWidth: Dp,
) : Modifier.Node(), DrawModifierNode {

    private val startFactor = Animatable(if (fadeStart) 1f else 0f)
    private val endFactor = Animatable(if (fadeEnd) 1f else 0f)
    private var startJob: Job? = null
    private var endJob: Job? = null
    private val layerPaint = Paint()
    private var cachedLeftPx = -1f
    private var cachedLeftBrush: Brush? = null
    private var cachedRightWidthPx = -1f
    private var cachedRightPx = -1f
    private var cachedRightBrush: Brush? = null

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
        cachedLeftPx = -1f
        cachedLeftBrush = null
        cachedRightWidthPx = -1f
        cachedRightPx = -1f
        cachedRightBrush = null
    }

    private fun getLeftBrush(leftPx: Float): Brush {
        val existing = cachedLeftBrush
        if (existing != null && abs(cachedLeftPx - leftPx) <= 0.5f) {
            return existing
        }
        return Brush.horizontalGradient(
            colorStops = EdgeFadeLeftStops,
            startX = 0f,
            endX = leftPx,
        ).also {
            cachedLeftPx = leftPx
            cachedLeftBrush = it
        }
    }

    private fun getRightBrush(width: Float, rightPx: Float): Brush {
        val existing = cachedRightBrush
        if (existing != null && abs(cachedRightWidthPx - width) <= 0.5f && abs(cachedRightPx - rightPx) <= 0.5f) {
            return existing
        }
        return Brush.horizontalGradient(
            colorStops = EdgeFadeRightStops,
            startX = width - rightPx,
            endX = width,
        ).also {
            cachedRightWidthPx = width
            cachedRightPx = rightPx
            cachedRightBrush = it
        }
    }

    override fun ContentDrawScope.draw() {
        val maxFadePx = fadeWidth.toPx().coerceAtLeast(0f)
        if (maxFadePx <= 0.5f || size.width <= 1f || size.height <= 1f) {
            drawContent()
            return
        }
        val w = size.width
        val h = size.height
        val rtl = layoutDirection == LayoutDirection.Rtl
        val startPx = (maxFadePx * startFactor.value).coerceAtMost(w * 0.45f)
        val endPx = (maxFadePx * endFactor.value).coerceAtMost(w * 0.45f)
        val leftPx = if (rtl) endPx else startPx
        val rightPx = if (rtl) startPx else endPx
        if (leftPx <= 1f && rightPx <= 1f) {
            drawContent()
            return
        }
        val canvas = drawContext.canvas
        canvas.saveLayer(Rect(0f, 0f, w, h), layerPaint)
        try {
            drawContent()
            if (leftPx > 1f) {
                drawRect(
                    brush = getLeftBrush(leftPx),
                    topLeft = Offset.Zero,
                    size = Size(leftPx, h),
                    blendMode = BlendMode.DstIn,
                )
            }
            if (rightPx > 1f) {
                drawRect(
                    brush = getRightBrush(w, rightPx),
                    topLeft = Offset(w - rightPx, 0f),
                    size = Size(rightPx, h),
                    blendMode = BlendMode.DstIn,
                )
            }
        } finally {
            canvas.restore()
        }
    }
}
