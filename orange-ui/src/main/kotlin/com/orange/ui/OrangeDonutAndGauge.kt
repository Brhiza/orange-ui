package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import kotlin.math.min

/** Slice descriptor for [OrangeDonutChart]. */
@Immutable
data class OrangeDonutSlice(
    val label: String,
    val value: Float,
    val color: Color,
)

internal fun buildDonutSweepAngles(
    values: List<Float>,
    totalSweep: Float = 360f,
    gapDegrees: Float = 0f,
): List<Float> {
    if (values.isEmpty()) return emptyList()
    val positive = values.map { it.coerceAtLeast(0f) }
    val sum = positive.sum()
    if (sum <= 0f) return List(values.size) { 0f }
    val nonZeroCount = positive.count { it > 0f }
    val effectiveGap = if (nonZeroCount > 1) gapDegrees.coerceAtLeast(0f) else 0f
    val available = (totalSweep - effectiveGap * nonZeroCount).coerceAtLeast(0f)
    return positive.map { v -> if (v <= 0f) 0f else available * (v / sum) }
}

/**
 * Multi-segment ring donut chart with center summary and inline legend.
 */
@Composable
fun OrangeDonutChart(
    slices: List<OrangeDonutSlice>,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier,
    ringSize: Dp = 132.dp,
    strokeWidth: Dp = 16.dp,
    gapDegrees: Float = 5f,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val sweeps = remember(slices, gapDegrees) {
        buildDonutSweepAngles(slices.map { it.value }, totalSweep = 360f, gapDegrees = gapDegrees)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(ringSize)) {
                val strokePx = strokeWidth.toPx()
                val arcDiameter = min(size.width, size.height) - strokePx
                val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
                val arcSize = Size(arcDiameter, arcDiameter)
                drawArc(
                    color = colors.sliderTrack,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                var startAngle = -90f
                slices.forEachIndexed { index, slice ->
                    val sweep = sweeps.getOrElse(index) { 0f }
                    if (sweep > 0f) {
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                        startAngle += sweep + if (slices.count { it.value > 0f } > 1) gapDegrees else 0f
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText(
                    text = centerValue,
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary),
                )
                BasicText(
                    text = centerLabel,
                    style = typography.listSummary.copy(fontSize = 11.sp, color = colors.textSecondary),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val total = remember(slices) { slices.sumOf { it.value.coerceAtLeast(0f).toDouble() }.toFloat().coerceAtLeast(1f) }
            slices.forEach { slice ->
                val pct = ((slice.value.coerceAtLeast(0f) / total) * 100f).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(G2RoundedCornerShape(5.dp))
                            .background(slice.color),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicText(
                        text = slice.label,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(color = colors.textPrimary),
                    )
                    BasicText(
                        text = "$pct%",
                        style = typography.listSummary.copy(fontWeight = FontWeight.SemiBold, color = colors.textSecondary),
                    )
                }
            }
        }
    }
}

/**
 * Semi-circular 240-degree arc gauge for dashboard scores and capacity telemetry.
 */
@Composable
fun OrangeGauge(
    progress: Float,
    valueText: String,
    label: String,
    modifier: Modifier = Modifier,
    gaugeSize: Dp = 148.dp,
    strokeWidth: Dp = 14.dp,
    accentColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "orangeGaugeProgress",
    )
    val activeColor = accentColor ?: colors.primary

    Box(
        modifier = modifier.size(gaugeSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(gaugeSize)) {
            val strokePx = strokeWidth.toPx()
            val arcDiameter = min(size.width, size.height) - strokePx
            val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
            val arcSize = Size(arcDiameter, arcDiameter)
            drawArc(
                color = colors.sliderTrack,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = 150f,
                    sweepAngle = 240f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(
            modifier = Modifier.padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = valueText,
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary),
            )
            Spacer(modifier = Modifier.height(2.dp))
            BasicText(
                text = label,
                style = typography.listSummary.copy(fontSize = 12.sp, color = colors.textSecondary),
            )
        }
    }
}
