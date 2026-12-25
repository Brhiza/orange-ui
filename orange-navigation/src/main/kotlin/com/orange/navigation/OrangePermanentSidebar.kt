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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight
import com.orange.ui.OrangeBadge
import com.orange.ui.OrangeVerticalDivider

/**
 * OriginOS 7 平板横屏 / 桌面宽屏左侧常驻导航侧边栏（默认 `224.dp`）。
 */
@Composable
fun OrangePermanentSidebar(
    items: List<OrangeNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 224.dp,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val clampedIdx = if (items.isEmpty()) -1 else selectedIndex.coerceIn(0, items.lastIndex)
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
                .windowInsetsPadding(
                    WindowInsets.displayCutout.only(
                        WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.Bottom,
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = OrangeSpacing.CardPaddingHorizontal, vertical = OrangeSpacing.SpaceLg),
        ) {
            if (header != null) {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = OrangeSpacing.SpaceXs)) {
                    header()
                }
                Spacer(Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(OrangeSpacing.SpaceXs),
            ) {
                items.forEachIndexed { idx, item ->
                    key(item.id) {
                        val isSelected = idx == clampedIdx
                        val bgColor = if (isSelected) colors.primary.copy(alpha = 0.12f) else Color.Transparent
                        val hasCustomDesc = item.contentDescription != null
                        val badgeState = buildNavItemBadgeStateDescription(item, strings)
                        val a11yDescription = if (hasCustomDesc) {
                            buildNavItemSemanticsDescription(item, strings)
                        } else {
                            null
                        }
                        val itemContentColor = if (isSelected) colors.actionLink else colors.textPrimary
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                                .alpha(if (item.enabled) 1f else 0.45f)
                                .orangeLiquidPress(enabled = item.enabled, spec = OrangeLiquidSpec.Button)
                                .clip(itemShape)
                                .background(bgColor)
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
                                .padding(horizontal = OrangeSpacing.CardPaddingHorizontal, vertical = OrangeSpacing.SpaceSm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(modifier = Modifier.clearAndSetSemantics {}) {
                                    CompositionLocalProvider(LocalOrangeContentColor provides itemContentColor) {
                                        item.icon(isSelected)
                                    }
                                }
                                Spacer(Modifier.width(OrangeSpacing.SpaceMd))
                                BasicText(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = OrangeTheme.typography.listTitle.merge(
                                        TextStyle(
                                            color = itemContentColor,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        ),
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                if (item.badgeCount > 0 || item.showBadgeDot) {
                                    Spacer(Modifier.width(OrangeSpacing.SpaceSm))
                                    OrangeBadge(
                                        count = if (item.badgeCount > 0) item.badgeCount else null,
                                        modifier = Modifier.clearAndSetSemantics {},
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (footer != null) {
                Spacer(Modifier.height(OrangeSpacing.SpaceMd))
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = OrangeSpacing.SpaceXs),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    footer()
                }
            }
        }

        OrangeVerticalDivider()
    }
}
