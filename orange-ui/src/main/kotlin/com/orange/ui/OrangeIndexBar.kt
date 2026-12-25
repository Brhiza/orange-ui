package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlin.math.floor

internal fun resolveIndexBarSlot(yPx: Float, totalHeightPx: Float, count: Int): Int {
    if (count <= 0) return -1
    if (totalHeightPx <= 0f) return 0
    val raw = floor((yPx / totalHeightPx) * count).toInt()
    return raw.coerceIn(0, count - 1)
}

/**
 * 侧边 A–Z 快速字母定位索引条，支持点按与垂直滑选并左侧浮出放大提示气泡。
 */
@Composable
fun OrangeIndexBar(
    letters: List<String>,
    selectedIndex: Int,
    onSelect: (index: Int, letter: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (letters.isEmpty()) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val isZh = strings.isChineseLocale()
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val latestOnSelect by rememberUpdatedState(onSelect)
    var barSize by remember { mutableStateOf(IntSize.Zero) }
    var dragging by remember { mutableStateOf(false) }
    var activePopupIdx by remember { mutableIntStateOf(-1) }
    var lastBubbleLetter by remember { mutableStateOf("") }
    val popupTransition = remember { MutableTransitionState(false) }
    val pillShape = remember { G2RoundedCornerShape(14.dp) }
    val indexRangeDesc = remember(letters, isZh) {
        if (isZh) "字母快速索引条" else "${letters.first()}–${letters.last()}"
    }

    DisposableEffect(Unit) {
        onDispose {
            dragging = false
            activePopupIdx = -1
        }
    }

    fun triggerSlot(y: Float) {
        val idx = resolveIndexBarSlot(y, barSize.height.toFloat(), letters.size)
        if (idx >= 0 && idx != activePopupIdx) {
            activePopupIdx = idx
            lastBubbleLetter = letters[idx]
            haptics.perform(OrangeHapticType.SegmentTick)
            latestOnSelect(idx, letters[idx])
        }
    }

    val bubbleVisible = dragging && activePopupIdx in letters.indices
    popupTransition.targetState = bubbleVisible
    val showPopup = popupTransition.currentState || popupTransition.targetState || !popupTransition.isIdle

    Box(modifier = modifier) {
        if (showPopup && lastBubbleLetter.isNotEmpty()) {
            val bubbleOffsetPx = with(density) { (-58).dp.roundToPx() }
            Popup(
                alignment = Alignment.CenterStart,
                offset = IntOffset(bubbleOffsetPx, 0),
            ) {
                AnimatedVisibility(
                    visibleState = popupTransition,
                    enter = fadeIn(tween(100)) + scaleIn(initialScale = 0.8f),
                    exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.8f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .orangeGlass(
                                level = OrangeGlassLevel.L4,
                                shape = CircleShape,
                                cornerRadius = 23.dp,
                                useLiveBackdrop = false,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = lastBubbleLetter,
                            style = TextStyle(
                                color = colors.primary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }

        // Use plain Layout instead of BoxWithConstraints so IntrinsicSize.Max parents never crash.
        Layout(
            modifier = Modifier
                .clip(pillShape)
                .background(if (dragging) colors.inputSurface else Color.Transparent)
                .selectableGroup()
                .semantics { contentDescription = indexRangeDesc }
                .padding(vertical = 6.dp, horizontal = 6.dp)
                .onSizeChanged { barSize = it }
                .pointerInput(letters) {
                    detectTapGestures(
                        onTap = { pos ->
                            val idx = resolveIndexBarSlot(pos.y, barSize.height.toFloat(), letters.size)
                            if (idx >= 0) {
                                lastBubbleLetter = letters[idx]
                                haptics.perform(OrangeHapticType.Tick)
                                latestOnSelect(idx, letters[idx])
                            }
                        },
                    )
                }
                .pointerInput(letters) {
                    detectVerticalDragGestures(
                        onDragStart = { pos ->
                            dragging = true
                            triggerSlot(pos.y)
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            triggerSlot(change.position.y)
                        },
                        onDragEnd = {
                            dragging = false
                            activePopupIdx = -1
                        },
                        onDragCancel = {
                            dragging = false
                            activePopupIdx = -1
                        },
                    )
                },
            content = {
                letters.forEachIndexed { idx, letter ->
                    val isSelected = idx == selectedIndex
                    val actionLabel = if (isZh) "跳转到 $letter" else letter
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) colors.primary else Color.Transparent)
                            .semantics {
                                role = Role.Button
                                contentDescription = actionLabel
                                selected = isSelected
                                onClick(label = actionLabel) {
                                    lastBubbleLetter = letter
                                    haptics.perform(OrangeHapticType.Tick)
                                    latestOnSelect(idx, letter)
                                    true
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = letter,
                            maxLines = 1,
                            style = TextStyle(
                                color = if (isSelected) colors.onPrimary else colors.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            },
        ) { measurables, constraints ->
            val count = measurables.size
            val minSlotPx = 8.dp.roundToPx()
            val maxSlotPx = 18.dp.roundToPx()
            val compactThresholdPx = 14.dp.roundToPx()
            val compactHeight = constraints.hasBoundedHeight &&
                constraints.maxHeight < (count * compactThresholdPx)
            val gapPx = if (compactHeight) 0 else 2.dp.roundToPx()
            val slotSizePx = if (constraints.hasBoundedHeight && count > 0) {
                ((constraints.maxHeight - gapPx * (count - 1).coerceAtLeast(0)) / count)
                    .coerceIn(minSlotPx, maxSlotPx)
            } else {
                maxSlotPx
            }
            val childConstraints = Constraints.fixed(slotSizePx, slotSizePx)
            val placeables = measurables.map { it.measure(childConstraints) }
            val totalHeight = slotSizePx * count + gapPx * (count - 1).coerceAtLeast(0)
            layout(slotSizePx, totalHeight) {
                var y = 0
                placeables.forEach { placeable ->
                    placeable.placeRelative(0, y)
                    y += slotSizePx + gapPx
                }
            }
        }
    }
}
