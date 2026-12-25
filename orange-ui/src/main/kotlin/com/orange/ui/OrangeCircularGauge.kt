package com.orange.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import kotlin.math.abs

/**
 * OriginOS 7 交互式环形参数旋钮（与只读 240° 仪表盘 [OrangeGauge] 区分；亦可按语义名 [OrangeParameterDial] 调用）：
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
    enabled: Boolean = true,
    onDoubleTapReset: (() -> Unit)? = null,
    selectedFillColor: Color? = null,
    unselectedFillColor: Color? = null,
    accentColor: Color? = null,
    icon: @Composable (tint: Color) -> Unit,
) {
    val colors = OrangeTheme.colors
    val currentDensity = LocalDensity.current
    val cappedDensity = remember(currentDensity) {
        if (currentDensity.fontScale > 1.3f) {
            Density(density = currentDensity.density, fontScale = 1.3f)
        } else {
            currentDensity
        }
    }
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
        valueFraction.coerceFiniteIn(-1f, 1f) * 180f
    } else {
        valueFraction.coerceFiniteIn(0f, 1f) * 360f
    }

    Column(
        modifier = modifier
            .widthIn(min = 56.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .semantics {
                    contentDescription = label
                    if (isModified) {
                        stateDescription = valueText
                    }
                    this.selected = selected
                }
                .combinedClickable(
                    enabled = enabled,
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
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val inset = 2.dp.toPx()
                        val diameter = (size.minDimension - inset * 2f).coerceAtLeast(0f)
                        val trackStroke = Stroke(width = 1.6.dp.toPx())
                        val activeStroke = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
                        val arcTopLeft = Offset(inset, inset)
                        val arcSize = Size(diameter, diameter)
                        val dotRadius = 2.dp.toPx()
                        val dotCenter = Offset(size.width * 0.5f, inset)

                        onDrawBehind {
                            if (diameter <= 0f) return@onDrawBehind
                            drawCircle(color = fillColor, radius = diameter * 0.5f)
                            drawCircle(
                                color = trackColor,
                                radius = diameter * 0.5f,
                                style = trackStroke,
                            )
                            if (isModified && abs(sweepDeg) > 1f) {
                                drawArc(
                                    color = accent,
                                    startAngle = -90f,
                                    sweepAngle = sweepDeg,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = activeStroke,
                                )
                            } else if (isModified) {
                                drawCircle(
                                    color = accent,
                                    radius = dotRadius,
                                    center = dotCenter,
                                )
                            }
                        }
                    },
            )

            if (isModified) {
                CompositionLocalProvider(LocalDensity provides cappedDensity) {
                    OrangeText(
                        text = valueText,
                        color = if (selected) accent else colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            } else {
                icon(if (selected) accent else colors.textPrimary)
            }
        }

        CompositionLocalProvider(LocalDensity provides cappedDensity) {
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
}

/**
 * [OrangeCircularGauge] 的语义别名，明确其“可点击/双击归零的参数旋钮”定位，避免与只读 240° 仪表盘 [OrangeGauge] 混淆。
 */
@Composable
fun OrangeParameterDial(
    label: String,
    valueFraction: Float,
    valueText: String,
    selected: Boolean,
    isModified: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bipolar: Boolean = true,
    enabled: Boolean = true,
    onDoubleTapReset: (() -> Unit)? = null,
    selectedFillColor: Color? = null,
    unselectedFillColor: Color? = null,
    accentColor: Color? = null,
    icon: @Composable (tint: Color) -> Unit,
) {
    OrangeCircularGauge(
        label = label,
        valueFraction = valueFraction,
        valueText = valueText,
        selected = selected,
        isModified = isModified,
        onClick = onClick,
        modifier = modifier,
        bipolar = bipolar,
        enabled = enabled,
        onDoubleTapReset = onDoubleTapReset,
        selectedFillColor = selectedFillColor,
        unselectedFillColor = unselectedFillColor,
        accentColor = accentColor,
        icon = icon,
    )
}
