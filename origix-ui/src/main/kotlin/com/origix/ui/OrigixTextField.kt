package com.origix.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

/**
 * OriginOS 7 生产级表单输入框：支持标签、聚焦弹簧描边、错误态提示、字符计数与密码显隐。
 */
@Composable
fun OrigixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    label: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isPassword: Boolean = false,
    maxLength: Int? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val shape = remember { G2RoundedCornerShape(14.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    var passwordVisible by remember(isPassword) { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.destructive
            focused -> colors.primary
            else -> Color.Transparent
        },
        animationSpec = OrigixMotion.snappySpring(),
        label = "origix_textfield_border",
    )

    val effectiveVisual = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation()
        else -> visualTransformation
    }
    val textStyle = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.48f)
            .semantics {
                if (isError) {
                    error(errorText ?: "输入格式有误")
                }
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrEmpty()) {
            BasicText(
                text = label,
                style = OrigixTheme.typography.sectionHeader.merge(
                    TextStyle(color = if (isError) colors.destructive else colors.textSecondary),
                ),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp)
                .clip(shape)
                .background(colors.inputSurface)
                .border(width = 1.4.dp, color = borderColor, shape = shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(8.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textHint)),
                    )
                }
                val fieldDesc = label ?: placeholder.takeIf { it.isNotEmpty() }
                BasicTextField(
                    value = value,
                    onValueChange = { next ->
                        val clamped = if (maxLength != null && maxLength >= 0) next.take(maxLength) else next
                        onValueChange(clamped)
                    },
                    enabled = enabled,
                    readOnly = readOnly,
                    singleLine = singleLine,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(if (isError) colors.destructive else colors.primary),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    visualTransformation = effectiveVisual,
                    interactionSource = interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            if (fieldDesc != null) contentDescription = fieldDesc
                        },
                )
            }
            if (isPassword) {
                Spacer(Modifier.width(8.dp))
                OrigixEyeToggleIcon(
                    visible = passwordVisible,
                    tint = colors.textSecondary,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrigixHapticType.Click)
                                passwordVisible = !passwordVisible
                            },
                        )
                        .padding(4.dp),
                )
            } else if (trailingContent != null) {
                Spacer(Modifier.width(8.dp))
                trailingContent()
            }
        }

        val bottomMessage = if (isError && !errorText.isNullOrEmpty()) errorText else supportingText
        if (!bottomMessage.isNullOrEmpty() || maxLength != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = bottomMessage ?: "",
                    style = OrigixTheme.typography.listSummary.merge(
                        TextStyle(color = if (isError) colors.destructive else colors.textSecondary),
                    ),
                    modifier = Modifier.weight(1f),
                )
                if (maxLength != null) {
                    BasicText(
                        text = "${value.length}/$maxLength",
                        style = OrigixTheme.typography.caption.merge(
                            TextStyle(color = if (isError) colors.destructive else colors.textTertiary),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun OrigixEyeToggleIcon(
    visible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        val midY = size.height * 0.5f
        val path = Path().apply {
            moveTo(size.width * 0.1f, midY)
            quadraticTo(size.width * 0.5f, size.height * 0.12f, size.width * 0.9f, midY)
            quadraticTo(size.width * 0.5f, size.height * 0.88f, size.width * 0.1f, midY)
        }
        drawPath(path = path, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.5f, midY),
        )
        if (!visible) {
            drawLine(
                color = tint,
                start = Offset(size.width * 0.18f, size.height * 0.82f),
                end = Offset(size.width * 0.82f, size.height * 0.18f),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * OriginOS 7 液态玻璃胶囊搜索栏（`L1` 材质 + 清除/取消交互）。
 */
@Composable
fun OrigixSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索",
    useGlass: Boolean = true,
    showCancel: Boolean = query.isNotEmpty(),
    onCancel: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val shape = remember { G2RoundedCornerShape(22.dp) }
    val bgMod = if (useGlass) {
        Modifier.origixGlass(level = OrigixGlassLevel.L1, shape = shape, cornerRadius = 22.dp)
    } else {
        Modifier.background(colors.inputSurface)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(shape)
                .then(bgMod)
                .origixTouchLight(scene = OrigixTouchLightScene.SEARCH_VIEW, shape = shape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textHint)),
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onQueryChange("") },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "×",
                        style = OrigixTheme.typography.caption.copy(color = Color.White),
                    )
                }
            }
        }
        AnimatedVisibility(visible = showCancel) {
            BasicText(
                text = "取消",
                style = OrigixTheme.typography.button.merge(TextStyle(color = colors.primary)),
                modifier = Modifier
                    .padding(start = 12.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onQueryChange("")
                            onCancel?.invoke()
                        },
                    ),
            )
        }
    }
}
