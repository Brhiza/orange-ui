package com.orange.core

import com.orange.core.adaptive.ImmersiveBarRefTracker
import com.orange.core.adaptive.ImmersiveBarSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrangeImmersiveBarsTest {
    @Test
    fun refTrackerRestoresSnapshotOnlyWhenLastHolderReleases() {
        val tracker = ImmersiveBarRefTracker<Any>()
        val window = Any()
        var captureCount = 0
        val initial = ImmersiveBarSnapshot(
            prevBehavior = 2,
            prevStatusVisible = true,
            prevNavVisible = false,
        )

        assertTrue(tracker.acquire(window) { captureCount += 1; initial })
        assertFalse(tracker.acquire(window) { captureCount += 1; ImmersiveBarSnapshot(0, false, false) })
        assertEquals(1, captureCount)
        assertEquals(2, tracker.activeCount(window))

        assertNull(tracker.release(window))
        assertEquals(1, tracker.activeCount(window))

        val restored = tracker.release(window)
        assertNotNull(restored)
        assertEquals(initial, restored)
        assertEquals(0, tracker.activeCount(window))
        assertNull(tracker.release(window))
    }
}
