package com.orange.preference

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeCheckbox
import com.orange.ui.OrangeDropdown
import com.orange.ui.OrangeRadioButton
import com.orange.ui.OrangeSlider
import com.orange.ui.OrangeSwitch

@Composable
private fun OrangePreferenceRowBase(
    title: String,
    summary: String?,
    enabled: Boolean,
    onClick: (() -> Unit)?,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (onClick != null && pressed) colors.cardPressed else Color.Transparent,
        animationSpec = OrangeMotion.snappySpring(),
        label = "pref_row_bg",
    )

    val clickMod = if (onClick != null) {
        Modifier
            .orangeHoverFocus(
                cornerRadius = 8.dp,
                hoverColor = colors.textPrimary.copy(alpha = 0.04f),
                focusRingColor = colors.primary.copy(alpha = 0.72f),
                enabled = enabled,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .fillMaxWidth()
            .defaultMinSize(minHeight = OrangeSpacing.ListSingleItemMinHeight)
            .background(bg)
            .then(clickMod)
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f).widthIn(min = 104.dp)) {
            BasicText(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = summary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
    }
}

@Composable
private fun OrangeChevronIcon(color: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val p = Path().apply {
            moveTo(size.width * 0.35f, size.height * 0.22f)
            lineTo(size.width * 0.68f, size.height * 0.50f)
            lineTo(size.width * 0.35f, size.height * 0.78f)
        }
        drawPath(
            path = p,
            color = color,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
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
) {
    val colors = OrangeTheme.colors
    OrangePreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = onClick,
        leading = leading,
        trailing = if (!value.isNullOrEmpty()) {
            {
                BasicText(
                    text = value,
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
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
) {
    val colors = OrangeTheme.colors
    OrangePreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = onClick,
        leading = leading,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!value.isNullOrEmpty()) {
                    BasicText(
                        text = value,
                        style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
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
) {
    val haptics = rememberOrangeHaptics()
    OrangePreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.perform(OrangeHapticType.Confirm)
            onCheckedChange(!checked)
        },
        leading = leading,
        trailing = {
            OrangeSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}

@Composable
fun OrangeCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val haptics = rememberOrangeHaptics()
    OrangePreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.perform(OrangeHapticType.Tick)
            onCheckedChange(!checked)
        },
        leading = leading,
        trailing = {
            OrangeCheckbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}

@Composable
fun OrangeRadioPreference(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val haptics = rememberOrangeHaptics()
    OrangePreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.perform(OrangeHapticType.Tick)
            onClick()
        },
        trailing = {
            OrangeRadioButton(
                selected = selected,
                onClick = onClick,
                enabled = enabled,
            )
        },
    )
}

/**
 * 下拉设置项（对标 MIUIX `SuperDropdown`）。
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
) {
    OrangePreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = null,
        leading = leading,
        trailing = {
            OrangeDropdown(
                options = options,
                selectedIndex = selectedIndex,
                onSelectedIndexChange = onSelectedIndexChange,
                enabled = enabled,
                modifier = Modifier.widthIn(max = 132.dp),
            )
        },
    )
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
) {
    val colors = OrangeTheme.colors
    Column(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .fillMaxWidth()
            .padding(
                horizontal = OrangeSpacing.CardPaddingHorizontal,
                vertical = OrangeSpacing.CardPaddingVertical,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = title,
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            if (!valueLabel.isNullOrEmpty()) {
                BasicText(
                    text = valueLabel,
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.primary)),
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
        )
    }
}
