package com.origix.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import com.origix.core.theme.OrigixTexturedTier
import com.origix.core.theme.OrigixTheme
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * OriginOS 7「点触光感」8 套官方场景预设参数（对齐 `TouchLightParamentMap`）。
 */
@Immutable
data class OrigixTouchLightStyle(
    val lightPeakAlpha: Float,
    val darkPeakAlpha: Float,
    val coreRatio: Float,
    val coreEndRatio: Float,
)

enum class OrigixTouchLightScene(val style: OrigixTouchLightStyle) {
    SEARCH_VIEW(OrigixTouchLightStyle(0.40f, 0.15f, 0.20f, 0.80f)),
    BOTTOM_NAV(OrigixTouchLightStyle(0.40f, 0.15f, 0.30f, 0.80f)),
    TITLE(OrigixTouchLightStyle(0.40f, 0.15f, 0.30f, 0.80f)),
    LONG_TITLE(OrigixTouchLightStyle(0.40f, 0.15f, 0.25f, 0.80f)),
    MENU(OrigixTouchLightStyle(0.40f, 0.15f, 0.20f, 0.80f)),
    DIALOG(OrigixTouchLightStyle(0.40f, 0.15f, 0.20f, 0.80f)),
    BUTTON(OrigixTouchLightStyle(0.40f, 0.15f, 0.00f, 1.00f)),
    PANEL(OrigixTouchLightStyle(0.40f, 0.05f, 0.00f, 1.00f)),
}

/**
 * 点触瞬时光波反馈：手指按下时从触点向外扩散瞬时高光涟漪，松手后平滑消散。
 */
fun Modifier.origixTouchLight(
    scene: OrigixTouchLightScene = OrigixTouchLightScene.BUTTON,
    shape: Shape,
    enabled: Boolean? = null,
): Modifier = composed {
    val activeEnabled = (enabled ?: OrigixTheme.touchLightEnabled) &&
        OrigixTheme.texturedTier != OrigixTexturedTier.OFF
    if (!activeEnabled) return@composed this

    val isDark = OrigixTheme.isDark
    val scope = rememberCoroutineScope()
    var touchOffset by remember { mutableStateOf(Offset.Zero) }
    val spreadProgress = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }
    val peakAlpha = if (isDark) scene.style.darkPeakAlpha else scene.style.lightPeakAlpha

    this
        .clip(shape)
        .pointerInput(scene, peakAlpha) {
            awaitPointerEventScope {
                while (true) {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    touchOffset = down.position
                    scope.launch {
                        spreadProgress.snapTo(scene.style.coreRatio.coerceAtLeast(0.08f))
                        alphaAnim.snapTo(peakAlpha)
                        spreadProgress.animateTo(
                            targetValue = scene.style.coreEndRatio.coerceAtLeast(0.85f),
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                        )
                    }
                    waitForUpOrCancellation()
                    scope.launch {
                        alphaAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 360f),
                        )
                    }
                }
            }
        }
        .drawWithContent {
            drawContent()
            val alpha = alphaAnim.value
            if (alpha > 0.005f) {
                val maxRadius = hypot(size.width, size.height).coerceAtLeast(32f)
                val radius = (maxRadius * spreadProgress.value).coerceAtLeast(16f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = alpha),
                            Color.White.copy(alpha = alpha * 0.45f),
                            Color.Transparent,
                        ),
                        center = touchOffset,
                        radius = radius,
                    ),
                )
            }
        }
}
