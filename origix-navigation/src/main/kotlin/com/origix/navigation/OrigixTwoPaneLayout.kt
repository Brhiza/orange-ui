package com.origix.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixDivider

/**
 * OriginOS 7 折叠屏主从双栏分屏骨架（对标设置页 `preferences_left_pane_weight=4` / `right=6`）：
 * - 展开内屏（`>= 600.dp`）：按 `40% / 60%` 同屏并排显示主栏与详情栏；
 * - 外屏/紧凑宽度（`< 600.dp`）：根据 [showDetailOnCompact] 单栏切换主栏或详情栏。
 */
@Composable
fun OrigixTwoPaneLayout(
    showDetailOnCompact: Boolean,
    masterPane: @Composable () -> Unit,
    detailPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowInfo = OrigixTheme.windowInfo
    if (windowInfo.useTwoPaneLayout) {
        Row(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(windowInfo.twoPaneLeftWeight)
                    .fillMaxHeight(),
            ) {
                masterPane()
            }
            OrigixDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(OrigixSpacing.HairlineDivider),
            )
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
