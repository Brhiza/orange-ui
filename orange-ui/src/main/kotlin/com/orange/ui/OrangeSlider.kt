package com.orange.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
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
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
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

/**
 * 控制子树内的 [OrangeSlider] 是否默认启用“纵向滚动让位”手势仲裁（适合放入 `verticalScroll` 侧栏与底表）。
 */
val LocalOrangeScrollSafeSlider = compositionLocalOf { false }

internal fun applyBipolarDetent(
    fraction: Float,
    centerFraction: Float,
    detent: Float,
): Float = if (detent > 0f && abs(fraction - centerFraction) <= detent + 1e-5f) centerFraction else fraction

/**
 * OriginOS 7 滑块（对应 `VGearSeekbar`），支持连续调节、可选档位吸附刻度、双向零点磁吸、渐变轨道与 TalkBack 调节。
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
    scrollSafe: Boolean = LocalOrangeScrollSafeSlider.current,
    onDragStart: (() -> Unit)? = null,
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
    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val latestOnReset by rememberUpdatedState(onDoubleTapReset)
    val hasDoubleTapReset = onDoubleTapReset != null
    var dragging by remember { mutableStateOf(false) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }
    var wasAtBoundary by remember { mutableStateOf(false) }
    var wasAtCenter by remember { mutableStateOf(false) }

    LaunchedEffect(enabled) {
        if (!enabled) dragging = false
    }

    val thumbSize by animateDpAsState(
        targetValue = if (dragging) 25.dp else OrangeSpacing.SliderThumbSize,
        animationSpec = OrangeMotion.snappySpring(),
        label = "slider_thumb_size",
    )

    val safeStart = if (valueRange.start.isFinite()) valueRange.start else 0f
    val safeEnd = if (valueRange.endInclusive.isFinite()) valueRange.endInclusive else 1f
    val minVal = min(safeStart, safeEnd)
    val maxVal = max(safeStart, safeEnd)
    val safeRange = minVal..maxVal
    val safeSteps = steps.coerceAtLeast(0)
    val span = (maxVal - minVal).coerceAtLeast(1e-6f)
    val safeValue = value.coerceFiniteIn(minVal, maxVal, fallback = minVal)
    val centerFraction = bipolarCenter?.let { ((it - minVal) / span).coerceFiniteIn(0f, 1f) }
    val activeColor = activeTrackColor ?: colors.sliderActive
    val inactiveColor = inactiveTrackColor ?: colors.sliderTrack

    fun mapOffsetToFraction(x: Float, width: Float, thumbPx: Float): Float {
        val usable = (width - thumbPx).coerceAtLeast(1f)
        val raw = ((x - thumbPx / 2f) / usable).coerceFiniteIn(0f, 1f)
        val stepped = if (safeSteps > 0) {
            val segments = safeSteps + 1
            (raw * segments).roundToInt().toFloat() / segments
        } else {
            raw
        }
        return if (centerFraction != null && safeSteps == 0) {
            applyBipolarDetent(stepped, centerFraction, detentFraction)
        } else {
            stepped
        }
    }

    fun emitAndHaptic(snappedFraction: Float, fromTap: Boolean) {
        val clampedFrac = snappedFraction.coerceFiniteIn(0f, 1f)
        val mapped = (minVal + span * clampedFrac).coerceIn(minVal, maxVal)
        if (safeSteps > 0) {
            val stepIdx = (clampedFrac * (safeSteps + 1)).roundToInt()
            if (fromTap || stepIdx != lastHapticStep) {
                haptics.perform(OrangeHapticType.SegmentTick)
                lastHapticStep = stepIdx
            }
        } else {
            val atEdge = clampedFrac <= 0.001f || clampedFrac >= 0.999f
            val atCenter = centerFraction != null && abs(clampedFrac - centerFraction) <= 1e-4f
            if (fromTap || (atEdge && !wasAtBoundary) || (atCenter && !wasAtCenter)) {
                haptics.perform(OrangeHapticType.Tick)
            }
            wasAtBoundary = atEdge
            wasAtCenter = atCenter
        }
        latestOnValueChange(mapped)
    }

    val fraction = ((safeValue - minVal) / span).coerceFiniteIn(0f, 1f)

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .fillMaxWidth()
            .height(34.dp)
            .orangeHoverFocus(cornerRadius = 17.dp, enabled = enabled)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeValue,
                    range = safeRange,
                    steps = safeSteps,
                )
                setProgress { targetValue ->
                    if (!enabled) return@setProgress false
                    val clamped = targetValue.coerceFiniteIn(minVal, maxVal, fallback = safeValue)
                    val targetFrac = ((clamped - minVal) / span).coerceFiniteIn(0f, 1f)
                    val snappedFrac = if (safeSteps > 0) {
                        val segments = safeSteps + 1
                        (targetFrac * segments).roundToInt().toFloat() / segments
                    } else {
                        targetFrac
                    }
                    emitAndHaptic(snappedFrac, fromTap = true)
                    latestOnFinished?.invoke()
                    true
                }
            }
            .pointerInput(enabled, safeRange, safeSteps, bipolarCenter, detentFraction, hasDoubleTapReset) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onTap = { offset ->
                        latestOnDragStart?.invoke()
                        val f = mapOffsetToFraction(offset.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                        emitAndHaptic(f, fromTap = true)
                        latestOnFinished?.invoke()
                    },
                    onDoubleTap = if (hasDoubleTapReset) {
                        {
                            latestOnDragStart?.invoke()
                            haptics.perform(OrangeHapticType.Confirm)
                            latestOnReset?.invoke()
                            latestOnFinished?.invoke()
                        }
                    } else null,
                )
            }
            .pointerInput(enabled, safeRange, safeSteps, bipolarCenter, detentFraction, scrollSafe) {
                if (!enabled) return@pointerInput
                if (scrollSafe) {
                    val slop = viewConfiguration.touchSlop
                    try {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val pointerId = down.id
                            var totalDx = 0f
                            var totalDy = 0f
                            var locked = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!change.pressed) {
                                    break
                                }
                                if (!locked) {
                                    val delta = change.position - change.previousPosition
                                    totalDx += delta.x
                                    totalDy += delta.y
                                    if (abs(totalDy) > slop && abs(totalDy) > abs(totalDx)) {
                                        // Yield immediately to parent vertical scroll container
                                        return@awaitEachGesture
                                    }
                                    if (abs(totalDx) > slop && abs(totalDx) >= abs(totalDy)) {
                                        locked = true
                                        dragging = true
                                        latestOnDragStart?.invoke()
                                        change.consume()
                                        val f = mapOffsetToFraction(change.position.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                                        emitAndHaptic(f, fromTap = true)
                                    }
                                } else {
                                    change.consume()
                                    val f = mapOffsetToFraction(change.position.x, size.width.toFloat(), OrangeSpacing.SliderThumbSize.toPx())
                                    emitAndHaptic(f, fromTap = false)
                                }
                            }
                            if (locked) {
                                dragging = false
                                latestOnFinished?.invoke()
                            }
                        }
                    } finally {
                        dragging = false
                    }
                } else {
                    try {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                dragging = true
                                latestOnDragStart?.invoke()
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
                    } finally {
                        dragging = false
                    }
                }
            },
    ) {
        val trackH = trackHeight.toPx()
        val thumbPx = thumbSize.toPx()
        val pad = thumbPx / 2f
        val trackWidth = (size.width - thumbPx).coerceAtLeast(1f)
        val centerY = size.height / 2f
        val trackTop = centerY - trackH / 2f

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

        if (centerFraction != null) {
            val zeroX = pad + trackWidth * centerFraction
            drawRoundRect(
                color = colors.textSecondary.copy(alpha = 0.65f),
                topLeft = Offset(zeroX - 1.dp.toPx(), centerY - trackH * 0.72f),
                size = Size(2.dp.toPx(), trackH * 1.44f),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            )
        }

        if (safeSteps > 0) {
            val segments = safeSteps + 1
            for (i in 0..segments) {
                val dotFrac = i.toFloat() / segments
                val dotX = pad + trackWidth * dotFrac
                drawCircle(
                    color = if (dotFrac <= fraction) colors.onPrimary.copy(alpha = 0.72f) else colors.textTertiary,
                    radius = 2.dp.toPx(),
                    center = Offset(dotX, centerY),
                )
            }
        }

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
