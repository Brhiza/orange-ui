package com.orange.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.resolveOrangeSidePanelWidth
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import com.orange.ui.OrangeOverlayPortal
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Stable
class OrangeDrawerState(initialOpen: Boolean = false) {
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

    companion object {
        val Saver: Saver<OrangeDrawerState, Boolean> = Saver(
            save = { it.isOpen },
            restore = { OrangeDrawerState(it) },
        )
    }
}

@Composable
fun rememberOrangeDrawerState(initialOpen: Boolean = false): OrangeDrawerState =
    rememberSaveable(saver = OrangeDrawerState.Saver) { OrangeDrawerState(initialOpen) }

/**
 * OriginOS 7 模态玻璃侧滑抽屉（支持左右侧停靠、RTL、挖孔屏避让、状态恢复、弹性拖回与密度无关阈值）。
 */
@Composable
fun OrangeModalDrawer(
    drawerState: OrangeDrawerState,
    modifier: Modifier = Modifier,
    side: OrangeRailSide = OrangeRailSide.Start,
    gesturesEnabled: Boolean = true,
    scrimDismissable: Boolean = true,
    drawerContent: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val isStart = side == OrangeRailSide.Start
    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current
    val panelShape = remember(isStart) {
        if (isStart) {
            G2RoundedCornerShape(topStart = 0.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 0.dp)
        } else {
            G2RoundedCornerShape(topStart = 28.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 28.dp)
        }
    }

    OrangeOverlayPortal(
        visible = drawerState.isOpen,
        onDismissRequest = { if (scrimDismissable) drawerState.close() },
    ) { transitionState, useLiveBackdrop ->
        val dragOffsetPx = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(drawerState.isOpen) {
            if (drawerState.isOpen) {
                dragOffsetPx.snapTo(0f)
            }
        }

        BoxWithConstraints(
            modifier = modifier.fillMaxSize(),
            contentAlignment = if (isStart) Alignment.CenterStart else Alignment.CenterEnd,
        ) {
            val drawerWidth = resolveOrangeSidePanelWidth(
                availableWidth = maxWidth,
                spec = OrangeTheme.windowInfo.adaptiveSpec,
            )
            val drawerWidthPx = with(density) { drawerWidth.toPx() }
            val dismissThresholdPx = min(drawerWidthPx * 0.32f, with(density) { 96.dp.toPx() })
            val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
            val closeTowardsNegative = isStart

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
                            onClick = { if (scrimDismissable) drawerState.close() },
                        ),
                )
            }

            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInHorizontally(OrangeMotion.snappySpring()) { if (isStart) -it else it } + fadeIn(tween(140)),
                exit = slideOutHorizontally(tween(160)) { if (isStart) -it else it } + fadeOut(tween(130)),
            ) {
                Column(
                    modifier = Modifier
                        .offset { IntOffset(dragOffsetPx.value.roundToInt(), 0) }
                        .width(drawerWidth)
                        .fillMaxHeight()
                        .orangeGlass(
                            level = OrangeGlassLevel.L4,
                            shape = panelShape,
                            cornerRadius = 28.dp,
                            useLiveBackdrop = useLiveBackdrop,
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .pointerInput(isStart, gesturesEnabled, dismissThresholdPx, rtlSign) {
                            if (!gesturesEnabled) return@pointerInput
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (abs(dragOffsetPx.value) > dismissThresholdPx) {
                                        // 保持当前偏移直至退场动画完成，避免跳回 0px 闪烁
                                        drawerState.close()
                                    } else {
                                        scope.launch {
                                            dragOffsetPx.animateTo(0f, OrangeMotion.snappySpring())
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        dragOffsetPx.animateTo(0f, OrangeMotion.snappySpring())
                                    }
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    val logicalDelta = dragAmount * rtlSign
                                    val candidate = dragOffsetPx.value + logicalDelta
                                    val clamped = if (closeTowardsNegative) {
                                        candidate.coerceAtMost(0f)
                                    } else {
                                        candidate.coerceAtLeast(0f)
                                    }
                                    if (clamped != dragOffsetPx.value) {
                                        change.consume()
                                        scope.launch { dragOffsetPx.snapTo(clamped) }
                                    }
                                },
                            )
                        }
                        .displayCutoutPadding()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    content = drawerContent,
                )
            }
        }
    }
}
