package com.orange.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * 可横向滚动路径面包屑导航，新增层级时自动滚到末尾，当前末级加粗高亮，支持点击历史层级回跳。
 */
@Composable
fun OrangeBreadcrumb(
    items: List<String>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    separator: String = "›",
    enabled: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val pillShape = remember { G2RoundedCornerShape(10.dp) }
    val scrollState = rememberScrollState()

    LaunchedEffect(items.size, items.lastOrNull()) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Row(
        modifier = modifier.horizontalScroll(scrollState),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { idx, label ->
            val isCurrent = idx == items.lastIndex
            val clickable = enabled && !isCurrent
            if (idx > 0) {
                BasicText(
                    text = separator,
                    maxLines = 1,
                    softWrap = false,
                    style = typography.listSummary.copy(
                        color = colors.textSecondary,
                        fontSize = 14.sp,
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(pillShape)
                    .then(
                        if (clickable) {
                            Modifier
                                .orangeHoverFocus(
                                    cornerRadius = 10.dp,
                                    hoverColor = colors.hoverOverlay,
                                    focusRingColor = colors.focusRing,
                                )
                                .clickable(
                                    role = Role.Button,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        haptics.perform(OrangeHapticType.Tick)
                                        onItemClick(idx)
                                    },
                                )
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = label,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = typography.listSummary.copy(
                        color = when {
                            isCurrent -> colors.textPrimary
                            enabled -> colors.primary
                            else -> colors.textDisabled
                        },
                        fontSize = 13.sp,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                )
            }
        }
    }
}
