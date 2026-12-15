package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

/**
 * 灵感源自 OriginOS 原子组件的桌面/仪表盘状态磁贴卡片：
 * 支持大号数值状态、激活微染底色、右上角控件槽位（如开关/标签）及底部微图扩展槽。
 */
@Composable
fun OrangeAtomTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    active: Boolean = false,
    cornerRadius: Dp = 22.dp,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }

    val bg by animateColorAsState(
        targetValue = if (active) colors.primary.copy(alpha = 0.11f) else colors.cardSurface,
        animationSpec = OrangeMotion.snappySpring(),
        label = "atom_tile_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) colors.primary.copy(alpha = 0.42f) else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "atom_tile_border",
    )

    val clickMod = if (onClick != null) {
        Modifier
            .orangeLiquidPress(spec = OrangeLiquidSpec.Card)
            .orangeTouchLight(scene = OrangeTouchLightScene.PANEL, shape = shape)
            .orangeHoverFocus(
                cornerRadius = cornerRadius,
                hoverColor = colors.textPrimary.copy(alpha = 0.04f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .then(clickMod)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    color = if (active) colors.primary else colors.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.weight(1f),
            )
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }

        Spacer(Modifier.height(10.dp))

        BasicText(
            text = value,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                color = colors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )

        if (!subtitle.isNullOrEmpty()) {
            Spacer(Modifier.height(3.dp))
            BasicText(
                text = subtitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                ),
            )
        }

        if (footer != null) {
            Spacer(Modifier.height(10.dp))
            footer()
        }
    }
}
