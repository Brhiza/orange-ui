package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.glass.LocalOrigixGlassBackdrop
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassSourceBox
import com.origix.glass.rememberOrigixGlassBackdrop
import com.origix.ui.LocalOrigixOverlayHost
import com.origix.ui.OrigixOverlayHost
import com.origix.ui.OrigixOverlayHostState
import com.origix.ui.OrigixSnackbarHost
import com.origix.ui.OrigixSnackbarHostState
import com.origix.ui.rememberOrigixOverlayHostState
import com.origix.ui.rememberOrigixSnackbarHostState

/**
 * OriginOS 7 折叠屏自适应脚手架：
 * - 组合树层面隔离背景源 [OrigixGlassSourceBox] 与同级浮层（底栏、侧栏、提示条、同窗弹窗），杜绝循环绘制；
 * - 外屏/直板（`< 600.dp`）显示底部悬浮胶囊导航栏与底边柔渐隐遮罩；
 * - Fold6 展开内屏（`>= 600.dp`）自动切换为左侧玻璃导航栏。
 */
@Composable
fun OrigixAdaptiveScaffold(
    navItems: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState = rememberOrigixGlassBackdrop(),
    overlayHostState: OrigixOverlayHostState = rememberOrigixOverlayHostState(),
    snackbarHostState: OrigixSnackbarHostState = rememberOrigixSnackbarHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo
    val density = LocalDensity.current
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPaddingDp = with(density) {
        if (bottomBarHeightPx > 0) bottomBarHeightPx.toDp() else 84.dp + navBarBottom
    }

    CompositionLocalProvider(LocalOrigixOverlayHost provides overlayHostState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.pageBackground),
        ) {
            if (windowInfo.useNavigationRail) {
                OrigixGlassSourceBox(
                    state = backdropState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.pageBackground),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        content(PaddingValues(start = 104.dp, bottom = navBarBottom))
                    }
                }
                CompositionLocalProvider(LocalOrigixGlassBackdrop provides backdropState) {
                    OrigixNavigationRail(
                        items = navItems,
                        selectedIndex = selectedIndex,
                        onSelect = onSelect,
                        backdropState = backdropState,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    if (navBarBottom > 0.dp) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(navBarBottom + 18.dp)
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.35f to colors.pageBackground.copy(alpha = 0.85f),
                                        0.62f to colors.pageBackground,
                                        1.0f to colors.pageBackground,
                                    ),
                                ),
                        )
                    }
                    OrigixSnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 104.dp, bottom = 16.dp)
                            .navigationBarsPadding(),
                    )
                    OrigixOverlayHost(state = overlayHostState)
                }
            } else {
                OrigixGlassSourceBox(
                    state = backdropState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.pageBackground),
                ) {
                    content(PaddingValues(bottom = bottomPaddingDp))
                }
                CompositionLocalProvider(LocalOrigixGlassBackdrop provides backdropState) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(bottomPaddingDp)
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.28f to colors.pageBackground.copy(alpha = 0.72f),
                                    0.48f to colors.pageBackground,
                                    1.0f to colors.pageBackground,
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .onSizeChanged { bottomBarHeightPx = it.height },
                    ) {
                        OrigixFloatingBottomBar(
                            items = navItems,
                            selectedIndex = selectedIndex,
                            onSelect = onSelect,
                            backdropState = backdropState,
                        )
                    }
                    OrigixSnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = bottomPaddingDp + 8.dp),
                    )
                    OrigixOverlayHost(state = overlayHostState)
                }
            }
        }
    }
}
