package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

/**
 * OriginOS 7 分裂胶囊操作按钮（左侧主操作 + 分割竖线 + 右侧更多/设置下拉触发区）。
 */
@Composable
fun OrangeSplitButton(
    text: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
    height: Dp = 32.dp,
    cornerRadius: Dp = 10.dp,
    containerColor: Color? = null,
    contentColor: Color? = null,
    disabledContainerColor: Color? = null,
    disabledContentColor: Color? = null,
    secondaryContentDescription: String = "更多选项",
    secondaryIcon: (@Composable (Color) -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val active = enabled && !loading
    val bg = if (active || loading) {
        containerColor ?: colors.primary
    } else {
        disabledContainerColor ?: colors.buttonGrayFill
    }
    val fg = if (active || loading) {
        contentColor ?: colors.onPrimary
    } else {
        disabledContentColor ?: colors.textTertiary
    }
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val displayText = if (loading) loadingText.orEmpty().ifEmpty { text } else text

    Row(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(bg)
            .orangeLiquidPress(enabled = active, spec = OrangeLiquidSpec.Button)
            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = active),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxHeight()
                .clickable(
                    enabled = active,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        haptics.perform(OrangeHapticType.Click)
                        onPrimaryClick()
                    },
                )
                .padding(start = 11.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                OrangeCircularProgressIndicator(
                    size = 13.dp,
                    strokeWidth = 1.6.dp,
                    color = fg,
                    trackColor = fg.copy(alpha = 0.25f),
                )
            }
            OrangeText(
                text = displayText,
                modifier = Modifier.weight(1f, fill = false),
                overflow = TextOverflow.Ellipsis,
                color = fg,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
        Box(
            modifier = Modifier
                .width(0.8.dp)
                .height(14.dp)
                .background(fg.copy(alpha = if (active) 0.34f else 0.18f)),
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .semantics {
                    role = Role.Button
                    contentDescription = secondaryContentDescription
                }
                .clickable(
                    enabled = active,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrangeHapticType.Tick)
                        onSecondaryClick()
                    },
                )
                .padding(start = 6.dp, end = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (secondaryIcon != null) {
                secondaryIcon(fg)
            } else {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.20f, size.height * 0.36f)
                        lineTo(size.width * 0.50f, size.height * 0.66f)
                        lineTo(size.width * 0.80f, size.height * 0.36f)
                    }
                    drawPath(
                        path = path,
                        color = fg,
                        style = Stroke(
                            width = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
    }
}
