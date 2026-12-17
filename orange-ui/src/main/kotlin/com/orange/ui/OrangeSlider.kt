package com.orange.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal fun applyBipolarDetent(
    fraction: Float,
    centerFraction: Float,
    detent: Float,
): Float = if (detent > 0f && abs(fraction - centerFraction) <= detent + 1e-5f) centerFraction else fraction

/**
 * OriginOS 7 滑块（对应 `VGearSeekbar`），支持连续调节、可选档位吸附刻度、双向零点磁吸与渐变轨道。
 */
@Composable
fun OrangeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    bipolarCenter: Float? = null,
    detentFraction: Float = 0.025f,
    onValueChangeFinished: (() -> Unit)? = null,
    onDoubleTapReset: (() -> Unit)? = null,
    trackHeight: Dp = OrangeSpacing.SliderTrackHeight,
    trackBrush: Brush? = null,
    activeTrackColor: Color? = null,
    inactiveTrackColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val latestOnReset by rememberUpdatedState(onDoubleTapReset)
    val hasDoubleTapReset = onDoubleTapReset != null
    var dragging by remember { mutableStateOf(false) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }
    var wasAtBoundary by remember { mutableStateOf(false) }
    var wasAtCenter by remember { mutableStateOf(false) }
    val thumbSize by animateDpAsState(
        targetValue = if (dragging) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "slider_thumb_size",
    )

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val centerFraction = bipolarCenter?.let { ((it - valueRange.start) / span).coerceIn(0f, 1f) }
    val activeColor = activeTrackColor ?: colors.sliderActive
    val inactiveColor = inactiveTrackColor ?: colors.sliderTrack

    fun mapOffsetToFraction(x: Float, width: Float, thumbPx: Float): Float {
        val usable = (width - thumbPx).coerceAtLeast(1f)
        val raw = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
        val stepped = if (steps > 0) {
            val segments = steps + 1
            (raw * segments).roundToInt().toFloat() / segments
        } else {
            raw
        }
        return if (centerFraction != null && steps == 0) {
            applyBipolarDetent(stepped, centerFraction, detentFraction)
        } else {
            stepped
        }
    }

    fun emitAndHaptic(snappedFraction: Float, fromTap: Boolean) {
        val mapped = valueRange.start + span * snappedFraction
        if (steps > 0) {
            val stepIdx = (snappedFraction * (steps + 1)).roundToInt()
            if (fromTap || stepIdx != lastHapticStep) {
                haptics.perform(OrangeHapticType.SegmentTick)
                lastHapticStep = stepIdx
            }
        } else {
            val atEdge = snappedFraction <= 0.001f || snappedFraction >= 0.999f
            val atCenter = centerFraction != null && abs(snappedFraction - centerFraction) <= 1e-4f
            if (fromTap || (atEdge && !wasAtBoundary) || (atCenter && !wasAtCenter)) {
                haptics.perform(OrangeHapticType.Tick)
            }
            wasAtBoundary = atEdge
            wasAtCenter = atCenter
        }
        latestOnValueChange(mapped)
    }

    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .fillMaxWidth()
            .height(32.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                    range = valueRange,
                    steps = steps,
                )
            }
            .pointerInput(enabled, valueRange, steps, bipolarCenter, detentFraction, hasDoubleTapReset) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onTap = { offset ->
                        val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        emitAndHaptic(f, fromTap = true)
                        latestOnFinished?.invoke()
                    },
                    onDoubleTap = if (hasDoubleTapReset) {
                        {
                            haptics.perform(OrangeHapticType.Confirm)
                            latestOnReset?.invoke()
                            latestOnFinished?.invoke()
                        }
                    } else null,
                )
            }
            .pointerInput(enabled, valueRange, steps, bipolarCenter, detentFraction) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        emitAndHaptic(f, fromTap = true)
                    },
                    onDragEnd = {
                        dragging = false
                        latestOnFinished?.invoke()
                    },
                    onDragCancel = {
                        dragging = false
                        latestOnFinished?.invoke()
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val f = mapOffsetToFraction(change.position.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        emitAndHaptic(f, fromTap = false)
                    },
                )
            },
    ) {
        val trackH = trackHeight.toPx()
        val thumbPx = thumbSize.toPx()
        val pad = thumbPx / 2f
        val trackWidth = (size.width - thumbPx).coerceAtLeast(1f)
        val centerY = size.height / 2f
        val trackTop = centerY - trackH / 2f

        // 背景轨道
        if (trackBrush != null) {
            drawRoundRect(
                brush = trackBrush,
                topLeft = Offset(pad, trackTop),
                size = Size(trackWidth, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            )
        } else {
            drawRoundRect(
                color = inactiveColor,
                topLeft = Offset(pad, trackTop),
                size = Size(trackWidth, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            )
        }

        // 激活轨道（单向或双向中点展开）
        if (trackBrush == null) {
            if (centerFraction != null) {
                val cX = pad + trackWidth * centerFraction
                val vX = pad + trackWidth * fraction
                val fillLeft = min(cX, vX)
                val fillWidth = (max(cX, vX) - fillLeft).coerceAtLeast(0f)
                if (fillWidth > 0.5f) {
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset(fillLeft, trackTop),
                        size = Size(fillWidth, trackH),
                        cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                    )
                }
            } else {
                val activeW = trackWidth * fraction
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(pad, trackTop),
                    size = Size(activeW.coerceAtLeast(0f), trackH),
                    cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
                )
            }
        }

        // 双向零点基准刻度
        if (centerFraction != null) {
            val zeroX = pad + trackWidth * centerFraction
            drawRoundRect(
                color = colors.textSecondary.copy(alpha = 0.65f),
                topLeft = Offset(zeroX - 1.dp.toPx(), centerY - trackH * 0.72f),
                size = Size(2.dp.toPx(), trackH * 1.44f),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            )
        }

        // 档位刻度点（steps > 0）
        if (steps > 0) {
            val segments = steps + 1
            for (i in 0..segments) {
                val dotX = pad + trackWidth * (i.toFloat() / segments)
                drawCircle(
                    color = if (i.toFloat() / segments <= fraction) Color.White.copy(alpha = 0.7f) else colors.textTertiary,
                    radius = 2.dp.toPx(),
                    center = Offset(dotX, centerY),
                )
            }
        }

        // 拇指（带边框环与阴影层次）
        val activeW = trackWidth * fraction
        val thumbCenter = Offset(pad + activeW, centerY)
        drawCircle(
            color = Color.Black.copy(alpha = 0.10f),
            radius = thumbPx / 2f + 1.dp.toPx(),
            center = thumbCenter + Offset(0f, 1.dp.toPx()),
        )
        drawCircle(
            color = colors.sliderThumb,
            radius = thumbPx / 2f,
            center = thumbCenter,
        )
        drawCircle(
            color = activeColor.copy(alpha = 0.85f),
            radius = thumbPx / 2f - 1.dp.toPx(),
            center = thumbCenter,
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}
