package com.orange.ui

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.lang.ref.WeakReference

/**
 * 同窗浮层层级优先级：数值越大越靠前，确保弹窗始终盖住底板/抽屉，锚点气泡始终盖住弹窗。
 */
enum class OrangeOverlayPriority(val level: Int) {
    Sheet(10),
    Drawer(15),
    Dialog(20),
    Popup(30),
    Critical(40),
}

@Stable
internal class OrangeOverlayEntry(
    val id: Any,
    onDismissRequest: () -> Unit,
    val transitionState: MutableTransitionState<Boolean>,
    content: @Composable () -> Unit,
    priority: OrangeOverlayPriority = OrangeOverlayPriority.Sheet,
    val insertionOrder: Long = 0L,
) {
    fun requestDismiss() {
        if (transitionState.targetState) onDismissRequestState()
    }

    var onDismissRequestState: () -> Unit by mutableStateOf(onDismissRequest)
    var contentState: @Composable () -> Unit by mutableStateOf(content)
    var priorityState: OrangeOverlayPriority by mutableStateOf(priority)
}

internal fun sortOverlayEntries(entries: List<OrangeOverlayEntry>): List<OrangeOverlayEntry> =
    entries.sortedWith(
        compareBy<OrangeOverlayEntry> { it.priorityState.level }
            .thenBy { it.insertionOrder },
    )

/**
 * 同窗口浮层宿主状态，使 [OrangeDialog] 与 [OrangeBottomSheet] 在主窗口内直接折射底层实时画面，
 * 按语义优先级稳定排序（`Popup > Dialog > Drawer > Sheet`）并支持系统返回键自动逐层退栈。
 */
@Stable
class OrangeOverlayHostState {
    private var nextInsertionOrder = 0L
    internal val entries = mutableStateListOf<OrangeOverlayEntry>()

    val hasActiveOverlays: Boolean
        get() = entries.isNotEmpty()

    internal fun sortedEntries(): List<OrangeOverlayEntry> = sortOverlayEntries(entries)

    internal fun upsert(
        id: Any,
        onDismissRequest: () -> Unit,
        transitionState: MutableTransitionState<Boolean>,
        priority: OrangeOverlayPriority = OrangeOverlayPriority.Sheet,
        content: @Composable () -> Unit,
    ) {
        val existing = entries.firstOrNull { it.id == id }
        if (existing != null) {
            if (existing.onDismissRequestState !== onDismissRequest) {
                existing.onDismissRequestState = onDismissRequest
            }
            if (existing.contentState !== content) {
                existing.contentState = content
            }
            if (existing.priorityState != priority) {
                existing.priorityState = priority
            }
        } else {
            nextInsertionOrder += 1L
            entries.add(
                OrangeOverlayEntry(
                    id = id,
                    onDismissRequest = onDismissRequest,
                    transitionState = transitionState,
                    content = content,
                    priority = priority,
                    insertionOrder = nextInsertionOrder,
                ),
            )
        }
    }

    internal fun remove(id: Any) {
        entries.removeAll { it.id == id }
    }
}

val LocalOrangeOverlayHost = staticCompositionLocalOf<OrangeOverlayHostState?> { null }

@Composable
fun rememberOrangeOverlayHostState(): OrangeOverlayHostState = remember { OrangeOverlayHostState() }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun OrangeOverlayHost(
    state: OrangeOverlayHostState,
    modifier: Modifier = Modifier,
) {
    val active = state.sortedEntries()
    val topInteractive = active.lastOrNull { it.transitionState.targetState }
    val hasInteractive = topInteractive != null
    val topEntryId = topInteractive?.id
    val hostView = LocalView.current
    val previousFocusRef = remember {
        object {
            var viewRef: WeakReference<View>? = null
            var wasInteractive: Boolean = false
        }
    }
    if (hasInteractive && !previousFocusRef.wasInteractive) {
        val currentFocused = hostView.rootView?.findFocus()
        if (currentFocused != null && currentFocused !== hostView) {
            previousFocusRef.viewRef = WeakReference(currentFocused)
        }
    }
    previousFocusRef.wasInteractive = hasInteractive

    LaunchedEffect(hasInteractive) {
        if (!hasInteractive) {
            val restoreTarget = previousFocusRef.viewRef?.get()
            previousFocusRef.viewRef = null
            if (restoreTarget != null && restoreTarget.isAttachedToWindow) {
                runCatching { restoreTarget.requestFocus() }
            }
        }
    }

    if (topInteractive != null) {
        BackHandler {
            topInteractive.requestDismiss()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        active.forEach { entry ->
            val isTop = entry.id === topEntryId
            key(entry.id) {
                val entryFocusRequester = remember { FocusRequester() }
                LaunchedEffect(isTop, topEntryId) {
                    if (isTop) {
                        runCatching { entryFocusRequester.requestFocus() }
                    }
                }
                val entryModifier = if (isTop) {
                    Modifier
                        .fillMaxSize()
                        .focusRequester(entryFocusRequester)
                        .focusProperties {
                            exit = { FocusRequester.Cancel }
                        }
                        .focusGroup()
                        .semantics { isTraversalGroup = true }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyUp && event.key == Key.Escape) {
                                entry.requestDismiss()
                                true
                            } else {
                                false
                            }
                        }
                        .focusable()
                } else {
                    Modifier
                        .fillMaxSize()
                        .focusProperties { canFocus = false }
                        .clearAndSetSemantics {}
                }
                Box(modifier = entryModifier) {
                    entry.contentState()
                }
            }
        }
    }
}

/**
 * 通用同窗浮层接入入口：
 * - 处于 [OrangeOverlayHost] 作用域内时，通过同窗挂载呈现真实实时 AGSL 背景折射与系统返回退栈；
 * - 独立窗口调用时，自动降级为全屏 [Dialog] 并传入 `useLiveBackdrop = false`。
 */
@Composable
fun OrangeOverlayPortal(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    priority: OrangeOverlayPriority = OrangeOverlayPriority.Sheet,
    content: @Composable (transitionState: MutableTransitionState<Boolean>, useLiveBackdrop: Boolean) -> Unit,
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
                decorFitsSystemWindows = false,
            ),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content(transitionState, false)
            }
        }
        return
    }

    val overlayId = remember { Any() }
    val latestContent by rememberUpdatedState(content)
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)
    val dismissCallback = remember { { latestOnDismiss() } }
    val overlayContent = remember<@Composable () -> Unit> {
        {
            latestContent(transitionState, true)
        }
    }

    SideEffect {
        if (shouldRender) {
            overlayHost.upsert(overlayId, dismissCallback, transitionState, priority, overlayContent)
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
