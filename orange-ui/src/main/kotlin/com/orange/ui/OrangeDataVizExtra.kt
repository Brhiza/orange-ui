package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

/** Segment descriptor for [OrangeComparisonBar]. */
@Immutable
data class OrangeSegmentItem(
    val label: String,
    val value: Float,
    val color: Color,
)

/** Ring metric descriptor for [OrangeMetricRing]. */
@Immutable
data class OrangeRingMetric(
    val label: String,
    val progress: Float,
    val valueLabel: String,
    val color: Color,
)

internal fun buildComparisonRatios(values: List<Float>): List<Float> {
    if (values.isEmpty()) return emptyList()
    val positive = values.map { it.coerceAtLeast(0f) }
    val sum = positive.sum()
    if (sum <= 0f) return List(values.size) { 0f }
    return positive.map { (it / sum).coerceIn(0f, 1f) }
}

/**
 * GitHub-style weekly activity heatmap grid rendered in G2 rounded cells.
 */
@Composable
fun OrangeHeatmapGrid(
    levels: List<Int>,
    modifier: Modifier = Modifier,
    columns: Int = 7,
    cellSpacing: Dp = 5.dp,
    activeColor: Color? = null,
    legendLowLabel: String = "低",
    legendHighLabel: String = "高",
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val baseColor = activeColor ?: colors.primary
    val safeCols = columns.coerceAtLeast(1)
    val rows = remember(levels, safeCols) { levels.chunked(safeCols) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(cellSpacing),
    ) {
        rows.forEach { rowValues ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(cellSpacing),
            ) {
                for (col in 0 until safeCols) {
                    val lvl = rowValues.getOrNull(col)?.coerceIn(0, 4) ?: -1
                    if (lvl < 0) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val cellColor = when (lvl) {
                            0 -> colors.sliderTrack.copy(alpha = 0.65f)
                            1 -> baseColor.copy(alpha = 0.28f)
                            2 -> baseColor.copy(alpha = 0.50f)
                            3 -> baseColor.copy(alpha = 0.74f)
                            else -> baseColor
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(G2RoundedCornerShape(6.dp))
                                .background(cellColor),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            BasicText(
                text = legendLowLabel,
                style = typography.listSummary.copy(fontSize = 11.sp, color = colors.textSecondary),
            )
            Spacer(modifier = Modifier.width(6.dp))
            (0..4).forEach { lvl ->
                val chipColor = when (lvl) {
                    0 -> colors.sliderTrack.copy(alpha = 0.65f)
                    1 -> baseColor.copy(alpha = 0.28f)
                    2 -> baseColor.copy(alpha = 0.50f)
                    3 -> baseColor.copy(alpha = 0.74f)
                    else -> baseColor
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(G2RoundedCornerShape(3.dp))
                        .background(chipColor),
                )
                if (lvl < 4) Spacer(modifier = Modifier.width(3.dp))
            }
            Spacer(modifier = Modifier.width(6.dp))
            BasicText(
                text = legendHighLabel,
                style = typography.listSummary.copy(fontSize = 11.sp, color = colors.textSecondary),
            )
        }
    }
}

/**
 * Multi-segment proportional horizontal pill bar with inline category legend.
 */
@Composable
fun OrangeComparisonBar(
    segments: List<OrangeSegmentItem>,
    modifier: Modifier = Modifier,
    barHeight: Dp = 12.dp,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val ratios = remember(segments) { buildComparisonRatios(segments.map { it.value }) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(G2RoundedCornerShape(barHeight / 2))
                .background(colors.sliderTrack),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            segments.forEachIndexed { index, segment ->
                val weight = ratios.getOrElse(index) { 0f }
                if (weight > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxHeight()
                            .background(segment.color),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            segments.forEachIndexed { index, segment ->
                val pct = ((ratios.getOrElse(index) { 0f }) * 100f).toInt()
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(G2RoundedCornerShape(4.dp))
                            .background(segment.color),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicText(
                        text = "${segment.label} $pct%",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Concentric three-ring fitness/telemetry indicator with side breakdown.
 */
@Composable
fun OrangeMetricRing(
    metrics: List<OrangeRingMetric>,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier,
    ringSize: Dp = 132.dp,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val capped = remember(metrics) { metrics.take(3) }
    val animated0 by animateFloatAsState(
        targetValue = capped.getOrNull(0)?.progress?.coerceIn(0f, 1f) ?: 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "ring0",
    )
    val animated1 by animateFloatAsState(
        targetValue = capped.getOrNull(1)?.progress?.coerceIn(0f, 1f) ?: 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "ring1",
    )
    val animated2 by animateFloatAsState(
        targetValue = capped.getOrNull(2)?.progress?.coerceIn(0f, 1f) ?: 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "ring2",
    )
    val animatedProgresses = listOf(animated0, animated1, animated2)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(ringSize)) {
                val strokePx = 10.dp.toPx()
                val ringGap = 4.dp.toPx()
                val baseDiameter = min(size.width, size.height) - strokePx
                capped.forEachIndexed { idx, metric ->
                    val diameter = (baseDiameter - idx * (strokePx + ringGap) * 2f).coerceAtLeast(strokePx)
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    drawArc(
                        color = metric.color.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                    val prog = animatedProgresses.getOrElse(idx) { 0f }
                    if (prog > 0f) {
                        drawArc(
                            color = metric.color,
                            startAngle = -90f,
                            sweepAngle = 360f * prog,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText(
                    text = centerValue,
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    ),
                )
                BasicText(
                    text = centerLabel,
                    style = typography.listSummary.copy(fontSize = 10.sp, color = colors.textSecondary),
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            capped.forEach { metric ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(G2RoundedCornerShape(5.dp))
                            .background(metric.color),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicText(
                        text = metric.label,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(color = colors.textPrimary),
                    )
                    BasicText(
                        text = metric.valueLabel,
                        style = typography.listSummary.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary,
                        ),
                    )
                }
            }
        }
    }
}
