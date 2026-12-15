package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/** Collapsible section descriptor for [OrangeAccordion]. */
@Immutable
data class OrangeAccordionSection(
    val id: String,
    val title: String,
    val summary: String = "",
    val body: String,
)

/** Recursive tree node descriptor for [OrangeTreeView]. */
@Immutable
data class OrangeTreeNode(
    val id: String,
    val label: String,
    val badge: String = "",
    val children: List<OrangeTreeNode> = emptyList(),
)

/** Flattened visible row produced by [flattenVisibleTree]. */
@Immutable
data class OrangeFlattenedTreeNode(
    val node: OrangeTreeNode,
    val depth: Int,
    val hasChildren: Boolean,
    val isExpanded: Boolean,
)

internal fun flattenVisibleTree(
    nodes: List<OrangeTreeNode>,
    expandedIds: Set<String>,
    depth: Int = 0,
): List<OrangeFlattenedTreeNode> {
    if (nodes.isEmpty()) return emptyList()
    val result = mutableListOf<OrangeFlattenedTreeNode>()
    for (node in nodes) {
        val hasChildren = node.children.isNotEmpty()
        val isExpanded = hasChildren && expandedIds.contains(node.id)
        result.add(OrangeFlattenedTreeNode(node, depth, hasChildren, isExpanded))
        if (isExpanded) {
            result.addAll(flattenVisibleTree(node.children, expandedIds, depth + 1))
        }
    }
    return result
}

/**
 * Grouped collapsible accordion list following OriginOS 7 G2 card separation.
 */
@Composable
fun OrangeAccordion(
    sections: List<OrangeAccordionSection>,
    expandedIds: Set<String>,
    onToggleSection: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(G2RoundedCornerShape(18.dp))
            .background(colors.cardSurface),
    ) {
        sections.forEachIndexed { index, section ->
            val expanded = expandedIds.contains(section.id)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .orangeHoverFocus(
                            cornerRadius = 12.dp,
                            hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                            focusRingColor = colors.primary,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            haptics.perform(OrangeHapticType.Tick)
                            onToggleSection(section.id)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = section.title,
                            style = typography.listTitle.copy(fontSize = 14.sp, color = colors.textPrimary),
                        )
                        if (section.summary.isNotEmpty()) {
                            BasicText(
                                text = section.summary,
                                style = typography.listSummary.copy(fontSize = 12.sp, color = colors.textSecondary),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicText(
                        text = if (expanded) "收起" else "展开",
                        style = typography.listSummary.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primary,
                        ),
                    )
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(animationSpec = OrangeMotion.defaultSpring()),
                    exit = shrinkVertically(animationSpec = OrangeMotion.snappySpring()),
                ) {
                    BasicText(
                        text = section.body,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                        style = typography.listSummary.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = colors.textSecondary,
                        ),
                    )
                }

                if (index < sections.lastIndex) {
                    OrangeDivider(startIndent = 14.dp)
                }
            }
        }
    }
}

/**
 * Interactive hierarchical tree view supporting expand/collapse nodes and active selection.
 */
@Composable
fun OrangeTreeView(
    nodes: List<OrangeTreeNode>,
    expandedIds: Set<String>,
    selectedId: String?,
    onToggleExpand: (String) -> Unit,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val flattened = remember(nodes, expandedIds) { flattenVisibleTree(nodes, expandedIds) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(G2RoundedCornerShape(18.dp))
            .background(colors.cardSurface)
            .padding(vertical = 4.dp),
    ) {
        flattened.forEach { row ->
            val isSelected = row.node.id == selectedId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(G2RoundedCornerShape(12.dp))
                    .background(if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.cardSurface)
                    .orangeHoverFocus(
                        cornerRadius = 12.dp,
                        hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                        focusRingColor = colors.primary,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Tick)
                        if (row.hasChildren) onToggleExpand(row.node.id)
                        onSelectNode(row.node.id)
                    }
                    .padding(start = (12 + row.depth * 18).dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = when {
                        !row.hasChildren -> "•"
                        row.isExpanded -> "▾"
                        else -> "▸"
                    },
                    modifier = Modifier.width(16.dp),
                    style = typography.listSummary.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (row.hasChildren) colors.primary else colors.textSecondary,
                    ),
                )
                BasicText(
                    text = row.node.label,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = typography.listTitle.copy(
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) colors.primary else colors.textPrimary,
                    ),
                )
                if (row.node.badge.isNotEmpty()) {
                    OrangeTag(text = row.node.badge, tone = OrangeTagTone.Neutral)
                }
            }
        }
    }
}
