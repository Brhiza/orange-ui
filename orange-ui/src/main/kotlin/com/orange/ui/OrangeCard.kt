package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

/**
 * OriginOS 7 分组卡片容器（默认 G2 `12.dp` 圆角、浅色 `#FFFFFF` / 深色 `#202020`）。
 */
@Composable
fun OrangeCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = OrangeTheme.shapes.card,
    containerColor: Color = OrangeTheme.colors.cardSurface,
    pressedColor: Color = OrangeTheme.colors.cardPressed,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = OrangeSpacing.CardPaddingHorizontal,
        vertical = OrangeSpacing.CardPaddingVertical,
    ),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    border: BorderStroke? = null,
    hairlineBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val interactive = onClick != null && enabled
    val interactionSource = if (onClick != null) remember { MutableInteractionSource() } else null
    val isPressed = if (interactionSource != null) {
        val pressedState by interactionSource.collectIsPressedAsState()
        pressedState
    } else {
        false
    }
    val bgModifier = if (onClick != null) {
        val animatedBg by animateColorAsState(
            targetValue = if (interactive && isPressed) pressedColor else containerColor,
            animationSpec = OrangeMotion.snappySpring(),
            label = "orange_card_bg",
        )
        Modifier.background(animatedBg)
    } else {
        Modifier.background(containerColor)
    }

    val pressScaleMod = if (interactive) {
        Modifier.orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Card)
    } else {
        Modifier
    }
    val innerInteractMod = if (onClick != null && interactionSource != null) {
        Modifier
            .orangeTouchLight(
                scene = OrangeTouchLightScene.PANEL,
                shape = shape,
                enabled = if (enabled) null else false,
            )
            .orangeHoverFocus(cornerRadius = cornerRadius, enabled = enabled)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            )
    } else {
        Modifier
    }

    val resolvedBorder = border ?: if (hairlineBorder) BorderStroke(0.5.dp, colors.hairline) else null
    Column(
        modifier = modifier
            .alpha(if (enabled || onClick == null) 1f else ORANGE_DISABLED_ALPHA)
            .then(pressScaleMod)
            .clip(shape)
            .then(bgModifier)
            .then(if (resolvedBorder != null) Modifier.border(resolvedBorder, shape) else Modifier)
            .then(innerInteractMod)
            .padding(contentPadding),
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides colors.textPrimary) {
            content()
        }
    }
}

/**
 * 搭载实时液态玻璃与点触光感的悬浮卡片容器。
 */
@Composable
fun OrangeGlassCard(
    modifier: Modifier = Modifier,
    level: OrangeGlassLevel = OrangeGlassLevel.L2,
    cornerRadius: Dp = OrangeSpacing.CardCornerRadius,
    backdropState: OrangeGlassBackdropState? = null,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = OrangeSpacing.CardPaddingHorizontal,
        vertical = OrangeSpacing.CardPaddingVertical,
    ),
    interactiveSpecular: Boolean = true,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val interactive = onClick != null && enabled
    val pressScaleMod = if (interactive) {
        Modifier.orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Card)
    } else {
        Modifier
    }
    val innerTouchMod = if (onClick != null) {
        Modifier
            .orangeTouchLight(scene = OrangeTouchLightScene.PANEL, shape = shape, enabled = if (enabled) null else false)
            .orangeHoverFocus(cornerRadius = cornerRadius, enabled = enabled)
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
            .alpha(if (enabled || onClick == null) 1f else 0.48f)
            .then(pressScaleMod)
            .orangeGlass(
                level = level,
                shape = shape,
                cornerRadius = cornerRadius,
                backdropState = backdropState,
                interactiveSpecular = interactiveSpecular && enabled,
            )
            .then(innerTouchMod)
            .padding(contentPadding),
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides colors.textPrimary) {
            content()
        }
    }
}
