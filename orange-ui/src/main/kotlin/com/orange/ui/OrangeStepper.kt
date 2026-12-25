package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal fun stepOrangeValue(current: Int, delta: Int, range: IntRange): Int {
    if (range.isEmpty()) return current
    val next = (current.toLong() + delta.toLong()).coerceIn(range.first.toLong(), range.last.toLong())
    return next.toInt()
}

/**
 * OriginOS 7 数值步进器（G2 圆角胶囊 `-  值  +`，支持长按连续加减、无障碍点击与防溢出）。
 */
@Composable
fun OrangeStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 0..100,
    step: Int = 1,
    enabled: Boolean = true,
    formatter: (Int) -> String = Int::toString,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val safeStep = step.coerceAtLeast(1)
    val canDecrease = enabled && !range.isEmpty() && value > range.first
    val canIncrease = enabled && !range.isEmpty() && value < range.last

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .heightIn(min = OrangeSpacing.MinTouchTarget)
            .drawBehind {
                val verticalInset = 5.dp.toPx()
                val pillH = (size.height - verticalInset * 2f).coerceAtLeast(38.dp.toPx()).coerceAtMost(size.height)
                val top = (size.height - pillH) / 2f
                val radius = 14.dp.toPx()
                drawRoundRect(
                    color = colors.inputSurface,
                    topLeft = Offset(0f, top),
                    size = Size(size.width, pillH),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
            .padding(horizontal = 3.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StepperActionButton(
            isPlus = false,
            enabled = canDecrease,
            description = strings.decrease,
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
            OrangeText(
                text = formatter(value),
                maxLines = 1,
                color = colors.textPrimary,
                style = OrangeTheme.typography.button.merge(TextStyle(fontWeight = FontWeight.SemiBold)),
            )
        }

        StepperActionButton(
            isPlus = true,
            enabled = canIncrease,
            description = strings.increase,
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
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val scope = rememberCoroutineScope()
    val btnShape = remember { G2RoundedCornerShape(11.dp) }
    val latestValue by rememberUpdatedState(currentValue)
    val latestOnChange by rememberUpdatedState(onValueChange)

    fun performSingleStep(): Boolean {
        val next = stepOrangeValue(latestValue, delta, range)
        return if (next != latestValue) {
            haptics.perform(OrangeHapticType.Tick)
            latestOnChange(next)
            true
        } else {
            false
        }
    }

    Box(
        modifier = Modifier
            .orangeMinTouchTarget(minWidth = OrangeSpacing.MinTouchTarget, minHeight = OrangeSpacing.MinTouchTarget)
            .orangeHoverFocus(cornerRadius = 11.dp, enabled = enabled)
            .onKeyEvent { keyEvent ->
                if (!enabled) return@onKeyEvent false
                val isActivateKey = keyEvent.key == Key.Enter ||
                    keyEvent.key == Key.NumPadEnter ||
                    keyEvent.key == Key.Spacebar ||
                    keyEvent.key == Key.DirectionCenter
                if (isActivateKey && keyEvent.type == KeyEventType.KeyDown) {
                    performSingleStep()
                } else {
                    false
                }
            }
            .focusable(enabled = enabled)
            .semantics {
                role = Role.Button
                contentDescription = description
                if (!enabled) {
                    disabled()
                } else {
                    onClick(label = description) {
                        performSingleStep()
                    }
                }
            }
            .pointerInput(enabled, delta, range) {
                if (!enabled) return@pointerInput
                val slop = viewConfiguration.touchSlop
                val longPressMs = viewConfiguration.longPressTimeoutMillis.coerceAtLeast(350L)
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    var cancelled = false
                    var repeated = false
                    val repeatJob = scope.launch {
                        delay(longPressMs)
                        repeated = true
                        var running = latestValue
                        while (true) {
                            val next = stepOrangeValue(running, delta, range)
                            if (next == running) break
                            running = next
                            haptics.perform(OrangeHapticType.Tick)
                            latestOnChange(running)
                            delay(90)
                        }
                    }
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || change.isConsumed) {
                                cancelled = true
                                break
                            }
                            if (!change.pressed) {
                                break
                            }
                            if ((change.position - down.position).getDistance() > slop) {
                                cancelled = true
                                break
                            }
                        }
                    } finally {
                        repeatJob.cancel()
                    }
                    if (!cancelled && !repeated) {
                        performSingleStep()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(32.dp)
                .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Toolbar)
                .clip(btnShape)
                .background(if (enabled) colors.cardSurface else Color.Transparent)
                .orangeTouchLight(
                    scene = OrangeTouchLightScene.BUTTON,
                    shape = btnShape,
                    enabled = if (enabled) null else false,
                ),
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
}
