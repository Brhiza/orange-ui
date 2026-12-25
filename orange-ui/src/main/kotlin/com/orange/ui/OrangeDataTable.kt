package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.core.theme.withTabularNums

enum class OrangeTableSortDirection {
    None,
    Ascending,
    Descending,
}

/** 窄屏展示策略：[Table] 横向滚表；[Cards] 堆叠卡片条目；[Auto] 小于 600dp 且表宽超出时切卡片。 */
enum class OrangeDataTableMobileMode {
    Table,
    Auto,
    Cards,
}

internal fun resolveUseDataTableCards(
    mobileMode: OrangeDataTableMobileMode,
    availableWidth: Dp,
    minTableWidth: Dp,
): Boolean = when (mobileMode) {
    OrangeDataTableMobileMode.Cards -> true
    OrangeDataTableMobileMode.Table -> false
    OrangeDataTableMobileMode.Auto ->
        availableWidth.value.isFinite() && availableWidth < 600.dp && minTableWidth > availableWidth
}

@Immutable
data class OrangeTableColumn(
    val title: String,
    val width: Dp = 112.dp,
    val sortable: Boolean = false,
    val alignment: Alignment.Horizontal = Alignment.Start,
)

/**
 * 按容器可用宽度等比扩展列宽，避免折叠屏或平板上表格右侧留白。
 * 窄屏、空列表或非正列宽总和时原样保留 [columnMinWidths] 并交由横向滚动处理。
 */
internal fun resolveTableColumnWidths(
    availableWidth: Dp,
    columnMinWidths: List<Dp>,
    horizontalPadding: Dp = 16.dp,
): List<Dp> {
    if (columnMinWidths.isEmpty()) return emptyList()
    if (!availableWidth.value.isFinite() || !horizontalPadding.value.isFinite()) return columnMinWidths
    val minSum = columnMinWidths.sumOf { if (it.value.isFinite() && it.value > 0f) it.value.toDouble() else 0.0 }
    if (minSum <= 0.0 || !minSum.isFinite()) return columnMinWidths
    val safePadding = horizontalPadding.value.coerceAtLeast(0f).toDouble()
    val minTableWidth = minSum + safePadding
    if (availableWidth.value.toDouble() <= minTableWidth) return columnMinWidths
    val targetSum = availableWidth.value.toDouble() - safePadding
    val scale = targetSum / minSum
    val lastPositiveIndex = columnMinWidths.indexOfLast { it.value.isFinite() && it.value > 0f }
    var allocated = 0.0
    return columnMinWidths.mapIndexed { index, width ->
        val w = width.value
        if (!w.isFinite() || w <= 0f) {
            width
        } else if (index == lastPositiveIndex) {
            (targetSum - allocated).coerceAtLeast(w.toDouble()).toFloat().dp
        } else {
            val expanded = (w.toDouble() * scale).toFloat()
            allocated += expanded.toDouble()
            expanded.dp
        }
    }
}

/**
 * 轻量横向可滚动数据表，支持列对齐、表头排序指示、行点击与空态插槽。
 */
@Composable
fun OrangeDataTable(
    columns: List<OrangeTableColumn>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    sortColumnIndex: Int = -1,
    sortDirection: OrangeTableSortDirection = OrangeTableSortDirection.None,
    onColumnClick: ((Int) -> Unit)? = null,
    onRowClick: ((Int) -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
    mobileMode: OrangeDataTableMobileMode = OrangeDataTableMobileMode.Table,
) {
    if (columns.isEmpty()) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val cardShape = remember { G2RoundedCornerShape(16.dp) }
    val columnMinWidths = remember(columns) { columns.map { it.width } }
    val minTableWidth = remember(columnMinWidths) {
        columnMinWidths.fold(16.dp) { acc, w -> acc + w }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface),
    ) {
        val useCards = resolveUseDataTableCards(
            mobileMode = mobileMode,
            availableWidth = maxWidth,
            minTableWidth = minTableWidth,
        )
        if (useCards) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val hasSortable = onColumnClick != null && columns.any { it.sortable }
                if (hasSortable) {
                    OrangeScrollStrip(
                        fadeColor = colors.cardSurface,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                        columns.forEachIndexed { colIdx, col ->
                            if (!col.sortable) return@forEachIndexed
                            val isSorted = colIdx == sortColumnIndex && sortDirection != OrangeTableSortDirection.None
                            val arrow = when {
                                isSorted && sortDirection == OrangeTableSortDirection.Ascending -> " ↑"
                                isSorted && sortDirection == OrangeTableSortDirection.Descending -> " ↓"
                                else -> " ⇅"
                            }
                            OrangeChip(
                                label = "${col.title}$arrow",
                                selected = isSorted,
                                onClick = {
                                    haptics.perform(OrangeHapticType.Tick)
                                    onColumnClick?.invoke(colIdx)
                                },
                            )
                        }
                    }
                    OrangeDivider(modifier = Modifier.fillMaxWidth())
                }
                if (rows.isEmpty()) {
                    if (emptyContent != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            emptyContent()
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = strings.emptyDefault,
                                style = OrangeTheme.typography.listSummary.copy(color = colors.textTertiary),
                            )
                        }
                    }
                } else {
                    rows.forEachIndexed { rowIdx, row ->
                        if (rowIdx > 0) OrangeDivider(modifier = Modifier.fillMaxWidth())
                        val rowClick = if (onRowClick != null) {
                            Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .orangeHoverFocus(
                                    cornerRadius = 0.dp,
                                    hoverColor = colors.hoverOverlay,
                                    focusRingColor = colors.focusRing,
                                )
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        haptics.perform(OrangeHapticType.Click)
                                        onRowClick(rowIdx)
                                    },
                                )
                        } else {
                            Modifier
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(rowClick)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                        ) {
                            BasicText(
                                text = row.getOrElse(0) { "" },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    color = colors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ).withTabularNums(),
                            )
                            for (colIdx in 1 until columns.size) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                                ) {
                                    BasicText(
                                        text = columns[colIdx].title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            color = colors.textSecondary,
                                            fontSize = 12.sp,
                                        ),
                                        modifier = Modifier.weight(0.45f, fill = false),
                                    )
                                    androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
                                    BasicText(
                                        text = row.getOrElse(colIdx) { "" },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            color = colors.textPrimary,
                                            fontSize = 13.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        ).withTabularNums(),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            return@BoxWithConstraints
        }
        val resolvedColumnWidths = remember(maxWidth, columnMinWidths) {
            resolveTableColumnWidths(
                availableWidth = maxWidth,
                columnMinWidths = columnMinWidths,
                horizontalPadding = 16.dp,
            )
        }
        val resolvedTableWidth = if (maxWidth.value.isFinite()) maxOf(maxWidth, minTableWidth) else minTableWidth
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            Column(modifier = Modifier.width(resolvedTableWidth)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.inputSurface)
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    columns.forEachIndexed { colIdx, col ->
                        val isSorted = colIdx == sortColumnIndex && sortDirection != OrangeTableSortDirection.None
                        val arrow = when {
                            !col.sortable -> ""
                            isSorted && sortDirection == OrangeTableSortDirection.Ascending -> " ↑"
                            isSorted && sortDirection == OrangeTableSortDirection.Descending -> " ↓"
                            else -> " ⇅"
                        }
                        val cellAlign = when (col.alignment) {
                            Alignment.CenterHorizontally -> Alignment.Center
                            Alignment.End -> Alignment.CenterEnd
                            else -> Alignment.CenterStart
                        }
                        val sortStateLabel = when {
                            !col.sortable -> null
                            isSorted && sortDirection == OrangeTableSortDirection.Ascending -> strings.sortAscending
                            isSorted && sortDirection == OrangeTableSortDirection.Descending -> strings.sortDescending
                            else -> strings.sortable
                        }
                        val clickMod = if (col.sortable && onColumnClick != null) {
                            Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clearAndSetSemantics {
                                    role = Role.Button
                                    contentDescription = col.title
                                    if (sortStateLabel != null) stateDescription = sortStateLabel
                                }
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        haptics.perform(OrangeHapticType.Tick)
                                        onColumnClick(colIdx)
                                    },
                                )
                        } else if (sortStateLabel != null) {
                            Modifier.semantics { stateDescription = sortStateLabel }
                        } else {
                            Modifier
                        }
                        Box(
                            modifier = Modifier
                                .width(resolvedColumnWidths[colIdx])
                                .then(clickMod)
                                .padding(horizontal = 8.dp),
                            contentAlignment = cellAlign,
                        ) {
                            BasicText(
                                text = "${col.title}$arrow",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    color = if (isSorted) colors.primary else colors.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }

                if (rows.isEmpty()) {
                    if (emptyContent != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            emptyContent()
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = strings.emptyDefault,
                                style = OrangeTheme.typography.listSummary.copy(color = colors.textTertiary),
                            )
                        }
                    }
                } else {
                    rows.forEachIndexed { rowIdx, row ->
                        if (rowIdx > 0) OrangeDivider(modifier = Modifier.fillMaxWidth())
                        val rowClick = if (onRowClick != null) {
                            Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .orangeHoverFocus(
                                    cornerRadius = 0.dp,
                                    hoverColor = colors.hoverOverlay,
                                    focusRingColor = colors.focusRing,
                                )
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        haptics.perform(OrangeHapticType.Click)
                                        onRowClick(rowIdx)
                                    },
                                )
                        } else {
                            Modifier
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(rowClick)
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            columns.forEachIndexed { colIdx, col ->
                                val cellAlign = when (col.alignment) {
                                    Alignment.CenterHorizontally -> Alignment.Center
                                    Alignment.End -> Alignment.CenterEnd
                                    else -> Alignment.CenterStart
                                }
                                Box(
                                    modifier = Modifier
                                        .width(resolvedColumnWidths[colIdx])
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = cellAlign,
                                ) {
                                    BasicText(
                                        text = row.getOrElse(colIdx) { "" },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            color = colors.textPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = if (colIdx == 0) FontWeight.Medium else FontWeight.Normal,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Retains the original JVM signature prior to adding `mobileMode`. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeDataTable(
    columns: List<OrangeTableColumn>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    sortColumnIndex: Int = -1,
    sortDirection: OrangeTableSortDirection = OrangeTableSortDirection.None,
    onColumnClick: ((Int) -> Unit)? = null,
    onRowClick: ((Int) -> Unit)? = null,
    emptyContent: (@Composable () -> Unit)? = null,
) = OrangeDataTable(
    columns = columns,
    rows = rows,
    modifier = modifier,
    sortColumnIndex = sortColumnIndex,
    sortDirection = sortDirection,
    onColumnClick = onColumnClick,
    onRowClick = onRowClick,
    emptyContent = emptyContent,
    mobileMode = OrangeDataTableMobileMode.Table,
)
