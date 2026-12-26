package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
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
import com.orange.core.theme.orangeAccessibleOnColor
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

enum class OrangeButtonStyle {
    Primary,
    Secondary,
    Destructive,
    Glass,
    Outlined,
    Ghost,
}

enum class OrangeButtonSize(
    val minHeight: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
) {
    Small(32.dp, 12.dp, 6.dp),
    Medium(40.dp, 16.dp, 9.dp),
    Large(46.dp, 20.dp, 12.dp),
}

/**
 * OriginOS 7 按钮控件（支持流体按压缩放、点触光波反馈、自动 `LocalOrangeContentColor` 传播）。
 */
@Composable
fun OrangeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrangeButtonStyle = OrangeButtonStyle.Primary,
    enabled: Boolean = true,
    cornerRadius: Dp = OrangeTheme.shapes.button,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    minHeight: Dp = 44.dp,
    minWidth: Dp = 0.dp,
    containerColor: Color? = null,
    disabledContainerColor: Color? = null,
    border: BorderStroke? = null,
    loading: Boolean = false,
    contentColor: Color? = null,
    disabledContentColor: Color? = null,
    size: OrangeButtonSize? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val resolvedMinHeight = size?.minHeight ?: minHeight
    val resolvedPadding = size?.let {
        PaddingValues(horizontal = it.horizontalPadding, vertical = it.verticalPadding)
    } ?: contentPadding
    val clickable = enabled && !loading
    val activeBgColor = containerColor ?: when (style) {
        OrangeButtonStyle.Primary -> colors.primary
        OrangeButtonStyle.Secondary -> colors.buttonGrayFill
        OrangeButtonStyle.Destructive -> colors.buttonGrayFill
        OrangeButtonStyle.Glass, OrangeButtonStyle.Outlined, OrangeButtonStyle.Ghost -> Color.Transparent
    }
    val useDisabledOverride = !enabled && !loading && disabledContainerColor != null
    val bgColor = if (useDisabledOverride) disabledContainerColor ?: activeBgColor else activeBgColor
    val glassModifier = if (style == OrangeButtonStyle.Glass && containerColor == null && !useDisabledOverride) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = cornerRadius)
    } else {
        Modifier.background(bgColor)
    }
    val resolvedBorder = border ?: if (style == OrangeButtonStyle.Outlined) {
        BorderStroke(1.dp, colors.divider)
    } else {
        null
    }
    val borderMod = if (resolvedBorder != null) Modifier.border(resolvedBorder, shape) else Modifier
    val hasDisabledVisualOverride = disabledContainerColor != null || disabledContentColor != null
    val alphaMod = if (enabled || loading || hasDisabledVisualOverride) 1f else ORANGE_DISABLED_ALPHA
    val activeContentColor = contentColor ?: when (style) {
        OrangeButtonStyle.Primary -> orangeAccessibleOnColor(activeBgColor)
        OrangeButtonStyle.Secondary -> colors.buttonGrayText
        OrangeButtonStyle.Destructive -> colors.destructive
        OrangeButtonStyle.Glass, OrangeButtonStyle.Outlined -> colors.textPrimary
        OrangeButtonStyle.Ghost -> colors.primary
    }
    val defaultContentColor = if (!enabled && !loading && disabledContentColor != null) {
        disabledContentColor
    } else {
        activeContentColor
    }

    Box(
        modifier = modifier
            .orangeMinTouchTarget(minHeight = OrangeSpacing.MinTouchTarget)
            .orangeHoverFocus(cornerRadius = cornerRadius, enabled = clickable)
            .clickable(
                enabled = clickable,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Row(
            modifier = Modifier
                .alpha(alphaMod)
                .defaultMinSize(minWidth = minWidth, minHeight = resolvedMinHeight)
                .orangeLiquidPress(enabled = clickable, spec = OrangeLiquidSpec.Button)
                .clip(shape)
                .then(glassModifier)
                .then(borderMod)
                .orangeTouchLight(
                    scene = OrangeTouchLightScene.BUTTON,
                    shape = shape,
                    enabled = if (clickable) null else false,
                )
                .padding(resolvedPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalOrangeContentColor provides defaultContentColor) {
                if (loading) {
                    OrangeCircularProgressIndicator(
                        size = 15.dp,
                        strokeWidth = 1.6.dp,
                        color = defaultContentColor,
                        trackColor = defaultContentColor.copy(alpha = 0.25f),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                content()
            }
        }
    }
}

@Composable
fun OrangeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OrangeButtonStyle = OrangeButtonStyle.Primary,
    enabled: Boolean = true,
    cornerRadius: Dp = OrangeTheme.shapes.button,
    minHeight: Dp = 44.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    containerColor: Color? = null,
    contentColor: Color? = null,
    loading: Boolean = false,
    minWidth: Dp = 0.dp,
    disabledContainerColor: Color? = null,
    disabledContentColor: Color? = null,
    border: BorderStroke? = null,
    size: OrangeButtonSize? = null,
) {
    val colors = OrangeTheme.colors
    val activeBgColor = containerColor ?: when (style) {
        OrangeButtonStyle.Primary -> colors.primary
        OrangeButtonStyle.Secondary -> colors.buttonGrayFill
        OrangeButtonStyle.Destructive -> colors.buttonGrayFill
        OrangeButtonStyle.Glass, OrangeButtonStyle.Outlined, OrangeButtonStyle.Ghost -> Color.Transparent
    }
    val textColor = contentColor ?: when (style) {
        OrangeButtonStyle.Primary -> orangeAccessibleOnColor(activeBgColor)
        OrangeButtonStyle.Secondary -> colors.buttonGrayText
        OrangeButtonStyle.Destructive -> colors.destructive
        OrangeButtonStyle.Glass, OrangeButtonStyle.Outlined -> colors.textPrimary
        OrangeButtonStyle.Ghost -> colors.primary
    }
    OrangeButton(
        onClick = onClick,
        modifier = modifier,
        style = style,
        enabled = enabled,
        cornerRadius = cornerRadius,
        contentPadding = contentPadding,
        minHeight = minHeight,
        minWidth = minWidth,
        containerColor = containerColor,
        disabledContainerColor = disabledContainerColor,
        border = border,
        loading = loading,
        contentColor = textColor,
        disabledContentColor = disabledContentColor,
        size = size,
    ) {
        OrangeText(
            text = text,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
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
    selected: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    badgeColor: Color? = null,
    badgeBorderColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }
    val bgMod = if (useGlass && containerColor == null) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = size / 2f)
            .background(if (selected) colors.primary.copy(alpha = 0.14f) else Color.Transparent)
    } else {
        val fill = containerColor ?: if (selected) colors.primary.copy(alpha = 0.14f) else colors.buttonGrayFill
        Modifier.background(fill)
    }
    val borderMod = if (border != null) Modifier.border(border, shape) else Modifier
    val resolvedContentColor = if (contentColor != Color.Unspecified) {
        contentColor
    } else if (selected) {
        colors.primary
    } else {
        colors.textPrimary
    }
    val selectedSem = if (selected) Modifier.semantics { this.selected = true } else Modifier

    Box(
        modifier = modifier
            .orangeMinTouchTarget()
            .then(selectedSem)
            .orangeHoverFocus(cornerRadius = size / 2f, enabled = enabled)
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
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .size(size)
                .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Toolbar)
                .clip(shape)
                .then(bgMod)
                .then(borderMod)
                .orangeTouchLight(
                    scene = OrangeTouchLightScene.BUTTON,
                    shape = shape,
                    enabled = if (enabled) null else false,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalOrangeContentColor provides resolvedContentColor) {
                content()
            }
            if (badgeColor != null) {
                val dotBorder = if (badgeBorderColor != null) {
                    Modifier.border(0.8.dp, badgeBorderColor, CircleShape)
                } else {
                    Modifier
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(6.dp)
                        .background(badgeColor, CircleShape)
                        .then(dotBorder),
                )
            }
        }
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
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }
    val bgMod = if (useGlass && containerColor == null) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = size / 2f)
    } else {
        Modifier.background(containerColor ?: colors.primary)
    }
    val resolvedContentColor = contentColor ?: if (useGlass && containerColor == null) {
        colors.textPrimary
    } else {
        colors.onPrimary
    }

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .size(size)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Fab)
            .clip(shape)
            .then(bgMod)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = if (enabled) null else false)
            .orangeHoverFocus(cornerRadius = size / 2f, enabled = enabled)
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
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides resolvedContentColor, content = content)
    }
}

/**
 * OriginOS 7 扩展悬浮动作按钮（图标 + 文案胶囊，支持收起为圆形 FAB）。
 */
@Composable
fun OrangeExtendedFloatingActionButton(
    text: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    enabled: Boolean = true,
    useGlass: Boolean = false,
    height: Dp = OrangeSpacing.FloatingBarHeight,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(height) { G2RoundedCornerShape(height / 2f) }
    val bgMod = if (useGlass && containerColor == null) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = height / 2f)
    } else {
        Modifier.background(containerColor ?: colors.primary)
    }
    val resolvedContentColor = contentColor ?: if (useGlass && containerColor == null) {
        colors.textPrimary
    } else {
        colors.onPrimary
    }
    val horizontalPad by animateDpAsState(
        targetValue = if (expanded && text.isNotEmpty()) 18.dp else 0.dp,
        animationSpec = OrangeMotion.snappySpring(),
        label = "efab_hpad",
    )

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .defaultMinSize(minWidth = height, minHeight = height)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Fab)
            .clip(shape)
            .then(bgMod)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = if (enabled) null else false)
            .orangeHoverFocus(cornerRadius = height / 2f, enabled = enabled)
            .semantics {
                if (!expanded && text.isNotEmpty()) contentDescription = text
            }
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
            .padding(horizontal = horizontalPad),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides resolvedContentColor) {
            icon()
            AnimatedVisibility(visible = expanded && text.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    OrangeText(
                        text = text,
                        color = resolvedContentColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.button,
                    )
                }
            }
        }
    }
}
