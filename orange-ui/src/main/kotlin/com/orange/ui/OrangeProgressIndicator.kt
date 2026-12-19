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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import kotlin.math.sin

/**
 * OriginOS 7 确定线性进度条（内置 `NaN`/`Infinity` 防护与 RTL 镜像）。
 */
@Composable
fun OrangeLinearProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = OrangeTheme.colors.primary,
    trackColor: Color = OrangeTheme.colors.sliderTrack,
    height: Dp = 6.dp,
) {
    val safeProgress = progress.coerceFiniteIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = OrangeMotion.snappySpring(),
        label = "linear_progress",
    )
    val clampedAnimated = animated.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeProgress,
                    range = 0f..1f,
                )
            },
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(radius, radius),
        )
        val fillW = (size.width * clampedAnimated)
            .coerceAtLeast(if (clampedAnimated > 0f) size.height else 0f)
            .coerceAtMost(size.width)
        if (fillW > 0f) {
            val startX = if (layoutDirection == LayoutDirection.Rtl) size.width - fillW else 0f
            drawRoundRect(
                color = color,
                topLeft = Offset(startX, 0f),
                size = Size(fillW, size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}

/**
 * OriginOS 7 不确定流动线性进度条（支持 RTL 与 `Indeterminate` 语义）。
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
            .height(height)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(radius, radius),
        )
        val barWidth = size.width * (0.24f + 0.16f * sin(phase * Math.PI).toFloat())
        val rawStart = -barWidth + (size.width + barWidth) * phase
        val clampedStart = rawStart.coerceIn(0f, size.width)
        val clampedEnd = (rawStart + barWidth).coerceIn(0f, size.width)
        val drawW = clampedEnd - clampedStart
        if (drawW > 0f) {
            val startX = if (layoutDirection == LayoutDirection.Rtl) {
                size.width - clampedEnd
            } else {
                clampedStart
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(startX, 0f),
                size = Size(drawW, size.height),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}

/**
 * OriginOS 7 确定环形进度指示器（内缩 `strokeWidth / 2` 防止边缘裁切，内置 `NaN` 防护）。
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
    val safeProgress = progress.coerceFiniteIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = safeProgress,
        animationSpec = OrangeMotion.snappySpring(),
        label = "circular_progress",
    )
    val clampedAnimated = animated.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = safeProgress,
                    range = 0f..1f,
                )
            },
    ) {
        val strokePx = strokeWidth.toPx().coerceAtMost(this.size.minDimension * 0.5f)
        val inset = strokePx * 0.5f
        val arcSize = Size(
            (this.size.width - strokePx).coerceAtLeast(0f),
            (this.size.height - strokePx).coerceAtLeast(0f),
        )
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * clampedAnimated,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
    }
}

/**
 * OriginOS 7 不确定旋转环形加载指示器（内缩描边 + `Indeterminate` 语义）。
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
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate },
    ) {
        val strokePx = strokeWidth.toPx().coerceAtMost(this.size.minDimension * 0.5f)
        val inset = strokePx * 0.5f
        val arcSize = Size(
            (this.size.width - strokePx).coerceAtLeast(0f),
            (this.size.height - strokePx).coerceAtLeast(0f),
        )
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
        drawArc(
            color = color,
            startAngle = rotation - 90f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
    }
}
