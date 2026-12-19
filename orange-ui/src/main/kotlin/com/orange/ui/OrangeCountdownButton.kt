package com.orange.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * 验证码获取 / 防连点倒计时按钮。
 * 当 [counting] 为 `true` 时自动每秒倒数并禁用重复点击，归零后触发 [onFinished]。
 */
@Composable
fun OrangeCountdownButton(
    counting: Boolean,
    onClick: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    totalSeconds: Int = 60,
    enabled: Boolean = true,
    idleText: String = "获取验证码",
    countingTextTemplate: (Int) -> String = { "${it}s 后重发" },
    style: OrangeButtonStyle = OrangeButtonStyle.Secondary,
    cornerRadius: Dp = 20.dp,
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    var remaining by remember(counting, totalSeconds) {
        mutableIntStateOf(if (counting && totalSeconds > 0) totalSeconds else 0)
    }

    LaunchedEffect(counting, totalSeconds) {
        if (!counting) {
            remaining = 0
            return@LaunchedEffect
        }
        if (totalSeconds <= 0) {
            remaining = 0
            latestOnFinished()
            return@LaunchedEffect
        }
        var current = totalSeconds
        remaining = current
        while (current > 0) {
            delay(1000L)
            current -= 1
            remaining = current
        }
        latestOnFinished()
    }

    OrangeButton(
        text = if (counting && remaining > 0) countingTextTemplate(remaining) else idleText,
        onClick = onClick,
        modifier = modifier,
        style = style,
        enabled = enabled && !counting,
        cornerRadius = cornerRadius,
    )
}
