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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight
import com.orange.ui.OrangeBadge
import kotlin.math.roundToInt

internal fun floatingBottomBarVerticalPad(isFoldInner: Boolean): Dp =
    if (isFoldInner) 12.dp else 10.dp

/**
 * OriginOS 7 悬浮液态胶囊底栏（锁定高度 `54.dp`、圆角 `27.dp`、`L1` 实时液态玻璃）。
 * - 支持按住水平拖拽扫选页签与液态透镜形变跟手滑移；
 * - 支持 [minimized] 自动收纳为单枚圆形入口并与 [trailingAction] 热区钮并列停靠。
 */
@Composable
fun OrangeFloatingBottomBar(
    items: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrangeGlassBackdropState? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    minimized: Boolean = false,
    onExpandRequest: (() -> Unit)? = null,
    interactiveSpecular: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val windowInfo = OrangeTheme.windowInfo
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val pillShape = remember { G2RoundedCornerShape(OrangeSpacing.FloatingBarRadius) }
    val innerCapsuleShape = remember { G2RoundedCornerShape(24.dp) }
    val hasTrailing = trailingAction != null
    val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)
    val latestOnSelect by rememberUpdatedState(onSelect)
    val latestIdx by rememberUpdatedState(clampedIdx)
    val latestItems by rememberUpdatedState(items)
    val barMaxWidth = when {
        hasTrailing && windowInfo.isFoldInner -> 410.dp
        hasTrailing -> 440.dp
        windowInfo.isFoldInner -> 340.dp
        else -> 420.dp
    }
    val verticalPad = floatingBottomBarVerticalPad(windowInfo.isFoldInner)
    val horizontalPad = if (hasTrailing) 16.dp else 20.dp
    val anyEnabled = items.any { it.enabled }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .navigationBarsPadding()
            .padding(horizontal = horizontalPad, vertical = verticalPad),
        contentAlignment = if (minimized) Alignment.CenterEnd else Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = barMaxWidth)
                .then(if (minimized) Modifier else Modifier.fillMaxWidth()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = minimized,
                modifier = if (minimized) Modifier else Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.88f, animationSpec = OrangeMotion.snappySpring())) togetherWith
                        (fadeOut(tween(110)) + scaleOut(targetScale = 0.88f, animationSpec = tween(110))) using
                        SizeTransform(clip = false)
                },
                contentAlignment = Alignment.CenterStart,
                label = "duo_bottom_bar_morph",
            ) { isMinimized ->
                if (isMinimized) {
                    val activeItem = items[clampedIdx]
                    val canExpand = onExpandRequest != null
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
                                shape = pillShape,
                                cornerRadius = OrangeSpacing.FloatingBarRadius,
                                backdropState = backdropState,
                                interactiveSpecular = interactiveSpecular,
                            )
                            .orangeTouchLight(
                                scene = OrangeTouchLightScene.BOTTOM_NAV,
                                shape = pillShape,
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
                    val minInnerHeight = (OrangeSpacing.FloatingBarHeight - 6.dp).coerceAtLeast(OrangeSpacing.MinTouchTarget)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = OrangeSpacing.FloatingBarHeight)
                            .orangeGlass(
                                level = OrangeGlassLevel.L1,
                                shape = pillShape,
                                cornerRadius = OrangeSpacing.FloatingBarRadius,
                                backdropState = backdropState,
                                interactiveSpecular = interactiveSpecular,
                            )
                            .orangeTouchLight(
                                scene = OrangeTouchLightScene.BOTTOM_NAV,
                                shape = pillShape,
                                enabled = if (anyEnabled) null else false,
                            )
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                    ) {
                        val itemWidth = maxWidth / items.size
                        val itemWidthPx = with(density) { itemWidth.toPx() }
                        val targetOffsetPx = itemWidthPx * clampedIdx
                        val isDraggingState = remember { mutableStateOf(false) }
                        val dragOffsetPxState = remember { mutableFloatStateOf(targetOffsetPx) }
                        var lastHoveredIdx by remember { mutableIntStateOf(clampedIdx) }
                        val barWidthPx = itemWidthPx * items.size

                        DisposableEffect(items.size, itemWidthPx) {
                            onDispose { isDraggingState.value = false }
                        }

                        val animOffsetPxState = animateFloatAsState(
                            targetValue = if (isDraggingState.value) dragOffsetPxState.floatValue else targetOffsetPx,
                            animationSpec = OrangeMotion.defaultSpring(),
                            label = "bottom_bar_pill_x_px",
                        )

                        // Single-pass layout so heightIn(min = ...) grows naturally at 1.5x–2.0x font scale
                        // without fillMaxHeight() expanding the bar to full viewport height.
                        Layout(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(items.size, itemWidthPx, isRtl) {
                                    try {
                                        detectHorizontalDragGestures(
                                            onDragStart = { startOffset ->
                                                val currentItems = latestItems
                                                val logicalX = if (isRtl) (barWidthPx - startOffset.x) else startOffset.x
                                                val idx = resolveScrubTargetIndex(logicalX, itemWidthPx, 0f, currentItems.size)
                                                lastHoveredIdx = latestIdx
                                                if (currentItems.getOrNull(idx)?.enabled == false) {
                                                    isDraggingState.value = false
                                                    return@detectHorizontalDragGestures
                                                }
                                                isDraggingState.value = true
                                                dragOffsetPxState.floatValue = clampScrubOffset(logicalX, itemWidthPx, 0f, currentItems.size)
                                                if (idx != lastHoveredIdx) {
                                                    lastHoveredIdx = idx
                                                    haptics.perform(OrangeHapticType.SegmentTick)
                                                    latestOnSelect(idx)
                                                }
                                            },
                                            onDragEnd = { isDraggingState.value = false },
                                            onDragCancel = { isDraggingState.value = false },
                                            onHorizontalDrag = { change, _ ->
                                                change.consume()
                                                val currentItems = latestItems
                                                val logicalX = if (isRtl) (barWidthPx - change.position.x) else change.position.x
                                                val hovered = resolveScrubTargetIndex(logicalX, itemWidthPx, 0f, currentItems.size)
                                                if (currentItems.getOrNull(hovered)?.enabled == false) return@detectHorizontalDragGestures
                                                isDraggingState.value = true
                                                dragOffsetPxState.floatValue = clampScrubOffset(logicalX, itemWidthPx, 0f, currentItems.size)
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
                                },
                            content = {
                                OrangeLiquidSelectionPill(
                                    modifier = Modifier.width(itemWidth),
                                    shape = innerCapsuleShape,
                                    isDragging = isDraggingState.value,
                                    stretchHorizontal = true,
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = minInnerHeight),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    items.forEachIndexed { index, item ->
                                        key(item.id) {
                                            val isSelected = index == clampedIdx
                                            val hasCustomDesc = item.contentDescription != null
                                            val badgeState = buildNavItemBadgeStateDescription(item, strings)
                                            val a11yDescription = if (hasCustomDesc) {
                                                buildNavItemSemanticsDescription(item, strings)
                                            } else {
                                                null
                                            }
                                            val itemContentColor = if (isSelected) colors.actionLink else colors.navNormalText
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                                                    .alpha(if (item.enabled) 1f else 0.45f)
                                                    .clip(innerCapsuleShape)
                                                    .orangeHoverFocus(cornerRadius = 24.dp, enabled = item.enabled)
                                                    .semantics(mergeDescendants = true) {
                                                        role = Role.Tab
                                                        selected = isSelected
                                                        if (a11yDescription != null) {
                                                            contentDescription = a11yDescription
                                                        } else if (badgeState != null) {
                                                            stateDescription = badgeState
                                                        }
                                                    }
                                                    .clickable(
                                                        enabled = item.enabled,
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = {
                                                            if (!isSelected) haptics.perform(OrangeHapticType.SegmentTick)
                                                            onSelect(index)
                                                        },
                                                    )
                                                    .padding(vertical = 2.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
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
                                                    Spacer(Modifier.height(1.dp))
                                                    BasicText(
                                                        text = item.label,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        style = OrangeTheme.typography.caption.merge(
                                                            TextStyle(
                                                                fontSize = 10.sp,
                                                                lineHeight = 12.sp,
                                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                                color = itemContentColor,
                                                            ),
                                                        ),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                        ) { measurables, constraints ->
                            val rowPlaceable = measurables[1].measure(constraints.copy(minHeight = minInnerHeight.roundToPx()))
                            val pillWidthPx = itemWidthPx.roundToInt().coerceIn(0, rowPlaceable.width.coerceAtLeast(0))
                            val pillPlaceable = measurables[0].measure(Constraints.fixed(pillWidthPx, rowPlaceable.height))
                            val x = if (isDraggingState.value) dragOffsetPxState.floatValue else animOffsetPxState.value
                            layout(rowPlaceable.width, rowPlaceable.height) {
                                pillPlaceable.placeRelative(x.roundToInt(), 0)
                                rowPlaceable.placeRelative(0, 0)
                            }
                        }
                    }
                }
            }

            if (trailingAction != null) {
                trailingAction()
            }
        }
    }
}
