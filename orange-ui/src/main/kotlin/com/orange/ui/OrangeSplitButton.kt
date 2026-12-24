package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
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
    style: OrangeButtonStyle = OrangeButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
    height: Dp = 44.dp,
    cornerRadius: Dp = 22.dp,
    containerColor: Color? = null,
    contentColor: Color? = null,
    disabledContainerColor: Color? = null,
    disabledContentColor: Color? = null,
    secondaryContentDescription: String? = null,
    secondaryIcon: (@Composable (Color) -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val resolvedSecondaryDescription = secondaryContentDescription ?: strings.moreOptions
    val haptics = rememberOrangeHaptics()
    val active = enabled && !loading
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val bg = if (active || loading) {
        containerColor ?: when (style) {
            OrangeButtonStyle.Primary -> colors.primary
            OrangeButtonStyle.Secondary, OrangeButtonStyle.Destructive -> colors.buttonGrayFill
            OrangeButtonStyle.Glass, OrangeButtonStyle.Outlined, OrangeButtonStyle.Ghost -> Color.Transparent
        }
    } else {
        disabledContainerColor ?: colors.surfaceDisabled
    }
    val fg = if (active || loading) {
        contentColor ?: when (style) {
            OrangeButtonStyle.Primary -> colors.onPrimary
            OrangeButtonStyle.Secondary -> colors.buttonGrayText
            OrangeButtonStyle.Destructive -> colors.destructive
            OrangeButtonStyle.Glass, OrangeButtonStyle.Outlined -> colors.textPrimary
            OrangeButtonStyle.Ghost -> colors.primary
        }
    } else {
        disabledContentColor ?: colors.textDisabled
    }
    val bgMod = if (style == OrangeButtonStyle.Glass && containerColor == null && (active || loading)) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = cornerRadius)
    } else {
        Modifier.background(bg)
    }
    val borderMod = if (style == OrangeButtonStyle.Outlined) {
        Modifier.border(BorderStroke(1.dp, colors.divider), shape)
    } else {
        Modifier
    }
    val displayText = if (loading) loadingText.orEmpty().ifEmpty { text } else text

    Box(
        modifier = modifier.orangeMinTouchTarget(minHeight = com.orange.core.theme.OrangeSpacing.MinTouchTarget),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        OrangeAdaptiveLabelRow(
            modifier = Modifier
                .height(height)
                .orangeLiquidPress(enabled = active, spec = OrangeLiquidSpec.Button)
                .clip(shape)
                .then(bgMod)
                .then(borderMod)
                .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = shape, enabled = if (active) null else false),
            fillFlexWhenBounded = true,
        ) {
            OrangeAdaptiveLabelRow(
                modifier = Modifier
                    .layoutId(ORANGE_FLEX_LABEL_ID)
                    .fillMaxHeight()
                    .orangeHoverFocus(cornerRadius = cornerRadius, enabled = active)
                    .semantics {
                        if (loading && loadingText.isNullOrEmpty()) stateDescription = strings.loadingDefault
                    }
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
                    .padding(start = 12.dp, end = 8.dp),
                horizontalSpacing = 5.dp,
                centerContentHorizontally = true,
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
                    modifier = Modifier.layoutId(ORANGE_FLEX_LABEL_ID),
                    overflow = TextOverflow.Ellipsis,
                    color = fg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            OrangeVerticalDivider(
                topIndent = 10.dp,
                bottomIndent = 10.dp,
                thickness = 0.8.dp,
                color = fg.copy(alpha = if (active) 0.34f else 0.18f),
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = com.orange.core.theme.OrangeSpacing.MinTouchTarget)
                    .orangeHoverFocus(cornerRadius = cornerRadius, enabled = active)
                    .semantics {
                        role = Role.Button
                        contentDescription = resolvedSecondaryDescription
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
                    val chevronPath = remember { Path() }
                    Canvas(modifier = Modifier.size(12.dp)) {
                        chevronPath.reset()
                        chevronPath.moveTo(size.width * 0.20f, size.height * 0.36f)
                        chevronPath.lineTo(size.width * 0.50f, size.height * 0.66f)
                        chevronPath.lineTo(size.width * 0.80f, size.height * 0.36f)
                        drawPath(
                            path = chevronPath,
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
}
