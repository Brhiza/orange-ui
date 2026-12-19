package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
) {
    val normalized = remember(values) { normalizeSparklinePoints(values) }
    val linePath = remember { Path() }
    val areaPath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        if (normalized.isEmpty()) return@Canvas
        val pad = maxOf(6.dp.toPx(), strokeWidth.toPx() * 0.5f + 2.dp.toPx())
        val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
        val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
        val coords = if (normalized.size == 1) {
            val y = pad + usableH * (1f - normalized[0])
            listOf(Offset(pad, y), Offset(pad + usableW, y))
        } else {
            normalized.mapIndexed { idx, v ->
                val x = pad + usableW * (idx.toFloat() / (normalized.size - 1))
                val y = pad + usableH * (1f - v)
                Offset(x, y)
            }
        }

        linePath.reset()
        linePath.moveTo(coords[0].x, coords[0].y)
        for (i in 1 until coords.size) {
            val prev = coords[i - 1]
            val curr = coords[i]
            val midX = (prev.x + curr.x) / 2f
            linePath.cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
        }

        if (fillArea) {
            areaPath.reset()
            areaPath.addPath(linePath)
            areaPath.lineTo(coords.last().x, size.height)
            areaPath.lineTo(coords.first().x, size.height)
            areaPath.close()
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent),
                ),
            )
        }

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        if (showEndDot) {
            val end = coords.last()
            drawCircle(
                color = lineColor.copy(alpha = 0.25f),
                radius = 5.dp.toPx(),
                center = end,
            )
            drawCircle(
                color = lineColor,
                radius = 3.dp.toPx(),
                center = end,
            )
        }
    }
}
