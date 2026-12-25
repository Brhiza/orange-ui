package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.core.theme.withTabularNums
import kotlin.math.min
import kotlin.math.roundToInt

/** Slice descriptor for [OrangeDonutChart]. */
@Immutable
data class OrangeDonutSlice(
    val label: String,
    val value: Float,
    val color: Color,
)

private fun resolveEffectiveDonutGap(values: List<Float>, totalSweep: Float, gapDegrees: Float): Float {
    val nonZeroCount = values.count { it.isFinite() && it > 0f }
    if (nonZeroCount <= 1) return 0f
    val maxTotalGap = (totalSweep.coerceAtLeast(0f) * 0.6f)
    return gapDegrees.coerceFiniteIn(0f, maxTotalGap / nonZeroCount)
}

internal fun buildDonutSweepAngles(
    values: List<Float>,
    totalSweep: Float = 360f,
    gapDegrees: Float = 0f,
): List<Float> {
    if (values.isEmpty()) return emptyList()
    val safeTotalSweep = totalSweep.coerceFiniteIn(0f, 360f)
    val positive = values.map { if (it.isFinite() && it > 0f) it.toDouble() else 0.0 }
    val sum = positive.sum()
    if (sum <= 0.0 || !sum.isFinite()) return List(values.size) { 0f }
    val nonZeroCount = positive.count { it > 0.0 }
    val effectiveGap = resolveEffectiveDonutGap(values, safeTotalSweep, gapDegrees)
    val available = (safeTotalSweep - effectiveGap * nonZeroCount).coerceAtLeast(0f)
    return positive.map { v -> if (v <= 0.0) 0f else (available * (v / sum)).toFloat().coerceFiniteIn(0f, safeTotalSweep) }
}

internal fun buildDonutPercentages(values: List<Float>): List<Int> {
    if (values.isEmpty()) return emptyList()
    val positive = values.map { if (it.isFinite() && it > 0f) it.toDouble() else 0.0 }
    val total = positive.sum()
    if (total <= 0.0 || !total.isFinite()) return List(values.size) { 0 }
    return positive.map { ((it / total) * 100.0).roundToInt().coerceIn(0, 100) }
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
    val legendDotShape = remember { G2RoundedCornerShape(5.dp) }
    val rawValues = remember(slices) { slices.map { it.value } }
    val effectiveGap = remember(rawValues, gapDegrees) {
        resolveEffectiveDonutGap(rawValues, totalSweep = 360f, gapDegrees = gapDegrees)
    }
    val sweeps = remember(rawValues, effectiveGap) {
        buildDonutSweepAngles(rawValues, totalSweep = 360f, gapDegrees = effectiveGap)
    }
    val percentages = remember(rawValues) { buildDonutPercentages(rawValues) }

    val summaryDescription = remember(centerLabel, centerValue, slices, percentages) {
        buildString {
            append("$centerLabel $centerValue")
            slices.forEachIndexed { idx, slice ->
                append(", ${slice.label} ${percentages.getOrElse(idx) { 0 }}%")
            }
        }
    }
    val trackColor = colors.sliderTrack

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = summaryDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center,
        ) {
            Spacer(
                modifier = Modifier
                    .size(ringSize)
                    .drawWithCache {
                        val strokePx = strokeWidth.toPx().coerceAtLeast(1f)
                        val arcDiameter = (min(size.width, size.height) - strokePx).coerceAtLeast(1f)
                        val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
                        val arcSize = Size(arcDiameter, arcDiameter)
                        val roundStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                        val buttStroke = Stroke(width = strokePx, cap = StrokeCap.Butt)
                        val singleCapDeg = Math.toDegrees((strokePx / arcDiameter).toDouble()).toFloat()
                        val nonZeroCount = sweeps.count { it > 0f }

                        onDrawBehind {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = roundStroke,
                            )
                            var startAngle = -90f
                            slices.forEachIndexed { index, slice ->
                                val sweep = sweeps.getOrElse(index) { 0f }
                                if (sweep > 0f) {
                                    val useRoundCap = nonZeroCount <= 1 || sweep > singleCapDeg * 2f + 1.5f
                                    val drawStart = if (useRoundCap && nonZeroCount > 1) startAngle + singleCapDeg else startAngle
                                    val drawSweep = if (useRoundCap && nonZeroCount > 1) (sweep - singleCapDeg * 2f).coerceAtLeast(0.5f) else sweep
                                    drawArc(
                                        color = slice.color,
                                        startAngle = drawStart,
                                        sweepAngle = drawSweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = if (useRoundCap) roundStroke else buttStroke,
                                    )
                                    startAngle += sweep + effectiveGap
                                }
                            }
                        }
                    },
            )
            Column(
                modifier = Modifier.padding(horizontal = strokeWidth + 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    text = centerValue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary).withTabularNums(),
                )
                BasicText(
                    text = centerLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = typography.listSummary.copy(fontSize = 11.sp, color = colors.textSecondary),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            slices.forEachIndexed { index, slice ->
                val pct = percentages.getOrElse(index) { 0 }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(legendDotShape)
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
                    Spacer(modifier = Modifier.width(4.dp))
                    BasicText(
                        text = "$pct%",
                        maxLines = 1,
                        style = typography.listSummary.copy(fontWeight = FontWeight.SemiBold, color = colors.textSecondary).withTabularNums(),
                    )
                }
            }
        }
    }
}

/**
 * 只读 240° 仪表盘弧形刻度指示器（用于看板评分与容量概览；如需交互式参数旋钮请使用 [OrangeCircularGauge] / [OrangeParameterDial]）。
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
    val clamped = progress.coerceFiniteIn(0f, 1f)
    val animatedProgressState = animateFloatAsState(
        targetValue = clamped,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "orangeGaugeProgress",
    )
    val activeColor = accentColor ?: colors.primary

    val trackColor = colors.sliderTrack

    Box(
        modifier = modifier
            .size(gaugeSize)
            .clearAndSetSemantics { contentDescription = "$label $valueText" },
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            modifier = Modifier
                .size(gaugeSize)
                .drawWithCache {
                    val strokePx = strokeWidth.toPx().coerceAtLeast(1f)
                    val arcDiameter = (min(size.width, size.height) - strokePx).coerceAtLeast(1f)
                    val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
                    val arcSize = Size(arcDiameter, arcDiameter)
                    val roundStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                    onDrawBehind {
                        drawArc(
                            color = trackColor,
                            startAngle = 150f,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = roundStroke,
                        )
                        val safeProgress = animatedProgressState.value.coerceFiniteIn(0f, 1f)
                        if (safeProgress > 0f) {
                            drawArc(
                                color = activeColor,
                                startAngle = 150f,
                                sweepAngle = 240f * safeProgress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = roundStroke,
                            )
                        }
                    }
                },
        )
        Column(
            modifier = Modifier.padding(top = 8.dp, start = strokeWidth + 4.dp, end = strokeWidth + 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = valueText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary).withTabularNums(),
            )
            Spacer(modifier = Modifier.height(2.dp))
            BasicText(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = typography.listSummary.copy(fontSize = 12.sp, color = colors.textSecondary),
            )
        }
    }
}
