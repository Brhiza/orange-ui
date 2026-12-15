package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight
import com.origix.ui.OrigixBadge

/** 侧边悬浮导航栏停靠方向。 */
enum class OrigixRailSide {
    Start,
    End,
}

/**
 * 超宽横屏平板（`>= 840.dp`）或显式指定侧栏模式时使用的紧凑竖向悬浮玻璃胶囊，
 * 默认停靠在中下拇指舒适区（告别左上角），支持左右靠边与徽标提示。
 */
@Composable
fun OrigixNavigationRail(
    items: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState? = null,
    side: OrigixRailSide = OrigixRailSide.Start,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val railShape = remember { G2RoundedCornerShape(28.dp) }
    val itemShape = remember { G2RoundedCornerShape(18.dp) }
    val startPad = if (side == OrigixRailSide.Start) 12.dp else 0.dp
    val endPad = if (side == OrigixRailSide.End) 12.dp else 0.dp

    Column(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = startPad, end = endPad, top = 12.dp, bottom = 16.dp)
            .width(76.dp)
            .origixGlass(
                level = OrigixGlassLevel.L1,
                shape = railShape,
                cornerRadius = 28.dp,
                backdropState = backdropState,
            )
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(OrigixSpacing.NavigationRailItemHeight)
                    .clip(itemShape)
                    .background(if (isSelected) colors.navSelectionPill else Color.Transparent)
                    .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = itemShape)
                    .semantics {
                        role = Role.Tab
                        selected = isSelected
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!isSelected) haptics.perform(OrigixHapticType.SegmentTick)
                            onSelect(index)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        item.icon(isSelected)
                        if (item.badgeCount > 0) {
                            OrigixBadge(
                                count = item.badgeCount,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-3).dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrigixTheme.typography.caption.merge(
                            TextStyle(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colors.primary else colors.navNormalText,
                            ),
                        ),
                    )
                }
            }
        }
    }
}
