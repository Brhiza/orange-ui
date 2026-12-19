package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.theme.OrangeTheme
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun resolveRatingValue(
    xPx: Float,
    totalWidthPx: Float,
    maxStars: Int,
    allowHalf: Boolean,
): Float {
    if (maxStars <= 0 || totalWidthPx <= 0f || !xPx.isFinite()) return 0f
    if (xPx <= 0f) return 0f
    val raw = (xPx / totalWidthPx) * maxStars
    val clamped = raw.coerceFiniteIn(0f, maxStars.toFloat())
    return if (allowHalf) {
        (clamped * 2f).roundToInt().toFloat() / 2f
    } else {
        ceil(clamped).coerceIn(1f, maxStars.toFloat())
    }
}

private fun fillStarPath(path: Path, cx: Float, cy: Float, outerR: Float) {
    path.reset()
    val innerR = outerR * 0.43f
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * cos(angleRad)).toFloat()
        val y = cy + (r * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}

/**
 * 原生绘制零依赖星级评分条，支持点按、横向拖拽调节整星/半星与非置灰只读展示。
 */
@Composable
fun OrangeRatingBar(
    rating: Float,
    onRatingChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    allowHalf: Boolean = true,
    starSize: Dp = 26.dp,
    spacing: Dp = 8.dp,
    activeColor: Color = OrangeTheme.colors.warning,
    inactiveColor: Color = OrangeTheme.colors.sliderTrack,
    enabled: Boolean = true,
    readOnly: Boolean = false,
) {
    val haptics = rememberOrangeHaptics()
    val safeMaxStars = maxStars.coerceAtLeast(1)
    val safeRating = rating.coerceFiniteIn(0f, safeMaxStars.toFloat())
    val latestRating by rememberUpdatedState(safeRating)
    val latestOnRatingChange by rememberUpdatedState(onRatingChange)
    val interactive = enabled && !readOnly
    var widthPx by remember { mutableFloatStateOf(0f) }
    val starPath = remember { Path() }
    val totalWidth = starSize * safeMaxStars + spacing * (safeMaxStars - 1).coerceAtLeast(0)

    fun updateFromPointer(x: Float) {
        val next = resolveRatingValue(x, widthPx, safeMaxStars, allowHalf)
        if (next != latestRating) {
            haptics.perform(OrangeHapticType.SegmentTick)
            latestOnRatingChange(next)
        }
    }

    val gestureMod = if (interactive) {
        Modifier
            .pointerInput(safeMaxStars, allowHalf) {
                detectTapGestures { pos -> updateFromPointer(pos.x) }
            }
            .pointerInput(safeMaxStars, allowHalf) {
                detectHorizontalDragGestures(
                    onDragStart = { pos -> updateFromPointer(pos.x) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        updateFromPointer(change.position.x)
                    },
                )
            }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .width(totalWidth)
            .height(starSize)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .then(gestureMod)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeRating,
                    range = 0f..safeMaxStars.toFloat(),
                )
                setProgress { target ->
                    if (!interactive) return@setProgress false
                    val clamped = target.coerceFiniteIn(0f, safeMaxStars.toFloat())
                    val snapped = if (allowHalf) {
                        (clamped * 2f).roundToInt() / 2f
                    } else {
                        clamped.roundToInt().toFloat()
                    }
                    haptics.perform(OrangeHapticType.SegmentTick)
                    latestOnRatingChange(snapped)
                    true
                }
            },
    ) {
        val starPx = starSize.toPx()
        val gapPx = spacing.toPx()
        val radius = starPx * 0.48f
        val cy = size.height / 2f

        for (i in 0 until safeMaxStars) {
            val left = i * (starPx + gapPx)
            val cx = left + starPx / 2f
            fillStarPath(starPath, cx, cy, radius)
            drawPath(path = starPath, color = inactiveColor)

            val fillFraction = (safeRating - i).coerceIn(0f, 1f)
            if (fillFraction > 0f) {
                clipRect(
                    left = left,
                    top = 0f,
                    right = left + starPx * fillFraction,
                    bottom = size.height,
                ) {
                    drawPath(path = starPath, color = activeColor)
                }
            }
        }
    }
}
