package com.origix.navigation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight
import com.origix.ui.OrigixBadge

/** 侧边悬浮导航栏停靠方向（默认 [End] 右侧，对齐 iPhone Duo 右手拇指区）。 */
enum class OrigixRailSide {
    Start,
    End,
}

/**
 * 对标 iPhone Duo（iOS 27 HIG）的紧凑竖向悬浮玻璃导航胶囊：
 * - 支持垂直弹性滑移选中指示胶囊；
 * - [compactIconOnly] 开启后收窄为 `58.dp` 纯图标胶囊；
 * - [minimized] 收起态缩为单枚 `54.dp` 悬浮玻璃圆钮，点击后展开完整侧栏。
 */
@Composable
fun OrigixNavigationRail(
    items: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState? = null,
    side: OrigixRailSide = OrigixRailSide.End,
    compactIconOnly: Boolean = false,
    minimized: Boolean = false,
    onExpandRequest: (() -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)

    if (minimized) {
        val activeItem = items[clampedIdx]
        val miniShape = remember { G2RoundedCornerShape(27.dp) }
        Box(
            modifier = modifier
                .size(54.dp)
                .origixGlass(
                    level = OrigixGlassLevel.L1,
                    shape = miniShape,
                    cornerRadius = 27.dp,
                    backdropState = backdropState,
                )
                .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = miniShape)
                .semantics { role = Role.Tab }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrigixHapticType.Click)
                        onExpandRequest?.invoke()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            activeItem.icon(true)
        }
        return
    }

    val railWidth = if (compactIconOnly) 58.dp else 76.dp
    val itemHeight = if (compactIconOnly) 48.dp else OrigixSpacing.NavigationRailItemHeight
    val itemGap = 6.dp
    val railRadius = if (compactIconOnly) 29.dp else 28.dp
    val railShape = remember(railRadius) { G2RoundedCornerShape(railRadius) }
    val itemShape = remember(compactIconOnly) { G2RoundedCornerShape(if (compactIconOnly) 20.dp else 18.dp) }
    val pillY by animateDpAsState(
        targetValue = (itemHeight + itemGap) * clampedIdx,
        animationSpec = OrigixMotion.defaultSpring(),
        label = "rail_pill_y",
    )

    @Suppress("UNUSED_EXPRESSION")
    side

    Box(
        modifier = modifier
            .width(railWidth)
            .origixGlass(
                level = OrigixGlassLevel.L1,
                shape = railShape,
                cornerRadius = railRadius,
                backdropState = backdropState,
            )
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .offset(y = pillY)
                .fillMaxWidth()
                .height(itemHeight)
                .clip(itemShape)
                .background(colors.navSelectionPill),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(itemGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == clampedIdx
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clip(itemShape)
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
                        if (!compactIconOnly) {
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
    }
}
