package com.origix.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight
import com.origix.ui.OrigixBadge
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** 侧边悬浮导航栏停靠方向（默认 [End] 右侧，对齐 iPhone Duo 右手拇指区）。 */
enum class OrigixRailSide {
    Start,
    End,
}

/**
 * 对标 iPhone Duo（iOS 27 HIG）的紧凑竖向悬浮玻璃导航胶囊：
 * - 支持垂直拖拽扫选（Scrubbing）与液态透镜形变随指滑移；
 * - [compactIconOnly] 开启后收窄为 `58.dp` 纯图标胶囊，长按会在内侧浮出玻璃文字标签防盲猜；
 * - [minimized] 收起态平滑形变为单枚 `54.dp` 悬浮玻璃圆钮，点击后展开完整侧栏。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrigixNavigationRail(
    items: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState? = null,
    side: OrigixRailSide = OrigixRailSide.End,
    compactIconOnly: Boolean = false,
    minimized: Boolean = false,
    onExpandRequest: (() -> Unit)? = null,
    interactiveSpecular: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val density = LocalDensity.current
    val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestIdx by rememberUpdatedState(clampedIdx)
    var tooltipIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(tooltipIndex, compactIconOnly, minimized) {
        if (!compactIconOnly || minimized) {
            tooltipIndex = null
            return@LaunchedEffect
        }
        if (tooltipIndex != null) {
            delay(1400)
            tooltipIndex = null
        }
    }

    AnimatedContent(
        targetState = minimized,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(tween(150)) + scaleIn(initialScale = 0.86f, animationSpec = OrigixMotion.snappySpring())) togetherWith
                (fadeOut(tween(110)) + scaleOut(targetScale = 0.86f, animationSpec = tween(110))) using
                SizeTransform(clip = false)
        },
        contentAlignment = Alignment.BottomCenter,
        label = "duo_rail_morph",
    ) { isMinimized ->
        if (isMinimized) {
            val activeItem = items[clampedIdx]
            val miniShape = remember { G2RoundedCornerShape(27.dp) }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .origixGlass(
                        level = OrigixGlassLevel.L1,
                        shape = miniShape,
                        cornerRadius = 27.dp,
                        backdropState = backdropState,
                        interactiveSpecular = interactiveSpecular,
                    )
                    .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = miniShape)
                    .semantics {
                        role = Role.Button
                        contentDescription = "展开导航栏（当前：${activeItem.label}）"
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrigixHapticType.Click)
                            onExpandRequest?.invoke()
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                activeItem.icon(true)
            }
        } else {
            val railWidth = if (compactIconOnly) 58.dp else 76.dp
            val itemHeight = if (compactIconOnly) 48.dp else OrigixSpacing.NavigationRailItemHeight
            val itemGap = 6.dp
            val railRadius = if (compactIconOnly) 29.dp else 28.dp
            val railShape = remember(railRadius) { G2RoundedCornerShape(railRadius) }
            val itemShape = remember(compactIconOnly) { G2RoundedCornerShape(if (compactIconOnly) 20.dp else 18.dp) }
            val tooltipShape = remember { G2RoundedCornerShape(14.dp) }

            val itemHeightPx = with(density) { itemHeight.toPx() }
            val itemGapPx = with(density) { itemGap.toPx() }
            val targetPillYPx = (itemHeightPx + itemGapPx) * clampedIdx
            var isDragging by remember { mutableStateOf(false) }
            var dragPillYPx by remember { mutableFloatStateOf(targetPillYPx) }
            var lastHoveredIdx by remember { mutableIntStateOf(clampedIdx) }

            val animPillYPx by animateFloatAsState(
                targetValue = if (isDragging) dragPillYPx else targetPillYPx,
                animationSpec = OrigixMotion.defaultSpring(),
                label = "rail_pill_y_px",
            )
            val currentPillYPx = if (isDragging) dragPillYPx else animPillYPx

            Box(
                modifier = Modifier
                    .width(railWidth)
                    .origixGlass(
                        level = OrigixGlassLevel.L1,
                        shape = railShape,
                        cornerRadius = railRadius,
                        backdropState = backdropState,
                        interactiveSpecular = interactiveSpecular,
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(items.size, itemHeightPx, itemGapPx) {
                            detectVerticalDragGestures(
                                onDragStart = { startOffset ->
                                    isDragging = true
                                    tooltipIndex = null
                                    val idx = resolveScrubTargetIndex(startOffset.y, itemHeightPx, itemGapPx, items.size)
                                    lastHoveredIdx = latestIdx
                                    dragPillYPx = clampScrubOffset(startOffset.y, itemHeightPx, itemGapPx, items.size)
                                    if (idx != lastHoveredIdx) {
                                        lastHoveredIdx = idx
                                        haptics.perform(OrigixHapticType.SegmentTick)
                                        latestOnSelect(idx)
                                    }
                                },
                                onDragEnd = { isDragging = false },
                                onDragCancel = { isDragging = false },
                                onVerticalDrag = { change, _ ->
                                    val posY = change.position.y
                                    dragPillYPx = clampScrubOffset(posY, itemHeightPx, itemGapPx, items.size)
                                    val hovered = resolveScrubTargetIndex(posY, itemHeightPx, itemGapPx, items.size)
                                    if (hovered != lastHoveredIdx) {
                                        lastHoveredIdx = hovered
                                        haptics.perform(OrigixHapticType.SegmentTick)
                                        latestOnSelect(hovered)
                                    }
                                },
                            )
                        },
                ) {
                    OrigixLiquidSelectionPill(
                        modifier = Modifier
                            .offset { IntOffset(0, currentPillYPx.roundToInt()) }
                            .fillMaxWidth()
                            .height(itemHeight),
                        shape = itemShape,
                        isDragging = isDragging,
                        stretchHorizontal = false,
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(itemGap),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        items.forEachIndexed { index, item ->
                            val isSelected = index == clampedIdx
                            val itemMod = if (compactIconOnly) {
                                Modifier.combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        tooltipIndex = null
                                        if (!isSelected) haptics.perform(OrigixHapticType.SegmentTick)
                                        onSelect(index)
                                    },
                                    onLongClick = {
                                        haptics.perform(OrigixHapticType.LongPress)
                                        tooltipIndex = index
                                    },
                                )
                            } else {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) haptics.perform(OrigixHapticType.SegmentTick)
                                        onSelect(index)
                                    },
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(itemHeight)
                                    .clip(itemShape)
                                    .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = itemShape)
                                    .semantics {
                                        role = Role.Tab
                                        selected = isSelected
                                        contentDescription = item.label
                                    }
                                    .then(itemMod),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box {
                                        item.icon(isSelected)
                                        if (item.badgeCount > 0) {
                                            OrigixBadge(
                                                count = item.badgeCount,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 6.dp, y = (-3).dp),
                                            )
                                        }
                                    }
                                    if (!compactIconOnly) {
                                        Spacer(Modifier.height(4.dp))
                                        BasicText(
                                            text = item.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = OrigixTheme.typography.caption.merge(
                                                TextStyle(
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isSelected) colors.primary else colors.navNormalText,
                                                ),
                                            ),
                                        )
                                    }
                                }

                                if (compactIconOnly && tooltipIndex == index) {
                                    val tipOffsetX = with(density) {
                                        if (side == OrigixRailSide.End) (-68).dp.roundToPx() else 68.dp.roundToPx()
                                    }
                                    Popup(
                                        alignment = if (side == OrigixRailSide.End) Alignment.CenterStart else Alignment.CenterEnd,
                                        offset = IntOffset(tipOffsetX, 0),
                                        onDismissRequest = { tooltipIndex = null },
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .origixGlass(
                                                    level = OrigixGlassLevel.L4,
                                                    shape = tooltipShape,
                                                    cornerRadius = 14.dp,
                                                    useLiveBackdrop = false,
                                                )
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            BasicText(
                                                text = item.label,
                                                style = OrigixTheme.typography.caption.merge(
                                                    TextStyle(
                                                        color = colors.textPrimary,
                                                        fontWeight = FontWeight.Medium,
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
            }
        }
    }
}
