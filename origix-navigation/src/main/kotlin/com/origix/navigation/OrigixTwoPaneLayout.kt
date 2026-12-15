package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import com.origix.core.adaptive.OrigixFoldPosture
import com.origix.core.adaptive.OrigixHingeOrientation
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixDivider

/**
 * OriginOS 7 折叠屏主从双栏分屏骨架（对标设置页 `4:6` 权重 + 真实铰链与悬停姿态感知）：
 * - 半折叠悬停态（`TABLETOP` / 水平铰链分离）：自动切换为上下分栏，上屏展示详情，中间避让铰链；
 * - 展开内屏或书本态（`BOOK` / 宽度 `>= 600dp`）：按 `40% / 60%` 左右分栏，存在垂直铰链时自动保留安全中缝；
 * - 外屏/紧凑宽度（`< 600dp`）：根据 [showDetailOnCompact] 单栏切换主栏或详情栏。
 */
@Composable
fun OrigixTwoPaneLayout(
    showDetailOnCompact: Boolean,
    masterPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowInfo = OrigixTheme.windowInfo
    val colors = OrigixTheme.colors
    val isTabletop = windowInfo.posture == OrigixFoldPosture.TABLETOP ||
        (windowInfo.hinge.isSeparating && windowInfo.hinge.orientation == OrigixHingeOrientation.HORIZONTAL)

    if (isTabletop) {
        val hingeGap = windowInfo.hinge.hingeHeightDp.coerceAtLeast(OrigixSpacing.HairlineDivider)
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
                OrigixDivider()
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
        val verticalGap = if (windowInfo.hinge.isSeparating && windowInfo.hinge.orientation == OrigixHingeOrientation.VERTICAL) {
            windowInfo.hinge.hingeWidthDp.coerceAtLeast(OrigixSpacing.HairlineDivider)
        } else {
            OrigixSpacing.HairlineDivider
        }
        Row(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(windowInfo.twoPaneLeftWeight)
                    .fillMaxHeight(),
            ) {
                masterPane()
            }
            if (verticalGap > 1.dp) {
                Spacer(Modifier.width(verticalGap))
            } else {
                OrigixDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(OrigixSpacing.HairlineDivider),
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
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            if (showDetailOnCompact) detailPane() else masterPane()
        }
    }
}
