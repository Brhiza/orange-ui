package com.origix.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

internal class OrigixOverlayEntry(
    val id: Any,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    var onDismissRequestState: () -> Unit by mutableStateOf(onDismissRequest)
    var contentState: @Composable () -> Unit by mutableStateOf(content)
}

/**
 * 同窗口浮层宿主状态，使 [OrigixDialog] 与 [OrigixBottomSheet] 在主窗口内直接折射底层实时画面，
 * 避免跨 Window `GraphicsLayer` 失真并支持系统返回键自动逐层退栈。
 */
@Stable
class OrigixOverlayHostState {
    internal val entries = mutableStateListOf<OrigixOverlayEntry>()

    internal fun upsert(
        id: Any,
        onDismissRequest: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        val existing = entries.firstOrNull { it.id == id }
        if (existing != null) {
            existing.onDismissRequestState = onDismissRequest
            existing.contentState = content
        } else {
            entries.add(OrigixOverlayEntry(id, onDismissRequest, content))
        }
    }

    internal fun remove(id: Any) {
        entries.removeAll { it.id == id }
    }
}

val LocalOrigixOverlayHost = staticCompositionLocalOf<OrigixOverlayHostState?> { null }

@Composable
fun rememberOrigixOverlayHostState(): OrigixOverlayHostState = remember { OrigixOverlayHostState() }

@Composable
fun OrigixOverlayHost(
    state: OrigixOverlayHostState,
    modifier: Modifier = Modifier,
) {
    val active = state.entries.toList()
    if (active.isNotEmpty()) {
        BackHandler {
            active.lastOrNull()?.onDismissRequestState?.invoke()
        }
    }
    Box(modifier = modifier.fillMaxSize()) {
        active.forEach { entry ->
            key(entry.id) {
                Box(modifier = Modifier.fillMaxSize()) {
                    entry.contentState()
                }
            }
        }
    }
}
