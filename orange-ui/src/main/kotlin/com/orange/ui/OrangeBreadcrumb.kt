package com.orange.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * 可横向滚动路径面包屑导航，当前末级自动加粗高亮，支持点击历史层级回跳。
 */
@Composable
fun OrangeBreadcrumb(
    items: List<String>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    separator: String = "›",
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val pillShape = remember { G2RoundedCornerShape(10.dp) }

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { idx, label ->
            val isCurrent = idx == items.lastIndex
            if (idx > 0) {
                BasicText(
                    text = separator,
                    style = TextStyle(
                        color = colors.textSecondary,
                        fontSize = 14.sp,
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            BasicText(
                text = label,
                style = TextStyle(
                    color = if (isCurrent) colors.textPrimary else colors.primary,
                    fontSize = 13.sp,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                ),
                modifier = Modifier
                    .clip(pillShape)
                    .then(
                        if (!isCurrent) {
                            Modifier
                                .orangeHoverFocus(
                                    cornerRadius = 10.dp,
                                    hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                                    focusRingColor = colors.primary.copy(alpha = 0.72f),
                                )
                                .clickable(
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
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}
