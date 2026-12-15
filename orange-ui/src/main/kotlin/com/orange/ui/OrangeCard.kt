package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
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
    cornerRadius: Dp = OrangeSpacing.CardCornerRadius,
    containerColor: Color = OrangeTheme.colors.cardSurface,
    pressedColor: Color = OrangeTheme.colors.cardPressed,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = OrangeSpacing.CardPaddingHorizontal,
        vertical = OrangeSpacing.CardPaddingVertical,
    ),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedBg by animateColorAsState(
        targetValue = if (onClick != null && isPressed) pressedColor else containerColor,
        animationSpec = OrangeMotion.snappySpring(),
        label = "orange_card_bg",
    )

    val clickModifier = if (onClick != null) {
        Modifier
            .orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Card)
            .orangeHoverFocus(
                cornerRadius = cornerRadius,
                hoverColor = colors.textPrimary.copy(alpha = 0.04f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(animatedBg)
            .then(clickModifier)
            .padding(contentPadding),
        content = content,
    )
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
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val touchModifier = if (onClick != null) {
        Modifier
            .orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Card)
            .orangeTouchLight(scene = OrangeTouchLightScene.PANEL, shape = shape)
            .orangeHoverFocus(
                cornerRadius = cornerRadius,
                hoverColor = colors.textPrimary.copy(alpha = 0.04f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .orangeGlass(
                level = level,
                shape = shape,
                cornerRadius = cornerRadius,
                backdropState = backdropState,
                interactiveSpecular = interactiveSpecular,
            )
            .then(touchModifier)
            .padding(contentPadding),
        content = content,
    )
}
