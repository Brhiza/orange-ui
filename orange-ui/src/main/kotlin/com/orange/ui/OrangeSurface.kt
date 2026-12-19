package com.orange.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.Role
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

/**
 * OriginOS 7 通用容器平面（支持 G2 连续圆角、细描边、投影与 `LocalOrangeContentColor` 传播）。
 */
@Composable
fun OrangeSurface(
    modifier: Modifier = Modifier,
    shape: Shape = G2RoundedCornerShape(OrangeSpacing.CardCornerRadius),
    color: Color = OrangeTheme.colors.cardSurface,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val resolvedContentColor = contentColor.takeOrElse {
        if (color.alpha > 0.5f && color == colors.primary) colors.onPrimary else OrangeTheme.contentColor
    }
    val shadowMod = if (shadowElevation > 0.dp) {
        Modifier.shadow(elevation = shadowElevation, shape = shape, clip = false)
    } else {
        Modifier
    }
    val borderMod = if (border != null) Modifier.border(border, shape) else Modifier
    Box(
        modifier = modifier
            .then(shadowMod)
            .clip(shape)
            .background(color, shape)
            .then(borderMod),
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides resolvedContentColor, content = content)
    }
}

/**
 * OriginOS 7 可点击容器平面（支持可选流体按压与点触光感）。
 */
@Composable
fun OrangeSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = G2RoundedCornerShape(OrangeSpacing.CardCornerRadius),
    color: Color = OrangeTheme.colors.cardSurface,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    useLiquidPress: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val resolvedContentColor = contentColor.takeOrElse {
        when {
            color == colors.primary -> colors.onPrimary
            color.alpha > 0.8f && color.luminance() < 0.25f && !OrangeTheme.isDark -> Color.White
            else -> OrangeTheme.contentColor
        }
    }
    val shadowMod = if (shadowElevation > 0.dp) {
        Modifier.shadow(elevation = shadowElevation, shape = shape, clip = false)
    } else {
        Modifier
    }
    val borderMod = if (border != null) Modifier.border(border, shape) else Modifier
    val pressScaleMod = if (useLiquidPress) {
        Modifier.orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Button)
    } else {
        Modifier
    }
    val lightMod = if (useLiquidPress) {
        Modifier.orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = if (enabled) null else false)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.48f)
            .then(pressScaleMod)
            .then(shadowMod)
            .clip(shape)
            .background(color, shape)
            .then(borderMod)
            .then(lightMod)
            .orangeHoverFocus(cornerRadius = OrangeSpacing.CardCornerRadius, enabled = enabled)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides resolvedContentColor, content = content)
    }
}
