package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeEdgeFade
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight
import java.util.Locale
import kotlin.math.abs

/**
 * OriginOS 7 多分类可横向滚动胶囊页签栏（选中项自动基于视口中心平滑居中）。
 */
@Composable
fun OrangeScrollableTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 36.dp,
    horizontalSpacing: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp),
    trailingContent: (@Composable () -> Unit)? = null,
) {
    if (tabs.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val listState = rememberLazyListState()
    val pillShape = remember(height) { G2RoundedCornerShape(height / 2f) }
    val clamped = selectedIndex.coerceIn(0, tabs.lastIndex)

    LaunchedEffect(clamped, tabs.size) {
        val layoutInfo = listState.layoutInfo
        val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == clamped }
        if (item != null && layoutInfo.viewportSize.width > 0) {
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            val itemCenter = item.offset + item.size / 2
            val delta = itemCenter - viewportCenter
            if (abs(delta) > 4) {
                listState.animateScrollToItem(
                    index = clamped,
                    scrollOffset = -(layoutInfo.viewportSize.width - item.size) / 2,
                )
            }
        } else {
            listState.animateScrollToItem(index = clamped)
            val afterInfo = listState.layoutInfo
            val afterItem = afterInfo.visibleItemsInfo.firstOrNull { it.index == clamped }
            if (afterItem != null && afterInfo.viewportSize.width > 0) {
                listState.animateScrollToItem(
                    index = clamped,
                    scrollOffset = -(afterInfo.viewportSize.width - afterItem.size) / 2,
                )
            }
        }
    }

    val listRow: @Composable (Modifier) -> Unit = { rowMod ->
        LazyRow(
            state = listState,
            modifier = rowMod
                .orangeEdgeFade(
                    fadeStart = listState.canScrollBackward,
                    fadeEnd = listState.canScrollForward,
                    fadeWidth = 24.dp,
                )
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .selectableGroup(),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(
                items = tabs,
                key = { index, label -> "${index}_$label" },
            ) { index, label ->
                val isSelected = index == clamped
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) colors.primary else colors.inputSurface,
                    animationSpec = OrangeMotion.snappySpring(),
                    label = "scroll_tab_bg_$index",
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.onPrimary else colors.textSecondary,
                    animationSpec = OrangeMotion.snappySpring(),
                    label = "scroll_tab_fg_$index",
                )

                Box(
                    modifier = Modifier
                        .orangeMinTouchTarget(minHeight = OrangeSpacing.MinTouchTarget)
                        .orangeHoverFocus(cornerRadius = height / 2f, enabled = enabled)
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                        }
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (!isSelected) haptics.perform(OrangeHapticType.SegmentTick)
                                onTabSelected(index)
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = height)
                            .clip(pillShape)
                            .background(bgColor)
                            .orangeTouchLight(
                                scene = OrangeTouchLightScene.BUTTON,
                                shape = pillShape,
                                enabled = if (enabled) null else false,
                            )
                            .padding(horizontal = if (height <= 30.dp) 10.dp else 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        OrangeText(
                            text = label,
                            color = textColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = OrangeTheme.typography.button.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            }
        }
    }

    if (trailingContent != null) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listRow(Modifier.weight(1f))
            OrangeVerticalDivider(topIndent = 4.dp, bottomIndent = 4.dp)
            trailingContent()
        }
    } else {
        listRow(modifier.fillMaxWidth())
    }
}

/**
 * 液态胶囊分页指示器：当前页平滑拉长为 `20.dp` 主色胶囊，支持配合 `PagerState` 偏移 [pageOffsetFraction] 在绘制阶段零重组实时插值。
 */
@Composable
fun OrangePagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    pageOffsetFraction: Float = 0f,
    activeColor: Color = OrangeTheme.colors.primary,
    inactiveColor: Color = OrangeTheme.colors.divider,
) {
    if (pageCount <= 1) return
    val strings = OrangeTheme.strings
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val clamped = currentPage.coerceIn(0, pageCount - 1)
    val safeOffset = pageOffsetFraction.coerceFiniteIn(-1f, 1f, fallback = 0f)
    val position = (clamped + safeOffset).coerceIn(0f, (pageCount - 1).toFloat())
    val dotHeight = 6.dp
    val dotGap = 6.dp
    val activeExtraWidth = 14.dp
    // Total width is invariant regardless of active page fraction (no layout jumps during swipe).
    val totalWidth = dotHeight * pageCount + activeExtraWidth + dotGap * (pageCount - 1)

    Canvas(
        modifier = modifier
            .width(totalWidth)
            .height(dotHeight)
            .semantics {
                contentDescription = String.format(Locale.ROOT, strings.pageIndicator, clamped + 1, pageCount)
            },
    ) {
        val hPx = dotHeight.toPx()
        val gapPx = dotGap.toPx()
        val extraPx = activeExtraWidth.toPx()
        val rPx = hPx / 2f
        val corner = CornerRadius(rPx, rPx)
        var cursor = 0f
        for (i in 0 until pageCount) {
            val logicalIndex = if (isRtl) (pageCount - 1 - i) else i
            val proximity = (1f - abs(position - logicalIndex)).coerceIn(0f, 1f)
            val wPx = hPx + extraPx * proximity
            val dotColor = lerp(inactiveColor, activeColor, proximity)
            drawRoundRect(
                color = dotColor,
                topLeft = Offset(cursor, 0f),
                size = Size(wPx, hPx),
                cornerRadius = corner,
            )
            cursor += wPx + gapPx
        }
    }
}
