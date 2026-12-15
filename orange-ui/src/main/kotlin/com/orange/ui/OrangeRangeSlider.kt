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
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * OriginOS 7 双拇指区间滑块，支持连续/分档吸附与双端防交叉震动反馈。
 */
@Composable
fun OrangeRangeSlider(
    values: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    var activeThumb by remember { mutableIntStateOf(0) } // 0 = 无，1 = 起点，2 = 终点
    var lastHapticBucket by remember { mutableIntStateOf(-1) }

    val startThumbSize by animateDpAsState(
        targetValue = if (activeThumb == 1) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "range_start_thumb",
    )
    val endThumbSize by animateDpAsState(
        targetValue = if (activeThumb == 2) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "range_end_thumb",
    )

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val startFrac = ((values.start - valueRange.start) / span).coerceIn(0f, 1f)
    val endFrac = ((values.endInclusive - valueRange.start) / span).coerceIn(startFrac, 1f)

    fun mapOffsetToFraction(x: Float, width: Float, thumbPx: Float): Float {
        val usable = (width - thumbPx).coerceAtLeast(1f)
        val raw = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
        return if (steps > 0) {
            val segments = steps + 1
            (raw * segments).roundToInt().toFloat() / segments
        } else {
            raw
        }
    }

    fun emitRange(nextStartFrac: Float, nextEndFrac: Float, forceHaptic: Boolean) {
        val sVal = valueRange.start + span * nextStartFrac
        val eVal = valueRange.start + span * nextEndFrac
        if (steps > 0) {
            val segments = steps + 1
            val bucket = ((if (activeThumb == 1) nextStartFrac else nextEndFrac) * segments).roundToInt()
            if (forceHaptic || bucket != lastHapticBucket) {
                haptics.perform(OrangeHapticType.SegmentTick)
                lastHapticBucket = bucket
            }
        } else if (forceHaptic) {
            haptics.perform(OrangeHapticType.Tick)
        }
        onValueChange(sVal.coerceAtMost(eVal)..eVal.coerceAtLeast(sVal))
    }

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .fillMaxWidth()
            .height(34.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = (values.start + values.endInclusive) / 2f,
                    range = valueRange,
                    steps = steps,
                )
            }
            .pointerInput(enabled, valueRange, steps, startFrac, endFrac) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                    if (abs(f - startFrac) <= abs(f - endFrac)) {
                        activeThumb = 1
                        emitRange(f.coerceAtMost(endFrac), endFrac, forceHaptic = true)
                    } else {
                        activeThumb = 2
                        emitRange(startFrac, f.coerceAtLeast(startFrac), forceHaptic = true)
                    }
                    activeThumb = 0
                }
            }
            .pointerInput(enabled, valueRange, steps) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        val curS = ((values.start - valueRange.start) / span).coerceIn(0f, 1f)
                        val curE = ((values.endInclusive - valueRange.start) / span).coerceIn(curS, 1f)
                        activeThumb = if (abs(f - curS) <= abs(f - curE)) 1 else 2
                        if (activeThumb == 1) {
                            emitRange(f.coerceAtMost(curE), curE, forceHaptic = true)
                        } else {
                            emitRange(curS, f.coerceAtLeast(curS), forceHaptic = true)
                        }
                    },
                    onDragEnd = { activeThumb = 0 },
                    onDragCancel = { activeThumb = 0 },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val f = mapOffsetToFraction(change.position.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        val curS = ((values.start - valueRange.start) / span).coerceIn(0f, 1f)
                        val curE = ((values.endInclusive - valueRange.start) / span).coerceIn(curS, 1f)
                        if (activeThumb == 1) {
                            emitRange(f.coerceAtMost(curE), curE, forceHaptic = false)
                        } else if (activeThumb == 2) {
                            emitRange(curS, f.coerceAtLeast(curS), forceHaptic = false)
                        }
                    },
                )
            },
    ) {
        val trackH = OrangeSpacing.SliderTrackHeight.toPx()
        val thumbBasePx = OrangeSpacing.SliderThumbSize.toPx()
        val pad = thumbBasePx / 2f
        val trackWidth = (size.width - thumbBasePx).coerceAtLeast(1f)
        val centerY = size.height / 2f
        val trackTop = centerY - trackH / 2f

        drawRoundRect(
            color = colors.sliderTrack,
            topLeft = Offset(pad, trackTop),
            size = Size(trackWidth, trackH),
            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
        )

        val startX = pad + trackWidth * startFrac
        val endX = pad + trackWidth * endFrac
        drawRoundRect(
            color = colors.sliderActive,
            topLeft = Offset(startX, trackTop),
            size = Size((endX - startX).coerceAtLeast(trackH), trackH),
            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
        )

        if (steps > 0) {
            val segments = steps + 1
            for (i in 0..segments) {
                val dotFrac = i.toFloat() / segments
                val inRange = dotFrac in startFrac..endFrac
                drawCircle(
                    color = if (inRange) Color.White.copy(alpha = 0.72f) else colors.textTertiary,
                    radius = 2.dp.toPx(),
                    center = Offset(pad + trackWidth * dotFrac, centerY),
                )
            }
        }

        listOf(startX to startThumbSize.toPx(), endX to endThumbSize.toPx()).forEach { (cx, tPx) ->
            val center = Offset(cx, centerY)
            drawCircle(
                color = Color.Black.copy(alpha = 0.10f),
                radius = tPx / 2f + 1.dp.toPx(),
                center = center + Offset(0f, 1.dp.toPx()),
            )
            drawCircle(
                color = colors.sliderThumb,
                radius = tPx / 2f,
                center = center,
            )
            drawCircle(
                color = colors.sliderActive.copy(alpha = 0.85f),
                radius = tPx / 2f - 1.dp.toPx(),
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}
