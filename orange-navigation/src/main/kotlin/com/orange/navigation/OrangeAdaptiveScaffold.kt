package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.unit.Dp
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

/** 导航视觉风格：[Duo] 为悬浮液态玻璃胶囊 + 右下角热区；[Classic] 为 OriginOS 7 原版全宽/贴边导航。 */
enum class OrangeNavStyle {
    Duo,
    Classic,
}

/** 导航容器布局模式。 */
enum class OrangeNavLayoutMode {
    /** 自动：按屏幕宽度与 [OrangeNavStyle] 匹配底栏、折叠屏侧栏或平板常驻宽侧栏。 */
    Auto,
    FloatingBottomBar,
    FloatingSideRail,
    ClassicBottomBar,
    ClassicSideRail,
    PermanentSidebar,
}

internal enum class OrangeResolvedNavKind {
    FloatingBottomBar,
    ClassicBottomBar,
    FloatingSideRail,
    ClassicSideRail,
    PermanentSidebar,
}

internal fun resolveNavKind(
    mode: OrangeNavLayoutMode,
    style: OrangeNavStyle,
    useRail: Boolean,
    usePermanentSidebar: Boolean,
): OrangeResolvedNavKind = when (mode) {
    OrangeNavLayoutMode.Auto -> when {
        usePermanentSidebar -> OrangeResolvedNavKind.PermanentSidebar
        useRail -> if (style == OrangeNavStyle.Classic) {
            OrangeResolvedNavKind.ClassicSideRail
        } else {
            OrangeResolvedNavKind.FloatingSideRail
        }
        else -> if (style == OrangeNavStyle.Classic) {
            OrangeResolvedNavKind.ClassicBottomBar
        } else {
            OrangeResolvedNavKind.FloatingBottomBar
        }
    }
    OrangeNavLayoutMode.FloatingBottomBar -> OrangeResolvedNavKind.FloatingBottomBar
    OrangeNavLayoutMode.ClassicBottomBar -> OrangeResolvedNavKind.ClassicBottomBar
    OrangeNavLayoutMode.FloatingSideRail -> OrangeResolvedNavKind.FloatingSideRail
    OrangeNavLayoutMode.ClassicSideRail -> OrangeResolvedNavKind.ClassicSideRail
    OrangeNavLayoutMode.PermanentSidebar -> OrangeResolvedNavKind.PermanentSidebar
}

/**
 * Orange UI 三形态自适应脚手架（直板手机 · 折叠屏 · 平板横屏），支持 Duo 悬浮胶囊与 OriginOS 7 原版贴边双风格：
 * - 平板横屏（`>= 900dp`）：左侧常驻 `224.dp` 宽侧栏；
 * - 折叠屏展开（`600–899dp`）：支持 Duo 右侧竖向胶囊，或原版左侧全高 `80.dp` 窄侧栏；
 * - 直板手机 / 外屏（`< 600dp`）：支持 Duo 底部悬浮玻璃胶囊 + 热区，或原版通栏贴底导航栏。
 */
@Composable
fun OrangeAdaptiveScaffold(
    navItems: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    navLayoutMode: OrangeNavLayoutMode = OrangeNavLayoutMode.Auto,
    navStyle: OrangeNavStyle = OrangeNavStyle.Duo,
    railSide: OrangeRailSide = OrangeRailSide.End,
    compactRail: Boolean = false,
    railMinimized: Boolean = false,
    onRailExpandRequest: (() -> Unit)? = null,
    navScrollBehavior: OrangeNavScrollBehavior? = null,
    hotCornerAction: (@Composable () -> Unit)? = null,
    sidebarHeader: (@Composable () -> Unit)? = null,
    topBar: (@Composable () -> Unit)? = null,
    backdropState: OrangeGlassBackdropState = rememberOrangeGlassBackdrop(),
    overlayHostState: OrangeOverlayHostState = rememberOrangeOverlayHostState(),
    snackbarHostState: OrangeSnackbarHostState = rememberOrangeSnackbarHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrangeTheme.colors
    val windowInfo = OrangeTheme.windowInfo
    val density = LocalDensity.current
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topPaddingDp = with(density) {
        if (topBar != null && topBarHeightPx > 0) topBarHeightPx.toDp() else 0.dp
    }
    val bottomPaddingDp = with(density) {
        if (bottomBarHeightPx > 0) bottomBarHeightPx.toDp() else 84.dp + navBarBottom
    }
    val navKind = resolveNavKind(
        mode = navLayoutMode,
        style = navStyle,
        useRail = windowInfo.useNavigationRail,
        usePermanentSidebar = windowInfo.usePermanentSidebar,
    )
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
                        OrangeSidebarContentHost(
                            backdropState = backdropState,
                            snackbarHostState = snackbarHostState,
                            overlayHostState = overlayHostState,
                            topBar = topBar,
                            topPaddingDp = topPaddingDp,
                            onTopBarHeightChanged = { topBarHeightPx = it },
                            navBarBottom = navBarBottom,
                            pageBackground = colors.pageBackground,
                            content = content,
                        )
                    }
                }
                OrangeResolvedNavKind.ClassicSideRail -> {
                    Row(modifier = Modifier.fillMaxSize()) {
                        OrangeClassicNavigationRail(
                            items = navItems,
                            selectedIndex = selectedIndex,
                            onSelect = onSelect,
                            footer = hotCornerAction,
                        )
                        OrangeSidebarContentHost(
                            backdropState = backdropState,
                            snackbarHostState = snackbarHostState,
                            overlayHostState = overlayHostState,
                            topBar = topBar,
                            topPaddingDp = topPaddingDp,
                            onTopBarHeightChanged = { topBarHeightPx = it },
                            navBarBottom = navBarBottom,
                            pageBackground = colors.pageBackground,
                            content = content,
                        )
                    }
                }
                OrangeResolvedNavKind.FloatingSideRail -> {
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
                            content(
                                PaddingValues(
                                    top = topPaddingDp,
                                    start = railStartPad,
                                    end = railEndPad,
                                    bottom = navBarBottom,
                                ),
                            )
                        }
                    }

                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        if (topBar != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .onSizeChanged { topBarHeightPx = it.height },
                            ) {
                                topBar()
                            }
                        }
                        BottomSystemBarScrim(
                            navBarBottom = navBarBottom,
                            pageBackground = colors.pageBackground,
                        )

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
                OrangeResolvedNavKind.ClassicBottomBar -> {
                    val classicBottomPad = with(density) {
                        if (bottomBarHeightPx > 0) bottomBarHeightPx.toDp() else 56.dp + navBarBottom
                    }
                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.pageBackground),
                    ) {
                        content(PaddingValues(top = topPaddingDp, bottom = classicBottomPad))
                    }
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        if (topBar != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .onSizeChanged { topBarHeightPx = it.height },
                            ) {
                                topBar()
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .onSizeChanged {
                                    if (it.height > 0) {
                                        bottomBarHeightPx = it.height
                                    }
                                },
                        ) {
                            OrangeClassicBottomBar(
                                items = navItems,
                                selectedIndex = selectedIndex,
                                onSelect = onSelect,
                                backdropState = backdropState,
                            )
                        }
                        OrangeSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = classicBottomPad + 8.dp),
                        )
                        OrangeOverlayHost(state = overlayHostState)
                    }
                }
                OrangeResolvedNavKind.FloatingBottomBar -> {
                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.pageBackground),
                    ) {
                        content(PaddingValues(top = topPaddingDp, bottom = bottomPaddingDp))
                    }
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        if (topBar != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .onSizeChanged { topBarHeightPx = it.height },
                            ) {
                                topBar()
                            }
                        }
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

@Composable
private fun RowScope.OrangeSidebarContentHost(
    backdropState: OrangeGlassBackdropState,
    snackbarHostState: OrangeSnackbarHostState,
    overlayHostState: OrangeOverlayHostState,
    topBar: (@Composable () -> Unit)?,
    topPaddingDp: Dp,
    onTopBarHeightChanged: (Int) -> Unit,
    navBarBottom: Dp,
    pageBackground: Color,
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
        OrangeGlassSourceBox(
            state = backdropState,
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackground),
        ) {
            content(PaddingValues(top = topPaddingDp, bottom = navBarBottom))
        }
        CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
            if (topBar != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onSizeChanged { onTopBarHeightChanged(it.height) },
                ) {
                    topBar()
                }
            }
            BottomSystemBarScrim(
                navBarBottom = navBarBottom,
                pageBackground = pageBackground,
            )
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

@Composable
private fun BoxScope.BottomSystemBarScrim(
    navBarBottom: Dp,
    pageBackground: Color,
) {
    if (navBarBottom <= 0.dp) return
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(navBarBottom + 18.dp)
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.35f to pageBackground.copy(alpha = 0.88f),
                    0.55f to pageBackground,
                    1.0f to pageBackground,
                ),
            ),
    )
}
