package com.orange.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal fun resolveRangeThumbSelection(
    targetFrac: Float,
    startFrac: Float,
    endFrac: Float,
): Int {
    val distStart = abs(targetFrac - startFrac)
    val distEnd = abs(targetFrac - endFrac)
    if (abs(distStart - distEnd) < 1e-4f && abs(endFrac - startFrac) < 1e-4f) {
        return if (targetFrac > endFrac) 2 else 1
    }
    return if (distStart <= distEnd) 1 else 2
}

/**
 * OriginOS 7 双拇指区间滑块，支持连续/分档吸附、重合防死锁与双端防交叉震动反馈。
 */
@Composable
fun OrangeRangeSlider(
    values: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    trackHeight: Dp = OrangeSpacing.SliderTrackHeight,
    activeTrackColor: Color? = null,
    inactiveTrackColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val isDark = OrangeTheme.isDark
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val haptics = rememberOrangeHaptics()
    val safeStartBound = if (valueRange.start.isFinite()) valueRange.start else 0f
    val safeEndBound = if (valueRange.endInclusive.isFinite()) valueRange.endInclusive else 1f
    val minVal = min(safeStartBound, safeEndBound)
    val maxVal = max(safeStartBound, safeEndBound)
    val safeRange = minVal..maxVal
    val safeSteps = steps.coerceAtLeast(0)

    val safeValuesStart = values.start.coerceFiniteIn(minVal, maxVal, fallback = minVal)
    val safeValuesEnd = values.endInclusive.coerceFiniteIn(safeValuesStart, maxVal, fallback = safeValuesStart)
    val safeValues = safeValuesStart..safeValuesEnd

    val latestValues by rememberUpdatedState(safeValues)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)

    var activeThumb by remember { mutableIntStateOf(0) } // 0 = 无，1 = 起点，2 = 终点
    var lastHapticBucket by remember { mutableIntStateOf(-1) }

    LaunchedEffect(enabled) {
        if (!enabled) activeThumb = 0
    }

    val startThumbSizeState = animateDpAsState(
        targetValue = if (activeThumb == 1) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "range_start_thumb",
    )
    val endThumbSizeState = animateDpAsState(
        targetValue = if (activeThumb == 2) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "range_end_thumb",
    )

    val startFrac = orangeNormalizeFraction(safeValuesStart, minVal, maxVal)
    val endFrac = orangeNormalizeFraction(safeValuesEnd, minVal, maxVal).coerceAtLeast(startFrac)
    val activeColor = activeTrackColor ?: colors.sliderActive
    val inactiveColor = inactiveTrackColor ?: colors.sliderTrack
    val thumbShadowColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f)

    fun mapOffsetToFraction(x: Float, width: Float, thumbPx: Float): Float {
        val usable = (width - thumbPx).coerceAtLeast(1f)
        val visualRaw = ((x - thumbPx / 2f) / usable).coerceFiniteIn(0f, 1f)
        val raw = orangeMirrorFractionIfRtl(visualRaw, isRtl)
        return if (safeSteps > 0) {
            val segments = safeSteps + 1
            (raw * segments).roundToInt().toFloat() / segments
        } else {
            raw
        }
    }

    fun emitRange(nextStartFrac: Float, nextEndFrac: Float, forceHaptic: Boolean, thumb: Int) {
        val clampedS = nextStartFrac.coerceFiniteIn(0f, 1f)
        val clampedE = nextEndFrac.coerceFiniteIn(clampedS, 1f)
        val sVal = orangeInterpolateValue(clampedS, minVal, maxVal)
        val eVal = orangeInterpolateValue(clampedE, minVal, maxVal).coerceAtLeast(sVal)
        if (safeSteps > 0) {
            val segments = safeSteps + 1
            val bucket = ((if (thumb == 1) clampedS else clampedE) * segments).roundToInt()
            if (forceHaptic || bucket != lastHapticBucket) {
                haptics.perform(OrangeHapticType.SegmentTick)
                lastHapticBucket = bucket
            }
        } else if (forceHaptic) {
            haptics.perform(OrangeHapticType.Tick)
        }
        latestOnValueChange(sVal..eVal)
    }

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .fillMaxWidth()
            .height(OrangeSpacing.MinTouchTarget)
            .orangeHoverFocus(cornerRadius = OrangeSpacing.MinTouchTarget / 2f, enabled = enabled)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = (safeValuesStart + safeValuesEnd) * 0.5f,
                    range = safeRange,
                    steps = safeSteps,
                )
                setProgress { target ->
                    if (!enabled) return@setProgress false
                    val targetFrac = orangeNormalizeFraction(target, minVal, maxVal)
                    val curS = orangeNormalizeFraction(latestValues.start, minVal, maxVal)
                    val curE = orangeNormalizeFraction(latestValues.endInclusive, minVal, maxVal).coerceAtLeast(curS)
                    val snapped = if (safeSteps > 0) {
                        val segments = safeSteps + 1
                        (targetFrac * segments).roundToInt().toFloat() / segments
                    } else {
                        targetFrac
                    }
                    val picked = resolveRangeThumbSelection(snapped, curS, curE)
                    if (picked == 1) {
                        emitRange(snapped.coerceAtMost(curE), curE, forceHaptic = true, thumb = 1)
                    } else {
                        emitRange(curS, snapped.coerceAtLeast(curS), forceHaptic = true, thumb = 2)
                    }
                    latestOnFinished?.invoke()
                    true
                }
            }
            .pointerInput(enabled, safeRange, safeSteps, isRtl) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                    val curS = orangeNormalizeFraction(latestValues.start, minVal, maxVal)
                    val curE = orangeNormalizeFraction(latestValues.endInclusive, minVal, maxVal).coerceAtLeast(curS)
                    val picked = resolveRangeThumbSelection(f, curS, curE)
                    if (picked == 1) {
                        emitRange(f.coerceAtMost(curE), curE, forceHaptic = true, thumb = 1)
                    } else {
                        emitRange(curS, f.coerceAtLeast(curS), forceHaptic = true, thumb = 2)
                    }
                    latestOnFinished?.invoke()
                }
            }
            .pointerInput(enabled, safeRange, safeSteps, isRtl) {
                if (!enabled) return@pointerInput
                try {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                            val curS = orangeNormalizeFraction(latestValues.start, minVal, maxVal)
                            val curE = orangeNormalizeFraction(latestValues.endInclusive, minVal, maxVal).coerceAtLeast(curS)
                            activeThumb = resolveRangeThumbSelection(f, curS, curE)
                            if (activeThumb == 1) {
                                emitRange(f.coerceAtMost(curE), curE, forceHaptic = true, thumb = 1)
                            } else {
                                emitRange(curS, f.coerceAtLeast(curS), forceHaptic = true, thumb = 2)
                            }
                        },
                        onDragEnd = {
                            activeThumb = 0
                            latestOnFinished?.invoke()
                        },
                        onDragCancel = {
                            activeThumb = 0
                            latestOnFinished?.invoke()
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val f = mapOffsetToFraction(change.position.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                            val curS = orangeNormalizeFraction(latestValues.start, minVal, maxVal)
                            val curE = orangeNormalizeFraction(latestValues.endInclusive, minVal, maxVal).coerceAtLeast(curS)
                            if (activeThumb == 1) {
                                emitRange(f.coerceAtMost(curE), curE, forceHaptic = false, thumb = 1)
                            } else if (activeThumb == 2) {
                                emitRange(curS, f.coerceAtLeast(curS), forceHaptic = false, thumb = 2)
                            }
                        },
                    )
                } finally {
                    activeThumb = 0
                }
            },
    ) {
        val trackH = trackHeight.toPx()
        val thumbBasePx = OrangeSpacing.SliderThumbSize.toPx()
        val pad = thumbBasePx / 2f
        val trackWidth = (size.width - thumbBasePx).coerceAtLeast(1f)
        val centerY = size.height / 2f
        val trackTop = centerY - trackH / 2f

        drawRoundRect(
            color = inactiveColor,
            topLeft = Offset(pad, trackTop),
            size = Size(trackWidth, trackH),
            cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
        )

        val startVisualFrac = orangeMirrorFractionIfRtl(startFrac, isRtl)
        val endVisualFrac = orangeMirrorFractionIfRtl(endFrac, isRtl)
        val startX = pad + trackWidth * startVisualFrac
        val endX = pad + trackWidth * endVisualFrac
        val activeLeft = min(startX, endX)
        val activeW = (max(startX, endX) - activeLeft).coerceAtLeast(0f)
        if (activeW > 0.5f) {
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(activeLeft, trackTop),
                size = Size(activeW, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            )
        }

        val visibleSegments = orangeVisibleStepSegments(safeSteps, trackWidth)
        if (visibleSegments > 0) {
            for (i in 0..visibleSegments) {
                val dotFrac = i.toFloat() / visibleSegments
                val dotVisualFrac = orangeMirrorFractionIfRtl(dotFrac, isRtl)
                val inRange = dotFrac in startFrac..endFrac
                drawCircle(
                    color = if (inRange) colors.onPrimary.copy(alpha = 0.72f) else colors.textTertiary,
                    radius = 2.dp.toPx(),
                    center = Offset(pad + trackWidth * dotVisualFrac, centerY),
                )
            }
        }

        val drawThumb = { cx: Float, tPx: Float ->
            val center = Offset(cx, centerY)
            drawCircle(
                color = thumbShadowColor,
                radius = tPx / 2f + 1.dp.toPx(),
                center = center + if (isDark) Offset.Zero else Offset(0f, 1.dp.toPx()),
            )
            drawCircle(
                color = colors.sliderThumb,
                radius = tPx / 2f,
                center = center,
            )
            drawCircle(
                color = activeColor.copy(alpha = 0.85f),
                radius = tPx / 2f - 1.dp.toPx(),
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
        drawThumb(startX, startThumbSizeState.value.toPx())
        drawThumb(endX, endThumbSizeState.value.toPx())
    }
}
