package com.origix.navigation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.unit.sp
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

/**
 * OriginOS 7 悬浮液态胶囊底栏（锁定高度 `54.dp`、圆角 `27.dp`、`L1` 实时液态玻璃、选中胶囊弹性滑移）。
 */
@Composable
fun OrigixFloatingBottomBar(
    items: List<OrigixNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrigixGlassBackdropState? = null,
) {
    if (items.isEmpty()) return
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo
    val haptics = rememberOrigixHaptics()
    val pillShape = remember { G2RoundedCornerShape(OrigixSpacing.FloatingBarRadius) }
    val innerCapsuleShape = remember { G2RoundedCornerShape(23.dp) }
    val barMaxWidth = if (windowInfo.isFoldInner) 340.dp else 420.dp
    val verticalPad = if (windowInfo.isFoldInner) 12.dp else 10.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = verticalPad),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = barMaxWidth)
                .fillMaxWidth()
                .height(OrigixSpacing.FloatingBarHeight)
                .origixGlass(
                    level = OrigixGlassLevel.L1,
                    shape = pillShape,
                    cornerRadius = OrigixSpacing.FloatingBarRadius,
                    backdropState = backdropState,
                )
                .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = pillShape)
                .padding(4.dp),
        ) {
            val itemWidth = maxWidth / items.size
            val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)
            val offsetX by animateDpAsState(
                targetValue = itemWidth * clampedIdx,
                animationSpec = OrigixMotion.defaultSpring(),
                label = "bottom_bar_pill_x",
            )

            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(innerCapsuleShape)
                    .background(colors.navSelectionPill),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                    val selected = index == clampedIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(innerCapsuleShape)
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
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box {
                                item.icon(selected)
                                if (item.badgeCount > 0) {
                                    OrigixBadge(
                                        count = item.badgeCount,
                                        modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-3).dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            BasicText(
                                text = item.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = OrigixTheme.typography.caption.merge(
                                    TextStyle(
                                        fontSize = 10.sp,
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
    }
}
