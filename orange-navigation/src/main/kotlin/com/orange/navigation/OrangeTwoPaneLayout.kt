package com.orange.navigation

import android.view.PointerIcon as AndroidPointerIcon
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.LocalOrangeSuppressStatusBarsPadding
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.theme.LocalOrangePaneWidthDp
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeVerticalDivider
import kotlin.math.abs
import kotlin.math.roundToInt

enum class OrangeTwoPaneStrategy {
    Auto,
    ForceSinglePane,
}

enum class OrangeTabletopMode {
    Ignore,
    DetailTop,
    MasterTop,
}

val LocalOrangeTwoPaneCanSplit = compositionLocalOf<Boolean?> { null }

/**
 * [OrangeTwoPaneLayout] 状态：管理主从分栏比例 [splitFraction]、详情聚焦全屏态 [isDetailExpanded] 与是否经用户手动拖拽调节 [userResized]。
 */
@Stable
class OrangeTwoPaneState(
    initialSplitFraction: Float = 0.4f,
    initialDetailExpanded: Boolean = false,
    initialUserResized: Boolean = false,
) {
    private val defaultSplitFraction: Float = if (initialSplitFraction.isFinite()) {
        initialSplitFraction.coerceIn(0.15f, 0.8f)
    } else {
        0.4f
    }

    var splitFraction: Float by mutableFloatStateOf(defaultSplitFraction)
        private set

    var isDetailExpanded: Boolean by mutableStateOf(initialDetailExpanded)
        private set

    var userResized: Boolean by mutableStateOf(initialUserResized)
        internal set

    fun expandDetail() {
        isDetailExpanded = true
    }

    fun restoreSplit() {
        isDetailExpanded = false
    }

    fun toggleDetailExpanded() {
        isDetailExpanded = !isDetailExpanded
    }

    fun updateSplitFraction(
        fraction: Float,
        minFraction: Float = 0.28f,
        maxFraction: Float = 0.55f,
    ) {
        if (!fraction.isFinite()) return
        val safeMin = if (minFraction.isFinite()) minFraction.coerceIn(0.1f, 0.9f) else 0.28f
        val safeMax = if (maxFraction.isFinite()) maxFraction.coerceIn(safeMin, 0.9f) else maxOf(safeMin, 0.55f)
        splitFraction = fraction.coerceIn(safeMin, safeMax)
    }

    fun resetSplitFraction() {
        splitFraction = defaultSplitFraction
        userResized = false
    }

    companion object {
        val Saver: Saver<OrangeTwoPaneState, Any> = listSaver(
            save = { listOf(it.splitFraction, it.isDetailExpanded, it.defaultSplitFraction, it.userResized) },
            restore = { saved ->
                val rawSplit = (saved.getOrNull(0) as? Number)?.toFloat() ?: 0.4f
                val expanded = saved.getOrNull(1) as? Boolean ?: false
                val rawDefault = (saved.getOrNull(2) as? Number)?.toFloat() ?: rawSplit
                val resized = saved.getOrNull(3) as? Boolean ?: false
                OrangeTwoPaneState(
                    initialSplitFraction = rawDefault,
                    initialDetailExpanded = expanded,
                    initialUserResized = resized,
                ).apply {
                    if (rawSplit.isFinite()) {
                        splitFraction = rawSplit.coerceIn(0.1f, 0.9f)
                    }
                }
            },
        )
    }
}

@Composable
fun rememberOrangeTwoPaneState(
    initialSplitFraction: Float = 0.4f,
    initialDetailExpanded: Boolean = false,
    initialUserResized: Boolean = false,
): OrangeTwoPaneState = rememberSaveable(saver = OrangeTwoPaneState.Saver) {
    OrangeTwoPaneState(
        initialSplitFraction = initialSplitFraction,
        initialDetailExpanded = initialDetailExpanded,
        initialUserResized = initialUserResized,
    )
}

/**
 * 在容器宽度从可分栏降为紧凑单栏时清除 [isDetailExpanded]，避免再次展开时仍停留在单栏全屏详情态。
 */
internal fun normalizeDetailExpandedForWidth(
    isDetailExpanded: Boolean,
    canSplit: Boolean,
): Boolean = isDetailExpanded && canSplit

private fun isPaneFocusToggleEvent(event: KeyEvent): Boolean =
    event.type == KeyEventType.KeyDown &&
        event.nativeKeyEvent.repeatCount == 0 &&
        event.key == Key.Backslash &&
        (event.isAltPressed || event.isCtrlPressed) &&
        !event.isShiftPressed &&
        !event.isMetaPressed

internal fun resolvePaneFocusToggleVisible(
    containerCanSplit: Boolean?,
    windowCanFitTwoPane: Boolean,
    isDetailExpanded: Boolean,
    showWhenCompact: Boolean,
): Boolean = showWhenCompact || (containerCanSplit ?: windowCanFitTwoPane) || isDetailExpanded

/**
 * 配套 [OrangeTwoPaneLayout] 的详情聚焦全屏 / 恢复双栏切换按钮。
 * 在 [OrangeTwoPaneLayout] 内自动依据容器真实 `canSplit` 显隐，避免窄容器出现无效切换钮；独立使用时回退至 `windowInfo.canFitTwoPane()`。
 */
@Composable
fun OrangePaneFocusToggleButton(
    state: OrangeTwoPaneState,
    modifier: Modifier = Modifier,
    showWhenCompact: Boolean = false,
) {
    val windowInfo = OrangeTheme.windowInfo
    val containerCanSplit = LocalOrangeTwoPaneCanSplit.current
    if (!resolvePaneFocusToggleVisible(
            containerCanSplit = containerCanSplit,
            windowCanFitTwoPane = windowInfo.canFitTwoPane(),
            isDetailExpanded = state.isDetailExpanded,
            showWhenCompact = showWhenCompact,
        )
    ) {
        return
    }
    val strings = OrangeTheme.strings
    OrangeButton(
        text = if (state.isDetailExpanded) strings.restoreSplit else strings.focusDetail,
        onClick = { state.toggleDetailExpanded() },
        modifier = modifier,
        style = OrangeButtonStyle.Ghost,
        minHeight = 36.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        contentColor = OrangeTheme.colors.actionLink,
    )
}

internal fun resolveShouldUseHorizontalTwoPane(
    localWidth: Dp,
    verticalGap: Dp,
    minMasterWidth: Dp,
    minDetailWidth: Dp,
    hingeAlignedMasterWidth: Dp?,
    strategy: OrangeTwoPaneStrategy,
    isDetailExpanded: Boolean,
    useContainerWidth: Boolean,
    windowAllowsHorizontalTwoPane: Boolean,
): Boolean {
    if (strategy == OrangeTwoPaneStrategy.ForceSinglePane || isDetailExpanded) return false
    if (!useContainerWidth && !windowAllowsHorizontalTwoPane) return false
    val safeGap = verticalGap.coerceAtLeast(0.dp)
    val safeMinMaster = minMasterWidth.coerceAtLeast(0.dp)
    val safeMinDetail = minDetailWidth.coerceAtLeast(0.dp)
    if (hingeAlignedMasterWidth != null) {
        val hingeMinMaster = safeMinMaster.coerceAtMost(240.dp)
        val hingeMinDetail = safeMinDetail.coerceAtMost(260.dp)
        val detailWidth = localWidth - hingeAlignedMasterWidth - safeGap
        return hingeAlignedMasterWidth >= hingeMinMaster && detailWidth >= hingeMinDetail
    }
    return localWidth >= safeMinMaster + safeMinDetail + safeGap
}

internal fun resolveExpandedMasterWidth(
    availableWidth: Dp,
    leftWeight: Float,
    maxMasterWidth: Dp,
    useExpandedCap: Boolean,
    hasVerticalHinge: Boolean,
): Dp? {
    if (!useExpandedCap || hasVerticalHinge || availableWidth <= 0.dp) return null
    val proportional = availableWidth * leftWeight.coerceIn(0.2f, 0.55f)
    return proportional.coerceAtMost(maxMasterWidth)
}

/**
 * 计算垂直物理铰链在当前容器坐标系下对应的主栏宽度（从 `Start` 边量起，自动适配 RTL 镜像）。
 * 若容器过窄或铰链未落在安全区间内，则返回 `null` 以便回退为常规比例或单栏布局。
 */
internal fun resolveHorizontalHingeMasterWidth(
    localWidth: Dp,
    containerLeftDp: Dp,
    hingeBoundsLeftDp: Dp,
    hingeWidthDp: Dp,
    isRtl: Boolean,
    minPaneWidth: Dp = 120.dp,
    minContainerWidth: Dp = 360.dp,
): Dp? {
    if (localWidth < minContainerWidth) return null
    val safeHingeWidth = hingeWidthDp.coerceAtLeast(0.dp)
    val startOffset = if (isRtl) {
        (containerLeftDp + localWidth) - (hingeBoundsLeftDp + safeHingeWidth)
    } else {
        hingeBoundsLeftDp - containerLeftDp
    }
    val remaining = localWidth - startOffset - safeHingeWidth
    return if (startOffset >= minPaneWidth && remaining >= minPaneWidth) startOffset else null
}

/**
 * 计算水平物理铰链（`TABLETOP` 半折叠悬停态）在当前容器坐标系下的上屏详情高度。
 * 若容器过矮或铰链不在安全区间内，返回 `null` 以便回退为均分或单栏。
 */
internal fun resolveTabletopDetailHeight(
    localHeight: Dp,
    containerTopDp: Dp,
    hingeBoundsTopDp: Dp,
    hingeGap: Dp,
    minPaneHeight: Dp = 120.dp,
    minContainerHeight: Dp = 360.dp,
): Dp? {
    if (localHeight < minContainerHeight) return null
    val detailHeight = hingeBoundsTopDp - containerTopDp
    val bottomHeight = localHeight - detailHeight - hingeGap.coerceAtLeast(0.dp)
    return if (detailHeight >= minPaneHeight && bottomHeight >= minPaneHeight) detailHeight else null
}

/**
 * OriginOS 7 折叠屏与平板主从双栏分屏骨架：
 * - 半折叠悬停态（`TABLETOP` / 水平铰链分离）：默认 [OrangeTabletopMode.Ignore] 不主动翻转；按需 opt-in `DetailTop` / `MasterTop` 后按 `hinge.boundsTopDp` 上下避让物理铰链；
 * - 有垂直分离铰链（`BOOK` 态）：优先按真实物理铰链坐标（兼容 RTL 镜像）对齐左右栏，并校验两侧最小内容宽度；
 * - 宽屏平板（`>= 900dp` 无垂直铰链）：默认按 [maxMasterWidth]（`360.dp`）封顶主栏，开启 [resizable] 时支持拖拽调节与双击重置；
 * - 折叠屏展开态（按 [minMasterWidth] + [minDetailWidth] + 间隙动态判断）：按 [state.splitFraction]（默认 `40% / 60%`）左右分栏；
 * - 外屏/紧凑容器或 [OrangeTwoPaneState.isDetailExpanded] 聚焦态：单栏切换主栏或详情栏，经 `movableContentOf` 与 `SaveableStateHolder` 保活状态。
 */
@Composable
fun OrangeTwoPaneLayout(
    showDetailOnCompact: Boolean,
    masterPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    maxMasterWidth: Dp = 360.dp,
    useContainerWidth: Boolean = true,
    onCompactBack: (() -> Unit)? = null,
    state: OrangeTwoPaneState = rememberOrangeTwoPaneState(),
    strategy: OrangeTwoPaneStrategy = OrangeTwoPaneStrategy.Auto,
    tabletopMode: OrangeTabletopMode = OrangeTabletopMode.Ignore,
    minMasterWidth: Dp = 280.dp,
    minDetailWidth: Dp = 360.dp,
    resizable: Boolean = false,
    minSplitFraction: Float = 0.28f,
    maxSplitFraction: Float = 0.55f,
) {
    val windowInfo = OrangeTheme.windowInfo
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val stateHolder = rememberSaveableStateHolder()
    var containerWindowLeftPx by remember { mutableFloatStateOf(0f) }
    var containerWindowTopPx by remember { mutableFloatStateOf(0f) }
    var containerPositioned by remember { mutableStateOf(false) }

    val latestMasterPane by rememberUpdatedState(masterPane)
    val latestDetailPane by rememberUpdatedState(detailPane)
    val movableMaster = remember(stateHolder) {
        movableContentOf {
            stateHolder.SaveableStateProvider("master") { latestMasterPane() }
        }
    }
    val movableDetail = remember(stateHolder) {
        movableContentOf {
            stateHolder.SaveableStateProvider("detail") { latestDetailPane() }
        }
    }

    val safeMinSplit = if (minSplitFraction.isFinite()) minSplitFraction.coerceIn(0.15f, 0.7f) else 0.28f
    val safeMaxSplit = if (maxSplitFraction.isFinite()) maxSplitFraction.coerceIn(safeMinSplit, 0.8f) else maxOf(safeMinSplit, 0.55f)
    val effectiveSplit = state.splitFraction.coerceIn(safeMinSplit, safeMaxSplit)

    val rawIsTabletop = tabletopMode != OrangeTabletopMode.Ignore && (
        windowInfo.posture == OrangeFoldPosture.TABLETOP ||
            (windowInfo.hinge.isSeparating && windowInfo.hinge.orientation == OrangeHingeOrientation.HORIZONTAL)
        )
    val hasVerticalHinge = windowInfo.hinge.isSeparating &&
        windowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                val pos = coords.positionInWindow()
                containerWindowLeftPx = pos.x
                containerWindowTopPx = pos.y
                if (!containerPositioned) containerPositioned = true
            },
    ) {
        val localWidth = maxWidth
        val localHeight = maxHeight
        val isTabletop = rawIsTabletop && (!useContainerWidth || localHeight >= 360.dp)
        val verticalGap = if (hasVerticalHinge) {
            windowInfo.hinge.hingeWidthDp.coerceAtLeast(OrangeSpacing.HairlineDivider)
        } else {
            OrangeSpacing.HairlineDivider
        }
        val hingeAlignedMasterWidth: Dp? = if (hasVerticalHinge && containerPositioned) {
            val containerLeftDp = with(density) { containerWindowLeftPx.toDp() }
            resolveHorizontalHingeMasterWidth(
                localWidth = localWidth,
                containerLeftDp = containerLeftDp,
                hingeBoundsLeftDp = windowInfo.hinge.boundsLeftDp,
                hingeWidthDp = verticalGap,
                isRtl = isRtl,
            )
        } else {
            null
        }
        val naturalCanSplit = resolveShouldUseHorizontalTwoPane(
            localWidth = localWidth,
            verticalGap = verticalGap,
            minMasterWidth = minMasterWidth,
            minDetailWidth = minDetailWidth,
            hingeAlignedMasterWidth = hingeAlignedMasterWidth,
            strategy = strategy,
            isDetailExpanded = false,
            useContainerWidth = useContainerWidth,
            windowAllowsHorizontalTwoPane = windowInfo.useHorizontalTwoPane,
        )
        val useHorizontalTwoPane = resolveShouldUseHorizontalTwoPane(
            localWidth = localWidth,
            verticalGap = verticalGap,
            minMasterWidth = minMasterWidth,
            minDetailWidth = minDetailWidth,
            hingeAlignedMasterWidth = hingeAlignedMasterWidth,
            strategy = strategy,
            isDetailExpanded = state.isDetailExpanded,
            useContainerWidth = useContainerWidth,
            windowAllowsHorizontalTwoPane = windowInfo.useHorizontalTwoPane,
        )
        val hasPositiveWidth = localWidth > 0.dp
        LaunchedEffect(state, naturalCanSplit, containerPositioned, hasPositiveWidth) {
            if (containerPositioned && hasPositiveWidth && state.isDetailExpanded) {
                val normalized = normalizeDetailExpandedForWidth(
                    isDetailExpanded = state.isDetailExpanded,
                    canSplit = naturalCanSplit,
                )
                if (!normalized) {
                    state.restoreSplit()
                }
            }
        }
        val focusShortcutModifier = if (naturalCanSplit || state.isDetailExpanded) {
            Modifier.onPreviewKeyEvent { event ->
                if (isPaneFocusToggleEvent(event)) {
                    state.toggleDetailExpanded()
                    true
                } else {
                    false
                }
            }
        } else {
            Modifier
        }

        val providedCanSplit = if (isTabletop) false else naturalCanSplit
        CompositionLocalProvider(LocalOrangeTwoPaneCanSplit provides providedCanSplit) {
        if (isTabletop) {
            val hingeGap = windowInfo.hinge.hingeHeightDp.coerceAtLeast(OrangeSpacing.HairlineDivider)
            val tabletopTopHeight = if (containerPositioned) {
                val containerTopDp = with(density) { containerWindowTopPx.toDp() }
                resolveTabletopDetailHeight(
                    localHeight = localHeight,
                    containerTopDp = containerTopDp,
                    hingeBoundsTopDp = windowInfo.hinge.boundsTopDp,
                    hingeGap = hingeGap,
                )
            } else {
                null
            }
            val topPaneIsDetail = tabletopMode == OrangeTabletopMode.DetailTop
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = if (tabletopTopHeight != null) {
                        Modifier
                            .height(tabletopTopHeight)
                            .fillMaxWidth()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    },
                ) {
                    CompositionLocalProvider(LocalOrangePaneWidthDp provides localWidth) {
                        if (topPaneIsDetail) movableDetail() else movableMaster()
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(hingeGap)
                        .background(colors.pageBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    OrangeDivider()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    CompositionLocalProvider(
                        LocalOrangeSuppressStatusBarsPadding provides true,
                        LocalOrangePaneWidthDp provides localWidth,
                    ) {
                        if (topPaneIsDetail) movableMaster() else movableDetail()
                    }
                }
            }
        } else if (useHorizontalTwoPane) {
            val usableWidth = (localWidth - verticalGap).coerceAtLeast(0.dp)
            val safeMinMaster = minMasterWidth.coerceAtLeast(0.dp)
            val safeMinDetail = minDetailWidth.coerceAtLeast(0.dp)
            val cappedMasterWidth = when {
                hingeAlignedMasterWidth != null -> hingeAlignedMasterWidth
                resizable && state.userResized -> {
                    val minBound = safeMinMaster.coerceAtMost(usableWidth)
                    val maxBound = (usableWidth - safeMinDetail).coerceAtLeast(minBound)
                    (usableWidth * effectiveSplit).coerceIn(minBound, maxBound)
                }
                else -> resolveExpandedMasterWidth(
                    availableWidth = localWidth,
                    leftWeight = effectiveSplit,
                    maxMasterWidth = maxMasterWidth,
                    useExpandedCap = windowInfo.usePermanentSidebar,
                    hasVerticalHinge = hasVerticalHinge && containerPositioned,
                )
            }
            val resolvedMasterWidth = cappedMasterWidth ?: (usableWidth * effectiveSplit)
            val resolvedDetailWidth = (usableWidth - resolvedMasterWidth).coerceAtLeast(0.dp)
            val showResizeHandle = resizable && !hasVerticalHinge

            Box(modifier = Modifier.fillMaxSize().then(focusShortcutModifier)) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = if (cappedMasterWidth != null) {
                            Modifier
                                .width(cappedMasterWidth)
                                .fillMaxHeight()
                        } else {
                            Modifier
                                .weight(effectiveSplit)
                                .fillMaxHeight()
                        },
                    ) {
                        CompositionLocalProvider(LocalOrangePaneWidthDp provides resolvedMasterWidth) {
                            movableMaster()
                        }
                    }
                    if (verticalGap > 1.dp) {
                        Spacer(Modifier.width(verticalGap))
                    } else {
                        OrangeVerticalDivider()
                    }
                    Box(
                        modifier = Modifier
                            .weight((1f - effectiveSplit).coerceAtLeast(0.01f))
                            .fillMaxHeight(),
                    ) {
                        CompositionLocalProvider(LocalOrangePaneWidthDp provides resolvedDetailWidth) {
                            movableDetail()
                        }
                    }
                }

                if (showResizeHandle && usableWidth > 0.dp) {
                    val handleWidth = 16.dp
                    val interactionSource = remember { MutableInteractionSource() }
                    val isHovered by interactionSource.collectIsHoveredAsState()
                    val isFocused by interactionSource.collectIsFocusedAsState()
                    var isDragging by remember { mutableStateOf(false) }
                    var dragRawFraction by remember { mutableFloatStateOf(effectiveSplit) }
                    var lastSnappedPoint by remember { mutableStateOf<Float?>(null) }
                    val isActive = isDragging || isHovered || isFocused
                    val pillWidth by animateDpAsState(
                        targetValue = if (isActive) 4.dp else 3.dp,
                        animationSpec = tween(durationMillis = 120),
                        label = "twoPaneResizePillWidth",
                    )
                    val pillHeight by animateDpAsState(
                        targetValue = if (isActive) 48.dp else 36.dp,
                        animationSpec = tween(durationMillis = 120),
                        label = "twoPaneResizePillHeight",
                    )
                    val pillColor by animateColorAsState(
                        targetValue = when {
                            isDragging -> colors.actionLink
                            isHovered || isFocused -> colors.actionLink.copy(alpha = 0.85f)
                            else -> colors.textTertiary.copy(alpha = 0.45f)
                        },
                        animationSpec = tween(durationMillis = 120),
                        label = "twoPaneResizePillColor",
                    )

                    val usableWidthPx = with(density) { usableWidth.toPx() }.coerceAtLeast(1f)
                    val resolvedMasterPx = with(density) { resolvedMasterWidth.toPx() }
                    val halfHandlePx = with(density) { (handleWidth / 2).toPx() }
                    val latestUsablePx by rememberUpdatedState(usableWidthPx)
                    val latestResolvedMasterPx by rememberUpdatedState(resolvedMasterPx)
                    val latestIsRtl by rememberUpdatedState(isRtl)
                    val latestMinSplit by rememberUpdatedState(safeMinSplit)
                    val latestMaxSplit by rememberUpdatedState(safeMaxSplit)
                    val snapPoints = remember(safeMinSplit, safeMaxSplit) {
                        TwoPaneSnapPoints.filter { it in safeMinSplit..safeMaxSplit }
                    }
                    val latestSnapPoints by rememberUpdatedState(snapPoints)

                    val dragState = rememberDraggableState { delta ->
                        val signedDelta = if (latestIsRtl) -delta else delta
                        val nextRaw = (dragRawFraction + signedDelta / latestUsablePx)
                            .coerceIn(latestMinSplit, latestMaxSplit)
                        dragRawFraction = nextRaw
                        val matchedSnap = latestSnapPoints.firstOrNull { abs(nextRaw - it) < 0.012f }
                        val targetFraction = if (matchedSnap != null) {
                            if (lastSnappedPoint != matchedSnap) {
                                lastSnappedPoint = matchedSnap
                                haptics.perform(OrangeHapticType.SegmentTick)
                            }
                            matchedSnap
                        } else {
                            if (lastSnappedPoint != null && abs(nextRaw - lastSnappedPoint!!) > 0.018f) {
                                lastSnappedPoint = null
                            }
                            nextRaw
                        }
                        state.userResized = true
                        state.updateSplitFraction(targetFraction, latestMinSplit, latestMaxSplit)
                    }

                    val context = LocalContext.current
                    val resizePointerIcon = remember(context) {
                        PointerIcon(
                            AndroidPointerIcon.getSystemIcon(
                                context,
                                AndroidPointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW,
                            ),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset { IntOffset((resolvedMasterPx - halfHandlePx).roundToInt(), 0) }
                            .width(handleWidth)
                            .fillMaxHeight()
                            .pointerHoverIcon(resizePointerIcon)
                            .hoverable(interactionSource)
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val step = if (event.isShiftPressed) 0.05f else 0.02f
                                val direction = when (event.key) {
                                    Key.DirectionLeft -> if (latestIsRtl) 1f else -1f
                                    Key.DirectionRight -> if (latestIsRtl) -1f else 1f
                                    else -> return@onPreviewKeyEvent false
                                }
                                state.userResized = true
                                state.updateSplitFraction(
                                    fraction = state.splitFraction + direction * step,
                                    minFraction = latestMinSplit,
                                    maxFraction = latestMaxSplit,
                                )
                                haptics.perform(OrangeHapticType.SegmentTick)
                                true
                            }
                            .focusable(interactionSource = interactionSource)
                            .pointerInput(state) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        lastSnappedPoint = null
                                        state.resetSplitFraction()
                                        haptics.perform(OrangeHapticType.Tick)
                                    },
                                )
                            }
                            .draggable(
                                state = dragState,
                                orientation = Orientation.Horizontal,
                                onDragStarted = {
                                    isDragging = true
                                    dragRawFraction = (latestResolvedMasterPx / latestUsablePx)
                                        .coerceIn(latestMinSplit, latestMaxSplit)
                                    lastSnappedPoint = null
                                },
                                onDragStopped = {
                                    isDragging = false
                                    lastSnappedPoint = null
                                },
                            )
                            .semantics {
                                contentDescription = strings.resizeDivider
                                stateDescription = "${(effectiveSplit * 100).roundToInt()}%"
                                onClick(label = strings.resetSplitRatio) {
                                    state.resetSplitFraction()
                                    true
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(pillWidth)
                                .height(pillHeight)
                                .clip(RoundedCornerShape(2.dp))
                                .background(pillColor),
                        )
                    }
                }
            }
        } else {
            val showDetailSingle = state.isDetailExpanded || showDetailOnCompact
            val canHandleBack = state.isDetailExpanded || (showDetailOnCompact && onCompactBack != null)
            BackHandler(enabled = canHandleBack) {
                when {
                    state.isDetailExpanded && naturalCanSplit -> state.restoreSplit()
                    !naturalCanSplit && showDetailOnCompact && onCompactBack != null -> {
                        if (state.isDetailExpanded) state.restoreSplit()
                        onCompactBack()
                    }
                    state.isDetailExpanded -> state.restoreSplit()
                    else -> onCompactBack?.invoke()
                }
            }
            Box(
                modifier = if (state.isDetailExpanded) {
                    Modifier.fillMaxSize().then(focusShortcutModifier)
                } else {
                    Modifier.fillMaxSize()
                },
            ) {
                CompositionLocalProvider(LocalOrangePaneWidthDp provides localWidth) {
                    if (showDetailSingle) {
                        movableDetail()
                    } else {
                        movableMaster()
                    }
                }
            }
        }
        }
    }
}

private val TwoPaneSnapPoints = floatArrayOf(0.33f, 0.40f, 0.50f)
