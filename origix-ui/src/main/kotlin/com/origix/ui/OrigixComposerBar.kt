package com.origix.ui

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass

/**
 * OriginOS 7 悬浮液态玻璃底部输入栏（适用 AI 对话 / IM 回复 / 评论区，支持发送态与流式生成停止态切换）。
 */
@Composable
fun OrigixComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "输入内容...",
    isGenerating: Boolean = false,
    onStop: (() -> Unit)? = null,
    enabled: Boolean = true,
    backdropState: OrigixGlassBackdropState? = null,
    leadingAction: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val pillShape = remember { G2RoundedCornerShape(24.dp) }
    val canSend = enabled && (isGenerating || value.isNotBlank())
    val textStyle = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .origixGlass(
                level = OrigixGlassLevel.L1,
                shape = pillShape,
                cornerRadius = 24.dp,
                backdropState = backdropState,
                interactiveSpecular = true,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (leadingAction != null) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center,
            ) {
                leadingAction()
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 38.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                BasicText(
                    text = placeholder,
                    style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textHint)),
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
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (!isGenerating && value.isNotBlank()) {
                            haptics.perform(OrigixHapticType.Confirm)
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
                .size(38.dp)
                .clip(CircleShape)
                .background(if (canSend) colors.primary else colors.buttonGrayFill)
                .origixLiquidPress(enabled = canSend, spec = OrigixLiquidSpec.Fab)
                .alpha(if (canSend) 1f else 0.55f)
                .semantics {
                    role = Role.Button
                    contentDescription = if (isGenerating) "停止生成" else "发送"
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = canSend,
                    onClick = {
                        if (isGenerating) {
                            haptics.perform(OrigixHapticType.Click)
                            onStop?.invoke()
                        } else {
                            haptics.perform(OrigixHapticType.Confirm)
                            onSend()
                        }
                    },
                ),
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
                    val arrow = Path().apply {
                        moveTo(size.width * 0.5f, size.height * 0.18f)
                        lineTo(size.width * 0.5f, size.height * 0.84f)
                        moveTo(size.width * 0.22f, size.height * 0.44f)
                        lineTo(size.width * 0.5f, size.height * 0.16f)
                        lineTo(size.width * 0.78f, size.height * 0.44f)
                    }
                    drawPath(
                        path = arrow,
                        color = iconColor,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }
    }
}
