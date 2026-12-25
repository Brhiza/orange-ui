package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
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
    enabled: Boolean = true,
) {
    if (sections.isEmpty()) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val containerShape = remember { G2RoundedCornerShape(18.dp) }
    val chevronPath = remember { Path() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.cardSurface),
    ) {
        sections.forEachIndexed { index, section ->
            key(section.id) {
                val expanded = expandedIds.contains(section.id)
                val rotation by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = OrangeMotion.snappySpring(),
                    label = "accordion_chevron",
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .orangeHoverFocus(
                                cornerRadius = 12.dp,
                                hoverColor = colors.hoverOverlay,
                                focusRingColor = colors.focusRing,
                                enabled = enabled,
                            )
                            .semantics {
                                stateDescription = if (expanded) strings.expandedState else strings.collapsedState
                            }
                            .clickable(
                                enabled = enabled,
                                role = Role.Button,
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
                                style = typography.listTitle.copy(
                                    fontSize = 14.sp,
                                    color = if (enabled) colors.textPrimary else colors.textDisabled,
                                ),
                            )
                            if (section.summary.isNotEmpty()) {
                                BasicText(
                                    text = section.summary,
                                    style = typography.listSummary.copy(
                                        fontSize = 12.sp,
                                        color = if (enabled) colors.textSecondary else colors.textDisabled,
                                    ),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OrangeTriangleChevron(
                            color = if (enabled) colors.primary else colors.textDisabled,
                            rotationDegrees = rotation,
                            path = chevronPath,
                            modifier = Modifier.size(16.dp),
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
    enabled: Boolean = true,
    expandOnRowClick: Boolean = true,
) {
    if (nodes.isEmpty()) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val containerShape = remember { G2RoundedCornerShape(18.dp) }
    val rowShape = remember { G2RoundedCornerShape(12.dp) }
    val chevronPath = remember { Path() }
    val flattened = remember(nodes, expandedIds) { flattenVisibleTree(nodes, expandedIds) }
    val collapsedChevronAngle = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 90f else -90f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.cardSurface)
            .padding(vertical = 4.dp),
    ) {
        flattened.forEach { row ->
            key(row.node.id) {
                val isSelected = row.node.id == selectedId
                val clampedDepth = row.depth.coerceAtMost(6)
                val chevronRotation by animateFloatAsState(
                    targetValue = if (row.isExpanded) 0f else collapsedChevronAngle,
                    animationSpec = OrangeMotion.snappySpring(),
                    label = "tree_chevron",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(rowShape)
                        .background(if (isSelected) colors.primary.copy(alpha = 0.12f) else Color.Transparent)
                        .orangeHoverFocus(
                            cornerRadius = 12.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                            enabled = enabled,
                        )
                        .semantics {
                            if (isSelected) selected = true
                            if (row.hasChildren) {
                                stateDescription = if (row.isExpanded) strings.expandedState else strings.collapsedState
                            }
                        }
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            haptics.perform(OrangeHapticType.Tick)
                            if (expandOnRowClick && row.hasChildren) onToggleExpand(row.node.id)
                            onSelectNode(row.node.id)
                        }
                        .padding(start = (clampedDepth * 16).dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(rowShape)
                            .then(
                                if (row.hasChildren && enabled) {
                                    Modifier.clickable(
                                        role = Role.Button,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClickLabel = if (row.isExpanded) strings.collapse else strings.expand,
                                    ) {
                                        haptics.perform(OrangeHapticType.Tick)
                                        onToggleExpand(row.node.id)
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (row.hasChildren) {
                            OrangeTriangleChevron(
                                color = if (enabled) colors.primary else colors.textDisabled,
                                rotationDegrees = chevronRotation,
                                path = chevronPath,
                                modifier = Modifier.size(14.dp),
                            )
                        } else {
                            Canvas(modifier = Modifier.size(6.dp)) {
                                drawCircle(color = if (enabled) colors.textSecondary else colors.textDisabled)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    BasicText(
                        text = row.node.label,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listTitle.copy(
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = when {
                                !enabled -> colors.textDisabled
                                isSelected -> colors.primary
                                else -> colors.textPrimary
                            },
                        ),
                    )
                    if (row.node.badge.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        OrangeTag(text = row.node.badge, tone = OrangeTagTone.Neutral)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrangeTriangleChevron(
    color: Color,
    rotationDegrees: Float,
    path: Path,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.graphicsLayer { rotationZ = rotationDegrees },
    ) {
        val w = size.width
        val h = size.height
        path.reset()
        path.moveTo(w * 0.22f, h * 0.36f)
        path.lineTo(w * 0.50f, h * 0.66f)
        path.lineTo(w * 0.78f, h * 0.36f)
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
