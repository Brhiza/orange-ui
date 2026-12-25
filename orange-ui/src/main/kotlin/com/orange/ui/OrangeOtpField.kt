package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

internal fun sanitizeOtpInput(raw: String, length: Int, digitsOnly: Boolean = true): String {
    val safeLen = length.coerceIn(1, 12)
    val filtered = if (digitsOnly) raw.filter { it.isDigit() } else raw.filter { !it.isWhitespace() }
    return filtered.take(safeLen)
}

/**
 * OriginOS 7 验证码 / PIN 分格输入框（单隐式输入框天然兼容系统短信填充与整串粘贴）。
 */
@Composable
fun OrangeOtpField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    digitsOnly: Boolean = true,
    masked: Boolean = false,
    isError: Boolean = false,
    errorText: String? = null,
    enabled: Boolean = true,
    onComplete: ((String) -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val isZh = strings.isChineseLocale()
    val haptics = rememberOrangeHaptics()
    val keyboardController = LocalSoftwareKeyboardController.current
    val latestOnComplete by rememberUpdatedState(onComplete)
    val cellCount = length.coerceIn(1, 12)
    val sanitized = remember(value, cellCount, digitsOnly) { sanitizeOtpInput(value, cellCount, digitsOnly) }
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val cellShape = remember { G2RoundedCornerShape(12.dp) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .semantics {
                if (isError) error(errorText ?: strings.invalidCode)
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled,
                    onClick = {
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            BasicTextField(
                value = sanitized,
                onValueChange = { raw ->
                    val next = sanitizeOtpInput(raw, cellCount, digitsOnly)
                    if (next != sanitized) {
                        haptics.perform(OrangeHapticType.Tick)
                        onValueChange(next)
                        if (next.length == cellCount && sanitized.length < cellCount) {
                            haptics.perform(OrangeHapticType.Confirm)
                            latestOnComplete?.invoke(next)
                        }
                    }
                },
                enabled = enabled,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = orangeResolveOtpKeyboardType(digitsOnly, masked),
                    imeAction = imeAction,
                ),
                keyboardActions = keyboardActions,
                visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(color = Color.Transparent, fontSize = 1.sp),
                cursorBrush = SolidColor(Color.Transparent),
                interactionSource = interactionSource,
                modifier = Modifier
                    .size(1.dp)
                    .focusRequester(focusRequester)
                    .semantics {
                        contentDescription = when {
                            isZh && masked -> "密码输入框"
                            isZh -> "验证码输入框"
                            masked -> "PIN input"
                            else -> "Verification code input"
                        }
                        stateDescription = if (isZh) {
                            "已输入 ${sanitized.length}/$cellCount 位"
                        } else {
                            "${sanitized.length}/$cellCount"
                        }
                        if (masked) password()
                    },
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (index in 0 until cellCount) {
                        val ch = sanitized.getOrNull(index)
                        val isCurrent = focused && index == sanitized.length.coerceAtMost(cellCount - 1)
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                isError -> colors.destructive
                                isCurrent -> colors.primary
                                ch != null -> colors.divider
                                else -> Color.Transparent
                            },
                            animationSpec = OrangeMotion.snappySpring(),
                            label = "otp_cell_border_$index",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .clip(cellShape)
                                .background(colors.inputSurface)
                                .border(width = 1.5.dp, color = borderColor, shape = cellShape)
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (ch != null) {
                                if (masked) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(colors.textPrimary),
                                    )
                                } else {
                                    BasicText(
                                        text = ch.toString(),
                                        style = OrangeTheme.typography.largeTitle.merge(
                                            TextStyle(
                                                color = colors.textPrimary,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                    )
                                }
                            } else if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(20.dp)
                                        .background(colors.primary),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isError && !errorText.isNullOrEmpty()) {
            BasicText(
                text = errorText,
                style = OrangeTheme.typography.caption.merge(TextStyle(color = colors.destructive)),
            )
        }
    }
}
