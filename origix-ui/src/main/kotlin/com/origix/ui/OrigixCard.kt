package com.origix.ui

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
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.OrigixMotion
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

/**
 * OriginOS 7 分组卡片容器（默认 G2 `12.dp` 圆角、浅色 `#FFFFFF` / 深色 `#202020`）。
 */
@Composable
fun OrigixCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = OrigixSpacing.CardCornerRadius,
    containerColor: Color = OrigixTheme.colors.cardSurface,
    pressedColor: Color = OrigixTheme.colors.cardPressed,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = OrigixSpacing.CardPaddingHorizontal,
        vertical = OrigixSpacing.CardPaddingVertical,
    ),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedBg by animateColorAsState(
        targetValue = if (onClick != null && isPressed) pressedColor else containerColor,
        animationSpec = OrigixMotion.snappySpring(),
        label = "origix_card_bg",
    )

    val clickModifier = if (onClick != null) {
        Modifier
            .origixLiquidPress(enabled = true, spec = OrigixLiquidSpec.Card)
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
fun OrigixGlassCard(
    modifier: Modifier = Modifier,
    level: OrigixGlassLevel = OrigixGlassLevel.L2,
    cornerRadius: Dp = OrigixSpacing.CardCornerRadius,
    backdropState: OrigixGlassBackdropState? = null,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = OrigixSpacing.CardPaddingHorizontal,
        vertical = OrigixSpacing.CardPaddingVertical,
    ),
    interactiveSpecular: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val touchModifier = if (onClick != null) {
        Modifier
            .origixLiquidPress(enabled = true, spec = OrigixLiquidSpec.Card)
            .origixTouchLight(scene = OrigixTouchLightScene.PANEL, shape = shape)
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
            .origixGlass(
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
