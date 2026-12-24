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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

/**
 * 灵感源自 OriginOS 原子组件的桌面/仪表盘状态磁贴卡片。
 */
@Composable
fun OrangeAtomTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    active: Boolean = false,
    enabled: Boolean = true,
    cornerRadius: Dp = 22.dp,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val interactive = onClick != null && enabled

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

    val pressScaleMod = if (interactive) {
        Modifier.orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Card)
    } else {
        Modifier
    }
    val innerClickMod = if (onClick != null) {
        Modifier
            .orangeTouchLight(scene = OrangeTouchLightScene.PANEL, shape = shape, enabled = if (enabled) null else false)
            .orangeHoverFocus(cornerRadius = cornerRadius, enabled = enabled)
            .semantics { this.selected = active }
            .clickable(
                enabled = enabled,
                role = Role.Button,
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
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .then(pressScaleMod)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .then(innerClickMod)
            .padding(16.dp),
    ) {
        CompositionLocalProvider(
            LocalOrangeContentColor provides if (active) colors.primary else colors.textPrimary,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OrangeText(
                    text = title,
                    color = if (active) colors.primary else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.label,
                    modifier = Modifier.weight(1f),
                )
                if (trailing != null) {
                    Spacer(Modifier.width(8.dp))
                    trailing()
                }
            }

            Spacer(Modifier.height(10.dp))

            OrangeText(
                text = value,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.headline.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
            )

            if (!subtitle.isNullOrEmpty()) {
                Spacer(Modifier.height(3.dp))
                OrangeText(
                    text = subtitle,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary,
                )
            }

            if (footer != null) {
                Spacer(Modifier.height(10.dp))
                footer()
            }
        }
    }
}
