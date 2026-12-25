package com.orange.ui

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * 验证码获取 / 防连点倒计时按钮。
 * 当 [counting] 为 `true` 时基于单调时钟（`elapsedRealtime`）倒数并禁用重复点击，归零后触发 [onFinished]。
 */
@Composable
fun OrangeCountdownButton(
    counting: Boolean,
    onClick: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    totalSeconds: Int = 60,
    enabled: Boolean = true,
    idleText: String = OrangeTheme.strings.getVerificationCode,
    countingTextTemplate: ((Int) -> String)? = null,
    style: OrangeButtonStyle = OrangeButtonStyle.Secondary,
    cornerRadius: Dp = 20.dp,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val strings = OrangeTheme.strings
    val resolvedCountingTemplate = countingTextTemplate ?: { seconds ->
        String.format(Locale.ROOT, strings.resendAfterSeconds, seconds)
    }
    val latestOnFinished by rememberUpdatedState(onFinished)
    var endElapsedMs by rememberSaveable(counting, totalSeconds) {
        mutableLongStateOf(
            if (counting && totalSeconds > 0) {
                SystemClock.elapsedRealtime() + totalSeconds * 1000L
            } else {
                0L
            },
        )
    }
    var remaining by rememberSaveable(counting, totalSeconds) {
        mutableIntStateOf(if (counting && totalSeconds > 0) totalSeconds else 0)
    }

    LaunchedEffect(counting, totalSeconds) {
        if (!counting) {
            endElapsedMs = 0L
            remaining = 0
            return@LaunchedEffect
        }
        if (totalSeconds <= 0) {
            endElapsedMs = 0L
            remaining = 0
            latestOnFinished()
            return@LaunchedEffect
        }
        val nowStart = SystemClock.elapsedRealtime()
        if (endElapsedMs <= 0L || endElapsedMs - nowStart > totalSeconds * 1000L + 2000L) {
            endElapsedMs = nowStart + totalSeconds * 1000L
        }
        while (true) {
            val now = SystemClock.elapsedRealtime()
            val secsLeft = orangeCountdownRemainingSeconds(endElapsedMs, now)
            remaining = secsLeft
            if (secsLeft <= 0) {
                latestOnFinished()
                return@LaunchedEffect
            }
            val msToNextTick = ((endElapsedMs - now) - (secsLeft - 1L) * 1000L).coerceIn(16L, 1000L)
            delay(msToNextTick)
        }
    }

    OrangeButton(
        text = if (counting && remaining > 0) resolvedCountingTemplate(remaining) else idleText,
        onClick = onClick,
        modifier = modifier,
        style = style,
        enabled = enabled && !counting,
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        contentColor = contentColor,
    )
}
