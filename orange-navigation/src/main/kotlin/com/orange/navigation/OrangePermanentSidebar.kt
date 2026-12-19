package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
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
                .displayCutoutPadding()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 16.dp),
        ) {
            if (header != null) {
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp)) {
                    header()
                }
                Spacer(Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEachIndexed { idx, item ->
                    key(item.id) {
                        val isSelected = idx == clampedIdx
                        val bgColor = if (isSelected) colors.primary.copy(alpha = 0.12f) else Color.Transparent
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .alpha(if (item.enabled) 1f else 0.45f)
                                .orangeLiquidPress(enabled = item.enabled, spec = OrangeLiquidSpec.Button)
                                .clip(itemShape)
                                .background(bgColor)
                                .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = itemShape, enabled = if (item.enabled) null else false)
                                .orangeHoverFocus(cornerRadius = 14.dp, enabled = item.enabled)
                                .clickable(
                                    enabled = item.enabled,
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
                                    if (item.contentDescription != null) contentDescription = item.contentDescription
                                }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            item.icon(isSelected)
                            Spacer(Modifier.width(12.dp))
                            BasicText(
                                text = item.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = OrangeTheme.typography.listTitle.merge(
                                    TextStyle(
                                        color = if (isSelected) colors.primary else colors.textPrimary,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            if (item.badgeCount > 0 || item.showBadgeDot) {
                                Spacer(Modifier.width(8.dp))
                                OrangeBadge(count = if (item.badgeCount > 0) item.badgeCount else null)
                            }
                        }
                    }
                }
            }

            if (footer != null) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    footer()
                }
            }
        }

        OrangeVerticalDivider()
    }
}
