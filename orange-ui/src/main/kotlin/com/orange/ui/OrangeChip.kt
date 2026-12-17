package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 标签胶囊组件，支持选中高光与流体按压反馈。
 */
@Composable
fun OrangeChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    minHeight: Dp = 34.dp,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    modifiedDot: Boolean = false,
    maxLabelWidth: Dp = Dp.Unspecified,
    containerColor: Color? = null,
    selectedContainerColor: Color? = null,
    borderColor: Color? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }

    val bg by animateColorAsState(
        targetValue = if (selected) {
            selectedContainerColor ?: colors.primary.copy(alpha = 0.14f)
        } else {
            containerColor ?: colors.inputSurface
        },
        animationSpec = OrangeMotion.snappySpring(),
        label = "chip_bg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) colors.primary else (borderColor ?: Color.Transparent),
        animationSpec = OrangeMotion.snappySpring(),
        label = "chip_border",
    )
    val borderWidth = when {
        selected -> 0.9.dp
        borderColor != null -> 0.5.dp
        else -> 1.2.dp
    }

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .defaultMinSize(minHeight = minHeight)
            .clip(shape)
            .background(bg)
            .border(width = borderWidth, color = border, shape = shape)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Toolbar)
            .semantics {
                role = Role.Checkbox
                this.selected = selected
            }
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Tick)
                    onClick()
                },
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        BasicText(
            text = label,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
                .then(if (maxLabelWidth != Dp.Unspecified) Modifier.widthIn(max = maxLabelWidth) else Modifier),
            style = OrangeTheme.typography.listSummary.merge(
                TextStyle(
                    color = if (selected) colors.primary else colors.textPrimary,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            ),
        )
        if (modifiedDot) {
            Box(Modifier.size(5.dp).background(colors.primary, CircleShape))
        }
        trailingContent?.invoke(this)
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
    OrangeChip(
        label = label,
        selected = selected,
        onClick = { onSelectedChange(!selected) },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = if (selected) {
            {
                Canvas(modifier = Modifier.size(13.dp)) {
                    val p = Path().apply {
                        moveTo(size.width * 0.15f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.78f)
                        lineTo(size.width * 0.86f, size.height * 0.24f)
                    }
                    drawPath(
                        path = p,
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
