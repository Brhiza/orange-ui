package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 圆角复选框。
 */
@Composable
fun OrangeCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OrangeTriStateCheckbox(
        state = if (checked) ToggleableState.On else ToggleableState.Off,
        onClick = if (onCheckedChange != null) {
            { onCheckedChange(!checked) }
        } else {
            null
        },
        modifier = modifier,
        enabled = enabled,
    )
}

/**
 * OriginOS 7 三态圆角复选框（支持 `On` / `Off` / `Indeterminate` 半选，适用于列表全选与树形节点）。
 */
@Composable
fun OrangeTriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val isActive = state != ToggleableState.Off
    val fill by animateColorAsState(
        targetValue = if (isActive) colors.primary else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "checkbox_fill",
    )
    val border by animateColorAsState(
        targetValue = if (isActive) colors.primary else colors.checkboxFrame,
        animationSpec = OrangeMotion.snappySpring(),
        label = "checkbox_border",
    )
    val markProgress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = OrangeMotion.snappySpring(),
        label = "checkbox_mark",
    )
    val tickPath = remember { Path() }

    val stateDesc = when (state) {
        ToggleableState.On -> strings.selected
        ToggleableState.Indeterminate -> strings.indeterminateState
        ToggleableState.Off -> strings.unselected
    }
    val drawCheckbox: @Composable (Modifier) -> Unit = { canvasMod ->
        Canvas(modifier = canvasMod.size(22.dp)) {
            val r = 6.dp.toPx()
            val stroke = 1.6.dp.toPx()
            val halfStroke = stroke * 0.5f
            drawRoundRect(
                color = fill,
                cornerRadius = CornerRadius(r, r),
            )
            drawRoundRect(
                color = border,
                topLeft = Offset(halfStroke, halfStroke),
                size = Size((size.width - stroke).coerceAtLeast(0f), (size.height - stroke).coerceAtLeast(0f)),
                cornerRadius = CornerRadius((r - halfStroke).coerceAtLeast(0f), (r - halfStroke).coerceAtLeast(0f)),
                style = Stroke(width = stroke),
            )
            if (markProgress > 0.05f) {
                if (state == ToggleableState.Indeterminate) {
                    val halfLen = size.width * 0.24f * markProgress
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    drawLine(
                        color = colors.onPrimary,
                        start = Offset(cx - halfLen, cy),
                        end = Offset(cx + halfLen, cy),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                } else {
                    tickPath.reset()
                    val x1 = size.width * 0.26f
                    val y1 = size.height * 0.52f
                    val x2 = size.width * 0.44f
                    val y2 = size.height * 0.69f
                    val x3 = size.width * 0.75f
                    val y3 = size.height * 0.33f
                    tickPath.moveTo(x1, y1)
                    if (markProgress <= 0.5f) {
                        val t = markProgress * 2f
                        tickPath.lineTo(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t)
                    } else {
                        val t = (markProgress - 0.5f) * 2f
                        tickPath.lineTo(x2, y2)
                        tickPath.lineTo(x2 + (x3 - x2) * t, y2 + (y3 - y2) * t)
                    }
                    drawPath(
                        path = tickPath,
                        color = colors.onPrimary,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
    }

    if (onClick != null) {
        Box(
            modifier = modifier
                .orangeMinTouchTarget()
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .orangeHoverFocus(cornerRadius = 6.dp, enabled = enabled)
                .semantics {
                    stateDescription = stateDesc
                }
                .triStateToggleable(
                    state = state,
                    enabled = enabled,
                    role = Role.Checkbox,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrangeHapticType.Tick)
                        onClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            drawCheckbox(Modifier)
        }
    } else {
        drawCheckbox(
            modifier
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .semantics {
                    role = Role.Checkbox
                    toggleableState = state
                    stateDescription = stateDesc
                },
        )
    }
}

/**
 * OriginOS 7 单选圆钮。
 */
@Composable
fun OrangeRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val ringColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.checkboxFrame,
        animationSpec = OrangeMotion.snappySpring(),
        label = "radio_ring",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = OrangeMotion.defaultSpring(),
        label = "radio_dot",
    )

    val stateDesc = if (selected) strings.selected else strings.unselected
    val drawRadio: @Composable (Modifier) -> Unit = { canvasMod ->
        Canvas(modifier = canvasMod.size(22.dp)) {
            val stroke = 1.8.dp.toPx()
            drawCircle(
                color = ringColor,
                radius = size.minDimension / 2f - stroke / 2f,
                style = Stroke(width = stroke),
            )
            if (dotScale > 0.05f) {
                drawCircle(
                    color = colors.primary,
                    radius = (size.minDimension * 0.28f) * dotScale.coerceIn(0f, 1.15f),
                )
            }
        }
    }

    if (onClick != null) {
        Box(
            modifier = modifier
                .orangeMinTouchTarget()
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .orangeHoverFocus(cornerRadius = 11.dp, enabled = enabled)
                .semantics {
                    this.selected = selected
                    stateDescription = stateDesc
                }
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.RadioButton,
                    onClick = {
                        haptics.perform(OrangeHapticType.Tick)
                        onClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            drawRadio(Modifier)
        }
    } else {
        drawRadio(
            modifier
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .semantics {
                    role = Role.RadioButton
                    this.selected = selected
                    stateDescription = stateDesc
                },
        )
    }
}
