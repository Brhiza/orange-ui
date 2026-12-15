package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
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

/** 导航容器布局模式。 */
enum class OrigixNavLayoutMode {
    /** 自动：外屏 `< 600dp` 用底栏（支持右下角热区钮），展开内屏 `>= 600dp` 用 iPhone Duo 右侧偏下竖向胶囊 + 右下角热区集群。 */
    Auto,
    FloatingBottomBar,
    FloatingSideRail,
}

/**
 * OriginOS 7 折叠屏自适应脚手架（深度对标 iPhone Duo / iOS 27 Liquid Glass）：
 * - 展开态（`>= 600dp`）：默认在**右侧偏下拇指区**停靠紧凑竖向液态玻璃胶囊 + 正下方 **右下角热区钮**，彻底解放垂直与左侧视野；支持切换左手左侧或底部居中；
 * - 紧凑态（`< 600dp`）：底部悬浮液态玻璃胶囊 + 右下角独立圆形热区钮，保持内外屏右下角热区肌肉记忆一致。
 */
@Composable
fun OrigixAdaptiveScaffold(
    navItems: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    navLayoutMode: OrigixNavLayoutMode = OrigixNavLayoutMode.Auto,
    railSide: OrigixRailSide = OrigixRailSide.End,
    compactRail: Boolean = false,
    railMinimized: Boolean = false,
    onRailExpandRequest: (() -> Unit)? = null,
    navScrollBehavior: OrigixNavScrollBehavior? = null,
    hotCornerAction: (@Composable () -> Unit)? = null,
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
    val useRail = when (navLayoutMode) {
        OrigixNavLayoutMode.Auto -> windowInfo.useNavigationRail
        OrigixNavLayoutMode.FloatingBottomBar -> false
        OrigixNavLayoutMode.FloatingSideRail -> true
    }
    val effectiveMinimized = railMinimized || (navScrollBehavior?.isMinimized == true)
    val expandHandler: (() -> Unit)? = remember(navScrollBehavior, onRailExpandRequest) {
        if (navScrollBehavior != null || onRailExpandRequest != null) {
            {
                navScrollBehavior?.expand()
                onRailExpandRequest?.invoke()
            }
        } else {
            null
        }
    }
    val scrollModifier = if (navScrollBehavior != null) {
        Modifier.nestedScroll(navScrollBehavior.nestedScrollConnection)
    } else {
        Modifier
    }

    LaunchedEffect(selectedIndex) {
        navScrollBehavior?.expand()
    }

    CompositionLocalProvider(
        LocalOrigixOverlayHost provides overlayHostState,
        LocalOrigixNavScrollBehavior provides navScrollBehavior,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.pageBackground)
                .then(scrollModifier),
        ) {
            if (useRail) {
                val railReserve = when {
                    railMinimized && navScrollBehavior == null -> 0.dp
                    compactRail -> 74.dp
                    else -> 92.dp
                }
                val railStartPad = if (railSide == OrigixRailSide.Start) railReserve else 0.dp
                val railEndPad = if (railSide == OrigixRailSide.End) railReserve else 0.dp

                OrigixGlassSourceBox(
                    state = backdropState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.pageBackground),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        content(PaddingValues(start = railStartPad, end = railEndPad, bottom = navBarBottom))
                    }
                }

                CompositionLocalProvider(LocalOrigixGlassBackdrop provides backdropState) {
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

                    Column(
                        modifier = Modifier
                            .align(if (railSide == OrigixRailSide.End) Alignment.BottomEnd else Alignment.BottomStart)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(
                                start = if (railSide == OrigixRailSide.Start) 12.dp else 0.dp,
                                end = if (railSide == OrigixRailSide.End) 12.dp else 0.dp,
                                bottom = 14.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrigixNavigationRail(
                            items = navItems,
                            selectedIndex = selectedIndex,
                            onSelect = onSelect,
                            backdropState = backdropState,
                            side = railSide,
                            compactIconOnly = compactRail,
                            minimized = effectiveMinimized,
                            onExpandRequest = expandHandler,
                        )
                        if (hotCornerAction != null) {
                            hotCornerAction()
                        }
                    }

                    OrigixSnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = railStartPad, end = railEndPad, bottom = 16.dp)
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
                            .onSizeChanged {
                                if (!effectiveMinimized && it.height > 0) {
                                    bottomBarHeightPx = it.height
                                }
                            },
                    ) {
                        OrigixFloatingBottomBar(
                            items = navItems,
                            selectedIndex = selectedIndex,
                            onSelect = onSelect,
                            backdropState = backdropState,
                            trailingAction = hotCornerAction,
                            minimized = effectiveMinimized,
                            onExpandRequest = expandHandler,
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
