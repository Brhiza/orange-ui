package com.orange.core

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import com.orange.core.motion.OrangeTopAppBarScrollBehavior
import com.orange.core.motion.OrangeTopAppBarState
import com.orange.core.motion.calculateOverScrollOffset
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeMotionBehaviorTest {

    @Test
    fun overScrollOffsetIsZeroBoundedAndSymmetric() {
        val maxPx = 120f
        val viewportPx = 1600f

        assertEquals(0f, calculateOverScrollOffset(0f, viewportPx, maxPx), 1e-4f)

        val small = calculateOverScrollOffset(120f, viewportPx, maxPx)
        val large = calculateOverScrollOffset(800f, viewportPx, maxPx)
        val huge = calculateOverScrollOffset(100_000f, viewportPx, maxPx)

        assertTrue(small > 0f && small < large)
        assertTrue(large < huge && huge <= maxPx)
        assertEquals(
            -small,
            calculateOverScrollOffset(-120f, viewportPx, maxPx),
            1e-4f,
        )
    }

    @Test
    fun topAppBarScrollBehaviorCollapsesAndTracksOverlap() {
        val state = OrangeTopAppBarState(initialHeightOffsetLimit = -100f)
        val behavior = OrangeTopAppBarScrollBehavior(state)
        val conn = behavior.nestedScrollConnection

        assertEquals(0f, state.collapsedFraction, 1e-4f)
        assertEquals(0f, state.overlappedFraction, 1e-4f)

        // 向上滚动 60px：顶栏折叠 60%
        val preConsumed1 = conn.onPreScroll(Offset(0f, -60f), NestedScrollSource.UserInput)
        assertEquals(-60f, preConsumed1.y, 1e-4f)
        assertEquals(0.6f, state.collapsedFraction, 1e-4f)
        assertEquals(0.6f, state.overlappedFraction, 1e-4f)

        // 继续向上滚动 80px：仅消费剩余 40px 完成折叠
        val preConsumed2 = conn.onPreScroll(Offset(0f, -80f), NestedScrollSource.UserInput)
        assertEquals(-40f, preConsumed2.y, 1e-4f)
        assertEquals(1f, state.collapsedFraction, 1e-4f)

        // 内容继续上滚后，顶栏保持 100% 重叠与折叠
        conn.onPostScroll(Offset(0f, -120f), Offset.Zero, NestedScrollSource.UserInput)
        assertEquals(1f, state.overlappedFraction, 1e-4f)

        // 回到顶部后继续下拉，展开顶栏
        val postExpand = conn.onPostScroll(Offset.Zero, Offset(0f, 100f), NestedScrollSource.UserInput)
        assertEquals(100f, postExpand.y, 1e-4f)
        assertEquals(0f, state.collapsedFraction, 1e-4f)
    }

    @Test
    fun pinnedTopAppBarDrivesOverlapAndResetsAtTop() {
        val state = OrangeTopAppBarState(initialHeightOffsetLimit = 0f)
        val behavior = OrangeTopAppBarScrollBehavior(state)
        val conn = behavior.nestedScrollConnection

        val pre = conn.onPreScroll(Offset(0f, -80f), NestedScrollSource.UserInput)
        assertEquals(0f, pre.y, 1e-4f)
        assertEquals(0f, state.collapsedFraction, 1e-4f)

        conn.onPostScroll(Offset(0f, -48f), Offset.Zero, NestedScrollSource.UserInput)
        assertEquals(1f, state.overlappedFraction, 1e-4f)

        // 到达顶部后若仍有余量下拉，应自动清零消除浮点残留
        conn.onPostScroll(Offset.Zero, Offset(0f, 12f), NestedScrollSource.UserInput)
        assertEquals(0f, state.contentOffset, 1e-4f)
        assertEquals(0f, state.overlappedFraction, 1e-4f)

        conn.onPostScroll(Offset(0f, -30f), Offset.Zero, NestedScrollSource.UserInput)
        assertTrue(state.overlappedFraction > 0f)
        behavior.reset()
        assertEquals(0f, state.heightOffset, 1e-4f)
        assertEquals(0f, state.contentOffset, 1e-4f)
    }
    @Test
    fun topAppBarClearsOverlapWhenChildReachesTopDuringSameScroll() {
        val state = OrangeTopAppBarState(initialHeightOffsetLimit = -100f, initialContentOffset = -150f)
        val connection = OrangeTopAppBarScrollBehavior(state).nestedScrollConnection

        connection.onPostScroll(Offset(0f, 130f), Offset(0f, 6f), NestedScrollSource.UserInput)

        assertEquals(0f, state.contentOffset, 0f)
        assertEquals(0f, state.overlappedFraction, 0f)
    }

    @Test
    fun resetAndNewScrollCancelThePendingSnap() {
        val clock = BroadcastFrameClock()
        runBlocking(clock) {
            val state = OrangeTopAppBarState(initialHeightOffsetLimit = -100f)
            val behavior = OrangeTopAppBarScrollBehavior(state)
            val connection = behavior.nestedScrollConnection

            repeat(2) { attempt ->
                connection.onPreScroll(Offset(0f, -65f), NestedScrollSource.UserInput)
                val fling = launch { withTimeout(2_000L) { connection.onPostFling(Velocity.Zero, Velocity.Zero) } }
                yield()
                yield()
                assertTrue(clock.hasAwaiters)
                clock.sendFrame(1_000_000L)
                yield()
                assertTrue(clock.hasAwaiters)

                val expected = if (attempt == 0) {
                    behavior.reset()
                    0f
                } else {
                    connection.onPreScroll(Offset(0f, -10f), NestedScrollSource.UserInput)
                    -75f
                }
                clock.sendFrame(300_000_000L)
                fling.join()
                assertEquals(expected, state.heightOffset, 0f)
            }
        }
    }

    @Test
    fun topAppBarStateSaverRoundTripsOffsets() {
        val original = OrangeTopAppBarState(
            initialHeightOffsetLimit = -120f,
            initialHeightOffset = -60f,
            initialContentOffset = -200f,
        )
        @Suppress("UNCHECKED_CAST")
        val saver = OrangeTopAppBarState.Saver as androidx.compose.runtime.saveable.Saver<OrangeTopAppBarState, Any>
        val saved = with(saver) { SaverScope { true }.save(original) }!!
        val restored = saver.restore(saved)!!
        assertEquals(-120f, restored.heightOffsetLimit, 1e-4f)
        assertEquals(-60f, restored.heightOffset, 1e-4f)
        assertEquals(-200f, restored.contentOffset, 1e-4f)
        assertEquals(0.5f, restored.collapsedFraction, 1e-4f)
    }
}
