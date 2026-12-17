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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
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
    title: String? = null,
    maxWidth: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    showDragHandle: Boolean = true,
    useGlass: Boolean = true,
    containerColor: Color? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrangeOverlayHost.current
    if (overlayHost == null) {
        if (!visible) return
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrangeTheme.colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRequest,
                    ),
                contentAlignment = Alignment.BottomCenter,
            ) {
                OrangeBottomSheetBody(
                    visible = visible,
                    onDismissRequest = onDismissRequest,
                    title = title,
                    maxWidth = maxWidth,
                    contentPadding = contentPadding,
                    showDragHandle = showDragHandle,
                    useLiveBackdrop = false,
                    useGlass = useGlass,
                    containerColor = containerColor,
                    headerTrailing = headerTrailing,
                    content = content,
                )
            }
        }
        return
    }

    val overlayId = remember { Any() }
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val shouldRender = transitionState.currentState || transitionState.targetState || !transitionState.isIdle

    val overlayContent: @Composable () -> Unit = {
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
                            onClick = { if (transitionState.targetState) onDismissRequest() },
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
                    visible = visible,
                    onDismissRequest = onDismissRequest,
                    title = title,
                    maxWidth = maxWidth,
                    contentPadding = contentPadding,
                    showDragHandle = showDragHandle,
                    useLiveBackdrop = true,
                    useGlass = useGlass,
                    containerColor = containerColor,
                    headerTrailing = headerTrailing,
                    content = content,
                )
            }
        }
    }

    if (shouldRender) {
        SideEffect {
            overlayHost.upsert(overlayId, onDismissRequest, transitionState, overlayContent)
        }
    }
    DisposableEffect(overlayHost, shouldRender) {
        if (shouldRender) {
            overlayHost.upsert(overlayId, onDismissRequest, transitionState, overlayContent)
        }
        onDispose {
            overlayHost.remove(overlayId)
        }
    }
}

@Composable
private fun OrangeBottomSheetBody(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String?,
    maxWidth: Dp?,
    contentPadding: PaddingValues,
    showDragHandle: Boolean,
    useLiveBackdrop: Boolean,
    useGlass: Boolean,
    containerColor: Color?,
    headerTrailing: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val windowInfo = OrangeTheme.windowInfo
    val haptics = rememberOrangeHaptics()
    val shape = remember { G2TopRoundedCornerShape(OrangeSpacing.SheetTopCornerRadius) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val latestDismiss by rememberUpdatedState(onDismissRequest)
    val latestVisible by rememberUpdatedState(visible)
    val dismissThreshold = with(LocalDensity.current) { 80.dp.toPx() }
    val resolvedMaxWidth = maxWidth ?: if (windowInfo.isLargeScreen) 540.dp else 1000.dp

    LaunchedEffect(visible) {
        if (visible) dragOffsetY = 0f
    }

    val surfaceMod = if (useGlass) {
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
        dragOffsetY = (dragOffsetY + delta).coerceAtLeast(0f)
    }
    val headerDragMod = Modifier.draggable(
        state = dragState,
        orientation = Orientation.Vertical,
        enabled = visible,
        onDragStopped = {
            if (latestVisible && dragOffsetY > dismissThreshold) {
                haptics.perform(OrangeHapticType.Tick)
                latestDismiss()
                // Give the owner a frame to apply the visibility change.
                withFrameNanos { }
            }
            if (latestVisible) {
                dragState.drag {
                    animate(dragOffsetY, 0f, animationSpec = OrangeMotion.defaultSpring()) { value, _ ->
                        if (latestVisible) dragBy(value.coerceAtLeast(0f) - dragOffsetY)
                    }
                }
            }
        },
    )

    Column(
        modifier = Modifier
            .widthIn(max = resolvedMaxWidth)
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
                            .size(OrangeSpacing.SheetHandleWidth, OrangeSpacing.SheetHandleHeight)
                            .clip(CircleShape)
                            .background(colors.divider),
                    )
                    Spacer(Modifier.height(14.dp))
                }
                if (!title.isNullOrEmpty() || headerTrailing != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!title.isNullOrEmpty()) {
                            BasicText(
                                text = title,
                                modifier = Modifier.weight(1f),
                                style = OrangeTheme.typography.dialogTitle.merge(TextStyle(color = colors.textPrimary)),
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
        Spacer(Modifier.height(12.dp))
    }
}

/** Retains the original positional call and JVM signature. */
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
