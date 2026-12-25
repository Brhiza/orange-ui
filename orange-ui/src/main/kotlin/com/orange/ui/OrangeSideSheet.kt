package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeAdaptiveSpec
import com.orange.core.adaptive.resolveOrangeSidePanelWidth
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class OrangeSideSheetEdge {
    Start,
    End,
}

internal fun resolveOrangeSideSheetWidth(
    availableWidth: Dp,
    spec: OrangeAdaptiveSpec,
    widthFraction: Float = Float.NaN,
    maxWidth: Dp = Dp.Unspecified,
): Dp {
    val fractionOverride = if (widthFraction.isFinite()) {
        widthFraction.coerceFiniteIn(0.35f, 1f)
    } else {
        null
    }
    return resolveOrangeSidePanelWidth(
        availableWidth = availableWidth,
        spec = spec,
        widthFractionOverride = fractionOverride,
        maxWidthOverride = maxWidth,
    )
}

/**
 * 返回侧边面板向外关闭/滑出的物理水平方向符号：
 * `-1` 表示屏幕左侧向外，`+1` 表示屏幕右侧向外。
 */
internal fun resolveSideSheetOutwardSign(
    edge: OrangeSideSheetEdge,
    layoutDirection: LayoutDirection,
): Int {
    val isVisualLeft = (edge == OrangeSideSheetEdge.Start) == (layoutDirection == LayoutDirection.Ltr)
    return if (isVisualLeft) -1 else 1
}

/**
 * OriginOS 7 侧边弹出面板（适用平板/折叠屏筛选器与详情抽屉，L4 液态玻璃质感，支持水平拖拽关闭与 RTL）。
 * [widthFraction] 默认 `Float.NaN`，表示沿用当前窗口断点的自适应 `spec.sidePanelWidthFraction`。
 */
@Composable
fun OrangeSideSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    edge: OrangeSideSheetEdge = OrangeSideSheetEdge.End,
    widthFraction: Float = Float.NaN,
    maxWidth: Dp = Dp.Unspecified,
    useGlass: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    containerColor: Color? = null,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
    dragEnabled: Boolean = true,
    scrollable: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)
    val maxWidthOverride = maxWidth
    val windowInfo = OrangeTheme.windowInfo

    val outwardSign = resolveSideSheetOutwardSign(edge, layoutDirection)
    val isVisualLeft = outwardSign < 0
    val strings = OrangeTheme.strings
    val topSideCutoutSides = if (edge == OrangeSideSheetEdge.Start) {
        WindowInsetsSides.Top + WindowInsetsSides.Start
    } else {
        WindowInsetsSides.Top + WindowInsetsSides.End
    }
    val statusBars = WindowInsets.statusBars
    val displayCutout = WindowInsets.displayCutout
    val navigationBars = WindowInsets.navigationBars
    val ime = WindowInsets.ime
    val combinedInsets = remember(statusBars, displayCutout, navigationBars, ime, topSideCutoutSides) {
        val topSideInsets = statusBars.union(displayCutout.only(topSideCutoutSides))
        val bottomInsets = navigationBars
            .union(displayCutout.only(WindowInsetsSides.Bottom))
            .union(ime)
        topSideInsets.union(bottomInsets)
    }
    val panelAlignment = if (edge == OrangeSideSheetEdge.Start) Alignment.CenterStart else Alignment.CenterEnd
    val panelShape = remember(edge) {
        if (edge == OrangeSideSheetEdge.Start) {
            G2RoundedCornerShape(topStart = 0.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 0.dp)
        } else {
            G2RoundedCornerShape(topStart = 28.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 28.dp)
        }
    }
    val dismissDistancePx = with(density) { 96.dp.toPx() }
    val dismissVelocityPx = with(density) { 900.dp.toPx() }

    OrangeOverlayPortal(
        visible = visible,
        onDismissRequest = { if (dismissOnBackPress) latestOnDismiss() },
    ) { transitionState, useLiveBackdrop ->
        var dragOffsetPx by remember { mutableFloatStateOf(0f) }
        var settleJob by remember { mutableStateOf<Job?>(null) }

        LaunchedEffect(visible, edge, dragEnabled, layoutDirection) {
            if (visible || !dragEnabled) {
                settleJob?.cancel()
                settleJob = null
                dragOffsetPx = 0f
            }
        }

        val surfaceMod = if (useGlass && containerColor == null) {
            Modifier.orangeGlass(
                level = OrangeGlassLevel.L4,
                shape = panelShape,
                cornerRadius = 28.dp,
                useLiveBackdrop = useLiveBackdrop,
                backdropState = backdropState,
            )
        } else {
            Modifier
                .clip(panelShape)
                .background(containerColor ?: colors.sheetSurface)
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val panelWidth = resolveOrangeSideSheetWidth(
                availableWidth = this.maxWidth,
                spec = windowInfo.adaptiveSpec,
                widthFraction = widthFraction,
                maxWidth = maxWidthOverride,
            )
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (dismissOnClickOutside && transitionState.targetState) {
                                    latestOnDismiss()
                                }
                            },
                        ),
                )
            }

            AnimatedVisibility(
                visibleState = transitionState,
                modifier = Modifier.align(panelAlignment),
                enter = fadeIn(tween(160)) + slideInHorizontally(
                    animationSpec = OrangeMotion.defaultSpring(),
                    initialOffsetX = { fullWidth -> outwardSign * fullWidth },
                ),
                exit = fadeOut(tween(140)) + slideOutHorizontally(
                    animationSpec = tween(180),
                    targetOffsetX = { fullWidth -> outwardSign * fullWidth },
                ),
            ) {
                Column(
                    modifier = modifier
                        .fillMaxHeight()
                        .width(panelWidth)
                        // Use absoluteOffset so physical pointer delta from draggable() is never double-mirrored in RTL.
                        .absoluteOffset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                        .then(
                            if (dragEnabled) {
                                Modifier.draggable(
                                    orientation = Orientation.Horizontal,
                                    onDragStarted = {
                                        settleJob?.cancel()
                                        settleJob = null
                                    },
                                    state = rememberDraggableState { delta ->
                                        settleJob?.cancel()
                                        settleJob = null
                                        val next = dragOffsetPx + delta
                                        dragOffsetPx = if (isVisualLeft) next.coerceAtMost(0f) else next.coerceAtLeast(0f)
                                    },
                                    onDragStopped = { velocity ->
                                        val movedOut = if (isVisualLeft) -dragOffsetPx else dragOffsetPx
                                        val flungOut = if (isVisualLeft) velocity < -dismissVelocityPx else velocity > dismissVelocityPx
                                        if ((movedOut > dismissDistancePx || (flungOut && abs(velocity) > dismissVelocityPx)) &&
                                            transitionState.targetState
                                        ) {
                                            haptics.perform(OrangeHapticType.Click)
                                            latestOnDismiss()
                                        } else {
                                            settleJob?.cancel()
                                            val start = dragOffsetPx
                                            settleJob = scope.launch {
                                                animate(
                                                    initialValue = start,
                                                    targetValue = 0f,
                                                    initialVelocity = velocity,
                                                    animationSpec = OrangeMotion.snappySpring(),
                                                ) { value, _ ->
                                                    dragOffsetPx = value
                                                }
                                            }
                                        }
                                    },
                                )
                            } else {
                                Modifier
                            },
                        )
                        .then(surfaceMod)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .windowInsetsPadding(combinedInsets),
                ) {
                    CompositionLocalProvider(LocalOrangeContentColor provides colors.textPrimary) {
                        if (!title.isNullOrEmpty() || headerTrailing != null) {
                            val headerTopPad = if (windowInfo.isCompactHeight) 6.dp else 12.dp
                            val headerBottomPad = if (windowInfo.isCompactHeight) 6.dp else 8.dp
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 12.dp, top = headerTopPad, bottom = headerBottomPad),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (!title.isNullOrEmpty()) {
                                    OrangeText(
                                        text = title,
                                        modifier = Modifier
                                            .weight(1f)
                                            .semantics { heading() },
                                        style = OrangeTheme.typography.dialogTitle.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                        ),
                                        maxLines = 1,
                                    )
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                if (headerTrailing != null) {
                                    headerTrailing()
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(
                                            role = Role.Button,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                haptics.perform(OrangeHapticType.Click)
                                                if (transitionState.targetState) latestOnDismiss()
                                            },
                                        )
                                        .semantics { contentDescription = strings.close },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.size(12.dp)) {
                                        val stroke = 1.8.dp.toPx()
                                        drawLine(colors.textSecondary, Offset.Zero, Offset(size.width, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                                        drawLine(colors.textSecondary, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                                    }
                                }
                            }
                            OrangeDivider()
                        } else {
                            Spacer(Modifier.height(8.dp))
                        }

                        val bodyScrollMod = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
                        val effectiveBodyPadding = if (windowInfo.isCompactHeight && contentPadding == PaddingValues(horizontal = 20.dp, vertical = 12.dp)) {
                            PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                        } else {
                            contentPadding
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .then(bodyScrollMod)
                                .padding(effectiveBodyPadding),
                            content = content,
                        )
                    }
                }
            }
        }
    }
}
