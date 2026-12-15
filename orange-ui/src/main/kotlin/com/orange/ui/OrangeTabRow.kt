package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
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
) {
    if (tabs.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val outerShape = remember { G2RoundedCornerShape(20.dp) }
    val pillShape = remember { G2RoundedCornerShape(17.dp) }
    val clampedIdx = selectedIndex.coerceIn(0, tabs.lastIndex)
    val latestOnSelect by rememberUpdatedState(onTabSelected)
    val latestIdx by rememberUpdatedState(clampedIdx)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(OrangeSpacing.SegmentedTabHeight)
            .clip(outerShape)
            .background(colors.inputSurface)
            .padding(OrangeSpacing.SegmentedTabPadding),
    ) {
        val tabWidth = maxWidth / tabs.size
        val tabWidthPx = with(density) { tabWidth.toPx().coerceAtLeast(1f) }
        val targetOffsetPx = tabWidthPx * clampedIdx
        var isDragging by remember { mutableStateOf(false) }
        var dragOffsetPx by remember { mutableFloatStateOf(targetOffsetPx) }
        var lastHoveredIdx by remember { mutableIntStateOf(clampedIdx) }

        val animOffsetPx by animateFloatAsState(
            targetValue = if (isDragging) dragOffsetPx else targetOffsetPx,
            animationSpec = OrangeMotion.defaultSpring(),
            label = "tab_indicator_offset_px",
        )
        val currentOffsetPx = if (isDragging) dragOffsetPx else animOffsetPx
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
                .fillMaxSize()
                .pointerInput(tabs.size, tabWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            lastHoveredIdx = latestIdx
                            val maxOffset = (tabs.size - 1) * tabWidthPx
                            dragOffsetPx = (offset.x - tabWidthPx * 0.5f).coerceIn(0f, maxOffset)
                            val idx = floor(offset.x / tabWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                            if (idx != lastHoveredIdx) {
                                lastHoveredIdx = idx
                                haptics.perform(OrangeHapticType.SegmentTick)
                                latestOnSelect(idx)
                            }
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { change, _ ->
                            val maxOffset = (tabs.size - 1) * tabWidthPx
                            dragOffsetPx = (change.position.x - tabWidthPx * 0.5f).coerceIn(0f, maxOffset)
                            val hovered = floor(change.position.x / tabWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                            if (hovered != lastHoveredIdx) {
                                lastHoveredIdx = hovered
                                haptics.perform(OrangeHapticType.SegmentTick)
                                latestOnSelect(hovered)
                            }
                        },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(currentOffsetPx.roundToInt(), 0) }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = pillScaleX
                        scaleY = pillScaleY
                    }
                    .clip(pillShape)
                    .background(colors.cardSurface),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, label ->
                    val selected = index == clampedIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (!selected) haptics.perform(OrangeHapticType.SegmentTick)
                                    onTabSelected(index)
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = OrangeTheme.typography.button.merge(
                                TextStyle(
                                    color = if (selected) colors.textPrimary else colors.textSecondary,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }
}
