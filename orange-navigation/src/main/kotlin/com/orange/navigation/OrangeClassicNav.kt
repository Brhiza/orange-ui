package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import com.orange.core.theme.LocalOrangeContentColor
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
import com.orange.ui.OrangeVerticalDivider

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
    val strings = OrangeTheme.strings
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
        Modifier.background(colors.bottomNavSurface)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(surfaceModifier),
    ) {
        OrangeDivider()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { idx, item ->
                    key(item.id) {
                        val isSelected = idx == clampedIdx
                        val hasCustomDesc = item.contentDescription != null
                        val badgeState = buildNavItemBadgeStateDescription(item, strings)
                        val a11yDescription = if (hasCustomDesc) {
                            buildNavItemSemanticsDescription(item, strings)
                        } else {
                            null
                        }
                        val itemContentColor = if (isSelected) colors.actionLink else colors.navNormalText
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                                .alpha(if (item.enabled) 1f else 0.45f)
                                .orangeLiquidPress(enabled = item.enabled, spec = OrangeLiquidSpec.Button)
                                .clip(itemShape)
                                .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = itemShape, enabled = if (item.enabled) null else false)
                                .orangeHoverFocus(cornerRadius = 14.dp, enabled = item.enabled)
                                .semantics(mergeDescendants = true) {
                                    role = Role.Tab
                                    selected = isSelected
                                    if (a11yDescription != null) {
                                        contentDescription = a11yDescription
                                    } else if (badgeState != null) {
                                        stateDescription = badgeState
                                    }
                                }
                                .clickable(
                                    enabled = item.enabled,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) haptics.perform(OrangeHapticType.Click)
                                        onSelect(idx)
                                    },
                                )
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(modifier = Modifier.clearAndSetSemantics {}) {
                                    CompositionLocalProvider(LocalOrangeContentColor provides itemContentColor) {
                                        item.icon(isSelected)
                                    }
                                    if (item.badgeCount > 0 || item.showBadgeDot) {
                                        OrangeBadge(
                                            count = if (item.badgeCount > 0) item.badgeCount else null,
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
                                    style = OrangeTheme.typography.caption.merge(
                                        TextStyle(
                                            color = itemContentColor,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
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
    backdropState: OrangeGlassBackdropState? = null,
    useGlass: Boolean = false,
) {
    if (items.isEmpty() && footer == null) return
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val clampedIdx = if (items.isEmpty()) -1 else selectedIndex.coerceIn(0, items.lastIndex)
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

    Row(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .then(surfaceModifier),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(
                    WindowInsets.displayCutout.only(
                        WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.Bottom,
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = OrangeSpacing.SpaceSm, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(OrangeSpacing.SpaceSm, Alignment.CenterVertically),
            ) {
                items.forEachIndexed { idx, item ->
                    key(item.id) {
                        val isSelected = idx == clampedIdx
                        val hasCustomDesc = item.contentDescription != null
                        val badgeState = buildNavItemBadgeStateDescription(item, strings)
                        val a11yDescription = if (hasCustomDesc) {
                            buildNavItemSemanticsDescription(item, strings)
                        } else {
                            null
                        }
                        val itemContentColor = if (isSelected) colors.actionLink else colors.navNormalText
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                                .alpha(if (item.enabled) 1f else 0.45f)
                                .orangeLiquidPress(enabled = item.enabled, spec = OrangeLiquidSpec.Button)
                                .clip(itemShape)
                                .background(
                                    if (isSelected) colors.primary.copy(alpha = 0.12f) else Color.Transparent,
                                )
                                .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = itemShape, enabled = if (item.enabled) null else false)
                                .orangeHoverFocus(cornerRadius = 14.dp, enabled = item.enabled)
                                .semantics(mergeDescendants = true) {
                                    role = Role.Tab
                                    selected = isSelected
                                    if (a11yDescription != null) {
                                        contentDescription = a11yDescription
                                    } else if (badgeState != null) {
                                        stateDescription = badgeState
                                    }
                                }
                                .clickable(
                                    enabled = item.enabled,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) haptics.perform(OrangeHapticType.Click)
                                        onSelect(idx)
                                    },
                                )
                                .padding(vertical = 10.dp, horizontal = OrangeSpacing.SpaceXs),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(modifier = Modifier.clearAndSetSemantics {}) {
                                    CompositionLocalProvider(LocalOrangeContentColor provides itemContentColor) {
                                        item.icon(isSelected)
                                    }
                                    if (item.badgeCount > 0 || item.showBadgeDot) {
                                        OrangeBadge(
                                            count = if (item.badgeCount > 0) item.badgeCount else null,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 6.dp, y = (-3).dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(OrangeSpacing.SpaceXs))
                                BasicText(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = OrangeTheme.typography.caption.merge(
                                        TextStyle(
                                            color = itemContentColor,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            if (footer != null) {
                Spacer(Modifier.height(10.dp))
                footer()
            }
        }

        OrangeVerticalDivider()
    }
}
