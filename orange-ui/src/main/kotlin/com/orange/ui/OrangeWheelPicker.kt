package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import java.util.Locale
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

internal fun resolveEffectiveWheelItemHeight(itemHeight: Dp): Dp =
    itemHeight.coerceAtLeast(OrangeSpacing.MinTouchTarget * 0.8f)

internal fun resolveWheelCenterIndex(
    firstVisibleIndex: Int,
    firstVisibleOffsetPx: Int,
    itemHeightPx: Float,
    itemCount: Int,
): Int {
    if (itemCount <= 0) return 0
    val safeHeight = if (itemHeightPx.isFinite() && itemHeightPx > 1f) itemHeightPx else 1f
    val extra = if (firstVisibleOffsetPx > safeHeight * 0.5f) 1 else 0
    return (firstVisibleIndex + extra).coerceIn(0, itemCount - 1)
}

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
    enabled: Boolean = true,
    label: String? = null,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val effectiveVisibleCount = if (visibleCount % 2 == 0) visibleCount + 1 else visibleCount.coerceAtLeast(3)
    val halfVisible = (effectiveVisibleCount - 1) / 2
    val effectiveItemHeight = resolveEffectiveWheelItemHeight(itemHeight)
    val itemHeightPx = with(density) { effectiveItemHeight.toPx().coerceAtLeast(1f) }
    val clampedTarget = selectedIndex.coerceIn(0, items.lastIndex)

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = clampedTarget)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val latestCallback by rememberUpdatedState(onSelectedIndexChange)
    var isProgrammaticScroll by remember { mutableStateOf(false) }

    val centerIndex by remember(items.size, itemHeightPx) {
        derivedStateOf {
            resolveWheelCenterIndex(
                firstVisibleIndex = listState.firstVisibleItemIndex,
                firstVisibleOffsetPx = listState.firstVisibleItemScrollOffset,
                itemHeightPx = itemHeightPx,
                itemCount = items.size,
            )
        }
    }

    LaunchedEffect(listState, items.size) {
        snapshotFlow { centerIndex }
            .distinctUntilChanged()
            .drop(1)
            .collect { newIndex ->
                if (!isProgrammaticScroll) {
                    haptics.perform(OrangeHapticType.Tick)
                    latestCallback(newIndex)
                }
            }
    }

    LaunchedEffect(clampedTarget, items.size, listState.isScrollInProgress) {
        if (!listState.isScrollInProgress && centerIndex != clampedTarget) {
            isProgrammaticScroll = true
            try {
                if (listState.firstVisibleItemIndex >= items.size) {
                    listState.scrollToItem(clampedTarget)
                } else {
                    listState.animateScrollToItem(clampedTarget)
                }
            } finally {
                isProgrammaticScroll = false
            }
        }
    }

    val lensShape = remember { G2RoundedCornerShape(12.dp) }

    Box(
        modifier = modifier
            .height(effectiveItemHeight * effectiveVisibleCount)
            .clip(lensShape)
            .graphicsLayer { alpha = if (enabled) 1f else ORANGE_DISABLED_ALPHA }
            .semantics {
                if (!label.isNullOrEmpty()) contentDescription = label
                stateDescription = items[centerIndex]
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = centerIndex.toFloat(),
                    range = 0f..items.lastIndex.toFloat(),
                    steps = (items.size - 2).coerceAtLeast(0),
                )
                setProgress { target ->
                    if (!enabled) return@setProgress false
                    val targetIdx = target.roundToInt().coerceIn(0, items.lastIndex)
                    if (targetIdx != centerIndex) {
                        haptics.perform(OrangeHapticType.Tick)
                        latestCallback(targetIdx)
                        scope.launch { listState.animateScrollToItem(targetIdx) }
                    }
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(effectiveItemHeight)
                .clip(lensShape)
                .background(colors.inputSurface),
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            userScrollEnabled = enabled,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(halfVisible) {
                Spacer(Modifier.height(effectiveItemHeight))
            }
            items(items.size) { index ->
                val isCentered by remember(index) {
                    derivedStateOf { centerIndex == index }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(effectiveItemHeight)
                        .graphicsLayer {
                            val dist = abs(index - centerIndex)
                            alpha = when (dist) {
                                0 -> 1f
                                1 -> 0.52f
                                else -> 0.24f
                            }
                            val s = when (dist) {
                                0 -> 1.06f
                                1 -> 0.94f
                                else -> 0.86f
                            }
                            scaleX = s
                            scaleY = s
                        }
                        .clickable(
                            enabled = enabled && !isCentered,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            scope.launch {
                                listState.animateScrollToItem(index)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = items[index],
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.toolbarTitleCompact.merge(
                            TextStyle(
                                color = if (isCentered) colors.primary else colors.textPrimary,
                                fontWeight = if (isCentered) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                        ),
                    )
                }
            }
            items(halfVisible) {
                Spacer(Modifier.height(effectiveItemHeight))
            }
        }
    }
}

/**
 * 便捷 24 小时制滚轮时间选择器（支持分钟步进，并发滚动时读取最新兄弟值）。
 */
@Composable
fun OrangeTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    minuteStep: Int = 1,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val safeStep = minuteStep.coerceIn(1, 30)
    val hours = remember { (0..23).map { String.format(Locale.ROOT, "%02d", it) } }
    val minuteValues = remember(safeStep) { (0..59 step safeStep).toList() }
    val minuteLabels = remember(minuteValues) { minuteValues.map { String.format(Locale.ROOT, "%02d", it) } }
    val safeHour = hour.coerceIn(0, 23)
    val safeMinuteIndex = remember(minute, minuteValues) {
        val clamped = minute.coerceIn(0, 59)
        minuteValues.indices.minByOrNull { abs(minuteValues[it] - clamped) } ?: 0
    }
    val latestHour by rememberUpdatedState(safeHour)
    val latestMinute by rememberUpdatedState(minuteValues[safeMinuteIndex])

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
            onSelectedIndexChange = { newHour -> onTimeChange(newHour, latestMinute) },
            modifier = Modifier.weight(1f),
            label = strings.hour,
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
            items = minuteLabels,
            selectedIndex = safeMinuteIndex,
            onSelectedIndexChange = { idx ->
                onTimeChange(latestHour, minuteValues[idx.coerceIn(0, minuteValues.lastIndex)])
            },
            modifier = Modifier.weight(1f),
            label = strings.minute,
        )
    }
}

/**
 * 同窗 L4 液态玻璃时间选择弹窗。
 */
@Composable
fun OrangeTimePickerDialog(
    visible: Boolean,
    hour: Int,
    minute: Int,
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    title: String? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    minuteStep: Int = 1,
) {
    val strings = OrangeTheme.strings
    val latestHour by rememberUpdatedState(hour)
    val latestMinute by rememberUpdatedState(minute)
    var draftHour by rememberSaveable { mutableIntStateOf(hour.coerceIn(0, 23)) }
    var draftMinute by rememberSaveable { mutableIntStateOf(minute.coerceIn(0, 59)) }

    // Reset draft atomically only when the dialog opens so external clock ticks do not wipe user edits.
    LaunchedEffect(visible) {
        if (visible) {
            draftHour = latestHour.coerceIn(0, 23)
            draftMinute = latestMinute.coerceIn(0, 59)
        }
    }

    OrangeDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title ?: strings.selectTime,
        confirmText = confirmText ?: strings.confirm,
        dismissText = dismissText ?: strings.cancel,
        onConfirm = {
            onConfirm(draftHour, draftMinute)
            onDismissRequest()
        },
        content = {
            OrangeTimePicker(
                hour = draftHour,
                minute = draftMinute,
                minuteStep = minuteStep,
                onTimeChange = { h, m ->
                    draftHour = h
                    draftMinute = m
                },
            )
        },
    )
}
