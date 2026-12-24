package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 标志性环形拇指开关（对应系统 `VMoveBoolButton`）。
 * 轨道采用低饱和高亮底色，拇指自带随状态变色的环形描边，切换时呈弹簧脉冲形变。
 */
@Composable
fun OrangeSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val interactionSource = if (onCheckedChange != null) remember { MutableInteractionSource() } else null
    val isPressed = if (interactionSource != null) {
        val pressedState by interactionSource.collectIsPressedAsState()
        pressedState
    } else {
        false
    }

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.switchTrackOn else colors.switchTrackOff,
        animationSpec = OrangeMotion.snappySpring(),
        label = "switch_track",
    )
    val ringColor by animateColorAsState(
        targetValue = if (checked) colors.switchRingOn else colors.switchRingOff,
        animationSpec = OrangeMotion.snappySpring(),
        label = "switch_ring",
    )
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = OrangeMotion.snappySpring(),
        label = "switch_progress",
    )
    val thumbExtraWidth by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = OrangeMotion.snappySpring(),
        label = "switch_stretch",
    )
    val stateDesc = if (checked) strings.on else strings.off

    val drawSwitch: @Composable (Modifier) -> Unit = { canvasMod ->
        Canvas(modifier = canvasMod.size(OrangeSpacing.SwitchWidth, OrangeSpacing.SwitchHeight)) {
            val trackRadius = size.height / 2f
            drawRoundRect(
                color = trackColor,
                cornerRadius = CornerRadius(trackRadius, trackRadius),
            )

            val thumbH = OrangeSpacing.SwitchThumbSize.toPx()
            val thumbW = thumbH + thumbExtraWidth.toPx()
            val padding = (size.height - thumbH) / 2f
            val startX = padding
            val endX = (size.width - padding - thumbW).coerceAtLeast(startX)
            val visualProgress = orangeMirrorFractionIfRtl(thumbProgress, isRtl)
            val thumbX = (startX + (endX - startX) * visualProgress).coerceIn(startX, endX)
            val thumbCorner = thumbH / 2f

            // 拇指内填充
            drawRoundRect(
                color = colors.switchThumb,
                topLeft = Offset(thumbX, padding),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbCorner, thumbCorner),
            )
            // OriginOS 7 环形描边
            val ringStroke = 2.5.dp.toPx()
            drawRoundRect(
                color = ringColor,
                topLeft = Offset(thumbX + ringStroke / 2f, padding + ringStroke / 2f),
                size = Size(thumbW - ringStroke, thumbH - ringStroke),
                cornerRadius = CornerRadius(thumbCorner, thumbCorner),
                style = Stroke(width = ringStroke),
            )
        }
    }

    if (onCheckedChange != null && interactionSource != null) {
        Box(
            modifier = modifier
                .orangeMinTouchTarget()
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .orangeHoverFocus(cornerRadius = OrangeSpacing.SwitchHeight / 2f, enabled = enabled)
                .semantics { stateDescription = stateDesc }
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Switch,
                    onValueChange = { next ->
                        haptics.perform(OrangeHapticType.Confirm)
                        onCheckedChange(next)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            drawSwitch(Modifier)
        }
    } else {
        drawSwitch(
            modifier
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .semantics {
                    role = Role.Switch
                    toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                    stateDescription = stateDesc
                },
        )
    }
}
