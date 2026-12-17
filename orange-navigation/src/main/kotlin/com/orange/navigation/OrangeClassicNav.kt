package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight
import com.orange.ui.OrangeBadge
import com.orange.ui.OrangeDivider

/**
 * OriginOS 7 原版通栏贴底导航栏：
 * 全宽贴底停靠、顶部系统细分割线，支持微磨砂底面与等分图标文字导航，适合常规单手分页应用。
 */
@Composable
fun OrangeClassicBottomBar(
    items: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropState: OrangeGlassBackdropState? = null,
    useGlass: Boolean = false,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)
    val itemShape = remember { G2RoundedCornerShape(14.dp) }

    val tier = OrangeTheme.texturedTier
    val surfaceModifier = if (useGlass) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L1,
            shape = RectangleShape,
            cornerRadius = 0.dp,
            backdropState = backdropState,
            tier = if (tier == OrangeTexturedTier.OFF) tier else OrangeTexturedTier.SOFT,
        )
    } else {
        Modifier.background(colors.cardSurface)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(surfaceModifier),
    ) {
        OrangeDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(56.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { idx, item ->
                val isSelected = idx == clampedIdx
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(itemShape)
                        .orangeLiquidPress(spec = OrangeLiquidSpec.Button)
                        .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = itemShape)
                        .orangeHoverFocus(
                            cornerRadius = 14.dp,
                            hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                            focusRingColor = colors.primary.copy(alpha = 0.72f),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrangeHapticType.Click)
                                onSelect(idx)
                            },
                        )
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box {
                        item.icon(isSelected)
                        if (item.badgeCount > 0) {
                            OrangeBadge(
                                count = item.badgeCount,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-3).dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    BasicText(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            color = if (isSelected) colors.primary else colors.navNormalText,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * OriginOS 7 原版左侧全高贴边窄侧栏（默认宽 `80.dp`），适合折叠屏展开态偏好经典侧边导航的场景。
 */
@Composable
fun OrangeClassicNavigationRail(
    items: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 80.dp,
    footer: (@Composable () -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val clampedIdx = selectedIndex.coerceIn(0, items.lastIndex)
    val itemShape = remember { G2RoundedCornerShape(14.dp) }

    Row(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .background(colors.cardSurface),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == clampedIdx
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(
                                if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.cardSurface,
                            )
                            .orangeLiquidPress(spec = OrangeLiquidSpec.Button)
                            .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = itemShape)
                            .orangeHoverFocus(
                                cornerRadius = 14.dp,
                                hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                                focusRingColor = colors.primary.copy(alpha = 0.72f),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.perform(OrangeHapticType.Click)
                                    onSelect(idx)
                                },
                            )
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box {
                            item.icon(isSelected)
                            if (item.badgeCount > 0) {
                                OrangeBadge(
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
                            style = TextStyle(
                                color = if (isSelected) colors.primary else colors.navNormalText,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            }

            if (footer != null) {
                Spacer(Modifier.height(10.dp))
                footer()
            }
        }

        OrangeDivider(
            modifier = Modifier
                .fillMaxHeight()
                .width(OrangeSpacing.HairlineDivider),
        )
    }
}
