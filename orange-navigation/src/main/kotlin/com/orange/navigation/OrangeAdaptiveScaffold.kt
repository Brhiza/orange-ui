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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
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
    useClassicGlass: Boolean = false,
    backdropState: OrangeGlassBackdropState = rememberOrangeGlassBackdrop(),
    overlayHostState: OrangeOverlayHostState = rememberOrangeOverlayHostState(),
    snackbarHostState: OrangeSnackbarHostState = rememberOrangeSnackbarHostState(),
    sidebarFooter: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrangeTheme.colors
    val windowInfo = OrangeTheme.windowInfo
    val density = LocalDensity.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val navKind = resolveNavKind(
        mode = navLayoutMode,
        style = navStyle,
        useRail = windowInfo.useNavigationRail,
        usePermanentSidebar = windowInfo.usePermanentSidebar,
    )
    var bottomBarHeightPx by remember(navKind, navItems.isEmpty()) { mutableIntStateOf(0) }
    val bottomPaddingDp = when {
        navItems.isEmpty() -> navBarBottom
        bottomBarHeightPx > 0 -> with(density) { bottomBarHeightPx.toDp() }
        navKind == OrangeResolvedNavKind.ClassicBottomBar -> 56.dp + navBarBottom
        else -> 84.dp + navBarBottom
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
                .background(colors.pageBackground),
        ) {
            when (navKind) {
                OrangeResolvedNavKind.PermanentSidebar -> {
                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier.fillMaxSize().background(colors.pageBackground),
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            OrangePermanentSidebar(
                                items = navItems,
                                selectedIndex = selectedIndex,
                                onSelect = onSelect,
                                header = sidebarHeader,
                                footer = sidebarFooter,
                            )
                            OrangeSidebarContentHost(
                                backdropState = backdropState,
                                snackbarHostState = snackbarHostState,
                                topBar = topBar,
                                navBarBottom = navBarBottom,
                                pageBackground = colors.pageBackground,
                                scrollModifier = scrollModifier,
                                floatingAction = hotCornerAction,
                                content = content,
                            )
                        }
                    }
                }
                OrangeResolvedNavKind.ClassicSideRail -> {
                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier.fillMaxSize().background(colors.pageBackground),
                    ) {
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
                                topBar = topBar,
                                navBarBottom = navBarBottom,
                                pageBackground = colors.pageBackground,
                                scrollModifier = scrollModifier,
                                content = content,
                            )
                        }
                    }
                }
                OrangeResolvedNavKind.FloatingSideRail -> {
                    val effectiveCompactRail = compactRail || windowInfo.adaptiveSpec.useCompactNavRail
                    val railReserve = when {
                        navItems.isEmpty() && hotCornerAction == null -> 0.dp
                        railMinimized && navScrollBehavior == null -> 0.dp
                        effectiveCompactRail -> 74.dp
                        else -> 92.dp
                    }
                    val railStartPad = if (railSide == OrangeRailSide.Start) railReserve else 0.dp
                    val railEndPad = if (railSide == OrangeRailSide.End) railReserve else 0.dp
                    val railVerticalGap = if (windowInfo.isCompactHeight) 8.dp else 10.dp
                    val railBottomPad = if (windowInfo.isCompactHeight) 10.dp else 14.dp

                    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    OrangeNavContentLayout(topBar, backdropState, scrollModifier) { topPadding ->
                        OrangeGlassSourceBox(
                            state = backdropState,
                            modifier = Modifier.fillMaxSize().background(colors.pageBackground),
                        ) {
                            content(
                                PaddingValues(
                                    top = topPadding,
                                    start = railStartPad,
                                    end = railEndPad,
                                    bottom = navBarBottom,
                                ),
                            )
                        }
                        BottomSystemBarScrim(navBarBottom, colors.pageBackground)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .displayCutoutPadding()
                                .padding(top = maxOf(topPadding, statusBarTop))
                                .navigationBarsPadding()
                                .padding(
                                    start = if (railSide == OrangeRailSide.Start) 12.dp else 0.dp,
                                    end = if (railSide == OrangeRailSide.End) 12.dp else 0.dp,
                                    bottom = railBottomPad,
                                ),
                            contentAlignment = if (railSide == OrangeRailSide.End) Alignment.BottomEnd else Alignment.BottomStart,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(railVerticalGap, Alignment.Bottom),
                            ) {
                                OrangeNavigationRail(
                                    items = navItems,
                                    selectedIndex = selectedIndex,
                                    onSelect = onSelect,
                                    backdropState = backdropState,
                                    side = railSide,
                                    compactIconOnly = effectiveCompactRail,
                                    minimized = effectiveMinimized,
                                    onExpandRequest = expandHandler,
                                )
                                hotCornerAction?.invoke()
                            }
                        }

                        OrangeSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(start = railStartPad, end = railEndPad, bottom = 16.dp)
                                .navigationBarsPadding()
                                .imePadding(),
                        )
                    }
                }
                OrangeResolvedNavKind.ClassicBottomBar, OrangeResolvedNavKind.FloatingBottomBar -> {
                    val floating = navKind == OrangeResolvedNavKind.FloatingBottomBar
                    OrangeNavContentLayout(topBar, backdropState, scrollModifier) { topPadding ->
                        OrangeGlassSourceBox(
                            state = backdropState,
                            modifier = Modifier.fillMaxSize().background(colors.pageBackground),
                        ) {
                            content(PaddingValues(top = topPadding, bottom = bottomPaddingDp))
                        }
                        if (floating && navItems.isNotEmpty() && !effectiveMinimized) {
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
                        } else if (floating && effectiveMinimized) {
                            BottomSystemBarScrim(navBarBottom, colors.pageBackground)
                        }
                        if (!floating && hotCornerAction != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 16.dp, bottom = bottomPaddingDp + 12.dp),
                            ) {
                                hotCornerAction()
                            }
                        } else if (floating && navItems.isEmpty() && hotCornerAction != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .navigationBarsPadding()
                                    .padding(end = 16.dp, bottom = 14.dp),
                            ) {
                                hotCornerAction()
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .onSizeChanged {
                                    if (!floating || !effectiveMinimized || navItems.isEmpty()) {
                                        bottomBarHeightPx = it.height
                                    }
                                },
                        ) {
                            if (floating) {
                                OrangeFloatingBottomBar(
                                    items = navItems,
                                    selectedIndex = selectedIndex,
                                    onSelect = onSelect,
                                    backdropState = backdropState,
                                    trailingAction = hotCornerAction,
                                    minimized = effectiveMinimized,
                                    onExpandRequest = expandHandler,
                                )
                            } else {
                                OrangeClassicBottomBar(
                                    items = navItems,
                                    selectedIndex = selectedIndex,
                                    onSelect = onSelect,
                                    backdropState = backdropState,
                                    useGlass = useClassicGlass,
                                )
                            }
                        }
                        OrangeSnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = bottomPaddingDp + 8.dp)
                                .imePadding(),
                        )
                    }
                }
            }
            CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                OrangeOverlayHost(state = overlayHostState)
            }
        }
    }
}

@Composable
private fun RowScope.OrangeSidebarContentHost(
    backdropState: OrangeGlassBackdropState,
    snackbarHostState: OrangeSnackbarHostState,
    topBar: (@Composable () -> Unit)?,
    navBarBottom: Dp,
    pageBackground: Color,
    scrollModifier: Modifier = Modifier,
    floatingAction: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    OrangeNavContentLayout(topBar, backdropState, Modifier.weight(1f).then(scrollModifier)) { topPadding ->
        val fabEndClearance = if (floatingAction != null) 84.dp else 0.dp
        val fabBottomClearance = if (floatingAction != null) 76.dp else 0.dp
        Box(
            modifier = Modifier.fillMaxSize().background(pageBackground),
        ) {
            content(PaddingValues(top = topPadding, end = fabEndClearance, bottom = navBarBottom + fabBottomClearance))
        }
        BottomSystemBarScrim(navBarBottom, pageBackground)
        if (floatingAction != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .padding(end = 20.dp, bottom = 20.dp),
            ) {
                floatingAction()
            }
        }
        OrangeSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(end = fabEndClearance, bottom = 16.dp)
                .navigationBarsPadding()
                .imePadding(),
        )
    }
}

@Composable
private fun OrangeNavContentLayout(
    topBar: (@Composable () -> Unit)?,
    backdropState: OrangeGlassBackdropState,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(Dp) -> Unit,
) {
    SubcomposeLayout(modifier.fillMaxSize()) { constraints ->
        val header = topBar?.let {
            subcompose("topBar") {
                CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                    Box(Modifier.fillMaxWidth()) { it() }
                }
            }.single().measure(constraints.copy(minHeight = 0))
        }
        val topPadding = (header?.height ?: 0).toDp()
        val bodyConstraints = if (constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            Constraints.fixed(constraints.maxWidth, constraints.maxHeight)
        } else {
            constraints
        }
        val body = subcompose("body") {
            CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                Box { content(topPadding) }
            }
        }.single().measure(bodyConstraints)
        layout(body.width, body.height) {
            body.placeRelative(0, 0)
            header?.placeRelative(0, 0)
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

/** Retains the original positional call and JVM signature. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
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
    backdropState: OrangeGlassBackdropState = rememberOrangeGlassBackdrop(),
    overlayHostState: OrangeOverlayHostState = rememberOrangeOverlayHostState(),
    snackbarHostState: OrangeSnackbarHostState = rememberOrangeSnackbarHostState(),
    legacyContent: @Composable (PaddingValues) -> Unit,
) = OrangeAdaptiveScaffold(
    navItems = navItems,
    selectedIndex = selectedIndex,
    onSelect = onSelect,
    modifier = modifier,
    navLayoutMode = navLayoutMode,
    navStyle = navStyle,
    railSide = railSide,
    compactRail = compactRail,
    railMinimized = railMinimized,
    onRailExpandRequest = onRailExpandRequest,
    navScrollBehavior = navScrollBehavior,
    hotCornerAction = hotCornerAction,
    sidebarHeader = sidebarHeader,
    backdropState = backdropState,
    overlayHostState = overlayHostState,
    snackbarHostState = snackbarHostState,
    content = legacyContent,
    topBar = null,
)
