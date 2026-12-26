package com.orange.navigation

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class OrangeAdaptiveScaffoldHideBarTest {

    @Test
    fun fallbackBottomBarHeightDropsToZeroWhenBottomBarHidden() {
        assertEquals(
            0.dp,
            resolveFallbackBottomBarHeight(
                hasNavItems = false,
                navKind = OrangeResolvedNavKind.FloatingBottomBar,
                isFoldInner = false,
            ),
        )
        assertEquals(
            0.dp,
            resolveFallbackBottomBarHeight(
                hasNavItems = false,
                navKind = OrangeResolvedNavKind.ClassicBottomBar,
                isFoldInner = false,
            ),
        )
    }
}
