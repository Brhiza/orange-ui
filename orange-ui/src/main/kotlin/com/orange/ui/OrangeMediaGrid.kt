package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/** Media thumbnail item for [OrangeMediaGrid]. */
@Immutable
data class OrangeMediaGridItem(
    val id: String,
    val label: String,
    val badge: String = "",
    val tintColor: Color? = null,
)

/**
 * Multi-column square media/album tile grid with "+N" overflow badge support.
 */
@Composable
fun OrangeMediaGrid(
    items: List<OrangeMediaGridItem>,
    modifier: Modifier = Modifier,
    columns: Int = 3,
    totalCount: Int = items.size,
    onItemClick: ((Int) -> Unit)? = null,
    itemContent: (@Composable (item: OrangeMediaGridItem, index: Int) -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val tileShape = remember { G2RoundedCornerShape(14.dp) }
    val windowInfo = OrangeTheme.windowInfo
    val maxColumns = when {
        windowInfo.widthDp >= 900.dp -> 8
        windowInfo.widthDp >= 600.dp -> 6
        else -> 4
    }
    val safeCols = columns.coerceIn(1, maxColumns)
    val rows = remember(items, safeCols) { items.chunked(safeCols) }
    val overflow = (totalCount - items.size).coerceAtLeast(0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        rows.forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (col in 0 until safeCols) {
                    val item = rowItems.getOrNull(col)
                    val flatIndex = rowIdx * safeCols + col
                    if (item == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val isLastOverflow = flatIndex == items.lastIndex && overflow > 0
                        val bg = item.tintColor ?: colors.primary.copy(alpha = 0.12f)
                        val tileDescription = buildString {
                            append(item.label)
                            if (item.badge.isNotEmpty()) append("，${item.badge}")
                            if (isLastOverflow) append("，还有 $overflow 项")
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(tileShape)
                                .background(bg)
                                .orangeHoverFocus(
                                    cornerRadius = 14.dp,
                                    hoverColor = colors.hoverOverlay,
                                    focusRingColor = colors.focusRing,
                                    enabled = onItemClick != null,
                                )
                                .semantics { contentDescription = tileDescription }
                                .then(
                                    if (onItemClick != null) {
                                        Modifier.clickable(
                                            role = Role.Button,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) {
                                            haptics.perform(OrangeHapticType.Click)
                                            onItemClick(flatIndex)
                                        }
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            if (itemContent != null) {
                                itemContent(item, flatIndex)
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    if (item.badge.isNotEmpty()) {
                                        OrangeTag(text = item.badge, tone = OrangeTagTone.Neutral)
                                    } else {
                                        Spacer(modifier = Modifier.size(1.dp))
                                    }
                                    BasicText(
                                        text = item.label,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        style = typography.listSummary.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textPrimary,
                                        ),
                                    )
                                }
                            }
                            if (isLastOverflow) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(colors.scrim.copy(alpha = 0.56f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = "+$overflow",
                                        style = typography.listTitle.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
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
