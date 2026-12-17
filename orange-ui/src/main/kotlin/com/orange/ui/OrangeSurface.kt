package com.orange.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

/**
 * OriginOS 7 通用容器平面（支持 G2 连续圆角、细描边与投影，零 Material 3 依赖）。
 */
@Composable
fun OrangeSurface(
    modifier: Modifier = Modifier,
    shape: Shape = G2RoundedCornerShape(OrangeSpacing.CardCornerRadius),
    color: Color = OrangeTheme.colors.cardSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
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
        content()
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
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    useLiquidPress: Boolean = false,
    content: @Composable () -> Unit,
) {
    val haptics = rememberOrangeHaptics()
    val shadowMod = if (shadowElevation > 0.dp) {
        Modifier.shadow(elevation = shadowElevation, shape = shape, clip = false)
    } else {
        Modifier
    }
    val borderMod = if (border != null) Modifier.border(border, shape) else Modifier
    val pressMod = if (useLiquidPress) {
        Modifier
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Button)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = enabled)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(shadowMod)
            .clip(shape)
            .background(color, shape)
            .then(borderMod)
            .then(pressMod)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        propagateMinConstraints = true,
    ) {
        content()
    }
}
