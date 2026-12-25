package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
    val positive = values.map { if (it.isFinite() && it > 0f) it.toDouble() else 0.0 }
    val sum = positive.sum()
    if (sum <= 0.0 || !sum.isFinite()) return List(values.size) { 0f }
    return positive.map { (it / sum).toFloat().coerceFiniteIn(0f, 1f) }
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
    legendLowLabel: String = if (OrangeTheme.strings.isChineseLocale()) "低" else "Low",
    legendHighLabel: String = if (OrangeTheme.strings.isChineseLocale()) "高" else "High",
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val isZh = strings.isChineseLocale()
    val typography = OrangeTheme.typography
    val isDark = OrangeTheme.isDark
    val baseColor = activeColor ?: colors.primary
    val emptyCellColor = if (isDark) Color(0x18FFFFFF) else Color(0x0E000000)
    val safeCols = columns.coerceAtLeast(1)
    val rows = remember(levels, safeCols) { levels.chunked(safeCols) }
    val cellShape = remember { G2RoundedCornerShape(6.dp) }
    val chipShape = remember { G2RoundedCornerShape(3.dp) }
    val isDenseGrid = safeCols > 14

    val heatmapDescription = remember(levels.size, legendLowLabel, legendHighLabel, isZh) {
        if (isZh) {
            "活跃热力图，共 ${levels.size} 格，$legendLowLabel 至 $legendHighLabel"
        } else {
            "Activity heatmap, ${levels.size} cells, $legendLowLabel to $legendHighLabel"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = heatmapDescription },
        verticalArrangement = Arrangement.spacedBy(cellSpacing),
    ) {
        Column(
            modifier = if (isDenseGrid) {
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            },
            verticalArrangement = Arrangement.spacedBy(cellSpacing),
        ) {
            rows.forEach { rowValues ->
                Row(
                    modifier = if (isDenseGrid) Modifier else Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                ) {
                    for (col in 0 until safeCols) {
                        val lvl = rowValues.getOrNull(col)?.coerceIn(0, 4) ?: -1
                        if (lvl < 0) {
                            Spacer(modifier = if (isDenseGrid) Modifier.size(12.dp) else Modifier.weight(1f))
                        } else {
                            val cellColor = when (lvl) {
                                0 -> emptyCellColor
                                1 -> baseColor.copy(alpha = 0.28f)
                                2 -> baseColor.copy(alpha = 0.50f)
                                3 -> baseColor.copy(alpha = 0.74f)
                                else -> baseColor
                            }
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (isDenseGrid) {
                                            Modifier.size(12.dp)
                                        } else {
                                            Modifier.weight(1f).aspectRatio(1f)
                                        },
                                    )
                                    .clip(cellShape)
                                    .background(cellColor),
                            )
                        }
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
                    0 -> emptyCellColor
                    1 -> baseColor.copy(alpha = 0.28f)
                    2 -> baseColor.copy(alpha = 0.50f)
                    3 -> baseColor.copy(alpha = 0.74f)
                    else -> baseColor
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(chipShape)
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
 * Multi-segment proportional horizontal pill bar with wrapping inline category legend.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrangeComparisonBar(
    segments: List<OrangeSegmentItem>,
    modifier: Modifier = Modifier,
    barHeight: Dp = 12.dp,
) {
    if (segments.isEmpty()) return
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val barShape = remember(barHeight) { G2RoundedCornerShape(barHeight / 2) }
    val dotShape = remember { G2RoundedCornerShape(4.dp) }
    val ratios = remember(segments) { buildComparisonRatios(segments.map { it.value }) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(barShape)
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

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            segments.forEachIndexed { index, segment ->
                val pct = ((ratios.getOrElse(index) { 0f }) * 100f).toInt()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(dotShape)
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
                        ).withTabularNums(),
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
    val dotShape = remember { G2RoundedCornerShape(5.dp) }
    val capped = remember(metrics) { metrics.take(3) }
    val strokeDp = if (capped.size >= 3) 8.dp else 10.dp
    val ringGapDp = if (capped.size >= 3) 3.dp else 4.dp
    val animated0State = animateFloatAsState(
        targetValue = capped.getOrNull(0)?.progress?.coerceFiniteIn(0f, 1f) ?: 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "ring0",
    )
    val animated1State = animateFloatAsState(
        targetValue = capped.getOrNull(1)?.progress?.coerceFiniteIn(0f, 1f) ?: 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "ring1",
    )
    val animated2State = animateFloatAsState(
        targetValue = capped.getOrNull(2)?.progress?.coerceFiniteIn(0f, 1f) ?: 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "ring2",
    )
    val centerPad = ((strokeDp + ringGapDp) * capped.size + 4.dp).coerceAtMost(ringSize * 0.34f)

    val summaryDescription = remember(centerLabel, centerValue, capped) {
        buildString {
            append("$centerLabel $centerValue")
            capped.forEach { append(", ${it.label} ${it.valueLabel}") }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = summaryDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center,
        ) {
            Spacer(
                modifier = Modifier
                    .size(ringSize)
                    .drawWithCache {
                        val strokePx = strokeDp.toPx()
                        val ringGap = ringGapDp.toPx()
                        val baseDiameter = (min(size.width, size.height) - strokePx).coerceAtLeast(strokePx)
                        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                        val geometries = capped.mapIndexed { idx, _ ->
                            val diameter = (baseDiameter - idx * (strokePx + ringGap) * 2f).coerceAtLeast(strokePx)
                            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                            topLeft to Size(diameter, diameter)
                        }
                        onDrawBehind {
                            capped.forEachIndexed { idx, metric ->
                                val (topLeft, arcSize) = geometries[idx]
                                drawArc(
                                    color = metric.color.copy(alpha = 0.16f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = stroke,
                                )
                                val rawProg = when (idx) {
                                    0 -> animated0State.value
                                    1 -> animated1State.value
                                    else -> animated2State.value
                                }
                                val prog = rawProg.coerceFiniteIn(0f, 1f)
                                if (prog > 0f) {
                                    drawArc(
                                        color = metric.color,
                                        startAngle = -90f,
                                        sweepAngle = 360f * prog,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke,
                                    )
                                }
                            }
                        }
                    },
            )
            Column(
                modifier = Modifier.padding(horizontal = centerPad),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    text = centerValue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = if (capped.size >= 3) 14.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    ).withTabularNums(),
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
                            .clip(dotShape)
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
                    Spacer(modifier = Modifier.width(4.dp))
                    BasicText(
                        text = metric.valueLabel,
                        maxLines = 1,
                        style = typography.listSummary.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary,
                        ).withTabularNums(),
                    )
                }
            }
        }
    }
}
