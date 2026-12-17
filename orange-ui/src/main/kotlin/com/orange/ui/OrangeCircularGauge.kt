package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import kotlin.math.abs

/**
 * OriginOS 7 环形参数旋钮：
 * 未改动时中心展示图标，改动后显示实时数值并沿外环绘制单向/双向进度弧；支持双击快速归零。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrangeCircularGauge(
    label: String,
    valueFraction: Float,
    valueText: String,
    selected: Boolean,
    isModified: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bipolar: Boolean = true,
    onDoubleTapReset: (() -> Unit)? = null,
    selectedFillColor: Color? = null,
    unselectedFillColor: Color? = null,
    accentColor: Color? = null,
    icon: @Composable (tint: Color) -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val accent = accentColor ?: colors.primary
    val fillTarget = if (selected) {
        selectedFillColor ?: accent.copy(alpha = 0.16f)
    } else {
        unselectedFillColor ?: colors.inputSurface
    }
    val fillColor by animateColorAsState(
        targetValue = fillTarget,
        animationSpec = OrangeMotion.snappySpring(),
        label = "orange_gauge_fill",
    )
    val trackColor = if (selected) accent.copy(alpha = 0.45f) else colors.divider
    val sweepDeg = if (bipolar) {
        valueFraction.coerceIn(-1f, 1f) * 180f
    } else {
        valueFraction.coerceIn(0f, 1f) * 360f
    }

    Column(
        modifier = modifier.width(52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (isModified) accent else Color.Transparent),
        )

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .semantics {
                    contentDescription = label
                    this.selected = selected
                }
                .combinedClickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        haptics.perform(OrangeHapticType.Click)
                        onClick()
                    },
                    onDoubleClick = if (onDoubleTapReset != null) {
                        {
                            haptics.perform(OrangeHapticType.Confirm)
                            onDoubleTapReset()
                        }
                    } else null,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = 2.dp.toPx()
                val diameter = size.minDimension - inset * 2f
                drawCircle(color = fillColor, radius = diameter * 0.5f)
                drawCircle(
                    color = trackColor,
                    radius = diameter * 0.5f,
                    style = Stroke(width = 1.6.dp.toPx()),
                )
                if (isModified && abs(sweepDeg) > 1f) {
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = sweepDeg,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(diameter, diameter),
                        style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            if (isModified) {
                OrangeText(
                    text = valueText,
                    color = if (selected) accent else colors.textPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
            } else {
                icon(if (selected) accent else colors.textPrimary)
            }
        }

        OrangeText(
            text = label,
            color = if (selected) colors.textPrimary else colors.textSecondary,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
