package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

@Immutable
data class OrangeDropdownOption(
    val label: String,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

/**
 * OriginOS 7 下拉选择器（对标 MIUIX `SuperDropdown` / `SuperSpinner`）。
 * 在脚手架内自动接入同窗防溢出玻璃菜单与实时背景折射。
 */
@Composable
fun OrangeDropdown(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val mapped = remember(options) { options.map { OrangeDropdownOption(label = it) } }
    OrangeDropdown(
        options = mapped,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun OrangeDropdown(
    options: List<OrangeDropdownOption>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String = "暂无选项",
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    var expanded by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    val hasOptions = options.isNotEmpty()
    val interactive = enabled && hasOptions
    val clampedIndex = if (hasOptions) selectedIndex.coerceIn(0, options.lastIndex) else -1
    val triggerText = if (hasOptions) options[clampedIndex].label else placeholder
    val triggerShape = remember { G2RoundedCornerShape(14.dp) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrEmpty()) {
            OrangeText(
                text = label,
                color = colors.textSecondary,
                style = OrangeTheme.typography.sectionHeader,
            )
        }
        Box(propagateMinConstraints = true) {
            OrangeAdaptiveLabelRow(
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        anchorBounds = coords.boundsInWindow()
                    }
                    .alpha(if (interactive) 1f else 0.45f)
                    .defaultMinSize(minHeight = 42.dp)
                    .orangeLiquidPress(enabled = interactive, spec = OrangeLiquidSpec.Toolbar)
                    .clip(triggerShape)
                    .background(colors.inputSurface)
                    .orangeHoverFocus(cornerRadius = 14.dp, enabled = interactive)
                    .semantics {
                        role = Role.DropdownList
                        if (!label.isNullOrEmpty()) contentDescription = "$label: $triggerText"
                    }
                    .clickable(
                        enabled = interactive,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            expanded = true
                        },
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalSpacing = 8.dp,
                fillFlexWhenBounded = true,
            ) {
                OrangeText(
                    text = triggerText,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    color = if (hasOptions) colors.textPrimary else colors.textHint,
                    style = OrangeTheme.typography.button,
                    modifier = Modifier.layoutId(ORANGE_FLEX_LABEL_ID),
                )
                OrangeUpDownChevron(color = colors.textSecondary)
            }

            if (hasOptions) {
                OrangeAnchoredOverlayMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    anchorBoundsInWindow = anchorBounds,
                    fallbackOffset = IntOffset(0, 110),
                    preferEndAlignment = true,
                    minWidth = 188.dp,
                    maxWidth = 280.dp,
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
                                .semantics { selected = isSelected }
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
                                if (!option.subtitle.isNullOrEmpty()) {
                                    OrangeText(
                                        text = option.subtitle,
                                        color = if (option.enabled) colors.textSecondary else colors.textDisabled,
                                        style = OrangeTheme.typography.listSummary,
                                    )
                                }
                            }
                            if (isSelected) {
                                Spacer(Modifier.width(8.dp))
                                OrangeCheckmarkIcon(color = colors.primary)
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
}

@Composable
private fun OrangeUpDownChevron(color: Color) {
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
private fun OrangeCheckmarkIcon(color: Color) {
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
