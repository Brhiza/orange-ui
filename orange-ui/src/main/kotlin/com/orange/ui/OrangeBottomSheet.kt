package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2TopRoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlin.math.roundToInt

/**
 * OriginOS 7 底部弹出面板（顶部 G2 `28.dp` 圆角、`L4` 液态玻璃质感、支持下拉阻尼关闭）。
 * 在 `OrangeScaffold` / `OrangeAdaptiveScaffold` 内自动使用同窗宿主以呈现真实实时 AGSL 折射。
 */
@Composable
fun OrangeBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    maxWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    showDragHandle: Boolean = true,
    useGlass: Boolean = true,
    containerColor: Color? = null,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
    dragEnabled: Boolean = true,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrangeOverlayHost.current
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val shouldRender = transitionState.currentState || transitionState.targetState || !transitionState.isIdle

    if (overlayHost == null) {
        if (!shouldRender) return
        Dialog(
            onDismissRequest = { if (transitionState.targetState) onDismissRequest() },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = dismissOnClickOutside,
                dismissOnBackPress = dismissOnBackPress,
                decorFitsSystemWindows = false,
            ),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(160)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OrangeTheme.colors.scrim)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (dismissOnClickOutside && transitionState.targetState) {
                                        onDismissRequest()
                                    }
                                },
                            ),
                    )
                }
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = OrangeMotion.snappySpring(),
                    ) + fadeIn(tween(180)),
                    exit = slideOutVertically(
                        targetOffsetY = { it },
                        animationSpec = tween(200),
                    ) + fadeOut(tween(160)),
                ) {
                    OrangeBottomSheetBody(
                        modifier = modifier,
                        visible = visible,
                        onDismissRequest = onDismissRequest,
                        title = title,
                        maxWidth = maxWidth,
                        contentPadding = contentPadding,
                        showDragHandle = showDragHandle,
                        useLiveBackdrop = false,
                        useGlass = useGlass,
                        containerColor = containerColor,
                        dragEnabled = dragEnabled,
                        headerTrailing = headerTrailing,
                        content = content,
                    )
                }
            }
        }
        return
    }

    val overlayId = remember { Any() }
    val latestOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val latestDismissOnBackPress by rememberUpdatedState(dismissOnBackPress)
    val latestDismissOnClickOutside by rememberUpdatedState(dismissOnClickOutside)
    val latestModifier by rememberUpdatedState(modifier)
    val latestVisible by rememberUpdatedState(visible)
    val latestTitle by rememberUpdatedState(title)
    val latestMaxWidth by rememberUpdatedState(maxWidth)
    val latestContentPadding by rememberUpdatedState(contentPadding)
    val latestShowDragHandle by rememberUpdatedState(showDragHandle)
    val latestUseGlass by rememberUpdatedState(useGlass)
    val latestContainerColor by rememberUpdatedState(containerColor)
    val latestDragEnabled by rememberUpdatedState(dragEnabled)
    val latestHeaderTrailing by rememberUpdatedState(headerTrailing)
    val latestContent by rememberUpdatedState(content)
    val backDismiss = remember {
        {
            if (latestDismissOnBackPress) latestOnDismissRequest()
        }
    }

    val overlayContent = remember<@Composable () -> Unit> {
        {
            val colors = OrangeTheme.colors
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(160)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.scrim)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (latestDismissOnClickOutside && transitionState.targetState) {
                                        latestOnDismissRequest()
                                    }
                                },
                            ),
                    )
                }
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = OrangeMotion.snappySpring(),
                    ) + fadeIn(tween(180)),
                    exit = slideOutVertically(
                        targetOffsetY = { it },
                        animationSpec = tween(200),
                    ) + fadeOut(tween(160)),
                ) {
                    OrangeBottomSheetBody(
                        modifier = latestModifier,
                        visible = latestVisible,
                        onDismissRequest = latestOnDismissRequest,
                        title = latestTitle,
                        maxWidth = latestMaxWidth,
                        contentPadding = latestContentPadding,
                        showDragHandle = latestShowDragHandle,
                        useLiveBackdrop = true,
                        useGlass = latestUseGlass,
                        containerColor = latestContainerColor,
                        dragEnabled = latestDragEnabled,
                        headerTrailing = latestHeaderTrailing,
                        content = latestContent,
                    )
                }
            }
        }
    }

    SideEffect {
        if (shouldRender) {
            overlayHost.upsert(overlayId, backDismiss, transitionState, OrangeOverlayPriority.Sheet, overlayContent)
        }
    }
    DisposableEffect(overlayHost, shouldRender) {
        onDispose {
            if (shouldRender) {
                overlayHost.remove(overlayId)
            }
        }
    }
}

@Composable
private fun OrangeBottomSheetBody(
    modifier: Modifier = Modifier,
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String?,
    maxWidth: Dp?,
    contentPadding: PaddingValues,
    showDragHandle: Boolean,
    useLiveBackdrop: Boolean,
    useGlass: Boolean,
    containerColor: Color?,
    dragEnabled: Boolean,
    headerTrailing: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val windowInfo = OrangeTheme.windowInfo
    val haptics = rememberOrangeHaptics()
    val shape = remember { G2TopRoundedCornerShape(OrangeSpacing.SheetTopCornerRadius) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var dismissingByDrag by remember { mutableStateOf(false) }
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestVisible by rememberUpdatedState(visible)
    val density = LocalDensity.current
    val dismissThreshold = with(density) { 80.dp.toPx() }
    val flingVelocityThreshold = with(density) { 600.dp.toPx() }
    val resolvedMaxWidth = maxWidth ?: windowInfo.adaptiveSpec.sheetMaxWidth
    val resolvedMaxHeight = (windowInfo.heightDp * if (windowInfo.isCompactHeight) 0.92f else 0.88f)
        .coerceAtLeast(220.dp)

    LaunchedEffect(visible, dragEnabled) {
        if (visible || !dragEnabled) {
            dragOffsetY = 0f
            dismissingByDrag = false
        }
    }

    val surfaceMod = if (useGlass && containerColor == null) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L4,
            shape = shape,
            cornerRadius = OrangeSpacing.SheetTopCornerRadius,
            useLiveBackdrop = useLiveBackdrop,
        )
    } else {
        Modifier
            .clip(shape)
            .background(containerColor ?: colors.sheetSurface)
    }

    val dragState = rememberDraggableState { delta ->
        if (!dismissingByDrag) {
            dragOffsetY = (dragOffsetY + delta).coerceAtLeast(0f)
        }
    }
    val headerDragMod = Modifier.draggable(
        state = dragState,
        orientation = Orientation.Vertical,
        enabled = visible && dragEnabled,
        onDragStopped = { velocity ->
            val shouldDismiss = dragOffsetY > dismissThreshold || velocity > flingVelocityThreshold
            if (latestVisible && shouldDismiss) {
                dismissingByDrag = true
                haptics.perform(OrangeHapticType.Tick)
                latestDismiss()
            } else if (latestVisible && !dismissingByDrag) {
                dragState.drag {
                    animate(dragOffsetY, 0f, initialVelocity = velocity, animationSpec = OrangeMotion.defaultSpring()) { value, _ ->
                        if (latestVisible && !dismissingByDrag) dragBy(value.coerceAtLeast(0f) - dragOffsetY)
                    }
                }
            }
        },
    )

    Column(
        modifier = modifier
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .widthIn(max = resolvedMaxWidth)
            .heightIn(max = resolvedMaxHeight)
            .fillMaxWidth()
            .offset { IntOffset(0, dragOffsetY.roundToInt().coerceAtLeast(0)) }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .then(surfaceMod)
            .navigationBarsPadding()
            .imePadding()
            .padding(contentPadding),
    ) {
        if (showDragHandle || !title.isNullOrEmpty() || headerTrailing != null) {
            Column(modifier = Modifier.fillMaxWidth().then(headerDragMod)) {
                if (showDragHandle) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .semantics {
                                contentDescription = strings.swipeDownToClosePanel
                                onClick(label = strings.closePanel) {
                                    if (latestVisible) {
                                        dismissingByDrag = true
                                        latestDismiss()
                                        true
                                    } else {
                                        false
                                    }
                                }
                            }
                            .padding(vertical = 8.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(OrangeSpacing.SheetHandleWidth, OrangeSpacing.SheetHandleHeight)
                                .clip(CircleShape)
                                .background(colors.divider),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
                if (!title.isNullOrEmpty() || headerTrailing != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!title.isNullOrEmpty()) {
                            OrangeText(
                                text = title,
                                color = colors.textPrimary,
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { heading() },
                                style = OrangeTheme.typography.dialogTitle,
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        headerTrailing?.invoke()
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
        content()
    }
}

/** Retains the original positional call and JVM signature. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    legacyContent: @Composable ColumnScope.() -> Unit,
) = OrangeBottomSheet(
    visible = visible,
    onDismissRequest = onDismissRequest,
    title = title,
    content = legacyContent,
    showDragHandle = true,
)
