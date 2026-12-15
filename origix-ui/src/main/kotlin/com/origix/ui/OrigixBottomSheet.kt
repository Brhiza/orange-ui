package com.origix.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2TopRoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * OriginOS 7 底部弹出面板（顶部 G2 `28.dp` 圆角、`L4` 液态玻璃质感、支持下拉阻尼关闭）。
 * 在 `OrigixScaffold` / `OrigixAdaptiveScaffold` 内自动使用同窗宿主以呈现真实实时 AGSL 折射。
 */
@Composable
fun OrigixBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrigixOverlayHost.current
    if (overlayHost == null) {
        if (!visible) return
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrigixTheme.colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissRequest,
                    ),
                contentAlignment = Alignment.BottomCenter,
            ) {
                OrigixBottomSheetBody(
                    onDismissRequest = onDismissRequest,
                    title = title,
                    useLiveBackdrop = false,
                    content = content,
                )
            }
        }
        return
    }

    val overlayId = remember { Any() }
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val shouldRender = transitionState.currentState || transitionState.targetState

    val overlayContent: @Composable () -> Unit = {
        val colors = OrigixTheme.colors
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
                            onClick = onDismissRequest,
                        ),
                )
            }
            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = OrigixMotion.snappySpring(),
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(200),
                ) + fadeOut(tween(160)),
            ) {
                OrigixBottomSheetBody(
                    onDismissRequest = onDismissRequest,
                    title = title,
                    useLiveBackdrop = true,
                    content = content,
                )
            }
        }
    }

    if (shouldRender) {
        SideEffect {
            overlayHost.upsert(overlayId, onDismissRequest, overlayContent)
        }
    }
    DisposableEffect(overlayHost, shouldRender) {
        if (shouldRender) {
            overlayHost.upsert(overlayId, onDismissRequest, overlayContent)
        }
        onDispose {
            overlayHost.remove(overlayId)
        }
    }
}

@Composable
private fun OrigixBottomSheetBody(
    onDismissRequest: () -> Unit,
    title: String?,
    useLiveBackdrop: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo
    val haptics = rememberOrigixHaptics()
    val shape = remember { G2TopRoundedCornerShape(OrigixSpacing.SheetTopCornerRadius) }
    val dragOffsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        dragOffsetY.snapTo(0f)
    }

    Column(
        modifier = Modifier
            .widthIn(max = if (windowInfo.isFoldInner) 540.dp else 1000.dp)
            .fillMaxWidth()
            .offset { IntOffset(0, dragOffsetY.value.roundToInt().coerceAtLeast(0)) }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .origixGlass(
                level = OrigixGlassLevel.L4,
                shape = shape,
                cornerRadius = OrigixSpacing.SheetTopCornerRadius,
                useLiveBackdrop = useLiveBackdrop,
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (dragOffsetY.value > 180f) {
                                haptics.perform(OrigixHapticType.Tick)
                                onDismissRequest()
                            } else {
                                dragOffsetY.animateTo(0f, OrigixMotion.defaultSpring())
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { dragOffsetY.animateTo(0f, OrigixMotion.defaultSpring()) }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                            dragOffsetY.snapTo(next)
                        }
                    },
                )
            }
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(OrigixSpacing.SheetHandleWidth, OrigixSpacing.SheetHandleHeight)
                .clip(CircleShape)
                .background(colors.divider),
        )
        Spacer(Modifier.height(14.dp))
        if (!title.isNullOrEmpty()) {
            BasicText(
                text = title,
                style = OrigixTheme.typography.dialogTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            Spacer(Modifier.height(12.dp))
        }
        content()
        Spacer(Modifier.height(12.dp))
    }
}
