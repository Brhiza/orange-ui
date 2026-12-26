package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

enum class OrangeChipStyle {
    Tonal,
    Surface,
    Outlined,
}

/**
 * OriginOS 7 标签胶囊组件，支持选中高光、流体按压反馈与键鼠焦点环。
 */
@Composable
fun OrangeChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectable: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    minHeight: Dp = 36.dp,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    modifiedDot: Boolean = false,
    maxLabelWidth: Dp = Dp.Unspecified,
    containerColor: Color? = null,
    selectedContainerColor: Color? = null,
    borderColor: Color? = null,
    contentColor: Color? = null,
    selectedContentColor: Color? = null,
    style: OrangeChipStyle = OrangeChipStyle.Tonal,
    selectedBorderColor: Color? = null,
    borderWidth: Dp? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val resolvedContentColor = if (selected) {
        selectedContentColor ?: colors.primary
    } else {
        contentColor ?: colors.textPrimary
    }

    val defaultUnselectedBg = when (style) {
        OrangeChipStyle.Tonal -> colors.inputSurface
        OrangeChipStyle.Surface -> colors.cardSurface
        OrangeChipStyle.Outlined -> Color.Transparent
    }
    val defaultUnselectedBorder = when (style) {
        OrangeChipStyle.Tonal -> Color.Transparent
        OrangeChipStyle.Surface -> colors.hairline
        OrangeChipStyle.Outlined -> colors.hairline
    }
    val defaultSelectedBorder = when (style) {
        OrangeChipStyle.Tonal -> colors.primary.copy(alpha = 0.35f)
        OrangeChipStyle.Surface -> colors.primary.copy(alpha = 0.42f)
        OrangeChipStyle.Outlined -> colors.primary.copy(alpha = 0.72f)
    }
    val resolvedBorderWidth = borderWidth ?: if (selected) 0.8.dp else 0.5.dp

    val bg by animateColorAsState(
        targetValue = if (selected) {
            selectedContainerColor ?: colors.primarySoft
        } else {
            containerColor ?: defaultUnselectedBg
        },
        animationSpec = OrangeMotion.snappySpring(),
        label = "chip_bg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) {
            selectedBorderColor ?: borderColor ?: defaultSelectedBorder
        } else {
            borderColor ?: defaultUnselectedBorder
        },
        animationSpec = OrangeMotion.snappySpring(),
        label = "chip_border",
    )
    val semMod = if (selectable) {
        Modifier.semantics {
            role = Role.Checkbox
            toggleableState = if (selected) ToggleableState.On else ToggleableState.Off
        }
    } else {
        Modifier.semantics {
            role = Role.Button
            if (selected) this.selected = true
        }
    }

    Box(
        modifier = modifier
            .orangeMinTouchTarget()
            .orangeHoverFocus(cornerRadius = cornerRadius, enabled = enabled)
            .then(semMod)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Tick)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        OrangeAdaptiveLabelRow(
            modifier = Modifier
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .defaultMinSize(minHeight = minHeight)
                .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Toolbar)
                .clip(shape)
                .background(bg)
                .border(width = resolvedBorderWidth, color = border, shape = shape)
                .padding(contentPadding),
            horizontalSpacing = 4.dp,
            centerContentHorizontally = true,
        ) {
            if (leadingIcon != null) {
                Box(contentAlignment = Alignment.Center) {
                    leadingIcon()
                }
            }
            OrangeText(
                text = label,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                color = resolvedContentColor,
                modifier = Modifier
                    .layoutId(ORANGE_FLEX_LABEL_ID)
                    .then(if (maxLabelWidth != Dp.Unspecified) Modifier.widthIn(max = maxLabelWidth) else Modifier),
                style = OrangeTheme.typography.listSummary.merge(
                    TextStyle(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                ),
            )
            if (modifiedDot) {
                Box(Modifier.size(5.dp).background(colors.primary, CircleShape))
            }
            if (trailingContent != null) {
                Row(verticalAlignment = Alignment.CenterVertically, content = trailingContent)
            }
        }
    }
}

/**
 * 带选中对勾图标的筛选标签胶囊。
 */
@Composable
fun OrangeFilterChip(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val checkPath = remember { Path() }
    OrangeChip(
        label = label,
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        modifier = modifier,
        enabled = enabled,
        selectable = true,
        leadingIcon = if (selected) {
            {
                Canvas(modifier = Modifier.size(13.dp)) {
                    checkPath.reset()
                    checkPath.moveTo(size.width * 0.15f, size.height * 0.52f)
                    checkPath.lineTo(size.width * 0.42f, size.height * 0.78f)
                    checkPath.lineTo(size.width * 0.86f, size.height * 0.24f)
                    drawPath(
                        path = checkPath,
                        color = colors.primary,
                        style = Stroke(
                            width = 1.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        } else {
            null
        },
    )
}
