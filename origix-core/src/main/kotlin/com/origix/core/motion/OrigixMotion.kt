package com.origix.core.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput

/**
 * OriginOS 7 原子动效 7.0 弹簧物理与曲线预设。
 */
object OrigixMotion {
    /** 官方默认弹性参数：`stiffness = 1500f, dampingRatio = 0.5f`。 */
    const val DefaultStiffness: Float = 1500f
    const val DefaultDampingRatio: Float = 0.5f

    /** 官方默认缓动曲线（微过冲）。 */
    val DefaultEasing: CubicBezierEasing = CubicBezierEasing(0.26f, 1.02f, 0.35f, 0.97f)

    fun <T> defaultSpring(): SpringSpec<T> = spring(
        dampingRatio = DefaultDampingRatio,
        stiffness = DefaultStiffness,
    )

    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = 1200f,
    )

    fun <T> bouncySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = 800f,
    )

    fun <T> gentleSpring(): SpringSpec<T> = spring(
        dampingRatio = 0.85f,
        stiffness = 400f,
    )

    const val PopupEnterDurationMs: Int = 150
    const val PopupExitDurationMs: Int = 200
    const val DialogEnterDurationMs: Int = 400
    const val DialogExitDurationMs: Int = 300
}

/**
 * 控件流体按压形变参数。
 */
@Immutable
data class OrigixLiquidSpec(
    val pressedScale: Float,
    val pressStiffness: Float = 900f,
    val releaseDampingRatio: Float = 0.62f,
    val releaseStiffness: Float = 750f,
) {
    companion object {
        val Button = OrigixLiquidSpec(pressedScale = 0.96f)
        val Fab = OrigixLiquidSpec(pressedScale = 1.08f, releaseDampingRatio = 0.55f)
        val Card = OrigixLiquidSpec(pressedScale = 0.985f, pressStiffness = 1100f, releaseDampingRatio = 0.75f)
        val BottomSheet = OrigixLiquidSpec(pressedScale = 0.99f)
        val SearchBar = OrigixLiquidSpec(pressedScale = 0.985f)
        val Popup = OrigixLiquidSpec(pressedScale = 0.97f)
        val Toolbar = OrigixLiquidSpec(pressedScale = 0.94f)
    }
}

/**
 * 首帧可打断的流体按压缩放修饰符。
 */
fun Modifier.origixLiquidPress(
    enabled: Boolean = true,
    spec: OrigixLiquidSpec = OrigixLiquidSpec.Button,
): Modifier = composed {
    if (!enabled) return@composed this
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) spec.pressedScale else 1f,
        animationSpec = if (pressed) {
            spring(dampingRatio = 0.88f, stiffness = spec.pressStiffness)
        } else {
            spring(dampingRatio = spec.releaseDampingRatio, stiffness = spec.releaseStiffness)
        },
        label = "origix_liquid_press",
    )
    this
        .pointerInput(enabled) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}
