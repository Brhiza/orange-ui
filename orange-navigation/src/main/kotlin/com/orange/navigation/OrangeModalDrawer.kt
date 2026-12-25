package com.orange.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import com.orange.ui.OrangeOverlayPriority
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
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
 * OriginOS 7 模态玻璃侧滑抽屉（支持左右侧停靠、RTL、外边缘挖孔避让、状态恢复、同步拖拽与速度抛滑关闭）。
 * 默认开启内容区纵向滚动（[scrollable] = true）防止小屏或软键盘弹出时裁切导航项；若内部自带 `LazyColumn`，请传 `scrollable = false`。
 */
@Composable
fun OrangeModalDrawer(
    drawerState: OrangeDrawerState,
    modifier: Modifier = Modifier,
    side: OrangeRailSide = OrangeRailSide.Start,
    gesturesEnabled: Boolean = true,
    scrimDismissable: Boolean = true,
    dismissOnBackPress: Boolean = scrimDismissable,
    scrollable: Boolean = true,
    drawerContent: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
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
    val outerCutoutSides = if (isStart) {
        WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.Bottom
    } else {
        WindowInsetsSides.End + WindowInsetsSides.Top + WindowInsetsSides.Bottom
    }
    val cutoutInsets = WindowInsets.displayCutout
    val statusInsets = WindowInsets.statusBars
    val navInsets = WindowInsets.navigationBars
    val imeInsets = WindowInsets.ime
    val drawerInsets = remember(cutoutInsets, statusInsets, navInsets, imeInsets, outerCutoutSides) {
        cutoutInsets.only(outerCutoutSides)
            .union(statusInsets)
            .union(navInsets)
            .union(imeInsets)
    }

    OrangeOverlayPortal(
        visible = drawerState.isOpen,
        onDismissRequest = { if (dismissOnBackPress) drawerState.close() },
        priority = OrangeOverlayPriority.Drawer,
    ) { transitionState, useLiveBackdrop ->
        val dragOffsetPx = remember { mutableFloatStateOf(0f) }
        val scope = rememberCoroutineScope()
        var settleJob by remember { mutableStateOf<Job?>(null) }

        LaunchedEffect(drawerState.isOpen) {
            if (drawerState.isOpen) {
                settleJob?.cancel()
                dragOffsetPx.floatValue = 0f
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
            val flingDismissVelocityPx = with(density) { 420.dp.toPx() }
            val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
            val closeTowardsNegative = isStart

            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(160)),
            ) {
                val scrimModifier = if (scrimDismissable) {
                    Modifier
                        .semantics {
                            role = Role.Button
                            contentDescription = strings.closePanel
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { drawerState.close() },
                        )
                } else {
                    Modifier.clearAndSetSemantics {}
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .then(scrimModifier),
                )
            }

            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInHorizontally(OrangeMotion.snappySpring()) { if (isStart) -it else it } + fadeIn(tween(140)),
                exit = slideOutHorizontally(tween(160)) { if (isStart) -it else it } + fadeOut(tween(130)),
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(dragOffsetPx.floatValue.roundToInt(), 0) }
                        .fillMaxHeight()
                        .orangeGlass(
                            level = OrangeGlassLevel.L4,
                            shape = panelShape,
                            cornerRadius = 28.dp,
                            useLiveBackdrop = useLiveBackdrop,
                        )
                        .semantics {
                            paneTitle = strings.sideNavDrawer
                            isTraversalGroup = true
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .pointerInput(isStart, gesturesEnabled, dismissThresholdPx, flingDismissVelocityPx, rtlSign) {
                            if (!gesturesEnabled) return@pointerInput
                            val velocityTracker = VelocityTracker()
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    settleJob?.cancel()
                                    velocityTracker.resetTracking()
                                },
                                onDragEnd = {
                                    val logicalVelocityX = velocityTracker.calculateVelocity().x * rtlSign
                                    val shouldDismiss = abs(dragOffsetPx.floatValue) > dismissThresholdPx ||
                                        if (closeTowardsNegative) {
                                            logicalVelocityX < -flingDismissVelocityPx
                                        } else {
                                            logicalVelocityX > flingDismissVelocityPx
                                        }
                                    if (shouldDismiss) {
                                        // 保持当前偏移直至退场动画完成，避免跳回 0px 闪烁
                                        drawerState.close()
                                    } else {
                                        settleJob?.cancel()
                                        settleJob = scope.launch {
                                            animate(
                                                initialValue = dragOffsetPx.floatValue,
                                                targetValue = 0f,
                                                animationSpec = OrangeMotion.snappySpring(),
                                            ) { value, _ ->
                                                dragOffsetPx.floatValue = value
                                            }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    settleJob?.cancel()
                                    settleJob = scope.launch {
                                        animate(
                                            initialValue = dragOffsetPx.floatValue,
                                            targetValue = 0f,
                                            animationSpec = OrangeMotion.snappySpring(),
                                        ) { value, _ ->
                                            dragOffsetPx.floatValue = value
                                        }
                                    }
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    val logicalDelta = dragAmount * rtlSign
                                    val candidate = dragOffsetPx.floatValue + logicalDelta
                                    val clamped = if (closeTowardsNegative) {
                                        candidate.coerceAtMost(0f)
                                    } else {
                                        candidate.coerceAtLeast(0f)
                                    }
                                    if (clamped != dragOffsetPx.floatValue) {
                                        change.consume()
                                        velocityTracker.addPointerInputChange(change)
                                        dragOffsetPx.floatValue = clamped
                                    }
                                },
                            )
                        }
                        .windowInsetsPadding(drawerInsets),
                ) {
                    Column(
                        modifier = Modifier
                            .width(drawerWidth)
                            .fillMaxHeight()
                            .then(
                                if (scrollable) {
                                    Modifier.verticalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                },
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        content = drawerContent,
                    )
                }
            }
        }
    }
}

/** Retains the original positional/JVM signature prior to adding `scrollable`. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeModalDrawer(
    drawerState: OrangeDrawerState,
    modifier: Modifier = Modifier,
    side: OrangeRailSide = OrangeRailSide.Start,
    gesturesEnabled: Boolean = true,
    scrimDismissable: Boolean = true,
    dismissOnBackPress: Boolean = scrimDismissable,
    drawerContent: @Composable ColumnScope.() -> Unit,
) = OrangeModalDrawer(
    drawerState = drawerState,
    modifier = modifier,
    side = side,
    gesturesEnabled = gesturesEnabled,
    scrimDismissable = scrimDismissable,
    dismissOnBackPress = dismissOnBackPress,
    scrollable = true,
    drawerContent = drawerContent,
)
