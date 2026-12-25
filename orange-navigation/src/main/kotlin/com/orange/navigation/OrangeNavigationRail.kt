package com.orange.navigation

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight
import com.orange.ui.OrangeBadge
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** 侧边悬浮导航栏停靠方向（默认 [End] 右侧，对齐 iPhone Duo 右手拇指区）。 */
enum class OrangeRailSide {
    Start,
    End,
}

internal const val OrangeCompactRailWidthDp = 58

/**
 * 对标 iPhone Duo（iOS 27 HIG）的紧凑竖向悬浮玻璃导航胶囊：
 * - 支持垂直拖拽扫选（Scrubbing）与液态透镜形变随指滑移；内容超出可用高度时自动切换为可纵向滚动；
 * - [compactIconOnly] 开启后收窄为 `58.dp` 纯图标胶囊，长按会在内侧浮出玻璃文字标签防盲猜；
 * - [minimized] 收起态平滑形变为单枚 `54.dp` 悬浮玻璃圆钮，点击后展开完整侧栏。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrangeNavigationRail(
    items: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrangeGlassBackdropState? = null,
    side: OrangeRailSide = OrangeRailSide.End,
    compactIconOnly: Boolean = false,
    minimized: Boolean = false,
    onExpandRequest: (() -> Unit)? = null,
    interactiveSpecular: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val accessibilityManager = LocalAccessibilityManager.current
    val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestIdx by rememberUpdatedState(clampedIdx)
    val latestItems by rememberUpdatedState(items)
    var tooltipIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(tooltipIndex, compactIconOnly, minimized) {
        if (!compactIconOnly || minimized) {
            tooltipIndex = null
            return@LaunchedEffect
        }
        if (tooltipIndex != null) {
            val timeoutMs = accessibilityManager?.calculateRecommendedTimeoutMillis(
                originalTimeoutMillis = 1400L,
                containsText = true,
            ) ?: 1400L
            delay(timeoutMs)
            tooltipIndex = null
        }
    }

    AnimatedContent(
        targetState = minimized,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(tween(150)) + scaleIn(initialScale = 0.86f, animationSpec = OrangeMotion.snappySpring())) togetherWith
                (fadeOut(tween(110)) + scaleOut(targetScale = 0.86f, animationSpec = tween(110))) using
                SizeTransform(clip = false)
        },
        contentAlignment = Alignment.BottomCenter,
        label = "duo_rail_morph",
    ) { isMinimized ->
        if (isMinimized) {
            val activeItem = items[clampedIdx]
            val canExpand = onExpandRequest != null
            val miniShape = remember { G2RoundedCornerShape(OrangeSpacing.FloatingBarRadius) }
            val activeDesc = buildNavItemSemanticsDescription(activeItem, strings)
            val expandDesc = if (canExpand) {
                "${strings.expandNavigation} ($activeDesc)"
            } else {
                activeDesc
            }
            Box(
                modifier = Modifier
                    .size(OrangeSpacing.FloatingBarHeight)
                    .orangeGlass(
                        level = OrangeGlassLevel.L1,
                        shape = miniShape,
                        cornerRadius = OrangeSpacing.FloatingBarRadius,
                        backdropState = backdropState,
                        interactiveSpecular = interactiveSpecular,
                    )
                    .orangeTouchLight(
                        scene = OrangeTouchLightScene.BOTTOM_NAV,
                        shape = miniShape,
                        enabled = if (canExpand) null else false,
                    )
                    .semantics(mergeDescendants = true) {
                        if (canExpand) role = Role.Button
                        contentDescription = expandDesc
                    }
                    .clickable(
                        enabled = canExpand,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onExpandRequest?.invoke()
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.clearAndSetSemantics {}) {
                    CompositionLocalProvider(LocalOrangeContentColor provides colors.actionLink) {
                        activeItem.icon(true)
                    }
                    if (activeItem.badgeCount > 0 || activeItem.showBadgeDot) {
                        OrangeBadge(
                            count = if (activeItem.badgeCount > 0) activeItem.badgeCount else null,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-3).dp),
                        )
                    }
                }
            }
        } else {
            val compactHeight = OrangeTheme.windowInfo.isCompactHeight
            val railWidth = if (compactIconOnly) OrangeCompactRailWidthDp.dp else OrangeSpacing.NavigationRailWidth
            val itemHeight = when {
                compactIconOnly -> OrangeSpacing.MinTouchTarget
                compactHeight -> 50.dp
                else -> OrangeSpacing.NavigationRailItemHeight
            }
            val itemGap = if (compactHeight) 4.dp else 6.dp
            val railVerticalPad = if (compactHeight) 6.dp else 8.dp
            val railRadius = if (compactIconOnly) 29.dp else 28.dp
            val railShape = remember(railRadius) { G2RoundedCornerShape(railRadius) }
            val itemShape = remember(compactIconOnly) { G2RoundedCornerShape(if (compactIconOnly) 20.dp else 18.dp) }
            val tooltipShape = remember { G2RoundedCornerShape(14.dp) }

            val itemHeightPx = with(density) { itemHeight.toPx() }
            val itemGapPx = with(density) { itemGap.toPx() }
            val tooltipGapPx = with(density) { 10.dp.roundToPx() }
            var measuredItemHeightPx by remember(items.size, itemHeightPx, compactIconOnly, density.fontScale) {
                mutableFloatStateOf(itemHeightPx)
            }
            val effectiveItemHeightPx = maxOf(itemHeightPx, measuredItemHeightPx)
            val effectiveItemHeight = with(density) { effectiveItemHeightPx.toDp() }
            val targetPillYPx = (effectiveItemHeightPx + itemGapPx) * clampedIdx
            val isDraggingState = remember { mutableStateOf(false) }
            val dragPillYPxState = remember { mutableFloatStateOf(targetPillYPx) }
            var lastHoveredIdx by remember { mutableIntStateOf(clampedIdx) }
            val totalRailHeight = effectiveItemHeight * items.size + itemGap * (items.size - 1).coerceAtLeast(0) + railVerticalPad * 2

            DisposableEffect(items.size, effectiveItemHeightPx, itemGapPx) {
                onDispose { isDraggingState.value = false }
            }

            val animPillYPxState = animateFloatAsState(
                targetValue = if (isDraggingState.value) dragPillYPxState.floatValue else targetPillYPx,
                animationSpec = OrangeMotion.defaultSpring(),
                label = "rail_pill_y_px",
            )

            BoxWithConstraints(
                modifier = Modifier
                    .width(railWidth)
                    .orangeGlass(
                        level = OrangeGlassLevel.L1,
                        shape = railShape,
                        cornerRadius = railRadius,
                        backdropState = backdropState,
                        interactiveSpecular = interactiveSpecular,
                    )
                    .padding(horizontal = 6.dp, vertical = railVerticalPad),
            ) {
                val canScroll = constraints.hasBoundedHeight && totalRailHeight > maxHeight
                val scrollMod = if (canScroll) {
                    Modifier.verticalScroll(rememberScrollState())
                } else {
                    Modifier
                }
                val scrubMod = if (canScroll) {
                    Modifier
                } else {
                    Modifier.pointerInput(items.size, effectiveItemHeightPx, itemGapPx) {
                        try {
                            detectVerticalDragGestures(
                                onDragStart = { startOffset ->
                                    val currentItems = latestItems
                                    tooltipIndex = null
                                    val idx = resolveScrubTargetIndex(startOffset.y, effectiveItemHeightPx, itemGapPx, currentItems.size)
                                    lastHoveredIdx = latestIdx
                                    if (currentItems.getOrNull(idx)?.enabled == false) {
                                        isDraggingState.value = false
                                        return@detectVerticalDragGestures
                                    }
                                    isDraggingState.value = true
                                    dragPillYPxState.floatValue = clampScrubOffset(startOffset.y, effectiveItemHeightPx, itemGapPx, currentItems.size)
                                    if (idx != lastHoveredIdx) {
                                        lastHoveredIdx = idx
                                        haptics.perform(OrangeHapticType.SegmentTick)
                                        latestOnSelect(idx)
                                    }
                                },
                                onDragEnd = { isDraggingState.value = false },
                                onDragCancel = { isDraggingState.value = false },
                                onVerticalDrag = { change, _ ->
                                    change.consume()
                                    val currentItems = latestItems
                                    val posY = change.position.y
                                    val hovered = resolveScrubTargetIndex(posY, effectiveItemHeightPx, itemGapPx, currentItems.size)
                                    if (currentItems.getOrNull(hovered)?.enabled == false) return@detectVerticalDragGestures
                                    isDraggingState.value = true
                                    dragPillYPxState.floatValue = clampScrubOffset(posY, effectiveItemHeightPx, itemGapPx, currentItems.size)
                                    if (hovered != lastHoveredIdx) {
                                        lastHoveredIdx = hovered
                                        haptics.perform(OrangeHapticType.SegmentTick)
                                        latestOnSelect(hovered)
                                    }
                                },
                            )
                        } finally {
                            isDraggingState.value = false
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(scrollMod)
                        .then(scrubMod),
                ) {
                    OrangeLiquidSelectionPill(
                        modifier = Modifier
                            .offset {
                                val y = if (isDraggingState.value) dragPillYPxState.floatValue else animPillYPxState.value
                                IntOffset(0, y.roundToInt())
                            }
                            .fillMaxWidth()
                            .heightIn(min = effectiveItemHeight),
                        shape = itemShape,
                        isDragging = isDraggingState.value,
                        stretchHorizontal = false,
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(itemGap),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        items.forEachIndexed { index, item ->
                            key(item.id) {
                                val isSelected = index == clampedIdx
                                val hasCustomDesc = item.contentDescription != null
                                val badgeState = buildNavItemBadgeStateDescription(item, strings)
                                val a11yDescription = if (compactIconOnly || hasCustomDesc) {
                                    buildNavItemSemanticsDescription(item, strings)
                                } else {
                                    null
                                }
                                val itemContentColor = if (isSelected) colors.actionLink else colors.navNormalText
                                val itemMod = if (compactIconOnly) {
                                    Modifier.combinedClickable(
                                        enabled = item.enabled,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            tooltipIndex = null
                                            if (!isSelected) haptics.perform(OrangeHapticType.SegmentTick)
                                            onSelect(index)
                                        },
                                        onLongClick = {
                                            haptics.perform(OrangeHapticType.LongPress)
                                            tooltipIndex = index
                                        },
                                    )
                                } else {
                                    Modifier.clickable(
                                        enabled = item.enabled,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            if (!isSelected) haptics.perform(OrangeHapticType.SegmentTick)
                                            onSelect(index)
                                        },
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                                        .heightIn(min = itemHeight)
                                        .onSizeChanged { size ->
                                            if (size.height > 0 && size.height.toFloat() > measuredItemHeightPx) {
                                                measuredItemHeightPx = size.height.toFloat()
                                            }
                                        }
                                        .alpha(if (item.enabled) 1f else 0.45f)
                                        .clip(itemShape)
                                        .orangeTouchLight(
                                            scene = OrangeTouchLightScene.BOTTOM_NAV,
                                            shape = itemShape,
                                            enabled = if (item.enabled) null else false,
                                        )
                                        .orangeHoverFocus(cornerRadius = if (compactIconOnly) 20.dp else 18.dp, enabled = item.enabled)
                                        .semantics(mergeDescendants = true) {
                                            role = Role.Tab
                                            selected = isSelected
                                            if (a11yDescription != null) {
                                                contentDescription = a11yDescription
                                            } else if (badgeState != null) {
                                                stateDescription = badgeState
                                            }
                                        }
                                        .then(itemMod)
                                        .padding(vertical = if (compactIconOnly) 0.dp else 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(modifier = Modifier.clearAndSetSemantics {}) {
                                            CompositionLocalProvider(LocalOrangeContentColor provides itemContentColor) {
                                                item.icon(isSelected)
                                            }
                                            if (item.badgeCount > 0 || item.showBadgeDot) {
                                                OrangeBadge(
                                                    count = if (item.badgeCount > 0) item.badgeCount else null,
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
                                                style = OrangeTheme.typography.caption.merge(
                                                    TextStyle(
                                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                        color = itemContentColor,
                                                    ),
                                                ),
                                            )
                                        }
                                    }

                                    if (compactIconOnly && tooltipIndex == index) {
                                        val positionProvider = remember(side, tooltipGapPx) {
                                            object : PopupPositionProvider {
                                                override fun calculatePosition(
                                                    anchorBounds: IntRect,
                                                    windowSize: IntSize,
                                                    layoutDirection: LayoutDirection,
                                                    popupContentSize: IntSize,
                                                ): IntOffset {
                                                    val placeOnLeft = if (layoutDirection == LayoutDirection.Rtl) {
                                                        side == OrangeRailSide.Start
                                                    } else {
                                                        side == OrangeRailSide.End
                                                    }
                                                    val x = if (placeOnLeft) {
                                                        anchorBounds.left - popupContentSize.width - tooltipGapPx
                                                    } else {
                                                        anchorBounds.right + tooltipGapPx
                                                    }.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
                                                    val y = (anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2)
                                                        .coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
                                                    return IntOffset(x, y)
                                                }
                                            }
                                        }
                                        Popup(
                                            popupPositionProvider = positionProvider,
                                            onDismissRequest = { tooltipIndex = null },
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .orangeGlass(
                                                        level = OrangeGlassLevel.L4,
                                                        shape = tooltipShape,
                                                        cornerRadius = 14.dp,
                                                        useLiveBackdrop = false,
                                                    )
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                            ) {
                                                BasicText(
                                                    text = item.label,
                                                    style = OrangeTheme.typography.caption.merge(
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
}
