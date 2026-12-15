package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

/**
 * 折叠屏展开态（`>= 600.dp`）左侧玻璃导航栏（宽 `84.dp`，每项锁定高度 `60.dp`）。
 */
@Composable
fun OrigixNavigationRail(
    items: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState? = null,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val railShape = remember { G2RoundedCornerShape(24.dp) }
    val itemShape = remember { G2RoundedCornerShape(16.dp) }

    Column(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            .width(OrigixSpacing.NavigationRailWidth)
            .fillMaxHeight()
            .origixGlass(
                level = OrigixGlassLevel.L1,
                shape = railShape,
                cornerRadius = 24.dp,
                backdropState = backdropState,
            )
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(OrigixSpacing.NavigationRailItemHeight)
                    .clip(itemShape)
                    .background(if (selected) colors.navSelectionPill else androidx.compose.ui.graphics.Color.Transparent)
                    .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = itemShape)
                    .semantics {
                        role = Role.Tab
                        this.selected = selected
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!selected) haptics.perform(OrigixHapticType.SegmentTick)
                            onSelect(index)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    item.icon(selected)
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrigixTheme.typography.caption.merge(
                            TextStyle(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) colors.primary else colors.navNormalText,
                            ),
                        ),
                    )
                }
            }
        }
    }
}
