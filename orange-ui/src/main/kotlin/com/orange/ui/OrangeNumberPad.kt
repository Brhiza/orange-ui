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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
    val cardShape = remember { G2RoundedCornerShape(20.dp) }
    val leftBottomLabel = if (allowDecimal) "." else "清空"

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
            PadKey(
                label = leftBottomLabel,
                modifier = Modifier.weight(1f),
                isSecondary = true,
                onClick = {
                    if (allowDecimal) onDigitClick(".") else onClearClick?.invoke()
                },
            )
            PadKey(
                label = "0",
                modifier = Modifier.weight(1f),
                onClick = { onDigitClick("0") },
            )
            PadKey(
                label = "⌫",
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

@Composable
private fun PadKey(
    label: String,
    modifier: Modifier = Modifier,
    isSecondary: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val keyShape = remember { G2RoundedCornerShape(14.dp) }

    Box(
        modifier = modifier
            .height(46.dp)
            .clip(keyShape)
            .background(if (isSecondary) colors.buttonGrayFill else colors.inputSurface)
            .orangeLiquidPress(spec = OrangeLiquidSpec.Button)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = keyShape)
            .orangeHoverFocus(
                cornerRadius = 14.dp,
                hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Tick)
                    onClick()
                },
            )
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = label,
            style = TextStyle(
                color = colors.textPrimary,
                fontSize = if (isSecondary && label.length > 1) 14.sp else 18.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}
