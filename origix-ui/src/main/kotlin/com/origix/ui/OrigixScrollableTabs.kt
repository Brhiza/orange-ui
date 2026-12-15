package com.origix.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixTouchLight

/**
 * OriginOS 7 多分类可横向滚动胶囊页签栏（适用 5–12+ 分类场景，选中项自动平滑定位居中）。
 */
@Composable
fun OrigixScrollableTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp),
) {
    if (tabs.isEmpty()) return
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val listState = rememberLazyListState()
    val pillShape = remember { G2RoundedCornerShape(17.dp) }
    val clamped = selectedIndex.coerceIn(0, tabs.lastIndex)

    LaunchedEffect(clamped) {
        listState.animateScrollToItem(index = (clamped - 1).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(tabs) { index, label ->
            val isSelected = index == clamped
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.primary else colors.inputSurface,
                animationSpec = OrigixMotion.snappySpring(),
                label = "scroll_tab_bg_$index",
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) colors.onPrimary else colors.textSecondary,
                animationSpec = OrigixMotion.snappySpring(),
                label = "scroll_tab_fg_$index",
            )

            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(pillShape)
                    .background(bgColor)
                    .origixTouchLight(scene = OrigixTouchLightScene.BUTTON, shape = pillShape)
                    .semantics {
                        role = Role.Tab
                        selected = isSelected
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!isSelected) haptics.perform(OrigixHapticType.SegmentTick)
                            onTabSelected(index)
                        },
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = label,
                    maxLines = 1,
                    style = OrigixTheme.typography.button.merge(
                        TextStyle(
                            color = textColor,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    ),
                )
            }
        }
    }
}

/**
 * 液态胶囊分页指示器：当前页平滑拉长为 `20.dp` 主色胶囊，支持配合 `PagerState` 偏移微调。
 */
@Composable
fun OrigixPagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = OrigixTheme.colors.primary,
    inactiveColor: Color = OrigixTheme.colors.divider,
) {
    if (pageCount <= 1) return
    val clamped = currentPage.coerceIn(0, pageCount - 1)
    val dotShape = remember { G2RoundedCornerShape(3.dp) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until pageCount) {
            val selected = i == clamped
            val width by animateDpAsState(
                targetValue = if (selected) 20.dp else 6.dp,
                animationSpec = OrigixMotion.snappySpring(),
                label = "pager_dot_w_$i",
            )
            val color by animateColorAsState(
                targetValue = if (selected) activeColor else inactiveColor,
                animationSpec = OrigixMotion.snappySpring(),
                label = "pager_dot_c_$i",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(6.dp)
                    .clip(dotShape)
                    .background(color),
            )
        }
    }
}
