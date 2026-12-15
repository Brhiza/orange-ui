package com.orange.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val maxVal = values.maxOf { it.coerceAtLeast(0f) }
    if (maxVal <= 0f) return List(values.size) { 0f }
    return values.map { (it.coerceAtLeast(0f) / maxVal).coerceIn(0f, 1f) }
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
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val ratios = remember(items) { normalizeBarRatios(items.map { it.value }) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        items.forEachIndexed { index, item ->
            val targetRatio = ratios.getOrElse(index) { 0f }
            val animatedRatio by animateFloatAsState(
                targetValue = targetRatio,
                animationSpec = OrangeMotion.defaultSpring(),
                label = "orangeBarRatio_$index",
            )
            val isSelected = selectedIndex == null || selectedIndex == index
            val barColor = (item.color ?: colors.primary).copy(alpha = if (isSelected) 1f else 0.34f)
            val displayVal = item.valueLabel.ifEmpty { item.value.toInt().toString() }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(G2RoundedCornerShape(10.dp))
                    .orangeHoverFocus(
                        cornerRadius = 10.dp,
                        hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                        focusRingColor = colors.primary,
                        enabled = onBarClick != null,
                    )
                    .then(
                        if (onBarClick != null) {
                            Modifier.clickable(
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
                        .clip(G2RoundedCornerShape(10.dp))
                        .background(colors.sliderTrack.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedRatio.coerceAtLeast(0.06f))
                            .clip(G2RoundedCornerShape(10.dp))
                            .background(barColor),
                    )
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
