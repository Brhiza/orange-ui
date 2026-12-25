package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

private val KEYPAD_ROWS = listOf(
    listOf("1", "2", "3"),
    listOf("4", "5", "6"),
    listOf("7", "8", "9"),
)

/**
 * 安全数字与记账键盘（0–9、退格、小数点/清空与可选确认按钮）。
 */
@Composable
fun OrangeNumberPad(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    modifier: Modifier = Modifier,
    allowDecimal: Boolean = false,
    onClearClick: (() -> Unit)? = null,
    confirmText: String? = null,
    onConfirmClick: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val cardShape = remember { G2RoundedCornerShape(20.dp) }
    val leftBottomLabel = if (allowDecimal) "." else strings.clear

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.cardSurface)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KEYPAD_ROWS.forEach { rowDigits ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowDigits.forEach { digit ->
                        PadKey(
                            label = digit,
                            modifier = Modifier.weight(1f),
                            onClick = { onDigitClick(digit) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val leftEnabled = allowDecimal || onClearClick != null
                if (leftEnabled) {
                    PadKey(
                        label = leftBottomLabel,
                        description = if (allowDecimal) strings.decimalPoint else strings.clear,
                        modifier = Modifier.weight(1f),
                        isSecondary = true,
                        onClick = {
                            if (allowDecimal) onDigitClick(".") else onClearClick?.invoke()
                        },
                    )
                } else {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    )
                }
                PadKey(
                    label = "0",
                    modifier = Modifier.weight(1f),
                    onClick = { onDigitClick("0") },
                )
                PadKey(
                    label = "⌫",
                    description = strings.backspace,
                    modifier = Modifier.weight(1f),
                    isSecondary = true,
                    onClick = onBackspaceClick,
                )
            }

            if (!confirmText.isNullOrEmpty() && onConfirmClick != null) {
                Spacer(Modifier.height(2.dp))
                OrangeButton(
                    text = confirmText,
                    style = OrangeButtonStyle.Primary,
                    onClick = onConfirmClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PadKey(
    label: String,
    modifier: Modifier = Modifier,
    description: String = label,
    enabled: Boolean = true,
    isSecondary: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val keyShape = remember { G2RoundedCornerShape(14.dp) }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0f)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Button)
            .clip(keyShape)
            .background(if (isSecondary) colors.buttonGrayFill else colors.inputSurface)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = keyShape, enabled = if (enabled) null else false)
            .orangeHoverFocus(cornerRadius = 14.dp, enabled = enabled)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Tick)
                    onClick()
                },
            )
            .semantics {
                if (enabled) {
                    contentDescription = description
                }
            }
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        OrangeText(
            text = label,
            color = colors.textPrimary,
            style = TextStyle(
                fontSize = if (isSecondary && label.length > 1) 14.sp else 18.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}
