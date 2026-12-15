package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

enum class OrangeButtonStyle {
    Primary,
    Secondary,
    Destructive,
    Glass,
}

/**
 * OriginOS 7 按钮控件（支持流体按压缩放与点触光波反馈）。
 */
@Composable
fun OrangeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrangeButtonStyle = OrangeButtonStyle.Primary,
    enabled: Boolean = true,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val bgColor = when (style) {
        OrangeButtonStyle.Primary -> colors.primary
        OrangeButtonStyle.Secondary -> colors.buttonGrayFill
        OrangeButtonStyle.Destructive -> colors.buttonGrayFill
        OrangeButtonStyle.Glass -> Color.Transparent
    }
    val glassModifier = if (style == OrangeButtonStyle.Glass) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = cornerRadius)
    } else {
        Modifier.background(bgColor)
    }

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .then(glassModifier)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Button)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = enabled)
            .orangeHoverFocus(
                cornerRadius = cornerRadius,
                hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
                enabled = enabled,
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun OrangeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrangeButtonStyle = OrangeButtonStyle.Primary,
    enabled: Boolean = true,
    cornerRadius: Dp = 22.dp,
) {
    val colors = OrangeTheme.colors
    val textColor = when (style) {
        OrangeButtonStyle.Primary -> colors.onPrimary
        OrangeButtonStyle.Secondary -> colors.buttonGrayText
        OrangeButtonStyle.Destructive -> colors.destructive
        OrangeButtonStyle.Glass -> colors.textPrimary
    }
    OrangeButton(
        onClick = onClick,
        modifier = modifier,
        style = style,
        enabled = enabled,
        cornerRadius = cornerRadius,
    ) {
        BasicText(
            text = text,
            style = OrangeTheme.typography.button.merge(TextStyle(color = textColor)),
        )
    }
}

/**
 * 顶栏 / 悬浮操作胶囊图标按钮（默认 `38.dp × 38.dp`）。
 */
@Composable
fun OrangeIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = OrangeSpacing.ToolbarButtonSize,
    useGlass: Boolean = true,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }
    val bgMod = if (useGlass) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = size / 2f)
    } else {
        Modifier.background(colors.buttonGrayFill)
    }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .size(size)
            .clip(shape)
            .then(bgMod)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Toolbar)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = enabled)
            .orangeHoverFocus(
                cornerRadius = size / 2f,
                hoverColor = colors.textPrimary.copy(alpha = 0.06f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
                enabled = enabled,
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * OriginOS 7 悬浮动作按钮（FAB，L1 液态玻璃或主蓝，按压放大 `1.08x`）。
 */
@Composable
fun OrangeFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    useGlass: Boolean = false,
    content: @Composable () -> Unit,
) {
    val haptics = rememberOrangeHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }
    val bgMod = if (useGlass) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = size / 2f)
    } else {
        Modifier.background(OrangeTheme.colors.primary)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(bgMod)
            .orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Fab)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
