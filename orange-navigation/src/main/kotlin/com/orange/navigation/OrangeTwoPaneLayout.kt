package com.orange.navigation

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeDivider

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
 * OriginOS 7 折叠屏与平板主从双栏分屏骨架：
 * - 半折叠悬停态（`TABLETOP` / 水平铰链分离）：上下分栏，上屏展示详情，中间避让铰链；
 * - 宽屏平板（`>= 900dp` 无垂直铰链）：主栏上限封顶 [maxMasterWidth]（默认 `360.dp`），右侧详情铺满剩余办公区域；
 * - 折叠屏展开态或书本态（`BOOK` / `600–899dp`）：按 `40% / 60%` 左右分栏并保留垂直铰链中缝；
 * - 外屏/紧凑宽度（`< 600dp`）：根据 [showDetailOnCompact] 单栏切换主栏或详情栏。
 */
@Composable
fun OrangeTwoPaneLayout(
    showDetailOnCompact: Boolean,
    masterPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    maxMasterWidth: Dp = 360.dp,
) {
    val windowInfo = OrangeTheme.windowInfo
    val colors = OrangeTheme.colors
    val isTabletop = windowInfo.posture == OrangeFoldPosture.TABLETOP ||
        (windowInfo.hinge.isSeparating && windowInfo.hinge.orientation == OrangeHingeOrientation.HORIZONTAL)

    if (isTabletop) {
        val hingeGap = windowInfo.hinge.hingeHeightDp.coerceAtLeast(OrangeSpacing.HairlineDivider)
        Column(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                detailPane()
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
                masterPane()
            }
        }
        return
    }

    if (windowInfo.useTwoPaneLayout) {
        val hasVerticalHinge = windowInfo.hinge.isSeparating &&
            windowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL
        val verticalGap = if (hasVerticalHinge) {
            windowInfo.hinge.hingeWidthDp.coerceAtLeast(OrangeSpacing.HairlineDivider)
        } else {
            OrangeSpacing.HairlineDivider
        }
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val cappedMasterWidth = resolveExpandedMasterWidth(
                availableWidth = maxWidth,
                leftWeight = windowInfo.twoPaneLeftWeight,
                maxMasterWidth = maxMasterWidth,
                useExpandedCap = windowInfo.usePermanentSidebar,
                hasVerticalHinge = hasVerticalHinge,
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
                    masterPane()
                }
                if (verticalGap > 1.dp) {
                    Spacer(Modifier.width(verticalGap))
                } else {
                    OrangeDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(OrangeSpacing.HairlineDivider),
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(windowInfo.twoPaneRightWeight)
                        .fillMaxHeight(),
                ) {
                    detailPane()
                }
            }
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            if (showDetailOnCompact) detailPane() else masterPane()
        }
    }
}
