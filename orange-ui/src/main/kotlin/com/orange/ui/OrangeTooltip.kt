package com.orange.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout

/**
 * 通用轻玻璃提示气泡容器：
 * - 自动防出屏（上方空间不足自动翻转至下方、水平钳制 `12.dp` 边距、限宽 `260.dp`）；
 * - 非破坏性长按检测，不吞噬子按钮短按点击事件。
 */
@Composable
fun OrangeTooltipBox(
    tooltip: String,
    modifier: Modifier = Modifier,
    visible: Boolean? = null,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val shape = remember { G2RoundedCornerShape(14.dp) }
    var longPressShown by remember { mutableStateOf(false) }
    var triggerToken by remember { mutableIntStateOf(0) }
    val active = visible ?: longPressShown

    LaunchedEffect(active, triggerToken, tooltip) {
        if (active && visible == null) {
            delay(1800)
            longPressShown = false
        }
    }

    val gapPx = with(density) { 8.dp.roundToPx() }
    val marginPx = with(density) { 12.dp.roundToPx() }
    val positionProvider = remember(gapPx, marginPx) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val maxX = (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
                val centeredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
                val x = centeredX.coerceIn(marginPx, maxX)

                val aboveY = anchorBounds.top - popupContentSize.height - gapPx
                val belowY = anchorBounds.bottom + gapPx
                val y = if (aboveY >= marginPx) {
                    aboveY
                } else {
                    belowY.coerceIn(marginPx, (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx))
                }
                return IntOffset(x, y)
            }
        }
    }

    val observeLongPress = if (visible == null) {
        Modifier.pointerInput(Unit) {
            val longPressMs = viewConfiguration.longPressTimeoutMillis
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                var timedOut = false
                try {
                    withTimeout(longPressMs) {
                        waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    }
                } catch (_: TimeoutCancellationException) {
                    timedOut = true
                }
                if (timedOut) {
                    haptics.perform(OrangeHapticType.LongPress)
                    longPressShown = true
                    triggerToken += 1
                    // Consume remaining events on Initial pass until release so child onClick does not fire.
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                        if (event.changes.none { it.pressed }) break
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(observeLongPress),
        contentAlignment = Alignment.Center,
    ) {
        content()

        if (active && tooltip.isNotEmpty()) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = {
                    longPressShown = false
                    onDismissRequest?.invoke()
                },
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .orangeGlass(
                            level = OrangeGlassLevel.L4,
                            shape = shape,
                            cornerRadius = 14.dp,
                            useLiveBackdrop = false,
                        )
                        .semantics { liveRegion = LiveRegionMode.Polite }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    OrangeText(
                        text = tooltip,
                        color = colors.textPrimary,
                        style = OrangeTheme.typography.caption.copy(fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
    }
}
