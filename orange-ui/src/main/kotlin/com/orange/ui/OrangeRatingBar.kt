package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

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
    val verts = ORANGE_UNIT_STAR_VERTICES
    for (i in 0 until 10) {
        val x = cx + verts[i * 2] * outerR
        val y = cy + verts[i * 2 + 1] * outerR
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
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val safeMaxStars = maxStars.coerceAtLeast(1)
    val safeRating = rating.coerceFiniteIn(0f, safeMaxStars.toFloat())
    val latestRating by rememberUpdatedState(safeRating)
    val latestOnRatingChange by rememberUpdatedState(onRatingChange)
    val interactive = enabled && !readOnly
    var widthPx by remember { mutableFloatStateOf(0f) }
    val starPath = remember { Path() }
    val totalWidth = (starSize * safeMaxStars + spacing * (safeMaxStars - 1).coerceAtLeast(0))
        .coerceAtLeast(OrangeSpacing.MinTouchTarget)
    val touchHeight = starSize.coerceAtLeast(OrangeSpacing.MinTouchTarget)
    val progressSteps = if (allowHalf) safeMaxStars * 2 - 1 else (safeMaxStars - 1).coerceAtLeast(0)

    fun updateFromPointer(x: Float) {
        val logicalX = if (isRtl) (widthPx - x) else x
        val next = resolveRatingValue(logicalX, widthPx, safeMaxStars, allowHalf)
        if (next != latestRating) {
            haptics.perform(OrangeHapticType.SegmentTick)
            latestOnRatingChange(next)
        }
    }

    val gestureMod = if (interactive) {
        Modifier
            .pointerInput(safeMaxStars, allowHalf, isRtl) {
                detectTapGestures { pos -> updateFromPointer(pos.x) }
            }
            .pointerInput(safeMaxStars, allowHalf, isRtl) {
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
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .width(totalWidth)
            .height(touchHeight)
            .orangeHoverFocus(cornerRadius = 10.dp, enabled = interactive)
            .onKeyEvent { keyEvent ->
                if (!interactive || keyEvent.type != KeyEventType.KeyDown) return@onKeyEvent false
                val dir = when (keyEvent.key) {
                    Key.DirectionRight -> if (isRtl) -1f else 1f
                    Key.DirectionLeft -> if (isRtl) 1f else -1f
                    else -> return@onKeyEvent false
                }
                val step = if (allowHalf) 0.5f else 1f
                val next = (latestRating + dir * step).coerceFiniteIn(0f, safeMaxStars.toFloat())
                if (next != latestRating) {
                    haptics.perform(OrangeHapticType.SegmentTick)
                    latestOnRatingChange(next)
                }
                true
            }
            .focusable(enabled = interactive)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .then(gestureMod)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeRating,
                    range = 0f..safeMaxStars.toFloat(),
                    steps = progressSteps,
                )
                stateDescription = String.format(
                    Locale.ROOT,
                    strings.ratingStarsTemplate,
                    "${safeRating}/${safeMaxStars}",
                )
                setProgress { target ->
                    if (!interactive) return@setProgress false
                    val snapped = orangeSnapRatingProgress(target, safeMaxStars, allowHalf)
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
        val contentWidth = starPx * safeMaxStars + gapPx * (safeMaxStars - 1).coerceAtLeast(0)
        val startOffset = ((size.width - contentWidth) / 2f).coerceAtLeast(0f)

        for (i in 0 until safeMaxStars) {
            val visualIdx = if (isRtl) (safeMaxStars - 1 - i) else i
            val left = startOffset + visualIdx * (starPx + gapPx)
            val cx = left + starPx / 2f
            fillStarPath(starPath, cx, cy, radius)
            drawPath(path = starPath, color = inactiveColor)

            val fillFraction = (safeRating - i).coerceIn(0f, 1f)
            if (fillFraction > 0f) {
                val clipLeft = if (isRtl) left + starPx * (1f - fillFraction) else left
                val clipRight = if (isRtl) left + starPx else left + starPx * fillFraction
                clipRect(
                    left = clipLeft,
                    top = 0f,
                    right = clipRight,
                    bottom = size.height,
                ) {
                    drawPath(path = starPath, color = activeColor)
                }
            }
        }
    }
}
