package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 多行文本编辑域：支持聚焦/报错弹簧边框、底部字数统计与工具按钮扩展槽。
 */
@Composable
fun OrangeTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    minLines: Int = 3,
    maxLines: Int = 6,
    maxLength: Int? = null,
    isError: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    footerActions: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val shape = remember { G2RoundedCornerShape(14.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.destructive
            focused -> colors.primary
            else -> Color.Transparent
        },
        animationSpec = OrangeMotion.snappySpring(),
        label = "orange_textarea_border",
    )
    val textStyle = OrangeTheme.typography.body.merge(TextStyle(color = colors.textPrimary))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .semantics {
                if (isError) error(errorText ?: strings.invalidInput)
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrEmpty()) {
            BasicText(
                text = label,
                style = OrangeTheme.typography.sectionHeader.merge(
                    TextStyle(color = if (isError) colors.destructive else colors.textSecondary),
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.inputSurface)
                .border(width = 1.4.dp, color = borderColor, shape = shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            val safeMinLines = minLines.coerceAtLeast(1)
            val safeMaxLines = maxLines.coerceAtLeast(safeMinLines)
            val desc = label ?: placeholder.takeIf { it.isNotEmpty() }
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    val clamped = if (maxLength != null && maxLength >= 0) next.takeCodePoints(maxLength) else next
                    onValueChange(clamped)
                },
                enabled = enabled,
                readOnly = readOnly,
                minLines = safeMinLines,
                maxLines = safeMaxLines,
                textStyle = textStyle,
                cursorBrush = SolidColor(if (isError) colors.destructive else colors.primary),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = (safeMinLines * 22).dp)
                    .semantics {
                        if (desc != null) contentDescription = desc
                    },
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            OrangeText(
                                text = placeholder,
                                color = colors.textHint,
                                style = OrangeTheme.typography.body,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            if (footerActions != null || maxLength != null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        footerActions?.invoke(this)
                    }
                    if (maxLength != null) {
                        BasicText(
                            text = "${orangeCodePointCount(value)}/$maxLength",
                            style = OrangeTheme.typography.caption.merge(
                                TextStyle(color = if (isError) colors.destructive else colors.textTertiary),
                            ),
                        )
                    }
                }
            }
        }

        val hintMsg = if (isError && !errorText.isNullOrEmpty()) errorText else supportingText
        AnimatedVisibility(visible = !hintMsg.isNullOrEmpty()) {
            OrangeText(
                text = hintMsg.orEmpty(),
                color = if (isError) colors.destructive else colors.textSecondary,
                style = OrangeTheme.typography.listSummary,
            )
        }
    }
}
