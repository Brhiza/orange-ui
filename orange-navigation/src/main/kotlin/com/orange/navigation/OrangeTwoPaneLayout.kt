package com.orange.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.LocalOrangeSuppressStatusBarsPadding
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeVerticalDivider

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
 * - 半折叠悬停态（`TABLETOP` / 水平铰链分离）：上下分栏，上屏展示详情，按 `hinge.boundsTopDp` 避让物理铰链；
 * - 有垂直分离铰链（`BOOK` 态）：优先按真实物理铰链坐标（兼容 RTL 镜像）对齐左右栏；
 * - 宽屏平板（`>= 900dp` 无垂直铰链）：主栏上限封顶 [maxMasterWidth]（默认 `360.dp`），右侧详情铺满剩余办公区域；
 * - 折叠屏展开态（`600–899dp`）：按 `40% / 60%` 左右分栏；
 * - 外屏/紧凑容器（`< 600dp`）：单栏切换主栏或详情栏，支持 [onCompactBack] 拦截返回键并用 `SaveableStateHolder` 保活状态。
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
) {
    val windowInfo = OrangeTheme.windowInfo
    val colors = OrangeTheme.colors
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val stateHolder = rememberSaveableStateHolder()
    var containerWindowLeftPx by remember { mutableFloatStateOf(0f) }
    var containerWindowTopPx by remember { mutableFloatStateOf(0f) }
    var containerPositioned by remember { mutableStateOf(false) }

    val rawIsTabletop = windowInfo.posture == OrangeFoldPosture.TABLETOP ||
        (windowInfo.hinge.isSeparating && windowInfo.hinge.orientation == OrangeHingeOrientation.HORIZONTAL)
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
        val useHorizontalTwoPane = if (useContainerWidth) {
            localWidth >= 600.dp || hingeAlignedMasterWidth != null
        } else {
            windowInfo.useHorizontalTwoPane && (localWidth >= 600.dp || hingeAlignedMasterWidth != null)
        }

        if (isTabletop) {
            val hingeGap = windowInfo.hinge.hingeHeightDp.coerceAtLeast(OrangeSpacing.HairlineDivider)
            val tabletopDetailHeight = if (containerPositioned) {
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
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = if (tabletopDetailHeight != null) {
                        Modifier
                            .height(tabletopDetailHeight)
                            .fillMaxWidth()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    },
                ) {
                    stateHolder.SaveableStateProvider("detail") { detailPane() }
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
                    CompositionLocalProvider(LocalOrangeSuppressStatusBarsPadding provides true) {
                        stateHolder.SaveableStateProvider("master") { masterPane() }
                    }
                }
            }
        } else if (useHorizontalTwoPane) {
            val cappedMasterWidth = hingeAlignedMasterWidth ?: resolveExpandedMasterWidth(
                availableWidth = localWidth,
                leftWeight = windowInfo.twoPaneLeftWeight,
                maxMasterWidth = maxMasterWidth,
                useExpandedCap = windowInfo.usePermanentSidebar,
                hasVerticalHinge = hasVerticalHinge && containerPositioned,
            )

            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = if (cappedMasterWidth != null) {
                        Modifier
                            .width(cappedMasterWidth)
                            .fillMaxHeight()
                    } else {
                        Modifier
                            .weight(windowInfo.twoPaneLeftWeight)
                            .fillMaxHeight()
                    },
                ) {
                    stateHolder.SaveableStateProvider("master") { masterPane() }
                }
                if (verticalGap > 1.dp) {
                    Spacer(Modifier.width(verticalGap))
                } else {
                    OrangeVerticalDivider()
                }
                Box(
                    modifier = Modifier
                        .weight(windowInfo.twoPaneRightWeight)
                        .fillMaxHeight(),
                ) {
                    stateHolder.SaveableStateProvider("detail") { detailPane() }
                }
            }
        } else {
            BackHandler(enabled = showDetailOnCompact && onCompactBack != null) {
                onCompactBack?.invoke()
            }
            Box(modifier = Modifier.fillMaxSize()) {
                if (showDetailOnCompact) {
                    stateHolder.SaveableStateProvider("detail") { detailPane() }
                } else {
                    stateHolder.SaveableStateProvider("master") { masterPane() }
                }
            }
        }
    }
}
