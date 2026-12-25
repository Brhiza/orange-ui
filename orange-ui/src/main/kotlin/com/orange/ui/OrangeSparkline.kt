package com.orange.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme

internal fun normalizeSparklinePoints(values: List<Float>): List<Float> {
    if (values.isEmpty()) return emptyList()
    val finiteValues = values.filter { it.isFinite() }
    if (finiteValues.isEmpty()) return List(values.size) { 0.5f }
    if (values.size == 1) return listOf(0.5f)
    val min = finiteValues.minOf { it.toDouble() }
    val max = finiteValues.maxOf { it.toDouble() }
    val span = max - min
    if (!span.isFinite() || span <= 1e-6) return List(values.size) { 0.5f }
    return values.map { v ->
        if (!v.isFinite()) 0.5f else ((v.toDouble() - min) / span).toFloat().coerceFiniteIn(0f, 1f)
    }
}

/**
 * 轻量零依赖趋势折线与面积微图（可直接嵌入指标卡或原子磁贴）。
 */
@Composable
fun OrangeSparkline(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = OrangeTheme.colors.primary,
    fillArea: Boolean = true,
    strokeWidth: Dp = 2.dp,
    height: Dp = 38.dp,
    showEndDot: Boolean = true,
    contentDescription: String? = null,
) {
    val strings = OrangeTheme.strings
    val isZh = strings.isChineseLocale()
    val normalized = remember(values) { normalizeSparklinePoints(values) }
    val semanticDesc = contentDescription ?: if (values.isNotEmpty()) {
        if (isZh) "趋势折线图，共 ${values.size} 个数据点" else "Trend line, ${values.size} points"
    } else {
        strings.emptyDefault
    }

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { this.contentDescription = semanticDesc }
            .drawWithCache {
                if (normalized.isEmpty()) {
                    return@drawWithCache onDrawBehind { }
                }
                val strokePx = strokeWidth.toPx()
                val pad = maxOf(6.dp.toPx(), strokePx * 0.5f + 2.dp.toPx())
                val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
                val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
                val coords = if (normalized.size == 1) {
                    val y = pad + usableH * (1f - normalized[0])
                    listOf(Offset(pad, y), Offset(pad + usableW, y))
                } else {
                    List(normalized.size) { idx ->
                        val x = pad + usableW * (idx.toFloat() / (normalized.size - 1))
                        val y = pad + usableH * (1f - normalized[idx])
                        Offset(x, y)
                    }
                }
                val linePath = Path().apply {
                    moveTo(coords[0].x, coords[0].y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                val areaPath = if (fillArea) {
                    Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, size.height)
                        lineTo(coords.first().x, size.height)
                        close()
                    }
                } else {
                    null
                }
                val areaBrush = if (fillArea) {
                    Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
                        startY = 0f,
                        endY = size.height,
                    )
                } else {
                    null
                }
                val stroke = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val endCenter = coords.last()
                val endHaloColor = lineColor.copy(alpha = 0.25f)
                val haloRadius = 5.dp.toPx()
                val dotRadius = 3.dp.toPx()

                onDrawBehind {
                    if (areaPath != null && areaBrush != null) {
                        drawPath(path = areaPath, brush = areaBrush)
                    }
                    drawPath(path = linePath, color = lineColor, style = stroke)
                    if (showEndDot) {
                        drawCircle(color = endHaloColor, radius = haloRadius, center = endCenter)
                        drawCircle(color = lineColor, radius = dotRadius, center = endCenter)
                    }
                }
            },
    )
}
