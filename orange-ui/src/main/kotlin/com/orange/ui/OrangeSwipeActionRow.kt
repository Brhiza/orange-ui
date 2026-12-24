package com.orange.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Immutable
data class OrangeSwipeAction(
    val label: String,
    val backgroundColor: Color,
    val contentColor: Color = Color.Unspecified,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

@Stable
class OrangeSwipeActionState(initialRevealed: Boolean = false) {
    var isRevealed: Boolean by mutableStateOf(initialRevealed)
        internal set

    internal var closeTrigger: (() -> Unit)? = null

    fun close() {
        isRevealed = false
        closeTrigger?.invoke()
    }
}

@Composable
fun rememberOrangeSwipeActionState(initialRevealed: Boolean = false): OrangeSwipeActionState =
    remember { OrangeSwipeActionState(initialRevealed) }

/**
 * OriginOS 7 侧滑操作行（对标系统 `VSideSlip`）：
 * - 仅在已展开或向展开方向滑动时消费事件，不破坏 `HorizontalPager` 与预测性返回手势；
 * - 兼容 RTL、动态按钮数量变更与外部 `OrangeSwipeActionState` 收起控制。
 */
@Composable
fun OrangeSwipeActionRow(
    actions: List<OrangeSwipeAction>,
    modifier: Modifier = Modifier,
    actionWidth: Dp = 72.dp,
    cornerRadius: Dp = OrangeSpacing.CardCornerRadius,
    state: OrangeSwipeActionState = rememberOrangeSwipeActionState(),
    content: @Composable () -> Unit,
) {
    if (actions.isEmpty()) {
        LaunchedEffect(state) { state.isRevealed = false }
        content()
        return
    }
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val actionShape = remember { G2RoundedCornerShape(14.dp) }

    val safeBtnWidth = actionWidth.coerceAtLeast(OrangeSpacing.MinTouchTarget)
    val gapDp = 6.dp
    val endPadDp = 6.dp
    val totalRevealDp = safeBtnWidth * actions.size + gapDp * (actions.size - 1) + endPadDp + 4.dp
    val totalRevealPx = with(density) { totalRevealDp.toPx().coerceAtLeast(1f) }

    var logicalOffsetPx by remember {
        mutableFloatStateOf(orangeResolveInitialSwipeOffset(state.isRevealed, totalRevealPx))
    } // 0f = 关闭，-totalRevealPx = 完全展开
    val anim = remember { Animatable(logicalOffsetPx) }
    val scope = rememberCoroutineScope()
    var animJob by remember { mutableStateOf<Job?>(null) }

    fun animateTo(target: Float) {
        animJob?.cancel()
        val clamped = target.coerceIn(-totalRevealPx, 0f)
        state.isRevealed = clamped < -totalRevealPx * 0.1f
        animJob = scope.launch {
            anim.snapTo(logicalOffsetPx)
            anim.animateTo(clamped, OrangeMotion.snappySpring()) {
                logicalOffsetPx = value
            }
        }
    }

    DisposableEffect(state, totalRevealPx) {
        val trigger = { animateTo(0f) }
        state.closeTrigger = trigger
        onDispose {
            animJob?.cancel()
            if (state.closeTrigger === trigger) {
                state.closeTrigger = null
            }
        }
    }

    LaunchedEffect(totalRevealPx) {
        if (state.isRevealed && logicalOffsetPx == 0f) {
            logicalOffsetPx = orangeResolveInitialSwipeOffset(true, totalRevealPx)
        } else if (logicalOffsetPx < -totalRevealPx) {
            logicalOffsetPx = -totalRevealPx
        }
    }

    val customA11yActions = remember(actions) {
        actions.filter { it.enabled }.map { action ->
            CustomAccessibilityAction(label = action.label) {
                animateTo(0f)
                action.onClick()
                true
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .padding(end = endPadDp, top = 4.dp, bottom = 4.dp)
                .then(if (!state.isRevealed) Modifier.clearAndSetSemantics {} else Modifier),
            horizontalArrangement = Arrangement.spacedBy(gapDp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions.forEach { action ->
                val actionInteractive = action.enabled && state.isRevealed
                val fgColor = if (action.contentColor != Color.Unspecified) {
                    action.contentColor
                } else if (action.backgroundColor.luminance() > 0.5f) {
                    Color(0xFF0A0A0A)
                } else {
                    Color.White
                }
                Box(
                    modifier = Modifier
                        .width(safeBtnWidth)
                        .fillMaxHeight()
                        .alpha(if (action.enabled) 1f else ORANGE_DISABLED_ALPHA)
                        .clip(actionShape)
                        .background(action.backgroundColor)
                        .orangeHoverFocus(cornerRadius = 14.dp, enabled = actionInteractive)
                        .semantics { role = Role.Button }
                        .clickable(
                            enabled = actionInteractive,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrangeHapticType.Click)
                                animateTo(0f)
                                action.onClick()
                            },
                        )
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OrangeText(
                        text = action.label,
                        color = fgColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.button.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = if (isRtl) -logicalOffsetPx else logicalOffsetPx
                }
                .semantics {
                    if (customA11yActions.isNotEmpty()) {
                        customActions = customA11yActions
                    }
                }
                .pointerInput(totalRevealPx, isRtl) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val dragStart = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                            val logicalDelta = if (isRtl) -over else over
                            if (logicalOffsetPx < -0.5f || logicalDelta < 0f) {
                                animJob?.cancel()
                                change.consume()
                                logicalOffsetPx = (logicalOffsetPx + logicalDelta).coerceIn(-totalRevealPx * 1.1f, 0f)
                            }
                        }
                        if (dragStart != null) {
                            val didDrag = horizontalDrag(dragStart.id) { change ->
                                val deltaX = change.positionChange().x
                                val logicalDelta = if (isRtl) -deltaX else deltaX
                                if (logicalOffsetPx < -0.5f || logicalDelta < 0f) {
                                    change.consume()
                                    logicalOffsetPx = (logicalOffsetPx + logicalDelta).coerceIn(-totalRevealPx * 1.1f, 0f)
                                }
                            }
                            if (didDrag) {
                                val open = logicalOffsetPx < -totalRevealPx * 0.45f
                                if (open) haptics.perform(OrangeHapticType.Tick)
                                animateTo(if (open) -totalRevealPx else 0f)
                            } else if (logicalOffsetPx < -0.5f) {
                                animateTo(0f)
                            }
                        }
                    }
                },
        ) {
            content()
            if (state.isRevealed) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(totalRevealPx, isRtl) {
                            val slop = viewConfiguration.touchSlop
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                var totalDx = 0f
                                var totalDy = 0f
                                var dragged = false
                                while (true) {
                                    val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (!dragged) {
                                            // Tap closes revealed row without firing child click handlers.
                                            change.consume()
                                            animateTo(0f)
                                        }
                                        break
                                    }
                                    val delta = change.positionChange()
                                    totalDx += delta.x
                                    totalDy += delta.y
                                    if (!dragged && abs(totalDx) > slop && abs(totalDx) >= abs(totalDy)) {
                                        // Hand off to horizontal swipe-to-close on foreground gesture detector.
                                        dragged = true
                                    } else if (!dragged && abs(totalDy) > slop) {
                                        // Yield to vertical scroll and close smoothly.
                                        animateTo(0f)
                                        break
                                    }
                                }
                            }
                        },
                )
            }
        }
    }
}
