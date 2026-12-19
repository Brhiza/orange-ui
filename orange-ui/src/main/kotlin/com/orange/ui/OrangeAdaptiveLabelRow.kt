package com.orange.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

internal const val ORANGE_FLEX_LABEL_ID = "orange_flex_label"

/**
 * 适配有限/无限宽度容器的单行标签布局：
 * - 在 `horizontalScroll` / `LazyRow`（`maxWidth == Infinity`）中按文本自然宽度完整展开，避免 `weight` 折叠为 0px；
 * - 在受限宽度容器中优先保证前后图标与分隔区宽度，剩余宽度分配给带 `layoutId(ORANGE_FLEX_LABEL_ID)` 的文本做省略号截断；
 * - [fillFlexWhenBounded] 为 true 且外部设置了最小宽度（如 `fillMaxWidth()`）时，弹性区会主动拉满剩余空间。
 */
@Composable
internal fun OrangeAdaptiveLabelRow(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 0.dp,
    centerContentHorizontally: Boolean = false,
    fillFlexWhenBounded: Boolean = false,
    content: @Composable () -> Unit,
) {
    Layout(
        content = content,
        modifier = modifier,
    ) { measurables, constraints ->
        val gapPx = horizontalSpacing.roundToPx().coerceAtLeast(0)
        val count = measurables.size
        if (count == 0) {
            return@Layout layout(constraints.minWidth, constraints.minHeight) {}
        }

        val totalGap = if (count > 1) gapPx * (count - 1) else 0
        val placeables = arrayOfNulls<Placeable>(count)
        val flexIndices = mutableListOf<Int>()
        var fixedWidth = 0

        for (i in 0 until count) {
            val measurable = measurables[i]
            if (measurable.layoutId == ORANGE_FLEX_LABEL_ID) {
                flexIndices.add(i)
            } else {
                val avail = if (constraints.hasBoundedWidth) {
                    (constraints.maxWidth - fixedWidth - totalGap).coerceAtLeast(0)
                } else {
                    constraints.maxWidth
                }
                val p = measurable.measure(
                    constraints.copy(minWidth = 0, maxWidth = avail, minHeight = 0),
                )
                placeables[i] = p
                fixedWidth += p.width
            }
        }

        if (flexIndices.isNotEmpty()) {
            val remainingMax = if (constraints.hasBoundedWidth) {
                (constraints.maxWidth - fixedWidth - totalGap).coerceAtLeast(0)
            } else {
                constraints.maxWidth
            }
            val perFlexMax = if (constraints.hasBoundedWidth) {
                remainingMax / flexIndices.size
            } else {
                remainingMax
            }
            val perFlexMin = if (fillFlexWhenBounded && constraints.hasBoundedWidth && constraints.minWidth > 0) {
                ((constraints.minWidth - fixedWidth - totalGap).coerceAtLeast(0) / flexIndices.size)
                    .coerceAtMost(perFlexMax)
            } else {
                0
            }
            val flexConstraints = constraints.copy(
                minWidth = perFlexMin,
                maxWidth = perFlexMax,
                minHeight = 0,
            )
            for (idx in flexIndices) {
                placeables[idx] = measurables[idx].measure(flexConstraints)
            }
        }

        var contentWidth = totalGap
        var maxChildH = 0
        for (i in 0 until count) {
            val p = placeables[i] ?: continue
            contentWidth += p.width
            maxChildH = max(maxChildH, p.height)
        }

        val layoutWidth = contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        val layoutHeight = maxChildH.coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(layoutWidth, layoutHeight) {
            var x = if (centerContentHorizontally && layoutWidth > contentWidth) {
                (layoutWidth - contentWidth) / 2
            } else {
                0
            }
            for (i in 0 until count) {
                val p = placeables[i] ?: continue
                val y = (layoutHeight - p.height) / 2
                p.placeRelative(x, y)
                x += p.width + gapPx
            }
        }
    }
}
