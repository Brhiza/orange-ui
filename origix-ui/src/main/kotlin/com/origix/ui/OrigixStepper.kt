package com.origix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal fun stepOrigixValue(current: Int, delta: Int, range: IntRange): Int {
    if (range.isEmpty()) return current
    return (current + delta).coerceIn(range.first, range.last)
}

/**
 * OriginOS 7 数值步进器（G2 圆角胶囊 `-  值  +`，支持长按连续加减与边界震感拦截）。
 */
@Composable
fun OrigixStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 0..100,
    step: Int = 1,
    enabled: Boolean = true,
    formatter: (Int) -> String = Int::toString,
) {
    val colors = OrigixTheme.colors
    val containerShape = remember { G2RoundedCornerShape(14.dp) }
    val safeStep = step.coerceAtLeast(1)
    val canDecrease = enabled && !range.isEmpty() && value > range.first
    val canIncrease = enabled && !range.isEmpty() && value < range.last

    Row(
        modifier = modifier
            .height(38.dp)
            .clip(containerShape)
            .background(colors.inputSurface)
            .alpha(if (enabled) 1f else 0.45f)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StepperActionButton(
            isPlus = false,
            enabled = canDecrease,
            description = "减少",
            currentValue = value,
            delta = -safeStep,
            range = range,
            onValueChange = onValueChange,
        )

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 44.dp)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = formatter(value),
                maxLines = 1,
                style = OrigixTheme.typography.button.merge(
                    TextStyle(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                ),
            )
        }

        StepperActionButton(
            isPlus = true,
            enabled = canIncrease,
            description = "增加",
            currentValue = value,
            delta = safeStep,
            range = range,
            onValueChange = onValueChange,
        )
    }
}

@Composable
private fun StepperActionButton(
    isPlus: Boolean,
    enabled: Boolean,
    description: String,
    currentValue: Int,
    delta: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val scope = rememberCoroutineScope()
    val btnShape = remember { G2RoundedCornerShape(11.dp) }
    val latestValue by rememberUpdatedState(currentValue)
    val latestOnChange by rememberUpdatedState(onValueChange)

    Box(
        modifier = Modifier
            .width(34.dp)
            .height(32.dp)
            .clip(btnShape)
            .background(if (enabled) colors.cardSurface else Color.Transparent)
            .origixLiquidPress(enabled = enabled, spec = OrigixLiquidSpec.Toolbar)
            .semantics {
                role = Role.Button
                contentDescription = description
            }
            .pointerInput(enabled, delta, range) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        val repeatJob = scope.launch {
                            var running = stepOrigixValue(latestValue, delta, range)
                            if (running != latestValue) {
                                haptics.perform(OrigixHapticType.Tick)
                                latestOnChange(running)
                            }
                            delay(380)
                            while (true) {
                                val next = stepOrigixValue(running, delta, range)
                                if (next == running) break
                                running = next
                                haptics.perform(OrigixHapticType.Tick)
                                latestOnChange(running)
                                delay(90)
                            }
                        }
                        waitForUpOrCancellation()
                        repeatJob.cancel()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val iconTint = if (enabled) colors.textPrimary else colors.textTertiary
        Canvas(modifier = Modifier.size(12.dp)) {
            val stroke = 1.8.dp.toPx()
            val mid = size.height * 0.5f
            drawLine(iconTint, Offset(0f, mid), Offset(size.width, mid), strokeWidth = stroke, cap = StrokeCap.Round)
            if (isPlus) {
                val midX = size.width * 0.5f
                drawLine(iconTint, Offset(midX, 0f), Offset(midX, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}
