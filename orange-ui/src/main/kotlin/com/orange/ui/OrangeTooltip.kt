package com.orange.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.delay

/**
 * 通用轻玻璃提示气泡容器：长按或显式 [visible] 控制时，自动在锚点上方弹起解释文案并在 1.8 秒后消隐。
 */
@OptIn(ExperimentalFoundationApi::class)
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
    val active = visible ?: longPressShown

    LaunchedEffect(active) {
        if (active && visible == null) {
            delay(1800)
            longPressShown = false
        }
    }

    val yOffsetPx = with(density) { (-44).dp.roundToPx() }

    Box(
        modifier = modifier.then(
            if (visible == null) {
                Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = {
                        haptics.perform(OrangeHapticType.LongPress)
                        longPressShown = true
                    },
                )
            } else {
                Modifier
            },
        ),
        contentAlignment = Alignment.Center,
    ) {
        content()

        if (active && tooltip.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, yOffsetPx),
                onDismissRequest = {
                    longPressShown = false
                    onDismissRequest?.invoke()
                },
            ) {
                Box(
                    modifier = Modifier
                        .orangeGlass(
                            level = OrangeGlassLevel.L4,
                            shape = shape,
                            cornerRadius = 14.dp,
                            useLiveBackdrop = false,
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    BasicText(
                        text = tooltip,
                        style = OrangeTheme.typography.caption.merge(
                            TextStyle(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium,
                            ),
                        ),
                    )
                }
            }
        }
    }
}
