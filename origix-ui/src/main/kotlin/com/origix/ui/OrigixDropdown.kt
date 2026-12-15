package com.origix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

@Immutable
data class OrigixDropdownOption(
    val label: String,
    val subtitle: String? = null,
)

/**
 * OriginOS 7 下拉选择器（对标 MIUIX `SuperDropdown` / `SuperSpinner`）。
 * 触发区为胶囊按钮，点击后弹出带当前选中对勾与 `L4` 玻璃质感的浮动菜单。
 */
@Composable
fun OrigixDropdown(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val mapped = remember(options) { options.map { OrigixDropdownOption(label = it) } }
    OrigixDropdown(
        options = mapped,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun OrigixDropdown(
    options: List<OrigixDropdownOption>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER")
    label: String? = null,
) {
    if (options.isEmpty()) return
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    var expanded by remember { mutableStateOf(false) }
    val clampedIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val triggerShape = remember { G2RoundedCornerShape(14.dp) }
    val menuShape = remember { G2RoundedCornerShape(OrigixSpacing.PopupMenuCornerRadius) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else 0.45f)
                .clip(triggerShape)
                .background(colors.inputSurface)
                .origixLiquidPress(enabled = enabled, spec = OrigixLiquidSpec.Toolbar)
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrigixHapticType.Click)
                        expanded = true
                    },
                )
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = options[clampedIndex].label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrigixTheme.typography.button.merge(TextStyle(color = colors.textPrimary)),
            )
            Spacer(Modifier.width(8.dp))
            OrigixUpDownChevron(color = colors.textSecondary)
        }

        if (expanded) {
            Popup(
                offset = IntOffset(0, 110),
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(min = 188.dp, max = 280.dp)
                        .origixGlass(
                            level = OrigixGlassLevel.L4,
                            shape = menuShape,
                            cornerRadius = OrigixSpacing.PopupMenuCornerRadius,
                            useLiveBackdrop = false,
                        )
                        .padding(vertical = 6.dp),
                ) {
                    options.forEachIndexed { index, option ->
                        val isSelected = index == clampedIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .origixTouchLight(scene = OrigixTouchLightScene.MENU, shape = menuShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) haptics.perform(OrigixHapticType.SegmentTick)
                                        onSelectedIndexChange(index)
                                        expanded = false
                                    },
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                BasicText(
                                    text = option.label,
                                    style = OrigixTheme.typography.listTitle.merge(
                                        TextStyle(
                                            color = if (isSelected) colors.primary else colors.textPrimary,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                    ),
                                )
                                if (!option.subtitle.isNullOrEmpty()) {
                                    BasicText(
                                        text = option.subtitle,
                                        style = OrigixTheme.typography.listSummary.merge(
                                            TextStyle(color = colors.textSecondary),
                                        ),
                                    )
                                }
                            }
                            if (isSelected) {
                                Spacer(Modifier.width(8.dp))
                                OrigixCheckmarkIcon(color = colors.primary)
                            }
                        }
                        if (index < options.lastIndex) {
                            OrigixDivider(startIndent = 16.dp, endIndent = 16.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrigixUpDownChevron(color: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val top = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.38f)
            lineTo(size.width * 0.50f, size.height * 0.16f)
            lineTo(size.width * 0.75f, size.height * 0.38f)
        }
        val bottom = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.62f)
            lineTo(size.width * 0.50f, size.height * 0.84f)
            lineTo(size.width * 0.75f, size.height * 0.62f)
        }
        drawPath(top, color = color, style = stroke)
        drawPath(bottom, color = color, style = stroke)
    }
}

@Composable
private fun OrigixCheckmarkIcon(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val p = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.76f)
            lineTo(size.width * 0.84f, size.height * 0.28f)
        }
        drawPath(
            path = p,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
