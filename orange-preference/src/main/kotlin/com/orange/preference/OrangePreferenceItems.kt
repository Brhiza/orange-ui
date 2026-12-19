package com.orange.preference

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight
import com.orange.ui.OrangeCheckbox
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeDropdownOption
import com.orange.ui.OrangePopover
import com.orange.ui.OrangeRadioButton
import com.orange.ui.OrangeSlider
import com.orange.ui.OrangeSwitch
import com.orange.ui.OrangeText

/**
 * 通用设置行容器：支持自定义 [leading] 与 [trailing]，仅对文本与前导区做禁用透明度，避免与内置禁用控件叠加成 0.19。
 */
@Composable
fun OrangePreferenceRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    titleColor: Color = Color.Unspecified,
    dimTrailingWhenDisabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (onClick != null && pressed && enabled) colors.cardPressed else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "pref_row_bg",
    )

    val clickMod = if (onClick != null) {
        Modifier
            .orangeHoverFocus(cornerRadius = 8.dp, enabled = enabled)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
            .background(bg)
            .then(clickMod)
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .alpha(if (enabled) 1f else 0.45f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f).widthIn(min = 104.dp)) {
                OrangeText(
                    text = title,
                    color = if (titleColor != Color.Unspecified) titleColor else colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listTitle,
                )
                if (!summary.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    OrangeText(
                        text = summary,
                        color = colors.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.listSummary,
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.alpha(if (enabled || !dimTrailingWhenDisabled) 1f else 0.45f)) {
                trailing()
            }
        }
    }
}

@Composable
private fun OrangeChevronIcon(color: Color) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val chevronPath = remember { Path() }
    Canvas(
        modifier = Modifier
            .size(14.dp)
            .graphicsLayer { scaleX = if (isRtl) -1f else 1f },
    ) {
        chevronPath.reset()
        chevronPath.moveTo(size.width * 0.35f, size.height * 0.22f)
        chevronPath.lineTo(size.width * 0.68f, size.height * 0.50f)
        chevronPath.lineTo(size.width * 0.35f, size.height * 0.78f)
        drawPath(
            path = chevronPath,
            color = color,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun OrangePrefCheckmarkIcon(color: Color) {
    val p = remember { Path() }
    Canvas(modifier = Modifier.size(16.dp)) {
        p.reset()
        p.moveTo(size.width * 0.18f, size.height * 0.52f)
        p.lineTo(size.width * 0.42f, size.height * 0.76f)
        p.lineTo(size.width * 0.84f, size.height * 0.28f)
        drawPath(
            path = p,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun OrangePrefUpDownChevron(color: Color) {
    val top = remember { Path() }
    val bottom = remember { Path() }
    Canvas(modifier = Modifier.size(14.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        top.reset()
        top.moveTo(size.width * 0.25f, size.height * 0.38f)
        top.lineTo(size.width * 0.50f, size.height * 0.16f)
        top.lineTo(size.width * 0.75f, size.height * 0.38f)
        bottom.reset()
        bottom.moveTo(size.width * 0.25f, size.height * 0.62f)
        bottom.lineTo(size.width * 0.50f, size.height * 0.84f)
        bottom.lineTo(size.width * 0.75f, size.height * 0.62f)
        drawPath(top, color = color, style = stroke)
        drawPath(bottom, color = color, style = stroke)
    }
}

@Composable
fun OrangeTextPreference(
    title: String,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    OrangePreferenceRow(
        title = title,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        onClick = onClick,
        leading = leading,
        trailing = if (!value.isNullOrEmpty()) {
            {
                OrangeText(
                    text = value,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 148.dp),
                    style = OrangeTheme.typography.listSummary,
                )
            }
        } else {
            null
        },
    )
}

@Composable
fun OrangeNavigationPreference(
    title: String,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    OrangePreferenceRow(
        title = title,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        onClick = onClick,
        leading = leading,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!value.isNullOrEmpty()) {
                    OrangeText(
                        text = value,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 132.dp),
                        style = OrangeTheme.typography.listSummary,
                    )
                    Spacer(Modifier.width(6.dp))
                }
                OrangeChevronIcon(color = colors.textTertiary)
            }
        },
    )
}

@Composable
fun OrangeSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed && enabled) colors.cardPressed else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "pref_switch_bg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
            .background(bg)
            .orangeHoverFocus(cornerRadius = 8.dp, enabled = enabled)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { next ->
                    haptics.perform(OrangeHapticType.Confirm)
                    onCheckedChange(next)
                },
            )
            .semantics { stateDescription = if (checked) "已开启" else "已关闭" }
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).alpha(if (enabled) 1f else 0.45f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f).widthIn(min = 104.dp)) {
                OrangeText(title, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, style = OrangeTheme.typography.listTitle)
                if (!summary.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    OrangeText(summary, color = colors.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis, style = OrangeTheme.typography.listSummary)
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        // 传入 null 避免双层 clickable / 双倍触感 / TalkBack 拆分成两个节点
        OrangeSwitch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
    }
}

@Composable
fun OrangeCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed && enabled) colors.cardPressed else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "pref_cb_bg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
            .background(bg)
            .orangeHoverFocus(cornerRadius = 8.dp, enabled = enabled)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { next ->
                    haptics.perform(OrangeHapticType.Tick)
                    onCheckedChange(next)
                },
            )
            .semantics { stateDescription = if (checked) "已选中" else "未选中" }
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).alpha(if (enabled) 1f else 0.45f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f).widthIn(min = 104.dp)) {
                OrangeText(title, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, style = OrangeTheme.typography.listTitle)
                if (!summary.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    OrangeText(summary, color = colors.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis, style = OrangeTheme.typography.listSummary)
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        OrangeCheckbox(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
    }
}

@Composable
fun OrangeRadioPreference(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed && enabled) colors.cardPressed else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "pref_radio_bg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
            .background(bg)
            .orangeHoverFocus(cornerRadius = 8.dp, enabled = enabled)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Tick)
                    onClick()
                },
            )
            .semantics { stateDescription = if (selected) "已选中" else "未选中" }
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).alpha(if (enabled) 1f else 0.45f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f).widthIn(min = 104.dp)) {
                OrangeText(title, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, style = OrangeTheme.typography.listTitle)
                if (!summary.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    OrangeText(summary, color = colors.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis, style = OrangeTheme.typography.listSummary)
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        OrangeRadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
        )
    }
}

/**
 * 下拉设置项（整行点击即可展开菜单，对齐 MIUIX `SuperDropdown`）。
 */
@Composable
fun OrangeDropdownPreference(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val mapped = remember(options) { options.map { OrangeDropdownOption(label = it) } }
    OrangeDropdownPreference(
        title = title,
        options = mapped,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        summary = summary,
        enabled = enabled,
        leading = leading,
        modifier = modifier,
    )
}

@JvmName("OrangeDropdownOptionPreference")
@Composable
fun OrangeDropdownPreference(
    title: String,
    options: List<OrangeDropdownOption>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    var expanded by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    val hasOptions = options.isNotEmpty()
    val interactive = enabled && hasOptions
    val clampedIndex = if (hasOptions) selectedIndex.coerceIn(0, options.lastIndex) else -1
    val selectedLabel = if (hasOptions) options[clampedIndex].label else ""

    Box(modifier = modifier.fillMaxWidth()) {
        OrangePreferenceRow(
            title = title,
            summary = summary,
            enabled = interactive,
            onClick = if (interactive) {
                { expanded = true }
            } else {
                null
            },
            leading = leading,
            trailing = {
                Row(
                    modifier = Modifier.onGloballyPositioned { anchorBounds = it.boundsInWindow() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selectedLabel.isNotEmpty()) {
                        OrangeText(
                            text = selectedLabel,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 128.dp),
                            style = OrangeTheme.typography.listSummary,
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    OrangePrefUpDownChevron(color = colors.textTertiary)
                }
            },
        )
        if (hasOptions) {
            OrangePopover(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                anchorBoundsInWindow = anchorBounds,
                fallbackOffset = IntOffset(0, 110),
                preferEndAlignment = true,
                minWidth = 188.dp,
                maxWidth = 280.dp,
                scrollable = true,
            ) {
                options.forEachIndexed { index, option ->
                    val isSelected = index == clampedIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = OrangeSpacing.PopupMenuItemMinHeight)
                            .orangeTouchLight(
                                scene = OrangeTouchLightScene.MENU,
                                shape = RectangleShape,
                                enabled = if (option.enabled) null else false,
                            )
                            .semantics {
                                role = Role.RadioButton
                                selected = isSelected
                            }
                            .clickable(
                                enabled = option.enabled,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    if (!isSelected) haptics.perform(OrangeHapticType.SegmentTick)
                                    onSelectedIndexChange(index)
                                    expanded = false
                                },
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            OrangeText(
                                text = option.label,
                                color = when {
                                    !option.enabled -> colors.textDisabled
                                    isSelected -> colors.primary
                                    else -> colors.textPrimary
                                },
                                style = OrangeTheme.typography.listTitle.merge(
                                    TextStyle(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                                ),
                            )
                            val subtitle = option.subtitle
                            if (!subtitle.isNullOrEmpty()) {
                                OrangeText(
                                    text = subtitle,
                                    color = if (option.enabled) colors.textSecondary else colors.textDisabled,
                                    style = OrangeTheme.typography.listSummary,
                                )
                            }
                        }
                        if (isSelected) {
                            Spacer(Modifier.width(8.dp))
                            OrangePrefCheckmarkIcon(color = colors.primary)
                        }
                    }
                    if (index < options.lastIndex) {
                        OrangeDivider(startIndent = 16.dp, endIndent = 16.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun OrangeSliderPreference(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueLabel: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    summary: String? = null,
    leading: (@Composable () -> Unit)? = null,
    bipolarCenter: Float? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onDoubleTapReset: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.45f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                OrangeText(
                    text = title,
                    color = colors.textPrimary,
                    style = OrangeTheme.typography.listTitle,
                )
                if (!summary.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    OrangeText(
                        text = summary,
                        color = colors.textSecondary,
                        style = OrangeTheme.typography.listSummary,
                    )
                }
            }
            if (!valueLabel.isNullOrEmpty()) {
                Spacer(Modifier.width(8.dp))
                OrangeText(
                    text = valueLabel,
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        OrangeSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            bipolarCenter = bipolarCenter,
            onValueChangeFinished = onValueChangeFinished,
            onDoubleTapReset = onDoubleTapReset,
        )
    }
}
