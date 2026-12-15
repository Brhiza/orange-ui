package com.origix.core.haptics

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/**
 * OriginOS 7 组件触感反馈类型，映射原生 Android `HapticFeedbackConstants`。
 */
enum class OrigixHapticType {
    Click,
    Confirm,
    Reject,
    Tick,
    SegmentTick,
    LongPress,
}

val LocalOrigixHapticsEnabled = staticCompositionLocalOf { true }

/**
 * 基于当前宿主 View 的轻量触感反馈触发器，自动遵循主题 [LocalOrigixHapticsEnabled] 开关。
 */
@Stable
class OrigixHaptics(
    private val view: View,
    private val enabled: Boolean,
) {
    fun perform(type: OrigixHapticType) {
        if (!enabled) return
        val constant = when (type) {
            OrigixHapticType.Click -> HapticFeedbackConstants.KEYBOARD_TAP
            OrigixHapticType.Confirm -> if (Build.VERSION.SDK_INT >= 30) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.CONTEXT_CLICK
            }
            OrigixHapticType.Reject -> if (Build.VERSION.SDK_INT >= 30) {
                HapticFeedbackConstants.REJECT
            } else {
                HapticFeedbackConstants.LONG_PRESS
            }
            OrigixHapticType.Tick -> HapticFeedbackConstants.CLOCK_TICK
            OrigixHapticType.SegmentTick -> when {
                Build.VERSION.SDK_INT >= 34 -> HapticFeedbackConstants.SEGMENT_TICK
                Build.VERSION.SDK_INT >= 27 -> HapticFeedbackConstants.TEXT_HANDLE_MOVE
                else -> HapticFeedbackConstants.CLOCK_TICK
            }
            OrigixHapticType.LongPress -> HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }
}

@Composable
fun rememberOrigixHaptics(enabled: Boolean = LocalOrigixHapticsEnabled.current): OrigixHaptics {
    val view = LocalView.current
    return remember(view, enabled) { OrigixHaptics(view, enabled) }
}
