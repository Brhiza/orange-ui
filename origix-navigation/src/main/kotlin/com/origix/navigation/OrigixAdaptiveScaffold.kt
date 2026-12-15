package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.glass.LocalOrigixGlassBackdrop
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.origixGlassSource
import com.origix.glass.rememberOrigixGlassBackdrop

/**
 * OriginOS 7 折叠屏自适应脚手架：
 * - 自动托管 [OrigixGlassBackdropState]，让悬浮底栏/侧栏实时折射底层滚动内容；
 * - 外屏/直板（`< 600.dp`）显示底部悬浮胶囊导航栏；
 * - Fold6 展开内屏（`>= 600.dp`）自动切换为左侧玻璃导航栏。
 */
@Composable
fun OrigixAdaptiveScaffold(
    navItems: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState = rememberOrigixGlassBackdrop(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo

    CompositionLocalProvider(LocalOrigixGlassBackdrop provides backdropState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.pageBackground),
        ) {
            if (windowInfo.useNavigationRail) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .origixGlassSource(backdropState),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // 为左侧悬浮 NavigationRail 预留固定安全边距，避免内容遮挡
                        content(PaddingValues(start = 104.dp))
                    }
                }
                OrigixNavigationRail(
                    items = navItems,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdropState = backdropState,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .origixGlassSource(backdropState),
                ) {
                    content(PaddingValues(bottom = 84.dp))
                }
                OrigixFloatingBottomBar(
                    items = navItems,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdropState = backdropState,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
