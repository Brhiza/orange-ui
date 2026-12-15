package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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

enum class OrangeTableSortDirection {
    None,
    Ascending,
    Descending,
}

@Immutable
data class OrangeTableColumn(
    val title: String,
    val width: Dp = 112.dp,
    val sortable: Boolean = false,
)

/**
 * 轻量横向可滚动数据表，支持点击表头排序指示与行点击交互。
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
) {
    if (columns.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val cardShape = remember { G2RoundedCornerShape(16.dp) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface)
            .horizontalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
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
                val clickMod = if (col.sortable && onColumnClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Tick)
                            onColumnClick(colIdx)
                        },
                    )
                } else {
                    Modifier
                }
                Box(
                    modifier = Modifier
                        .width(col.width)
                        .then(clickMod)
                        .padding(horizontal = 8.dp),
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

        rows.forEachIndexed { rowIdx, row ->
            if (rowIdx > 0) OrangeDivider()
            val rowClick = if (onRowClick != null) {
                Modifier
                    .orangeHoverFocus(
                        cornerRadius = 0.dp,
                        hoverColor = colors.textPrimary.copy(alpha = 0.04f),
                        focusRingColor = colors.primary.copy(alpha = 0.72f),
                    )
                    .clickable(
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
                    .then(rowClick)
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                columns.forEachIndexed { colIdx, col ->
                    Box(
                        modifier = Modifier
                            .width(col.width)
                            .padding(horizontal = 8.dp),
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
