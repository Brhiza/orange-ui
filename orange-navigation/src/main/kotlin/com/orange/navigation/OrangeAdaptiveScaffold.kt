package com.orange.navigation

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
import com.orange.core.theme.OrangeTheme
import com.orange.glass.LocalOrangeGlassBackdrop
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassSourceBox
import com.orange.glass.rememberOrangeGlassBackdrop
import com.orange.ui.LocalOrangeOverlayHost
import com.orange.ui.OrangeOverlayHost
import com.orange.ui.OrangeOverlayHostState
import com.orange.ui.OrangeSnackbarHost
import com.orange.ui.OrangeSnackbarHostState
import com.orange.ui.rememberOrangeOverlayHostState
import com.orange.ui.rememberOrangeSnackbarHostState

/** 导航容器布局模式。 */
enum class OrangeNavLayoutMode {
    /** 自动：手机 `< 600dp` 用悬浮底栏；折叠屏 `600–899dp` 用 Duo 右侧胶囊；平板 `>= 900dp` 用左侧常驻宽侧栏。 */
    Auto,
    FloatingBottomBar,
    FloatingSideRail,
    PermanentSidebar,
}

private enum class OrangeResolvedNavKind {
    BottomBar,
    FloatingRail,
    PermanentSidebar,
}

/**
 * OriginOS 7 三形态自适应脚手架（直板手机 · 折叠屏 Duo · 平板横屏常驻侧栏）：
 * - 平板横屏（`>= 900dp`）：左侧常驻 `224.dp` 宽侧栏（支持 `sidebarHeader` 与底部 `hotCornerAction`）；
 * - 折叠屏展开态（`600–899dp`）：右侧偏下拇指区停靠竖向液态玻璃胶囊 + 右下角热区钮；
 * - 直板手机 / 外屏（`< 600dp`）：底部悬浮 `54.dp` 液态玻璃胶囊 + 右下角独立圆形热区钮。
 */
@Composable
fun OrangeAdaptiveScaffold(
    navItems: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    navLayoutMode: OrangeNavLayoutMode = OrangeNavLayoutMode.Auto,
    railSide: OrangeRailSide = OrangeRailSide.End,
    compactRail: Boolean = false,
    railMinimized: Boolean = false,
    onRailExpandRequest: (() -> Unit)? = null,
    navScrollBehavior: OrangeNavScrollBehavior? = null,
    hotCornerAction: (@Composable () -> Unit)? = null,
    sidebarHeader: (@Composable () -> Unit)? = null,
    backdropState: OrangeGlassBackdropState = rememberOrangeGlassBackdrop(),
    overlayHostState: OrangeOverlayHostState = rememberOrangeOverlayHostState(),
    snackbarHostState: OrangeSnackbarHostState = rememberOrangeSnackbarHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrangeTheme.colors
    val windowInfo = OrangeTheme.windowInfo
    val density = LocalDensity.current
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPaddingDp = with(density) {
        if (bottomBarHeightPx > 0) bottomBarHeightPx.toDp() else 84.dp + navBarBottom
    }
    val navKind = when (navLayoutMode) {
        OrangeNavLayoutMode.Auto -> when {
            windowInfo.usePermanentSidebar -> OrangeResolvedNavKind.PermanentSidebar
            windowInfo.useNavigationRail -> OrangeResolvedNavKind.FloatingRail
            else -> OrangeResolvedNavKind.BottomBar
        }
        OrangeNavLayoutMode.FloatingBottomBar -> OrangeResolvedNavKind.BottomBar
        OrangeNavLayoutMode.FloatingSideRail -> OrangeResolvedNavKind.FloatingRail
        OrangeNavLayoutMode.PermanentSidebar -> OrangeResolvedNavKind.PermanentSidebar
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
        LocalOrangeOverlayHost provides overlayHostState,
        LocalOrangeNavScrollBehavior provides navScrollBehavior,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.pageBackground)
                .then(scrollModifier),
        ) {
            when (navKind) {
                OrangeResolvedNavKind.PermanentSidebar -> {
                    Row(modifier = Modifier.fillMaxSize()) {
                        OrangePermanentSidebar(
                            items = navItems,
                            selectedIndex = selectedIndex,
                            onSelect = onSelect,
                            header = sidebarHeader,
                            footer = hotCornerAction,
                        )
                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            OrangeGlassSourceBox(
                                state = backdropState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(colors.pageBackground),
                            ) {
                                content(PaddingValues(bottom = navBarBottom))
                            }
                            CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                                OrangeSnackbarHost(
                                    hostState = snackbarHostState,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 16.dp)
                                        .navigationBarsPadding(),
                                )
                                OrangeOverlayHost(state = overlayHostState)
                            }
                        }
                    }
                }
                OrangeResolvedNavKind.FloatingRail -> {
                    val railReserve = when {
                        railMinimized && navScrollBehavior == null -> 0.dp
                        compactRail -> 74.dp
                        else -> 92.dp
                    }
                    val railStartPad = if (railSide == OrangeRailSide.Start) railReserve else 0.dp
                    val railEndPad = if (railSide == OrangeRailSide.End) railReserve else 0.dp

                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.pageBackground),
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            content(PaddingValues(start = railStartPad, end = railEndPad, bottom = navBarBottom))
                        }
                    }

                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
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
                                .align(if (railSide == OrangeRailSide.End) Alignment.BottomEnd else Alignment.BottomStart)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(
                                    start = if (railSide == OrangeRailSide.Start) 12.dp else 0.dp,
                                    end = if (railSide == OrangeRailSide.End) 12.dp else 0.dp,
                                    bottom = 14.dp,
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OrangeNavigationRail(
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

                        OrangeSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(start = railStartPad, end = railEndPad, bottom = 16.dp)
                                .navigationBarsPadding(),
                        )
                        OrangeOverlayHost(state = overlayHostState)
                    }
                }
                OrangeResolvedNavKind.BottomBar -> {
                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.pageBackground),
                    ) {
                        content(PaddingValues(bottom = bottomPaddingDp))
                    }
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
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
                            OrangeFloatingBottomBar(
                                items = navItems,
                                selectedIndex = selectedIndex,
                                onSelect = onSelect,
                                backdropState = backdropState,
                                trailingAction = hotCornerAction,
                                minimized = effectiveMinimized,
                                onExpandRequest = expandHandler,
                            )
                        }
                        OrangeSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = bottomPaddingDp + 8.dp),
                        )
                        OrangeOverlayHost(state = overlayHostState)
                    }
                }
            }
        }
    }
}
