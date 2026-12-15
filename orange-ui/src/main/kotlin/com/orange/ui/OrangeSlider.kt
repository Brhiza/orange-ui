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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import kotlin.math.roundToInt

/**
 * OriginOS 7 滑块（对应 `VGearSeekbar`），支持连续调节与可选档位吸附刻度。
 */
@Composable
fun OrangeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    var dragging by remember { mutableStateOf(false) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }
    var wasAtBoundary by remember { mutableStateOf(false) }
    val thumbSize by animateDpAsState(
        targetValue = if (dragging) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "slider_thumb_size",
    )

    fun mapOffsetToFraction(x: Float, width: Float, thumbPx: Float): Float {
        val usable = (width - thumbPx).coerceAtLeast(1f)
        val fraction = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
        return if (steps > 0) {
            val segments = steps + 1
            (fraction * segments).roundToInt().toFloat() / segments
        } else {
            fraction
        }
    }

    fun emitAndHaptic(snappedFraction: Float, fromTap: Boolean) {
        val mapped = valueRange.start + (valueRange.endInclusive - valueRange.start) * snappedFraction
        if (steps > 0) {
            val stepIdx = (snappedFraction * (steps + 1)).roundToInt()
            if (fromTap || stepIdx != lastHapticStep) {
                haptics.perform(OrangeHapticType.SegmentTick)
                lastHapticStep = stepIdx
            }
        } else {
            val atEdge = snappedFraction <= 0.001f || snappedFraction >= 0.999f
            if (fromTap || (atEdge && !wasAtBoundary)) {
                haptics.perform(OrangeHapticType.Tick)
            }
            wasAtBoundary = atEdge
        }
        onValueChange(mapped)
    }

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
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
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                    emitAndHaptic(f, fromTap = true)
                }
            }
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        emitAndHaptic(f, fromTap = true)
                    },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val f = mapOffsetToFraction(change.position.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        emitAndHaptic(f, fromTap = false)
                    },
                )
            },
    ) {
        val trackH = OrangeSpacing.SliderTrackHeight.toPx()
        val thumbPx = thumbSize.toPx()
        val pad = thumbPx / 2f
        val trackWidth = (size.width - thumbPx).coerceAtLeast(1f)
        val centerY = size.height / 2f
        val trackTop = centerY - trackH / 2f

        // 背景轨道
        drawRoundRect(
            color = colors.sliderTrack,
            topLeft = Offset(pad, trackTop),
            size = Size(trackWidth, trackH),
            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
        )

        // 激活轨道
        val activeW = trackWidth * fraction
        drawRoundRect(
            color = colors.sliderActive,
            topLeft = Offset(pad, trackTop),
            size = Size(activeW.coerceAtLeast(0f), trackH),
            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
        )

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
            color = colors.sliderActive.copy(alpha = 0.85f),
            radius = thumbPx / 2f - 1.dp.toPx(),
            center = thumbCenter,
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}
