package com.origix.preference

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
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixCheckbox
import com.origix.ui.OrigixDropdown
import com.origix.ui.OrigixRadioButton
import com.origix.ui.OrigixSlider
import com.origix.ui.OrigixSwitch

@Composable
private fun OrigixPreferenceRowBase(
    title: String,
    summary: String?,
    enabled: Boolean,
    onClick: (() -> Unit)?,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (onClick != null && pressed) colors.cardPressed else Color.Transparent,
        animationSpec = OrigixMotion.snappySpring(),
        label = "pref_row_bg",
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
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
            .defaultMinSize(minHeight = OrigixSpacing.ListSingleItemMinHeight)
            .background(bg)
            .then(clickMod)
            .padding(
                horizontal = OrigixSpacing.CardPaddingHorizontal,
                vertical = OrigixSpacing.CardPaddingVertical,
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
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = summary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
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
private fun OrigixChevronIcon(color: Color) {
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
fun OrigixTextPreference(
    title: String,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    OrigixPreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = onClick,
        leading = leading,
        trailing = if (!value.isNullOrEmpty()) {
            {
                BasicText(
                    text = value,
                    style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
            }
        } else {
            null
        },
    )
}

@Composable
fun OrigixNavigationPreference(
    title: String,
    summary: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    OrigixPreferenceRowBase(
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
                        style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                OrigixChevronIcon(color = colors.textTertiary)
            }
        },
    )
}

@Composable
fun OrigixSwitchPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val haptics = rememberOrigixHaptics()
    OrigixPreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.perform(OrigixHapticType.Confirm)
            onCheckedChange(!checked)
        },
        leading = leading,
        trailing = {
            OrigixSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}

@Composable
fun OrigixCheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val haptics = rememberOrigixHaptics()
    OrigixPreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.perform(OrigixHapticType.Tick)
            onCheckedChange(!checked)
        },
        leading = leading,
        trailing = {
            OrigixCheckbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}

@Composable
fun OrigixRadioPreference(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val haptics = rememberOrigixHaptics()
    OrigixPreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = {
            haptics.perform(OrigixHapticType.Tick)
            onClick()
        },
        trailing = {
            OrigixRadioButton(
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
fun OrigixDropdownPreference(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    OrigixPreferenceRowBase(
        title = title,
        summary = summary,
        enabled = enabled,
        onClick = null,
        leading = leading,
        trailing = {
            OrigixDropdown(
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
fun OrigixSliderPreference(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueLabel: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val colors = OrigixTheme.colors
    Column(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .fillMaxWidth()
            .padding(
                horizontal = OrigixSpacing.CardPaddingHorizontal,
                vertical = OrigixSpacing.CardPaddingVertical,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = title,
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            if (!valueLabel.isNullOrEmpty()) {
                BasicText(
                    text = valueLabel,
                    style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.primary)),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        OrigixSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
        )
    }
}
