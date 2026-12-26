package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * OriginOS 7 锁定高度分段页签栏（高度固定 `40.dp`，切换零跳动，支持横向滑动扫选与弹性微拉伸）。
 */
@Composable
fun OrangeSegmentedTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = OrangeSpacing.SegmentedTabHeight,
    cornerRadius: Dp? = OrangeTheme.shapes.segmented,
    accentSelected: Boolean = false,
    trackColor: Color? = null,
    thumbColor: Color? = null,
    borderColor: Color? = null,
    selectedBorderColor: Color? = null,
    enabled: Boolean = true,
) {
    if (tabs.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val resolvedOuterCorner = cornerRadius ?: (height / 2f)
    val resolvedPillCorner = (resolvedOuterCorner - 3.dp).coerceAtLeast(4.dp)
    val outerShape = remember(resolvedOuterCorner) { G2RoundedCornerShape(resolvedOuterCorner) }
    val pillShape = remember(resolvedPillCorner) { G2RoundedCornerShape(resolvedPillCorner) }
    val clampedIdx = selectedIndex.coerceIn(0, tabs.lastIndex)
    val latestOnSelect by rememberUpdatedState(onTabSelected)
    val latestIdx by rememberUpdatedState(clampedIdx)
    val outerBorderMod = if (borderColor != null) Modifier.border(0.5.dp, borderColor, outerShape) else Modifier
    val resolvedThumbBg by animateColorAsState(
        targetValue = thumbColor ?: if (accentSelected) colors.primary.copy(alpha = 0.16f) else colors.segmentedPill,
        animationSpec = OrangeMotion.snappySpring(),
        label = "tab_thumb_bg",
    )
    val effectiveSelectedBorder = selectedBorderColor
        ?: if (accentSelected) null else colors.segmentedPillBorder.takeIf { it.alpha > 0f }
    val resolvedThumbBorder = if (effectiveSelectedBorder != null) {
        Modifier.border(0.6.dp, effectiveSelectedBorder, pillShape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier.orangeMinTouchTarget(minHeight = OrangeSpacing.MinTouchTarget),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .heightIn(min = height)
                .clip(outerShape)
                .background(trackColor ?: colors.segmentedTrack)
                .then(outerBorderMod)
                .selectableGroup()
                .padding(OrangeSpacing.SegmentedTabPadding),
        ) {
            var innerWidthPx by remember { mutableIntStateOf(0) }
            val tabWidthPx = (innerWidthPx.toFloat() / tabs.size.toFloat()).coerceAtLeast(1f)
            val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val targetOffsetPx = tabWidthPx * clampedIdx
            var isDragging by remember { mutableStateOf(false) }
            var dragOffsetPx by remember { mutableFloatStateOf(targetOffsetPx) }
            val indicatorOffset = remember { Animatable(targetOffsetPx) }
            var lastLayoutSignature by remember { mutableStateOf(tabs.size to tabWidthPx) }
            var lastHoveredIdx by remember { mutableIntStateOf(clampedIdx) }

            DisposableEffect(tabs.size, tabWidthPx) {
                onDispose { isDragging = false }
            }

            LaunchedEffect(targetOffsetPx, isDragging, tabs.size, tabWidthPx) {
                val layoutSignature = tabs.size to tabWidthPx
                if (layoutSignature != lastLayoutSignature) {
                    lastLayoutSignature = layoutSignature
                    dragOffsetPx = targetOffsetPx
                    indicatorOffset.snapTo(targetOffsetPx)
                } else if (!isDragging) {
                    if (indicatorOffset.value != dragOffsetPx && dragOffsetPx != targetOffsetPx) {
                        indicatorOffset.snapTo(dragOffsetPx)
                    }
                    indicatorOffset.animateTo(targetOffsetPx, OrangeMotion.defaultSpring())
                    dragOffsetPx = targetOffsetPx
                }
            }

            val pillScaleX by animateFloatAsState(
                targetValue = if (isDragging) 1.04f else 1f,
                animationSpec = OrangeMotion.snappySpring(),
                label = "tab_pill_sx",
            )
            val pillScaleY by animateFloatAsState(
                targetValue = if (isDragging) 1.02f else 1f,
                animationSpec = OrangeMotion.snappySpring(),
                label = "tab_pill_sy",
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = (height - OrangeSpacing.SegmentedTabPadding * 2).coerceAtLeast(0.dp))
                    .onSizeChanged { innerWidthPx = it.width }
                    .pointerInput(tabs.size, tabWidthPx, rtl, enabled) {
                        if (!enabled) return@pointerInput
                        fun logicalX(x: Float) = if (rtl) size.width - x else x
                        try {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isDragging = true
                                    lastHoveredIdx = latestIdx
                                    val maxOffset = (tabs.size - 1) * tabWidthPx
                                    dragOffsetPx = (logicalX(offset.x) - tabWidthPx * 0.5f).coerceIn(0f, maxOffset)
                                    val idx = floor(logicalX(offset.x) / tabWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                                    if (idx != lastHoveredIdx) {
                                        lastHoveredIdx = idx
                                        haptics.perform(OrangeHapticType.SegmentTick)
                                        latestOnSelect(idx)
                                    }
                                },
                                onDragEnd = { isDragging = false },
                                onDragCancel = { isDragging = false },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val maxOffset = (tabs.size - 1) * tabWidthPx
                                    dragOffsetPx = (logicalX(change.position.x) - tabWidthPx * 0.5f).coerceIn(0f, maxOffset)
                                    val hovered = floor(logicalX(change.position.x) / tabWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                                    if (hovered != lastHoveredIdx) {
                                        lastHoveredIdx = hovered
                                        haptics.perform(OrangeHapticType.SegmentTick)
                                        latestOnSelect(hovered)
                                    }
                                },
                            )
                        } finally {
                            isDragging = false
                        }
                    },
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .offset {
                                val currentPx = if (isDragging) dragOffsetPx else indicatorOffset.value
                                IntOffset(currentPx.roundToInt(), 0)
                            }
                            .fillMaxWidth(1f / tabs.size.toFloat())
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pillScaleX
                                scaleY = pillScaleY
                            }
                            .clip(pillShape)
                            .background(resolvedThumbBg)
                            .then(resolvedThumbBorder),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { index, label ->
                        val selected = index == clampedIdx
                        val textColor = when {
                            !selected -> colors.textSecondary
                            accentSelected -> colors.primary
                            else -> colors.textPrimary
                        }
                        val fontSize = when {
                            height <= 32.dp && tabs.size >= 4 -> 11.sp
                            height <= 32.dp -> 12.sp
                            else -> TextStyle.Default.fontSize
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = (height - OrangeSpacing.SegmentedTabPadding * 2).coerceAtLeast(0.dp))
                                .clip(pillShape)
                                .orangeHoverFocus(cornerRadius = resolvedPillCorner, enabled = enabled)
                                .semantics {
                                    role = Role.Tab
                                    this.selected = selected
                                }
                                .clickable(
                                    enabled = enabled,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!selected) haptics.perform(OrangeHapticType.SegmentTick)
                                        onTabSelected(index)
                                    },
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            OrangeText(
                                text = label,
                                color = textColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                style = OrangeTheme.typography.button.merge(
                                    TextStyle(
                                        fontSize = fontSize,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
