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
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.theme.OrangeSpacing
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

private val DefaultPermanentSidebarWidth = 224.dp
private val DefaultClassicRailWidth = 80.dp

/**
 * Coordinates automatic Duo floating rail minimization across multiple docked panes
 * (e.g., [OrangeSupportingPaneLayout] on Fold6 `< 900dp`) using keyed acquire/release
 * requests so concurrent panes do not overwrite one another.
 */
@Stable
class OrangeRailMinimizeRequestHost {
    private val requestKeys = mutableStateListOf<Any>()

    val hasRequests: Boolean
        get() = requestKeys.isNotEmpty()

    fun acquire(key: Any) {
        if (key !in requestKeys) {
            requestKeys.add(key)
        }
    }

    fun release(key: Any) {
        requestKeys.remove(key)
    }
}

val LocalOrangeScaffoldRailMinimizeRequests = compositionLocalOf<OrangeRailMinimizeRequestHost?> { null }

internal fun resolveFloatingRailReserve(
    hasNavItems: Boolean,
    hasHotCornerAction: Boolean,
    railMinimized: Boolean,
    hasScrollBehavior: Boolean,
    compactRail: Boolean,
    autoMinimizedByPane: Boolean = false,
): Dp = when {
    !hasNavItems && !hasHotCornerAction -> 0.dp
    (railMinimized && !hasScrollBehavior) || autoMinimizedByPane -> OrangeSpacing.FloatingBarHeight + 12.dp
    compactRail -> OrangeCompactRailWidthDp.dp + 12.dp
    else -> OrangeSpacing.NavigationRailWidth + 12.dp
}

internal fun resolveTabletopRailTopBoundPx(
    posture: OrangeFoldPosture,
    hinge: OrangeHingeInfo,
    containerTopDp: Dp,
    containerHeightPx: Int,
    defaultTopPx: Int,
    density: Density,
): Int {
    if (posture != OrangeFoldPosture.TABLETOP ||
        !hinge.isSeparating ||
        hinge.orientation != OrangeHingeOrientation.HORIZONTAL
    ) {
        return defaultTopPx
    }
    val hingeBottomDp = (hinge.boundsTopDp + hinge.hingeHeightDp - containerTopDp).coerceAtLeast(0.dp)
    val hingeBottomPx = with(density) { hingeBottomDp.roundToPx() }
    val minRailPx = with(density) { (OrangeSpacing.FloatingBarHeight + 16.dp).roundToPx() }
    if (containerHeightPx > 0 && containerHeightPx - hingeBottomPx < minRailPx) {
        return defaultTopPx
    }
    return maxOf(defaultTopPx, hingeBottomPx)
}

internal fun resolveSnackbarBottomOffsetPx(
    barHeightPx: Int,
    imeBottomPx: Int,
    gapPx: Int,
): Int = maxOf(imeBottomPx.coerceAtLeast(0), barHeightPx.coerceAtLeast(0)) + gapPx.coerceAtLeast(0)

internal fun resolveFallbackBottomBarHeight(
    hasNavItems: Boolean,
    navKind: OrangeResolvedNavKind,
    isFoldInner: Boolean,
): Dp = when {
    !hasNavItems -> 0.dp
    navKind == OrangeResolvedNavKind.ClassicBottomBar -> 56.dp + OrangeSpacing.HairlineDivider
    else -> OrangeSpacing.FloatingBarHeight + floatingBottomBarVerticalPad(isFoldInner) * 2
}

/**
 * 延迟读取 [WindowInsets] 的内边距实现，避免系统栏/键盘动画帧触发整个脚手架重组。
 */
@Stable
private class DeferredScaffoldPaddingValues(
    private val density: Density,
    private val navInsets: WindowInsets,
    private val sideEdgeInsets: WindowInsets? = null,
    private val topDp: Dp = 0.dp,
    private val startDp: Dp = 0.dp,
    private val endDp: Dp = 0.dp,
    private val extraBottomDp: Dp = 0.dp,
    private val measuredBottomPx: (() -> Int)? = null,
    private val includeSideStartInset: Boolean = false,
    private val includeSideEndInset: Boolean = false,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val base = if (isRtl) endDp else startDp
        val needInset = if (isRtl) includeSideEndInset else includeSideStartInset
        val inset = if (needInset && sideEdgeInsets != null) {
            with(density) { sideEdgeInsets.getLeft(this, layoutDirection).toDp() }
        } else {
            0.dp
        }
        return base + inset
    }

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val base = if (isRtl) startDp else endDp
        val needInset = if (isRtl) includeSideStartInset else includeSideEndInset
        val inset = if (needInset && sideEdgeInsets != null) {
            with(density) { sideEdgeInsets.getRight(this, layoutDirection).toDp() }
        } else {
            0.dp
        }
        return base + inset
    }

    override fun calculateTopPadding(): Dp = topDp

    override fun calculateBottomPadding(): Dp {
        val measuredPx = measuredBottomPx?.invoke() ?: 0
        return if (measuredPx > 0) {
            with(density) { measuredPx.toDp() }
        } else {
            extraBottomDp + with(density) { navInsets.getBottom(this).toDp() }
        }
    }
}

/**
 * Orange UI 三形态自适应脚手架（直板手机 · 折叠屏 · 平板横屏），支持 Duo 悬浮胶囊与 OriginOS 7 原版贴边双风格：
 * - 平板横屏（`>= 900dp`）：左侧常驻 `224.dp` 宽侧栏；
 * - 折叠屏展开（`600–899dp`）：支持 Duo 右侧竖向胶囊，或原版左侧全高 `80.dp` 窄侧栏；
 * - 直板手机 / 外屏（`< 600dp`）：支持 Duo 底部悬浮玻璃胶囊 + 热区，或原版通栏贴底导航栏。
 */
@OptIn(ExperimentalComposeUiApi::class)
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
    hideCompactBottomBar: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrangeTheme.colors
    val windowInfo = OrangeTheme.windowInfo
    val density = LocalDensity.current
    val navInsets = WindowInsets.navigationBars
    val statusInsets = WindowInsets.statusBars
    val imeInsets = WindowInsets.ime
    val cutoutInsets = WindowInsets.displayCutout
    val railEdgeInsets = remember(cutoutInsets, navInsets) { cutoutInsets.union(navInsets) }
    val railNavInsets = remember(navInsets) {
        navInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    }

    val navKind = resolveNavKind(
        mode = navLayoutMode,
        style = navStyle,
        useRail = windowInfo.useNavigationRail,
        usePermanentSidebar = windowInfo.usePermanentSidebar,
    )
    val isBottomBarKind = navKind == OrangeResolvedNavKind.ClassicBottomBar ||
        navKind == OrangeResolvedNavKind.FloatingBottomBar
    val showBottomBar = isBottomBarKind && navItems.isNotEmpty() && !hideCompactBottomBar
    val expandedBottomBarHeightPxState = remember(navKind, showBottomBar) { mutableIntStateOf(0) }
    val currentBottomBarHeightPxState = remember(navKind, showBottomBar) { mutableIntStateOf(0) }
    val fallbackBarHeight = resolveFallbackBottomBarHeight(
        hasNavItems = showBottomBar,
        navKind = navKind,
        isFoldInner = windowInfo.isFoldInner,
    )
    val railMinimizeRequests = remember { OrangeRailMinimizeRequestHost() }
    var userExpandedOverPane by remember { mutableStateOf(false) }
    val hasPaneMinimizeRequest = railMinimizeRequests.hasRequests
    LaunchedEffect(hasPaneMinimizeRequest) {
        if (!hasPaneMinimizeRequest) {
            userExpandedOverPane = false
        }
    }
    val autoMinimizedByPane = navKind == OrangeResolvedNavKind.FloatingSideRail &&
        hasPaneMinimizeRequest &&
        !userExpandedOverPane
    val effectiveMinimized = railMinimized ||
        (navScrollBehavior?.isMinimized == true) ||
        autoMinimizedByPane
    val expandHandler: (() -> Unit)? = remember(navScrollBehavior, onRailExpandRequest, autoMinimizedByPane) {
        if (navScrollBehavior != null || onRailExpandRequest != null || autoMinimizedByPane) {
            {
                if (autoMinimizedByPane) {
                    userExpandedOverPane = true
                }
                navScrollBehavior?.expand()
                onRailExpandRequest?.invoke()
            }
        } else {
            null
        }
    }
    val effectiveCompactRail = compactRail || windowInfo.adaptiveSpec.useCompactNavRail
    val railReserve = if (navKind == OrangeResolvedNavKind.FloatingSideRail) {
        resolveFloatingRailReserve(
            hasNavItems = navItems.isNotEmpty(),
            hasHotCornerAction = hotCornerAction != null,
            railMinimized = railMinimized,
            hasScrollBehavior = navScrollBehavior != null,
            compactRail = effectiveCompactRail,
            autoMinimizedByPane = autoMinimizedByPane,
        )
    } else {
        0.dp
    }
    val railStartPad = if (railSide == OrangeRailSide.Start) railReserve else 0.dp
    val railEndPad = if (railSide == OrangeRailSide.End) railReserve else 0.dp
    val scrollModifier = if (navScrollBehavior != null) {
        Modifier.nestedScroll(navScrollBehavior.nestedScrollConnection)
    } else {
        Modifier
    }

    // 使用 movableContentOf 保活跨折叠/展开/切换导航形态时的页面内部状态
    val latestContent by rememberUpdatedState(content)
    val movableContent = remember {
        movableContentOf<PaddingValues> { padding ->
            latestContent(padding)
        }
    }

    LaunchedEffect(selectedIndex, navScrollBehavior) {
        navScrollBehavior?.expand()
    }

    CompositionLocalProvider(
        LocalOrangeOverlayHost provides overlayHostState,
        LocalOrangeNavScrollBehavior provides navScrollBehavior,
        LocalOrangeScaffoldRailMinimizeRequests provides railMinimizeRequests,
    ) {
        val hasActiveOverlays = overlayHostState.hasActiveOverlays
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.pageBackground),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusProperties {
                        if (hasActiveOverlays) {
                            canFocus = false
                            enter = { FocusRequester.Cancel }
                        }
                    }
                    .then(if (hasActiveOverlays) Modifier.clearAndSetSemantics {} else Modifier),
            ) {
                when (navKind) {
                OrangeResolvedNavKind.PermanentSidebar -> {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        Row(modifier = Modifier.fillMaxSize().background(colors.pageBackground)) {
                            OrangePermanentSidebar(
                                items = navItems,
                                selectedIndex = selectedIndex,
                                onSelect = onSelect,
                                width = DefaultPermanentSidebarWidth,
                                header = sidebarHeader,
                                footer = sidebarFooter,
                            )
                            OrangeSidebarContentHost(
                                backdropState = backdropState,
                                topBar = topBar,
                                navInsets = navInsets,
                                pageBackground = colors.pageBackground,
                                modifier = scrollModifier,
                                floatingAction = hotCornerAction,
                                content = movableContent,
                            )
                        }
                    }
                }
                OrangeResolvedNavKind.ClassicSideRail -> {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        Row(modifier = Modifier.fillMaxSize().background(colors.pageBackground)) {
                            OrangeClassicNavigationRail(
                                items = navItems,
                                selectedIndex = selectedIndex,
                                onSelect = onSelect,
                                width = DefaultClassicRailWidth,
                                footer = hotCornerAction,
                                backdropState = if (useClassicGlass) backdropState else null,
                                useGlass = useClassicGlass,
                            )
                            OrangeSidebarContentHost(
                                backdropState = backdropState,
                                topBar = topBar,
                                navInsets = navInsets,
                                pageBackground = colors.pageBackground,
                                modifier = scrollModifier,
                                content = movableContent,
                            )
                        }
                    }
                }
                OrangeResolvedNavKind.FloatingSideRail -> {
                    val railVerticalGap = if (windowInfo.isCompactHeight) 8.dp else 10.dp
                    val railBottomPad = if (windowInfo.isCompactHeight) 10.dp else 14.dp
                    val containerWindowTopPx = remember { mutableFloatStateOf(0f) }

                    OrangeNavContentLayout(topBar, backdropState, scrollModifier) { topPadding, topBarHeightPx ->
                        val contentPadding = remember(
                            density,
                            navInsets,
                            railEdgeInsets,
                            topPadding,
                            railStartPad,
                            railEndPad,
                            railSide,
                        ) {
                            DeferredScaffoldPaddingValues(
                                density = density,
                                navInsets = navInsets,
                                sideEdgeInsets = railEdgeInsets,
                                topDp = topPadding,
                                startDp = railStartPad,
                                endDp = railEndPad,
                                includeSideStartInset = railSide == OrangeRailSide.Start,
                                includeSideEndInset = railSide == OrangeRailSide.End,
                            )
                        }
                        OrangeGlassSourceBox(
                            state = backdropState,
                            modifier = Modifier.fillMaxSize().background(colors.pageBackground),
                        ) {
                            movableContent(contentPadding)
                        }
                        BottomSystemBarScrim(navInsets, colors.pageBackground)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .onGloballyPositioned { coords ->
                                    val y = coords.positionInWindow().y
                                    if (abs(containerWindowTopPx.floatValue - y) > 0.5f) {
                                        containerWindowTopPx.floatValue = y
                                    }
                                }
                                .displayCutoutPadding()
                                .layout { measurable, constraints ->
                                    val defaultTopPx = maxOf(topBarHeightPx(), statusInsets.getTop(this))
                                    val isTabletopHorizontal = windowInfo.posture == OrangeFoldPosture.TABLETOP &&
                                        windowInfo.hinge.isSeparating &&
                                        windowInfo.hinge.orientation == OrangeHingeOrientation.HORIZONTAL
                                    val containerTopDp = if (isTabletopHorizontal) {
                                        containerWindowTopPx.floatValue.toDp()
                                    } else {
                                        0.dp
                                    }
                                    val minTopPx = resolveTabletopRailTopBoundPx(
                                        posture = windowInfo.posture,
                                        hinge = windowInfo.hinge,
                                        containerTopDp = containerTopDp,
                                        containerHeightPx = if (constraints.hasBoundedHeight) constraints.maxHeight else 0,
                                        defaultTopPx = defaultTopPx,
                                        density = this,
                                    )
                                    val maxH = if (constraints.hasBoundedHeight) {
                                        (constraints.maxHeight - minTopPx).coerceAtLeast(0)
                                    } else {
                                        constraints.maxHeight
                                    }
                                    val placeable = measurable.measure(
                                        constraints.copy(minHeight = 0, maxHeight = maxH),
                                    )
                                    layout(constraints.maxWidth, constraints.maxHeight) {
                                        placeable.placeRelative(0, minTopPx)
                                    }
                                }
                                .windowInsetsPadding(railNavInsets)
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
                                    modifier = Modifier.weight(1f, fill = false),
                                    backdropState = backdropState,
                                    side = railSide,
                                    compactIconOnly = effectiveCompactRail,
                                    minimized = effectiveMinimized,
                                    onExpandRequest = expandHandler,
                                )
                                hotCornerAction?.invoke()
                            }
                        }
                    }
                }
                OrangeResolvedNavKind.ClassicBottomBar, OrangeResolvedNavKind.FloatingBottomBar -> {
                    val floating = navKind == OrangeResolvedNavKind.FloatingBottomBar
                    OrangeNavContentLayout(topBar, backdropState, scrollModifier) { topPadding, _ ->
                        val contentPadding = remember(
                            density,
                            navInsets,
                            topPadding,
                            fallbackBarHeight,
                            expandedBottomBarHeightPxState,
                        ) {
                            DeferredScaffoldPaddingValues(
                                density = density,
                                navInsets = navInsets,
                                topDp = topPadding,
                                extraBottomDp = fallbackBarHeight,
                                measuredBottomPx = { expandedBottomBarHeightPxState.intValue },
                            )
                        }
                        OrangeGlassSourceBox(
                            state = backdropState,
                            modifier = Modifier.fillMaxSize().background(colors.pageBackground),
                        ) {
                            movableContent(contentPadding)
                        }
                        if (floating && showBottomBar && !effectiveMinimized) {
                            FloatingBottomBarScrim(
                                navInsets = navInsets,
                                pageBackground = colors.pageBackground,
                                barHeightPx = {
                                    val measured = expandedBottomBarHeightPxState.intValue
                                    if (measured > 0) measured else 0
                                },
                                fallbackBarHeight = fallbackBarHeight,
                            )
                        } else if (floating && showBottomBar && effectiveMinimized) {
                            BottomSystemBarScrim(navInsets, colors.pageBackground)
                        }
                        if (!floating && showBottomBar && hotCornerAction != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .windowInsetsPadding(cutoutInsets.only(WindowInsetsSides.End))
                                    .layout { measurable, constraints ->
                                        val measured = expandedBottomBarHeightPxState.intValue
                                        val barPx = if (measured > 0) {
                                            measured
                                        } else {
                                            fallbackBarHeight.roundToPx() + navInsets.getBottom(this)
                                        }
                                        val gapPx = 12.dp.roundToPx()
                                        val endPx = 16.dp.roundToPx()
                                        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                                        layout(placeable.width + endPx, placeable.height + barPx + gapPx) {
                                            placeable.placeRelative(0, 0)
                                        }
                                    },
                            ) {
                                hotCornerAction()
                            }
                        } else if (floating && !showBottomBar && !hideCompactBottomBar && hotCornerAction != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .windowInsetsPadding(cutoutInsets.only(WindowInsetsSides.End))
                                    .navigationBarsPadding()
                                    .padding(end = 16.dp, bottom = 14.dp),
                            ) {
                                hotCornerAction()
                            }
                        }
                        if (showBottomBar) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .onSizeChanged {
                                        currentBottomBarHeightPxState.intValue = it.height
                                        if (!floating || !effectiveMinimized) {
                                            expandedBottomBarHeightPxState.intValue = it.height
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
                        }
                    }
                }
            }
            }
            CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                OrangeOverlayHost(state = overlayHostState)

                // Keep a single modifier node with zero windowInsetsPadding chain switching to avoid
                // Compose 1.7.8 InsetsPaddingModifier ModifierLocal snapshot feedback loops on Fold6.
                val snackbarModifier = Modifier
                    .align(Alignment.BottomCenter)
                    .layout { measurable, constraints ->
                        val navBottomPx = navInsets.getBottom(this)
                        val imeBottomPx = imeInsets.getBottom(this)
                        val isRtl = layoutDirection == LayoutDirection.Rtl
                        val navStartPx = if (isRtl) {
                            navInsets.getRight(this, layoutDirection)
                        } else {
                            navInsets.getLeft(this, layoutDirection)
                        }
                        val navEndPx = if (isRtl) {
                            navInsets.getLeft(this, layoutDirection)
                        } else {
                            navInsets.getRight(this, layoutDirection)
                        }
                        val cutoutStartPx = if (isRtl) {
                            cutoutInsets.getRight(this, layoutDirection)
                        } else {
                            cutoutInsets.getLeft(this, layoutDirection)
                        }
                        val cutoutEndPx = if (isRtl) {
                            cutoutInsets.getLeft(this, layoutDirection)
                        } else {
                            cutoutInsets.getRight(this, layoutDirection)
                        }
                        val extraStartNavPx = (navStartPx - cutoutStartPx).coerceAtLeast(0)
                        val extraEndNavPx = (navEndPx - cutoutEndPx).coerceAtLeast(0)

                        val startPx: Int
                        val endPx: Int
                        val bottomOffsetPx: Int
                        when {
                            hasActiveOverlays -> {
                                startPx = extraStartNavPx
                                endPx = extraEndNavPx
                                bottomOffsetPx = maxOf(navBottomPx, imeBottomPx) + 16.dp.roundToPx()
                            }
                            navKind == OrangeResolvedNavKind.PermanentSidebar -> {
                                startPx = DefaultPermanentSidebarWidth.roundToPx()
                                endPx = if (hotCornerAction != null) 84.dp.roundToPx() else 0
                                bottomOffsetPx = maxOf(navBottomPx, imeBottomPx) + 16.dp.roundToPx()
                            }
                            navKind == OrangeResolvedNavKind.ClassicSideRail -> {
                                startPx = DefaultClassicRailWidth.roundToPx()
                                endPx = 0
                                bottomOffsetPx = maxOf(navBottomPx, imeBottomPx) + 16.dp.roundToPx()
                            }
                            navKind == OrangeResolvedNavKind.FloatingSideRail -> {
                                startPx = railStartPad.roundToPx() +
                                    if (railSide == OrangeRailSide.Start) extraStartNavPx else 0
                                endPx = railEndPad.roundToPx() +
                                    if (railSide == OrangeRailSide.End) extraEndNavPx else 0
                                bottomOffsetPx = maxOf(navBottomPx, imeBottomPx) + 16.dp.roundToPx()
                            }
                            else -> {
                                val floating = navKind == OrangeResolvedNavKind.FloatingBottomBar
                                val measuredCurrent = currentBottomBarHeightPxState.intValue
                                val measuredExpanded = expandedBottomBarHeightPxState.intValue
                                val barPx = when {
                                    floating && effectiveMinimized && measuredCurrent > 0 -> measuredCurrent
                                    floating && effectiveMinimized && navItems.isNotEmpty() ->
                                        (OrangeSpacing.FloatingBarHeight + floatingBottomBarVerticalPad(windowInfo.isFoldInner) * 2).roundToPx() +
                                            navBottomPx
                                    measuredCurrent > 0 -> measuredCurrent
                                    measuredExpanded > 0 -> measuredExpanded
                                    else -> fallbackBarHeight.roundToPx() + navBottomPx
                                }
                                startPx = 0
                                endPx = 0
                                bottomOffsetPx = resolveSnackbarBottomOffsetPx(
                                    barHeightPx = barPx,
                                    imeBottomPx = imeBottomPx,
                                    gapPx = 8.dp.roundToPx(),
                                )
                            }
                        }
                        val maxW = if (constraints.hasBoundedWidth) {
                            (constraints.maxWidth - startPx - endPx).coerceAtLeast(0)
                        } else {
                            constraints.maxWidth
                        }
                        val maxH = if (constraints.hasBoundedHeight) {
                            (constraints.maxHeight - bottomOffsetPx).coerceAtLeast(0)
                        } else {
                            constraints.maxHeight
                        }
                        val placeable = measurable.measure(
                            constraints.copy(minWidth = 0, maxWidth = maxW, minHeight = 0, maxHeight = maxH),
                        )
                        layout(placeable.width + startPx + endPx, placeable.height + bottomOffsetPx) {
                            placeable.placeRelative(startPx, 0)
                        }
                    }
                OrangeSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = snackbarModifier,
                )
            }
        }
    }
}

@Composable
private fun RowScope.OrangeSidebarContentHost(
    backdropState: OrangeGlassBackdropState,
    topBar: (@Composable () -> Unit)?,
    navInsets: WindowInsets,
    pageBackground: Color,
    modifier: Modifier = Modifier,
    floatingAction: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    OrangeNavContentLayout(topBar, backdropState, Modifier.weight(1f).then(modifier)) { topPadding, _ ->
        val fabBottomClearance = if (floatingAction != null) 76.dp else 0.dp
        val contentPadding = remember(density, navInsets, topPadding, fabBottomClearance) {
            DeferredScaffoldPaddingValues(
                density = density,
                navInsets = navInsets,
                topDp = topPadding,
                extraBottomDp = fabBottomClearance,
            )
        }
        OrangeGlassSourceBox(
            state = backdropState,
            modifier = Modifier.fillMaxSize().background(pageBackground),
        ) {
            content(contentPadding)
        }
        BottomSystemBarScrim(navInsets, pageBackground)
        if (floatingAction != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.End))
                    .padding(end = 20.dp, bottom = 20.dp),
            ) {
                floatingAction()
            }
        }
    }
}

@Composable
private fun OrangeNavContentLayout(
    topBar: (@Composable () -> Unit)?,
    backdropState: OrangeGlassBackdropState,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(topPadding: Dp, topBarHeightPx: () -> Int) -> Unit,
) {
    SubcomposeLayout(modifier.fillMaxSize()) { constraints ->
        val header = topBar?.let {
            subcompose("topBar") {
                CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                    Box(Modifier.fillMaxWidth()) { it() }
                }
            }.single().measure(constraints.copy(minHeight = 0))
        }
        val headerHeightPx = header?.height ?: 0
        val topPadding = headerHeightPx.toDp()
        val bodyConstraints = if (constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            Constraints.fixed(constraints.maxWidth, constraints.maxHeight)
        } else {
            constraints
        }
        val body = subcompose("body") {
            CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                Box { content(topPadding) { headerHeightPx } }
            }
        }.single().measure(bodyConstraints)
        layout(body.width, body.height) {
            body.placeRelative(0, 0)
            header?.placeRelative(0, 0)
        }
    }
}

@Composable
private fun BoxScope.FloatingBottomBarScrim(
    navInsets: WindowInsets,
    pageBackground: Color,
    barHeightPx: () -> Int,
    fallbackBarHeight: Dp,
) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val navBottomPx = navInsets.getBottom(this)
                    val totalBarPx = barHeightPx().let { measured ->
                        if (measured > 0) measured else fallbackBarHeight.roundToPx() + navBottomPx
                    }
                    val fadePx = (totalBarPx - navBottomPx + 14.dp.roundToPx()).coerceAtLeast(0)
                    val placeable = measurable.measure(
                        constraints.copy(minHeight = fadePx, maxHeight = fadePx),
                    )
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.42f to pageBackground.copy(alpha = 0.72f),
                        0.85f to pageBackground.copy(alpha = 0.96f),
                        1.0f to pageBackground,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val navBottomPx = navInsets.getBottom(this).coerceAtLeast(0)
                    val placeable = measurable.measure(
                        constraints.copy(minHeight = navBottomPx, maxHeight = navBottomPx),
                    )
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .background(pageBackground),
        )
    }
}

@Composable
private fun BoxScope.BottomSystemBarScrim(
    navInsets: WindowInsets,
    pageBackground: Color,
) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val bottomPx = navInsets.getBottom(this)
                    val h = if (bottomPx <= 0) 0 else 24.dp.roundToPx()
                    val placeable = measurable.measure(
                        constraints.copy(minHeight = h, maxHeight = h),
                    )
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to pageBackground.copy(alpha = 0.72f),
                        0.85f to pageBackground.copy(alpha = 0.96f),
                        1.0f to pageBackground,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val bottomPx = navInsets.getBottom(this).coerceAtLeast(0)
                    val placeable = measurable.measure(
                        constraints.copy(minHeight = bottomPx, maxHeight = bottomPx),
                    )
                    layout(placeable.width, placeable.height) {
                        placeable.placeRelative(0, 0)
                    }
                }
                .background(pageBackground),
        )
    }
}

/** Retains the original positional call and JVM signature. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@OptIn(ExperimentalComposeUiApi::class)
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
