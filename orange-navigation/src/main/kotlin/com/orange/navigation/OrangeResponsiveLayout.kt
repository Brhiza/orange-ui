package com.orange.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.adaptive.OrangeWidthClass
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme

internal fun resolveContainerWidthClass(widthDp: Dp): OrangeWidthClass = when {
    widthDp < 600.dp -> OrangeWidthClass.COMPACT
    widthDp < 900.dp -> OrangeWidthClass.MEDIUM
    else -> OrangeWidthClass.EXPANDED
}

internal fun resolveAdaptiveColumnCount(
    widthClass: OrangeWidthClass,
    compactColumns: Int = 1,
    mediumColumns: Int = 2,
    expandedColumns: Int = 3,
): Int = when (widthClass) {
    OrangeWidthClass.COMPACT -> compactColumns.coerceAtLeast(1)
    OrangeWidthClass.MEDIUM -> mediumColumns.coerceAtLeast(1)
    OrangeWidthClass.EXPANDED -> expandedColumns.coerceAtLeast(1)
}

internal fun resolveContentDrivenColumns(
    availableWidth: Dp,
    minItemWidth: Dp,
    spacing: Dp,
    minColumns: Int = 1,
    maxColumns: Int = 6,
): Int {
    val safeMin = minColumns.coerceAtLeast(1)
    val safeMax = maxColumns.coerceAtLeast(safeMin)
    if (minItemWidth == Dp.Unspecified || minItemWidth <= 0.dp || availableWidth <= 0.dp) {
        return safeMin
    }
    val safeSpacing = spacing.coerceAtLeast(0.dp)
    val ratio = (availableWidth.value + safeSpacing.value) / (minItemWidth.value + safeSpacing.value)
    if (!ratio.isFinite()) return safeMin
    return (ratio + 1e-4f).toInt().coerceIn(safeMin, safeMax)
}

/**
 * 将 [itemCount] 个条目按瀑布流（最短列优先或轮询）分配到 [columnCount] 列中，返回每列包含的原始索引列表。
 * 对齐 `orange-ui-web` v0.4.2 `distributeMasonryColumns`，非有限或非正权重按 `1f` 处理。
 */
fun distributeMasonryColumns(
    itemCount: Int,
    columnCount: Int,
    getItemWeight: ((Int) -> Float)? = null,
): List<List<Int>> {
    if (itemCount <= 0) return emptyList()
    val cols = columnCount.coerceAtLeast(1)
    if (cols == 1) return listOf((0 until itemCount).toList())
    val buckets = List(cols) { mutableListOf<Int>() }
    if (getItemWeight == null) {
        for (idx in 0 until itemCount) {
            buckets[idx % cols].add(idx)
        }
        return buckets
    }
    val heights = FloatArray(cols)
    for (idx in 0 until itemCount) {
        var targetCol = 0
        var minHeight = heights[0]
        for (c in 1 until cols) {
            if (heights[c] < minHeight) {
                minHeight = heights[c]
                targetCol = c
            }
        }
        val raw = getItemWeight(idx)
        val weight = if (raw.isFinite() && raw > 0f) raw else 1f
        buckets[targetCol].add(idx)
        heights[targetCol] += weight
    }
    return buckets
}

/**
 * 大屏/折叠屏单栏表单居中限宽容器（外屏窄屏全宽铺满，展开大屏自动限宽居中防一行过长）。
 * 若指定 [policy]，则优先按 `OrangeTheme.windowInfo.adaptiveSpec.maxWidthFor(policy)` 解析最大宽度。
 */
@Composable
fun OrangeCenteredContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = OrangeTheme.windowInfo.adaptiveSpec.formMaxWidth,
    policy: OrangeContentWidthPolicy? = null,
    content: @Composable () -> Unit,
) {
    val resolvedMaxWidth = if (policy != null) {
        OrangeTheme.windowInfo.adaptiveSpec.maxWidthFor(policy)
    } else {
        maxWidth
    }
    val innerModifier = if (resolvedMaxWidth != Dp.Unspecified) {
        Modifier
            .widthIn(max = resolvedMaxWidth)
            .fillMaxWidth()
    } else {
        Modifier.fillMaxWidth()
    }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(modifier = innerModifier) {
            content()
        }
    }
}

/**
 * 折叠屏与平板自适应多列网格容器（无嵌套滑动高度冲突，可直接放入任意 `Column`/`LazyColumn`）：
 * - 当指定 [minItemWidth]（非 `Dp.Unspecified` 且 `> 0.dp`）时，按内容最小宽度动态算列并夹紧至 `[minColumns, maxColumns]`；
 * - 否则按断点分档：外屏默认 1 列、Fold6 展开态 2 列、平板横屏 3 列。
 * - 注意：[equalRowHeight] 基于 `IntrinsicSize.Max` 实现；子项包含 `BoxWithConstraints` / `SubcomposeLayout`（如 `OrangeDataTable`）时必须保持 `false`，避免运行时抛出测量异常。
 */
@Composable
fun OrangeAdaptiveColumns(
    itemCount: Int,
    modifier: Modifier = Modifier,
    compactColumns: Int = 1,
    mediumColumns: Int = 2,
    expandedColumns: Int = 3,
    horizontalSpacing: Dp = OrangeSpacing.SpaceMd,
    verticalSpacing: Dp = OrangeSpacing.SpaceMd,
    useContainerWidth: Boolean = true,
    minItemWidth: Dp = Dp.Unspecified,
    minColumns: Int = 1,
    maxColumns: Int = 6,
    equalRowHeight: Boolean = false,
    masonry: Boolean = false,
    getItemWeight: ((Int) -> Float)? = null,
    itemContent: @Composable (index: Int) -> Unit,
) {
    if (itemCount <= 0) return
    val windowInfo = OrangeTheme.windowInfo

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = if (minItemWidth != Dp.Unspecified && minItemWidth > 0.dp) {
            resolveContentDrivenColumns(
                availableWidth = if (useContainerWidth) maxWidth else windowInfo.widthDp,
                minItemWidth = minItemWidth,
                spacing = horizontalSpacing,
                minColumns = minColumns,
                maxColumns = maxColumns,
            )
        } else {
            val widthClass = if (useContainerWidth) {
                resolveContainerWidthClass(maxWidth)
            } else {
                when {
                    windowInfo.usePermanentSidebar -> OrangeWidthClass.EXPANDED
                    windowInfo.isLargeScreen -> OrangeWidthClass.MEDIUM
                    else -> OrangeWidthClass.COMPACT
                }
            }
            resolveAdaptiveColumnCount(
                widthClass = widthClass,
                compactColumns = compactColumns,
                mediumColumns = mediumColumns,
                expandedColumns = expandedColumns,
            )
        }

        if (masonry && columns > 1) {
            val buckets = distributeMasonryColumns(
                itemCount = itemCount,
                columnCount = columns,
                getItemWeight = getItemWeight,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            ) {
                buckets.forEach { indices ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                    ) {
                        indices.forEach { idx ->
                            itemContent(idx)
                        }
                    }
                }
            }
            return@BoxWithConstraints
        }

        val applyEqualRowHeight = equalRowHeight && columns > 1
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        ) {
            var rowStart = 0
            while (rowStart < itemCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (applyEqualRowHeight) Modifier.height(IntrinsicSize.Max) else Modifier),
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                ) {
                    for (col in 0 until columns) {
                        val idx = rowStart + col
                        if (idx < itemCount) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(if (applyEqualRowHeight) Modifier.fillMaxHeight() else Modifier),
                            ) {
                                itemContent(idx)
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                rowStart += columns
            }
        }
    }
}

/** Retains the original JVM signature prior to adding `masonry` and `getItemWeight`. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeAdaptiveColumns(
    itemCount: Int,
    modifier: Modifier = Modifier,
    compactColumns: Int = 1,
    mediumColumns: Int = 2,
    expandedColumns: Int = 3,
    horizontalSpacing: Dp = OrangeSpacing.SpaceMd,
    verticalSpacing: Dp = OrangeSpacing.SpaceMd,
    useContainerWidth: Boolean = true,
    minItemWidth: Dp = Dp.Unspecified,
    minColumns: Int = 1,
    maxColumns: Int = 6,
    equalRowHeight: Boolean = false,
    itemContent: @Composable (index: Int) -> Unit,
) = OrangeAdaptiveColumns(
    itemCount = itemCount,
    modifier = modifier,
    compactColumns = compactColumns,
    mediumColumns = mediumColumns,
    expandedColumns = expandedColumns,
    horizontalSpacing = horizontalSpacing,
    verticalSpacing = verticalSpacing,
    useContainerWidth = useContainerWidth,
    minItemWidth = minItemWidth,
    minColumns = minColumns,
    maxColumns = maxColumns,
    equalRowHeight = equalRowHeight,
    masonry = false,
    getItemWeight = null,
    itemContent = itemContent,
)
