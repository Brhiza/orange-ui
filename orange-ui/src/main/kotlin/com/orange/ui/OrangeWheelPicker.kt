package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlin.math.abs

/**
 * OriginOS 7 惯性吸附滚轮选择器（对标系统 `VWheelView` & MIUIX `NumberPicker` 滚轮手感）。
 * 中央聚焦胶囊高亮，上下渐隐缩放，每切换一格自动触发清脆刻度震动反馈。
 */
@Composable
fun OrangeWheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visibleCount: Int = 5,
    itemHeight: Dp = 40.dp,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val effectiveVisibleCount = if (visibleCount % 2 == 0) visibleCount + 1 else visibleCount.coerceAtLeast(3)
    val halfVisible = (effectiveVisibleCount - 1) / 2
    val itemHeightPx = with(density) { itemHeight.toPx().coerceAtLeast(1f) }
    val clampedInitial = selectedIndex.coerceIn(0, items.lastIndex)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = clampedInitial)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val latestCallback by rememberUpdatedState(onSelectedIndexChange)

    val centerIndex by remember(items.size, itemHeightPx) {
        derivedStateOf {
            val base = listState.firstVisibleItemIndex
            val extra = if (listState.firstVisibleItemScrollOffset > itemHeightPx * 0.5f) 1 else 0
            (base + extra).coerceIn(0, items.lastIndex)
        }
    }

    LaunchedEffect(listState, items.size) {
        snapshotFlow { centerIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { newIndex ->
                haptics.perform(OrangeHapticType.Tick)
                latestCallback(newIndex)
            }
    }

    LaunchedEffect(selectedIndex, items.size) {
        val target = selectedIndex.coerceIn(0, items.lastIndex)
        if (!listState.isScrollInProgress && centerIndex != target) {
            listState.animateScrollToItem(target)
        }
    }

    val lensShape = remember { G2RoundedCornerShape(12.dp) }

    Box(
        modifier = modifier
            .height(itemHeight * effectiveVisibleCount)
            .clip(lensShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .clip(lensShape)
                .background(colors.inputSurface),
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(halfVisible) {
                Spacer(Modifier.height(itemHeight))
            }
            items(items.size) { index ->
                val dist = abs(index - centerIndex)
                val alpha = when (dist) {
                    0 -> 1f
                    1 -> 0.52f
                    else -> 0.24f
                }
                val scale = when (dist) {
                    0 -> 1.06f
                    1 -> 0.94f
                    else -> 0.86f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .graphicsLayer {
                            this.alpha = alpha
                            scaleX = scale
                            scaleY = scale
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = items[index],
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.toolbarTitleCompact.merge(
                            TextStyle(
                                color = if (dist == 0) colors.primary else colors.textPrimary,
                                fontWeight = if (dist == 0) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                        ),
                    )
                }
            }
            items(halfVisible) {
                Spacer(Modifier.height(itemHeight))
            }
        }
    }
}

/**
 * 便捷 24 小时制滚轮时间选择器。
 */
@Composable
fun OrangeTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val hours = remember { (0..23).map { "%02d".format(it) } }
    val minutes = remember { (0..59).map { "%02d".format(it) } }
    val safeHour = hour.coerceIn(0, 23)
    val safeMinute = minute.coerceIn(0, 59)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        OrangeWheelPicker(
            items = hours,
            selectedIndex = safeHour,
            onSelectedIndexChange = { newHour -> onTimeChange(newHour, safeMinute) },
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        BasicText(
            text = ":",
            style = OrangeTheme.typography.largeTitle.merge(
                TextStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
            ),
        )
        Spacer(Modifier.width(12.dp))
        OrangeWheelPicker(
            items = minutes,
            selectedIndex = safeMinute,
            onSelectedIndexChange = { newMinute -> onTimeChange(safeHour, newMinute) },
            modifier = Modifier.weight(1f),
        )
    }
}
