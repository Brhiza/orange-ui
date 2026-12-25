package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

/**
 * OriginOS 7 可折叠分组卡片（支持平滑高度展开与箭头旋转动效）。
 */
@Composable
fun OrangeExpandableCard(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val arrowPath = remember { Path() }
    val headerShape = remember { G2RoundedCornerShape(OrangeSpacing.CardCornerRadius) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = OrangeMotion.snappySpring(),
        label = "expand_arrow_rotation",
    )

    OrangeCard(
        modifier = modifier.alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                .orangeTouchLight(
                    scene = OrangeTouchLightScene.PANEL,
                    shape = headerShape,
                    enabled = if (enabled) null else false,
                )
                .orangeHoverFocus(cornerRadius = OrangeSpacing.CardCornerRadius, enabled = enabled)
                .semantics {
                    role = Role.Button
                    stateDescription = if (expanded) strings.expandedState else strings.collapsedState
                }
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrangeHapticType.Click)
                        onExpandedChange(!expanded)
                    },
                )
                .padding(
                    horizontal = OrangeSpacing.CardPaddingHorizontal,
                    vertical = OrangeSpacing.CardPaddingVertical,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                OrangeText(
                    text = title,
                    color = colors.textPrimary,
                    style = OrangeTheme.typography.listTitle,
                )
                if (!subtitle.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    OrangeText(
                        text = subtitle,
                        color = colors.textSecondary,
                        style = OrangeTheme.typography.listSummary,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Canvas(
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = rotation },
            ) {
                arrowPath.reset()
                arrowPath.moveTo(size.width * 0.22f, size.height * 0.36f)
                arrowPath.lineTo(size.width * 0.50f, size.height * 0.66f)
                arrowPath.lineTo(size.width * 0.78f, size.height * 0.36f)
                drawPath(
                    path = arrowPath,
                    color = colors.textSecondary,
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(OrangeMotion.snappySpring()) + fadeIn(OrangeMotion.snappySpring()),
            exit = shrinkVertically(OrangeMotion.snappySpring()) + fadeOut(OrangeMotion.snappySpring()),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                OrangeDivider(startIndent = 14.dp, endIndent = 14.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = OrangeSpacing.CardPaddingHorizontal,
                            vertical = OrangeSpacing.CardPaddingVertical,
                        ),
                    content = content,
                )
            }
        }
    }
}
