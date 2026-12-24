package com.orange.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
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

private val DefaultOrangeSurfaceShape: Shape = G2RoundedCornerShape(OrangeSpacing.CardCornerRadius)

private fun resolveSurfaceContentColor(
    color: Color,
    explicitContentColor: Color,
    primaryColor: Color,
    onPrimaryColor: Color,
    isDark: Boolean,
    fallbackContentColor: Color,
): Color = explicitContentColor.takeOrElse {
    when {
        color.alpha > 0.5f && color == primaryColor -> onPrimaryColor
        color.alpha > 0.8f && color.luminance() < 0.25f && !isDark -> Color.White
        else -> fallbackContentColor
    }
}

/**
 * OriginOS 7 通用容器平面（支持 G2 连续圆角、细描边、投影与 `LocalOrangeContentColor` 传播）。
 */
@Composable
fun OrangeSurface(
    modifier: Modifier = Modifier,
    shape: Shape = DefaultOrangeSurfaceShape,
    color: Color = OrangeTheme.colors.cardSurface,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val resolvedContentColor = resolveSurfaceContentColor(
        color = color,
        explicitContentColor = contentColor,
        primaryColor = colors.primary,
        onPrimaryColor = colors.onPrimary,
        isDark = OrangeTheme.isDark,
        fallbackContentColor = OrangeTheme.contentColor,
    )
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
    shape: Shape = DefaultOrangeSurfaceShape,
    color: Color = OrangeTheme.colors.cardSurface,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    useLiquidPress: Boolean = false,
    focusCornerRadius: Dp? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val resolvedContentColor = resolveSurfaceContentColor(
        color = color,
        explicitContentColor = contentColor,
        primaryColor = colors.primary,
        onPrimaryColor = colors.onPrimary,
        isDark = OrangeTheme.isDark,
        fallbackContentColor = OrangeTheme.contentColor,
    )
    val isPercentCorner = remember(shape, density) {
        shape is CornerBasedShape &&
            shape.topStart.toPx(Size(100f, 100f), density) != shape.topStart.toPx(Size(200f, 200f), density)
    }
    var minSidePx by remember { mutableFloatStateOf(0f) }
    val resolvedFocusRadius = focusCornerRadius ?: when (shape) {
        is CornerBasedShape -> with(density) {
            val refSize = if (isPercentCorner) Size(minSidePx, minSidePx) else Size.Zero
            shape.topStart.toPx(refSize, density).toDp()
        }
        else -> 0.dp
    }
    val sizeMod = if (focusCornerRadius == null && isPercentCorner) {
        Modifier.onSizeChanged { minSidePx = minOf(it.width, it.height).toFloat() }
    } else {
        Modifier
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
            .then(sizeMod)
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .then(pressScaleMod)
            .then(shadowMod)
            .clip(shape)
            .background(color, shape)
            .then(borderMod)
            .then(lightMod)
            .orangeHoverFocus(cornerRadius = resolvedFocusRadius, enabled = enabled)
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
