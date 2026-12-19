package com.orange.core.motion

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** 当前作用域内的可折叠顶栏状态，供子层 `orangeOverScroll` / `OrangePullToRefreshBox` 协作优先展开顶栏。 */
val LocalOrangeTopAppBarState = compositionLocalOf<OrangeTopAppBarState?> { null }

/**
 * OriginOS 7 顶栏折叠与内容重叠状态。
 */
@Stable
class OrangeTopAppBarState(
    initialHeightOffsetLimit: Float = -160f,
    initialHeightOffset: Float = 0f,
    initialContentOffset: Float = 0f,
) {
    var heightOffsetLimit: Float by mutableFloatStateOf(initialHeightOffsetLimit.coerceAtMost(0f))

    var heightOffset: Float by mutableFloatStateOf(
        initialHeightOffset.coerceIn(initialHeightOffsetLimit.coerceAtMost(0f), 0f),
    )

    var contentOffset: Float by mutableFloatStateOf(initialContentOffset.coerceAtMost(0f))

    /** 大标题折叠进度：`0f` 为完全展开，`1f` 为完全折叠。 */
    val collapsedFraction: Float
        get() = if (heightOffsetLimit < -0.5f) {
            (heightOffset / heightOffsetLimit).coerceIn(0f, 1f)
        } else {
            0f
        }

    /** 内容滚入顶栏下方的重叠进度（`0f..1f`），用于驱动顶栏渐进式液态玻璃显隐。 */
    val overlappedFraction: Float
        get() {
            val threshold = max(-heightOffsetLimit, 48f)
            val contentOverlap = (-contentOffset / threshold).coerceIn(0f, 1f)
            return max(collapsedFraction, contentOverlap)
        }

    fun reset() {
        heightOffset = 0f
        contentOffset = 0f
    }

    companion object {
        val Saver: Saver<OrangeTopAppBarState, *> = listSaver(
            save = { listOf(it.heightOffsetLimit, it.heightOffset, it.contentOffset) },
            restore = { OrangeTopAppBarState(it[0], it[1], it[2]) },
        )
    }
}

/**
 * 顶栏联动滚动控制器（对标 MIUIX `MiuixScrollBehavior`）。
 */
@Stable
class OrangeTopAppBarScrollBehavior(
    val state: OrangeTopAppBarState,
) {
    private var settleJob: Job? = null
    private var reachedTop = false

    fun reset() {
        settleJob?.cancel()
        reachedTop = false
        state.reset()
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source == NestedScrollSource.UserInput && available.y != 0f) settleJob?.cancel()
            if (available.y < 0f) reachedTop = false
            if (available.y >= 0f || state.heightOffsetLimit >= 0f) return Offset.Zero
            val prev = state.heightOffset
            val next = (prev + available.y).coerceIn(state.heightOffsetLimit, 0f)
            state.heightOffset = next
            return Offset(0f, next - prev)
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (available.y > 0f && consumed.y >= 0f) {
                reachedTop = true
                state.contentOffset = 0f
            } else {
                state.contentOffset = (state.contentOffset + consumed.y).coerceAtMost(0f)
            }
            if (available.y > 0f && state.heightOffsetLimit < 0f) {
                val prev = state.heightOffset
                val next = (prev + available.y).coerceIn(state.heightOffsetLimit, 0f)
                state.heightOffset = next
                return Offset(0f, next - prev)
            }
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = coroutineScope {
            settleJob?.cancel()
            if (available.y > 0f && consumed.y >= 0f) {
                reachedTop = true
                state.contentOffset = 0f
            }
            val fraction = state.collapsedFraction
            val target = if (reachedTop || fraction < 0.5f) 0f else state.heightOffsetLimit
            if (abs(target - state.heightOffset) > 0.5f) {
                val job = launch(start = CoroutineStart.LAZY) {
                    AnimationState(initialValue = state.heightOffset).animateTo(
                        targetValue = target,
                        animationSpec = OrangeMotion.snappySpring(),
                    ) {
                        state.heightOffset = value.coerceIn(state.heightOffsetLimit, 0f)
                    }
                }
                settleJob = job
                try {
                    job.join()
                } finally {
                    if (settleJob === job) settleJob = null
                }
            } else {
                state.heightOffset = target
            }
            Velocity.Zero
        }
    }
}

@Composable
fun rememberOrangeTopAppBarScrollBehavior(
    collapseDistance: Dp = 56.dp,
    pinned: Boolean = false,
): OrangeTopAppBarScrollBehavior {
    val limitPx = if (pinned || collapseDistance <= 0.dp) {
        0f
    } else {
        -with(LocalDensity.current) { collapseDistance.toPx().coerceAtLeast(1f) }
    }
    val state = rememberSaveable(saver = OrangeTopAppBarState.Saver) {
        OrangeTopAppBarState(initialHeightOffsetLimit = limitPx)
    }
    SideEffect {
        val safeLimit = limitPx.coerceAtMost(0f)
        if (state.heightOffsetLimit != safeLimit) {
            state.heightOffsetLimit = safeLimit
        }
        state.heightOffset = state.heightOffset.coerceIn(safeLimit, 0f)
    }
    return remember(state) { OrangeTopAppBarScrollBehavior(state) }
}
