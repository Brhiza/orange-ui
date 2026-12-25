package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass

/**
 * OriginOS 7 悬浮液态玻璃底部输入栏（适用 AI 对话 / IM 回复 / 评论区，支持发送态与流式生成停止态切换）。
 */
@Composable
fun OrangeComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = OrangeTheme.strings.inputPlaceholder,
    isGenerating: Boolean = false,
    onStop: (() -> Unit)? = null,
    enabled: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    imeAction: ImeAction = ImeAction.Default,
    leadingAction: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val pillShape = remember { G2RoundedCornerShape(24.dp) }
    val arrowPath = remember { Path() }
    val canStop = enabled && isGenerating && onStop != null
    val canSend = enabled && (canStop || (!isGenerating && value.isNotBlank()))
    val textStyle = OrangeTheme.typography.body.merge(TextStyle(color = colors.textPrimary))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .orangeGlass(
                level = OrangeGlassLevel.L1,
                shape = pillShape,
                cornerRadius = 24.dp,
                backdropState = backdropState,
                interactiveSpecular = true,
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (leadingAction != null) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalOrangeContentColor provides colors.textPrimary) {
                    leadingAction()
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                BasicText(
                    text = placeholder,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textHint)),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                minLines = 1,
                maxLines = 4,
                textStyle = textStyle,
                cursorBrush = SolidColor(colors.primary),
                keyboardOptions = KeyboardOptions(imeAction = imeAction),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (!isGenerating && value.isNotBlank()) {
                            haptics.perform(OrangeHapticType.Confirm)
                            onSend()
                        }
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = placeholder },
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = if (isGenerating) strings.stop else strings.send
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = canSend,
                    onClick = {
                        if (isGenerating) {
                            haptics.perform(OrangeHapticType.Click)
                            onStop?.invoke()
                        } else {
                            haptics.perform(OrangeHapticType.Confirm)
                            onSend()
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .orangeLiquidPress(enabled = canSend, spec = OrangeLiquidSpec.Fab)
                    .clip(CircleShape)
                    .background(if (canSend) colors.primary else colors.buttonGrayFill)
                    .graphicsLayer { alpha = if (canSend) 1f else 0.55f },
                contentAlignment = Alignment.Center,
            ) {
                val iconColor = if (canSend) colors.onPrimary else colors.textTertiary
                Canvas(modifier = Modifier.size(16.dp)) {
                    if (isGenerating) {
                        val side = size.minDimension * 0.54f
                        val left = (size.width - side) * 0.5f
                        drawRoundRect(
                            color = iconColor,
                            topLeft = Offset(left, left),
                            size = Size(side, side),
                            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                        )
                    } else {
                        arrowPath.reset()
                        arrowPath.moveTo(size.width * 0.5f, size.height * 0.18f)
                        arrowPath.lineTo(size.width * 0.5f, size.height * 0.84f)
                        arrowPath.moveTo(size.width * 0.22f, size.height * 0.44f)
                        arrowPath.lineTo(size.width * 0.5f, size.height * 0.16f)
                        arrowPath.lineTo(size.width * 0.78f, size.height * 0.44f)
                        drawPath(
                            path = arrowPath,
                            color = iconColor,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            }
        }
    }
}
