package com.orange.ui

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.withTabularNums
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

enum class OrangeFieldSurface {
    Recessed,
    Elevated,
}

/**
 * OriginOS 7 生产级表单输入框：支持标签、聚焦弹簧描边、错误态提示、字符计数与密码显隐。
 */
@Composable
fun OrangeTextField(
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
    surface: OrangeFieldSurface = OrangeFieldSurface.Recessed,
    cornerRadius: Dp = OrangeTheme.shapes.input,
    minHeight: Dp = 42.dp,
    containerColor: Color? = null,
    unfocusedBorderColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    var passwordVisible by remember(isPassword) { mutableStateOf(false) }

    val resolvedBg = containerColor ?: when (surface) {
        OrangeFieldSurface.Recessed -> colors.inputSurface
        OrangeFieldSurface.Elevated -> colors.cardSurface
    }
    val resolvedUnfocusedBorder = unfocusedBorderColor ?: colors.hairline
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.destructive
            focused -> colors.primary
            else -> resolvedUnfocusedBorder
        },
        animationSpec = OrangeMotion.snappySpring(),
        label = "orange_textfield_border",
    )
    val borderWidth = if (focused || isError) 1.dp else 0.5.dp

    val effectiveVisual = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation()
        else -> visualTransformation
    }
    val effectiveKeyboardOptions = remember(isPassword, passwordVisible, keyboardOptions) {
        orangeResolvePasswordKeyboardOptions(isPassword, passwordVisible, keyboardOptions)
    }
    val textStyle = OrangeTheme.typography.body.merge(TextStyle(color = colors.textPrimary))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .semantics {
                if (isError) {
                    error(errorText ?: strings.invalidFormat)
                }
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
                .clip(shape)
                .background(resolvedBg)
                .border(width = borderWidth, color = borderColor, shape = shape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(8.dp))
            }
            val fieldDesc = label ?: placeholder.takeIf { it.isNotEmpty() }
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    val clamped = if (maxLength != null && maxLength >= 0) next.takeCodePoints(maxLength) else next
                    onValueChange(clamped)
                },
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                textStyle = textStyle,
                cursorBrush = SolidColor(if (isError) colors.destructive else colors.primary),
                keyboardOptions = effectiveKeyboardOptions,
                keyboardActions = keyboardActions,
                visualTransformation = effectiveVisual,
                interactionSource = interactionSource,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = minHeight)
                    .semantics {
                        if (fieldDesc != null) contentDescription = fieldDesc
                        if (isPassword && !passwordVisible) password()
                    },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            OrangeText(
                                text = placeholder,
                                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                                overflow = if (singleLine) TextOverflow.Ellipsis else TextOverflow.Clip,
                                color = colors.textHint,
                                style = OrangeTheme.typography.body,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (isPassword) {
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .orangeMinTouchTarget()
                        .clip(CircleShape)
                        .orangeHoverFocus(cornerRadius = 16.dp, enabled = enabled)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrangeHapticType.Click)
                                passwordVisible = !passwordVisible
                            },
                        )
                        .semantics {
                            contentDescription = if (passwordVisible) strings.hidePassword else strings.showPassword
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    OrangeEyeToggleIcon(
                        visible = passwordVisible,
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .size(32.dp)
                            .padding(6.dp),
                    )
                }
            }
            if (trailingContent != null) {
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
                    style = OrangeTheme.typography.listSummary.merge(
                        TextStyle(color = if (isError) colors.destructive else colors.textSecondary),
                    ),
                    modifier = Modifier.weight(1f),
                )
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
}

@Composable
private fun OrangeEyeToggleIcon(
    visible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        val midY = size.height * 0.5f
        path.reset()
        path.moveTo(size.width * 0.1f, midY)
        path.quadraticTo(size.width * 0.5f, size.height * 0.12f, size.width * 0.9f, midY)
        path.quadraticTo(size.width * 0.5f, size.height * 0.88f, size.width * 0.1f, midY)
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
fun OrangeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    useGlass: Boolean = true,
    showCancel: Boolean = query.isNotEmpty(),
    cancelText: String? = null,
    onCancel: (() -> Unit)? = null,
    onSearch: ((String) -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions: KeyboardActions? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val resolvedPlaceholder = placeholder ?: strings.search
    val resolvedCancelText = cancelText ?: strings.cancel
    val shape = remember { G2RoundedCornerShape(22.dp) }
    val bgMod = if (useGlass) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L1, shape = shape, cornerRadius = 22.dp)
    } else {
        Modifier.background(colors.inputSurface)
    }
    val resolvedActions = keyboardActions ?: KeyboardActions(
        onSearch = { onSearch?.invoke(query) },
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.48f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                .clip(shape)
                .then(bgMod)
                .orangeTouchLight(scene = OrangeTouchLightScene.SEARCH_VIEW, shape = shape, enabled = if (enabled) null else false)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                enabled = enabled,
                singleLine = true,
                keyboardOptions = keyboardOptions,
                keyboardActions = resolvedActions,
                textStyle = OrangeTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                    .semantics { contentDescription = resolvedPlaceholder },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            OrangeText(
                                text = resolvedPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.textHint,
                                style = OrangeTheme.typography.body,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (query.isNotEmpty() && enabled) {
                Box(
                    modifier = Modifier
                        .orangeMinTouchTarget()
                        .clip(CircleShape)
                        .orangeHoverFocus(cornerRadius = 14.dp, enabled = true)
                        .semantics {
                            role = Role.Button
                            contentDescription = strings.clear
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onQueryChange("") },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.textSecondary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(8.dp)) {
                            val stroke = 1.6.dp.toPx()
                            drawLine(colors.cardSurface, Offset.Zero, Offset(size.width, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(colors.cardSurface, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                    }
                }
            }
            if (trailingIcon != null) {
                Spacer(Modifier.width(6.dp))
                trailingIcon()
            }
        }
        AnimatedVisibility(visible = showCancel) {
            Box(
                modifier = Modifier
                    .orangeMinTouchTarget()
                    .padding(start = 8.dp)
                    .clip(CircleShape)
                    .orangeHoverFocus(cornerRadius = 22.dp, enabled = enabled)
                    .semantics { role = Role.Button }
                    .clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onQueryChange("")
                            onCancel?.invoke()
                        },
                    )
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                OrangeText(
                    text = resolvedCancelText,
                    color = colors.primary,
                    maxLines = 1,
                    softWrap = false,
                    style = OrangeTheme.typography.button,
                )
            }
        }
    }
}

/**
 * 与 [OrangeTextField] 同高度/同圆角/同材质层级的选择触发框（日期、时间、下拉选项通用）。
 */
@Composable
fun OrangeSelectField(
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    leadingContent: (@Composable () -> Unit)? = null,
    surface: OrangeFieldSurface = OrangeFieldSurface.Recessed,
    cornerRadius: Dp = OrangeTheme.shapes.input,
    minHeight: Dp = 42.dp,
    enabled: Boolean = true,
    tabularNums: Boolean = false,
    containerColor: Color? = null,
    borderColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val resolvedBg = containerColor ?: when (surface) {
        OrangeFieldSurface.Recessed -> colors.inputSurface
        OrangeFieldSurface.Elevated -> colors.cardSurface
    }
    val resolvedBorder = borderColor ?: colors.hairline
    val displayText = value.ifEmpty { placeholder }
    val textColor = if (value.isEmpty()) colors.textHint else colors.textPrimary
    val baseStyle = OrangeTheme.typography.body
    val textStyle = if (tabularNums) baseStyle.withTabularNums() else baseStyle

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrEmpty()) {
            BasicText(
                text = label,
                style = OrangeTheme.typography.sectionHeader.merge(
                    TextStyle(color = colors.textSecondary),
                ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
                .clip(shape)
                .background(resolvedBg)
                .border(width = 0.5.dp, color = resolvedBorder, shape = shape)
                .orangeHoverFocus(cornerRadius = cornerRadius, enabled = enabled)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrangeHapticType.Click)
                        onClick()
                    },
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(8.dp))
            }
            OrangeText(
                text = displayText,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = textStyle,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            Canvas(modifier = Modifier.size(12.dp)) {
                val stroke = 1.6.dp.toPx()
                drawLine(
                    color = colors.textTertiary,
                    start = Offset(size.width * 0.18f, size.height * 0.34f),
                    end = Offset(size.width * 0.5f, size.height * 0.68f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = colors.textTertiary,
                    start = Offset(size.width * 0.5f, size.height * 0.68f),
                    end = Offset(size.width * 0.82f, size.height * 0.34f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
