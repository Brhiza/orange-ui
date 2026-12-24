package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import java.util.Locale
import kotlin.math.abs

/** Data point for [OrangeBarChart]. */
@Immutable
data class OrangeBarDatum(
    val label: String,
    val value: Float,
    val valueLabel: String = "",
    val color: Color? = null,
)

internal fun normalizeBarRatios(values: List<Float>): List<Float> {
    if (values.isEmpty()) return emptyList()
    val clean = values.map { if (it.isFinite() && it > 0f) it.toDouble() else 0.0 }
    val maxVal = clean.maxOrNull() ?: 0.0
    if (maxVal <= 0.0 || !maxVal.isFinite()) return List(values.size) { 0f }
    return clean.map { (it / maxVal).toFloat().coerceFiniteIn(0f, 1f) }
}

internal fun formatBarValue(value: Float): String {
    if (!value.isFinite()) return "0"
    if (abs(value - value.toLong().toFloat()) < 1e-4f && abs(value) < 1e12f) {
        return value.toLong().toString()
    }
    return String.format(Locale.ROOT, "%.1f", value)
}

/**
 * OriginOS 7 styled rounded capsule vertical bar chart with optional bar selection.
 */
@Composable
fun OrangeBarChart(
    items: List<OrangeBarDatum>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 148.dp,
    selectedIndex: Int? = null,
    onBarClick: ((Int) -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val barShape = remember { G2RoundedCornerShape(10.dp) }
    val ratios = remember(items) { normalizeBarRatios(items.map { it.value }) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        items.forEachIndexed { index, item ->
            key("${index}_${item.label}") {
                val targetRatio = ratios.getOrElse(index) { 0f }
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = OrangeMotion.defaultSpring(),
                    label = "orangeBarRatio_${item.label}",
                )
                val safeRatio = animatedRatio.coerceFiniteIn(0f, 1f).let {
                    if (targetRatio > 0f && it > 0f) maxOf(it, 0.02f) else it
                }
                val isSelected = selectedIndex == null || selectedIndex == index
                val barColor = (item.color ?: colors.primary).copy(alpha = if (isSelected) 1f else 0.48f)
                val trackBg = colors.sliderTrack
                val displayVal = item.valueLabel.ifEmpty { formatBarValue(item.value) }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(barShape)
                        .orangeHoverFocus(
                            cornerRadius = 10.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                            enabled = onBarClick != null,
                        )
                        .semantics {
                            contentDescription = "${item.label} $displayVal"
                            if (selectedIndex == index) selected = true
                        }
                        .then(
                            if (onBarClick != null) {
                                Modifier.clickable(
                                    role = Role.Button,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    haptics.perform(OrangeHapticType.Tick)
                                    onBarClick(index)
                                }
                            } else {
                                Modifier
                            },
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BasicText(
                        text = displayVal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selectedIndex == index) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selectedIndex == index) colors.primary else colors.textSecondary,
                        ),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .height(chartHeight)
                            .clip(barShape)
                            .background(trackBg),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        if (safeRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(safeRatio)
                                    .clip(barShape)
                                    .background(barColor),
                            )
                        }
                    }
                    BasicText(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(
                            fontSize = 11.sp,
                            color = if (selectedIndex == index) colors.textPrimary else colors.textSecondary,
                        ),
                    )
                }
            }
        }
    }
}
