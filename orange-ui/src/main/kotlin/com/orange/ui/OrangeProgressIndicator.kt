package com.orange.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import kotlin.math.sin

/**
 * OriginOS 7 确定进度条。
 */
@Composable
fun OrangeLinearProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = OrangeTheme.colors.primary,
    trackColor: Color = OrangeTheme.colors.sliderTrack,
    height: Dp = 6.dp,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = OrangeMotion.snappySpring(),
        label = "linear_progress",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = progress.coerceIn(0f, 1f),
                    range = 0f..1f,
                )
            },
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(radius, radius),
        )
        val fillW = (size.width * animated).coerceAtLeast(if (animated > 0f) size.height else 0f)
        if (fillW > 0f) {
            drawRoundRect(
                color = color,
                size = Size(fillW.coerceAtMost(size.width), size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}

/**
 * OriginOS 7 不确定流动线性进度条。
 */
@Composable
fun OrangeLinearProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = OrangeTheme.colors.primary,
    trackColor: Color = OrangeTheme.colors.sliderTrack,
    height: Dp = 6.dp,
) {
    val transition = rememberInfiniteTransition(label = "linear_indeterminate")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "linear_phase",
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(radius, radius),
        )
        val barWidth = size.width * (0.24f + 0.16f * sin(phase * Math.PI).toFloat())
        val startX = -barWidth + (size.width + barWidth) * phase
        val clampedStart = startX.coerceIn(0f, size.width)
        val clampedEnd = (startX + barWidth).coerceIn(0f, size.width)
        if (clampedEnd > clampedStart) {
            drawRoundRect(
                color = color,
                topLeft = Offset(clampedStart, 0f),
                size = Size(clampedEnd - clampedStart, size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}

/**
 * OriginOS 7 确定环形进度指示器。
 */
@Composable
fun OrangeCircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    strokeWidth: Dp = 3.dp,
    color: Color = OrangeTheme.colors.primary,
    trackColor: Color = OrangeTheme.colors.sliderTrack,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = OrangeMotion.snappySpring(),
        label = "circular_progress",
    )
    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = progress.coerceIn(0f, 1f),
                    range = 0f..1f,
                )
            },
    ) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = stroke,
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * animated,
            useCenter = false,
            style = stroke,
        )
    }
}

/**
 * OriginOS 7 不确定旋转环形加载指示器。
 */
@Composable
fun OrangeCircularProgressIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    strokeWidth: Dp = 3.dp,
    color: Color = OrangeTheme.colors.primary,
    trackColor: Color = OrangeTheme.colors.sliderTrack,
) {
    val transition = rememberInfiniteTransition(label = "circular_indeterminate")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "circular_rotation",
    )
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = stroke,
        )
        drawArc(
            color = color,
            startAngle = rotation - 90f,
            sweepAngle = 250f,
            useCenter = false,
            style = stroke,
        )
    }
}
