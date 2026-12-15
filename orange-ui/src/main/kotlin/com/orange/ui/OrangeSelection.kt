package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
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
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val fill by animateColorAsState(
        targetValue = if (checked) colors.primary else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "checkbox_fill",
    )
    val border by animateColorAsState(
        targetValue = if (checked) colors.primary else colors.checkboxFrame,
        animationSpec = OrangeMotion.snappySpring(),
        label = "checkbox_border",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = OrangeMotion.snappySpring(),
        label = "checkbox_tick",
    )

    val clickMod = if (onCheckedChange != null) {
        Modifier.clickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Checkbox,
            onClick = {
                haptics.perform(OrangeHapticType.Tick)
                onCheckedChange(!checked)
            },
        )
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .size(22.dp)
            .semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                stateDescription = if (checked) "已选中" else "未选中"
            }
            .then(clickMod),
    ) {
        val r = 6.dp.toPx()
        drawRoundRect(
            color = fill,
            cornerRadius = CornerRadius(r, r),
        )
        drawRoundRect(
            color = border,
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = 1.6.dp.toPx()),
        )
        if (checkProgress > 0.05f) {
            val p = Path().apply {
                val x1 = size.width * 0.26f
                val y1 = size.height * 0.52f
                val x2 = size.width * 0.44f
                val y2 = size.height * 0.69f
                val x3 = size.width * 0.75f
                val y3 = size.height * 0.33f
                moveTo(x1, y1)
                if (checkProgress <= 0.5f) {
                    val t = checkProgress * 2f
                    lineTo(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t)
                } else {
                    val t = (checkProgress - 0.5f) * 2f
                    lineTo(x2, y2)
                    lineTo(x2 + (x3 - x2) * t, y2 + (y3 - y2) * t)
                }
            }
            drawPath(
                path = p,
                color = Color.White,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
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

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.RadioButton,
            onClick = {
                haptics.perform(OrangeHapticType.Tick)
                onClick()
            },
        )
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.42f)
            .size(22.dp)
            .semantics {
                this.selected = selected
                stateDescription = if (selected) "已选中" else "未选中"
            }
            .then(clickMod),
    ) {
        val stroke = 1.8.dp.toPx()
        drawCircle(
            color = ringColor,
            radius = size.minDimension / 2f - stroke / 2f,
            style = Stroke(width = stroke),
        )
        if (dotScale > 0.05f) {
            drawCircle(
                color = colors.primary,
                radius = (size.minDimension * 0.28f) * dotScale,
            )
        }
    }
}
