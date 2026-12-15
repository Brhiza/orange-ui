package com.origix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * iPhone Duo 风格导航栏滚动联动状态：
 * 列表向下阅读滚动时自动把悬浮导航胶囊收纳为单枚圆形入口，向上回滑即刻弹性展开。
 */
@Stable
class OrigixNavScrollBehavior(
    private val collapseThresholdPx: Float,
    private val expandThresholdPx: Float,
    initialMinimized: Boolean = false,
) {
    var isMinimized: Boolean by mutableStateOf(initialMinimized)
        internal set

    private var accumulatedDeltaPx: Float by mutableFloatStateOf(0f)

    fun expand() {
        isMinimized = false
        accumulatedDeltaPx = 0f
    }

    fun minimize() {
        isMinimized = true
        accumulatedDeltaPx = 0f
    }

    fun reset() {
        expand()
    }

    internal fun onScrollDelta(deltaY: Float) {
        if (deltaY == 0f) return
        if ((deltaY < 0f && accumulatedDeltaPx > 0f) || (deltaY > 0f && accumulatedDeltaPx < 0f)) {
            accumulatedDeltaPx = 0f
        }
        accumulatedDeltaPx += deltaY
        if (!isMinimized && accumulatedDeltaPx <= -collapseThresholdPx) {
            isMinimized = true
            accumulatedDeltaPx = 0f
        } else if (isMinimized && accumulatedDeltaPx >= expandThresholdPx) {
            isMinimized = false
            accumulatedDeltaPx = 0f
        }
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (source == NestedScrollSource.UserInput) {
                onScrollDelta(consumed.y)
            }
            return Offset.Zero
        }
    }

    companion object {
        val Saver: Saver<OrigixNavScrollBehavior, *> = listSaver(
            save = { listOf(it.collapseThresholdPx, it.expandThresholdPx, if (it.isMinimized) 1f else 0f) },
            restore = {
                OrigixNavScrollBehavior(
                    collapseThresholdPx = it[0],
                    expandThresholdPx = it[1],
                    initialMinimized = it[2] > 0.5f,
                )
            },
        )
    }
}

val LocalOrigixNavScrollBehavior = staticCompositionLocalOf<OrigixNavScrollBehavior?> { null }

@Composable
fun rememberOrigixNavScrollBehavior(
    collapseThreshold: Dp = 56.dp,
    expandThreshold: Dp = 28.dp,
): OrigixNavScrollBehavior {
    val density = LocalDensity.current
    val collapsePx = with(density) { collapseThreshold.toPx().coerceAtLeast(8f) }
    val expandPx = with(density) { expandThreshold.toPx().coerceAtLeast(8f) }
    val behavior = rememberSaveable(collapsePx, expandPx, saver = OrigixNavScrollBehavior.Saver) {
        OrigixNavScrollBehavior(collapseThresholdPx = collapsePx, expandThresholdPx = expandPx)
    }
    return remember(behavior) { behavior }
}
