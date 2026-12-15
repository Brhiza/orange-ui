package com.origix.ui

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
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

enum class OrigixButtonStyle {
    Primary,
    Secondary,
    Destructive,
    Glass,
}

/**
 * OriginOS 7 按钮控件（支持流体按压缩放与点触光波反馈）。
 */
@Composable
fun OrigixButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrigixButtonStyle = OrigixButtonStyle.Primary,
    enabled: Boolean = true,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val bgColor = when (style) {
        OrigixButtonStyle.Primary -> colors.primary
        OrigixButtonStyle.Secondary -> colors.buttonGrayFill
        OrigixButtonStyle.Destructive -> colors.buttonGrayFill
        OrigixButtonStyle.Glass -> Color.Transparent
    }
    val glassModifier = if (style == OrigixButtonStyle.Glass) {
        Modifier.origixGlass(level = OrigixGlassLevel.L1, shape = shape, cornerRadius = cornerRadius)
    } else {
        Modifier.background(bgColor)
    }

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .then(glassModifier)
            .origixLiquidPress(enabled = enabled, spec = OrigixLiquidSpec.Button)
            .origixTouchLight(scene = OrigixTouchLightScene.BUTTON, shape = shape, enabled = enabled)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrigixHapticType.Click)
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
fun OrigixButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrigixButtonStyle = OrigixButtonStyle.Primary,
    enabled: Boolean = true,
    cornerRadius: Dp = 22.dp,
) {
    val colors = OrigixTheme.colors
    val textColor = when (style) {
        OrigixButtonStyle.Primary -> colors.onPrimary
        OrigixButtonStyle.Secondary -> colors.buttonGrayText
        OrigixButtonStyle.Destructive -> colors.destructive
        OrigixButtonStyle.Glass -> colors.textPrimary
    }
    OrigixButton(
        onClick = onClick,
        modifier = modifier,
        style = style,
        enabled = enabled,
        cornerRadius = cornerRadius,
    ) {
        BasicText(
            text = text,
            style = OrigixTheme.typography.button.merge(TextStyle(color = textColor)),
        )
    }
}

/**
 * 顶栏 / 悬浮操作胶囊图标按钮（默认 `38.dp × 38.dp`）。
 */
@Composable
fun OrigixIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = OrigixSpacing.ToolbarButtonSize,
    useGlass: Boolean = true,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val haptics = rememberOrigixHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }
    val bgMod = if (useGlass) {
        Modifier.origixGlass(level = OrigixGlassLevel.L1, shape = shape, cornerRadius = size / 2f)
    } else {
        Modifier.background(OrigixTheme.colors.buttonGrayFill)
    }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .size(size)
            .clip(shape)
            .then(bgMod)
            .origixLiquidPress(enabled = enabled, spec = OrigixLiquidSpec.Toolbar)
            .origixTouchLight(scene = OrigixTouchLightScene.BUTTON, shape = shape, enabled = enabled)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrigixHapticType.Click)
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
fun OrigixFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    useGlass: Boolean = false,
    content: @Composable () -> Unit,
) {
    val haptics = rememberOrigixHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }
    val bgMod = if (useGlass) {
        Modifier.origixGlass(level = OrigixGlassLevel.L1, shape = shape, cornerRadius = size / 2f)
    } else {
        Modifier.background(OrigixTheme.colors.primary)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(bgMod)
            .origixLiquidPress(enabled = true, spec = OrigixLiquidSpec.Fab)
            .origixTouchLight(scene = OrigixTouchLightScene.BUTTON, shape = shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrigixHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
