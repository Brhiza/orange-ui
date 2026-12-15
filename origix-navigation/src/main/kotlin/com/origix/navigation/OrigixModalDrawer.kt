package com.origix.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass
import com.origix.ui.OrigixOverlayPortal
import kotlin.math.abs
import kotlin.math.roundToInt

@Stable
class OrigixDrawerState(initialOpen: Boolean = false) {
    var isOpen: Boolean by mutableStateOf(initialOpen)
        private set

    fun open() {
        isOpen = true
    }

    fun close() {
        isOpen = false
    }

    fun toggle() {
        isOpen = !isOpen
    }
}

@Composable
fun rememberOrigixDrawerState(initialOpen: Boolean = false): OrigixDrawerState =
    remember { OrigixDrawerState(initialOpen) }

/**
 * OriginOS 7 模态玻璃侧滑抽屉（支持左右侧停靠、大屏限宽 `320.dp`、同窗实时折射与跟手滑动关闭）。
 */
@Composable
fun OrigixModalDrawer(
    drawerState: OrigixDrawerState,
    modifier: Modifier = Modifier,
    side: OrigixRailSide = OrigixRailSide.Start,
    drawerContent: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrigixTheme.colors
    val isStart = side == OrigixRailSide.Start
    val panelShape = remember(isStart) {
        if (isStart) {
            G2RoundedCornerShape(topStart = 0.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 0.dp)
        } else {
            G2RoundedCornerShape(topStart = 24.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 24.dp)
        }
    }

    OrigixOverlayPortal(
        visible = drawerState.isOpen,
        onDismissRequest = { drawerState.close() },
    ) { transitionState, useLiveBackdrop ->
        var dragOffsetPx by remember { mutableFloatStateOf(0f) }

        BoxWithConstraints(
            modifier = modifier.fillMaxSize(),
            contentAlignment = if (isStart) Alignment.CenterStart else Alignment.CenterEnd,
        ) {
            val drawerWidth = if (maxWidth >= 600.dp) 320.dp else (maxWidth * 0.82f).coerceAtMost(300.dp)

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
                            onClick = { drawerState.close() },
                        ),
                )
            }

            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInHorizontally(OrigixMotion.snappySpring()) { if (isStart) -it else it } + fadeIn(tween(140)),
                exit = slideOutHorizontally(tween(160)) { if (isStart) -it else it } + fadeOut(tween(130)),
            ) {
                Column(
                    modifier = Modifier
                        .offset { IntOffset(dragOffsetPx.roundToInt(), 0) }
                        .width(drawerWidth)
                        .fillMaxHeight()
                        .origixGlass(
                            level = OrigixGlassLevel.L4,
                            shape = panelShape,
                            cornerRadius = 24.dp,
                            useLiveBackdrop = useLiveBackdrop,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .pointerInput(isStart) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (abs(dragOffsetPx) > 120f) {
                                        drawerState.close()
                                    }
                                    dragOffsetPx = 0f
                                },
                                onDragCancel = { dragOffsetPx = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    val candidate = dragOffsetPx + dragAmount
                                    dragOffsetPx = if (isStart) candidate.coerceAtMost(0f) else candidate.coerceAtLeast(0f)
                                },
                            )
                        }
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    content = drawerContent,
                )
            }
        }
    }
}
