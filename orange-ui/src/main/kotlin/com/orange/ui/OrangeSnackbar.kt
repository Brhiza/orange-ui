package com.orange.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class OrangeSnackbarDuration(val durationMs: Long) {
    Short(2400L),
    Long(4200L),
    Indefinite(-1L),
}

enum class OrangeSnackbarResult {
    Dismissed,
    ActionPerformed,
}

@Immutable
data class OrangeSnackbarData(
    val id: Long,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val duration: OrangeSnackbarDuration = OrangeSnackbarDuration.Short,
    val accentColor: Color? = null,
)

/**
 * OriginOS 7 提示条宿主状态，支持 FIFO 队列、`suspend fun showSnackbar` 返回结果与即时 `show()`。
 */
@Stable
class OrangeSnackbarHostState {
    companion object {
        const val MAX_QUEUE_SIZE = 16
    }

    private var nextId by mutableLongStateOf(0L)
    private val queue = ArrayDeque<Pair<OrangeSnackbarData, CompletableDeferred<OrangeSnackbarResult>?>>()
    private var activeDeferred: CompletableDeferred<OrangeSnackbarResult>? = null

    var currentData by mutableStateOf<OrangeSnackbarData?>(null)
        private set

    internal val pendingCount: Int
        get() = queue.size

    fun show(
        message: String,
        actionLabel: String? = null,
        duration: OrangeSnackbarDuration = OrangeSnackbarDuration.Short,
        accentColor: Color? = null,
        onAction: (() -> Unit)? = null,
    ) {
        enqueue(
            message = message,
            actionLabel = actionLabel,
            duration = duration,
            accentColor = accentColor,
            onAction = onAction,
            deferred = null,
        )
    }

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        duration: OrangeSnackbarDuration = OrangeSnackbarDuration.Short,
        accentColor: Color? = null,
        onAction: (() -> Unit)? = null,
    ): OrangeSnackbarResult {
        val deferred = CompletableDeferred<OrangeSnackbarResult>()
        val data = enqueue(
            message = message,
            actionLabel = actionLabel,
            duration = duration,
            accentColor = accentColor,
            onAction = onAction,
            deferred = deferred,
        )
        return try {
            deferred.await()
        } finally {
            if (!deferred.isCompleted) {
                deferred.cancel()
                cancelEntry(data.id)
            }
        }
    }

    private fun enqueue(
        message: String,
        actionLabel: String?,
        duration: OrangeSnackbarDuration,
        accentColor: Color?,
        onAction: (() -> Unit)?,
        deferred: CompletableDeferred<OrangeSnackbarResult>?,
    ): OrangeSnackbarData {
        nextId += 1L
        val data = OrangeSnackbarData(
            id = nextId,
            message = message,
            actionLabel = actionLabel,
            onAction = onAction,
            duration = duration,
            accentColor = accentColor,
        )
        if (currentData == null) {
            currentData = data
            activeDeferred = deferred
        } else {
            while (queue.size >= MAX_QUEUE_SIZE) {
                val dropped = queue.removeFirstOrNull()
                dropped?.second?.complete(OrangeSnackbarResult.Dismissed)
            }
            queue.addLast(data to deferred)
        }
        return data
    }

    private fun cancelEntry(id: Long) {
        if (currentData?.id == id) {
            activeDeferred = null
            advanceQueue()
            return
        }
        val iterator = queue.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().first.id == id) {
                iterator.remove()
                break
            }
        }
    }

    internal fun performAction() {
        val data = currentData ?: return
        val callback = data.onAction
        val deferred = activeDeferred
        activeDeferred = null
        // Advance queue before invoking user callback to stay safe under re-entrant show()/dismiss().
        advanceQueue()
        deferred?.complete(OrangeSnackbarResult.ActionPerformed)
        callback?.invoke()
    }

    fun dismiss() {
        val deferred = activeDeferred
        activeDeferred = null
        advanceQueue()
        deferred?.complete(OrangeSnackbarResult.Dismissed)
    }

    private fun advanceQueue() {
        val next = queue.removeFirstOrNull()
        if (next != null) {
            currentData = next.first
            activeDeferred = next.second
        } else {
            currentData = null
        }
    }
}

@Composable
fun rememberOrangeSnackbarHostState(): OrangeSnackbarHostState = remember { OrangeSnackbarHostState() }

/**
 * OriginOS 7 悬浮提示条宿主（`L4` 液态玻璃胶囊、支持下拉关闭、队列与无障碍实时播报）。
 */
@Composable
fun OrangeSnackbarHost(
    hostState: OrangeSnackbarHostState,
    modifier: Modifier = Modifier,
    backdropState: OrangeGlassBackdropState? = null,
) {
    val active = hostState.currentData
    LaunchedEffect(active?.id) {
        if (active != null && active.duration.durationMs > 0L) {
            delay(active.duration.durationMs)
            if (hostState.currentData?.id == active.id) {
                hostState.dismiss()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = active,
            contentKey = { it?.id },
            transitionSpec = {
                (slideInVertically(OrangeMotion.snappySpring()) { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 2 } + fadeOut())
            },
            label = "orange_snackbar",
        ) { data ->
            if (data != null) {
                OrangeSnackbarPill(
                    data = data,
                    backdropState = backdropState,
                    onAction = { hostState.performAction() },
                    onDismiss = { hostState.dismiss() },
                )
            }
        }
    }
}

@Composable
private fun OrangeSnackbarPill(
    data: OrangeSnackbarData,
    backdropState: OrangeGlassBackdropState?,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val shape = remember { G2RoundedCornerShape(18.dp) }
    val dismissThresholdPx = with(LocalDensity.current) { 28.dp.toPx() }
    val latestDismiss by rememberUpdatedState(onDismiss)
    val scope = rememberCoroutineScope()
    var dragOffsetY by remember(data.id) { mutableFloatStateOf(0f) }
    var dismissedByDrag by remember(data.id) { mutableStateOf(false) }
    var settleJob by remember(data.id) { mutableStateOf<Job?>(null) }

    Row(
        modifier = Modifier
            .widthIn(max = OrangeTheme.windowInfo.adaptiveSpec.snackbarMaxWidth)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .offset { IntOffset(0, dragOffsetY.roundToInt().coerceAtLeast(0)) }
            .orangeGlass(
                level = OrangeGlassLevel.L4,
                shape = shape,
                cornerRadius = 18.dp,
                backdropState = backdropState,
            )
            .semantics {
                liveRegion = LiveRegionMode.Polite
                customActions = listOf(
                    CustomAccessibilityAction(label = strings.close) {
                        latestDismiss()
                        true
                    },
                )
            }
            .pointerInput(data.id) {
                detectVerticalDragGestures(
                    onDragStart = {
                        settleJob?.cancel()
                        settleJob = null
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        if (dismissedByDrag) return@detectVerticalDragGestures
                        val next = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                        dragOffsetY = next
                        if (next > dismissThresholdPx) {
                            dismissedByDrag = true
                            settleJob?.cancel()
                            settleJob = null
                            latestDismiss()
                        }
                    },
                    onDragEnd = {
                        if (!dismissedByDrag && dragOffsetY <= dismissThresholdPx && dragOffsetY > 0f) {
                            val start = dragOffsetY
                            settleJob?.cancel()
                            settleJob = scope.launch {
                                animate(start, 0f, animationSpec = OrangeMotion.snappySpring()) { value, _ ->
                                    dragOffsetY = value
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        if (dragOffsetY > 0f) {
                            val start = dragOffsetY
                            settleJob?.cancel()
                            settleJob = scope.launch {
                                animate(start, 0f, animationSpec = OrangeMotion.snappySpring()) { value, _ ->
                                    dragOffsetY = value
                                }
                            }
                        }
                    },
                )
            }
            .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (data.accentColor != null) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(data.accentColor),
            )
        }
        OrangeText(
            text = data.message,
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = OrangeTheme.typography.body,
            modifier = Modifier.weight(1f),
        )
        if (!data.actionLabel.isNullOrEmpty()) {
            Spacer(Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(G2RoundedCornerShape(10.dp))
                    .semantics { role = Role.Button }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onAction()
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                OrangeText(
                    text = data.actionLabel,
                    color = colors.actionLink,
                    maxLines = 1,
                    softWrap = false,
                    style = OrangeTheme.typography.button.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

/**
 * 轻量悬浮 Toast 胶囊（对标 `VToast`，自动延时消失与实时无障碍播报）。
 */
@Composable
fun OrangeToast(
    visible: Boolean,
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 2000L,
    backdropState: OrangeGlassBackdropState? = null,
) {
    val colors = OrangeTheme.colors
    val shape = remember { G2RoundedCornerShape(22.dp) }
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(visible, message, durationMs) {
        if (visible && durationMs > 0L) {
            delay(durationMs)
            latestOnDismiss()
        }
    }

    AnimatedVisibility(
        modifier = modifier,
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = OrangeMotion.snappySpring()),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .widthIn(max = OrangeTheme.windowInfo.adaptiveSpec.toastMaxWidth)
                .orangeGlass(
                    level = OrangeGlassLevel.L4,
                    shape = shape,
                    cornerRadius = 22.dp,
                    backdropState = backdropState,
                )
                .semantics { liveRegion = LiveRegionMode.Polite }
                .padding(horizontal = 20.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            OrangeText(
                text = message,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.body,
            )
        }
    }
}
