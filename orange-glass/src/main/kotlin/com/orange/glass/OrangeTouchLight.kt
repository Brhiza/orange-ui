package com.orange.glass

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import com.orange.core.theme.LocalOrangeColors
import com.orange.core.theme.LocalOrangeIsDark
import com.orange.core.theme.LocalOrangeTexturedTier
import com.orange.core.theme.LocalOrangeTouchLightEnabled
import com.orange.core.theme.OrangeTexturedTier
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

/**
 * OriginOS 7「点触光感」8 套官方场景预设参数（对齐 `TouchLightParamentMap`）。
 */
@Immutable
data class OrangeTouchLightStyle(
    val lightPeakAlpha: Float,
    val darkPeakAlpha: Float,
    val coreRatio: Float,
    val coreEndRatio: Float,
)

enum class OrangeTouchLightScene(val style: OrangeTouchLightStyle) {
    SEARCH_VIEW(OrangeTouchLightStyle(0.40f, 0.15f, 0.20f, 0.80f)),
    BOTTOM_NAV(OrangeTouchLightStyle(0.40f, 0.15f, 0.30f, 0.80f)),
    TITLE(OrangeTouchLightStyle(0.40f, 0.15f, 0.30f, 0.80f)),
    LONG_TITLE(OrangeTouchLightStyle(0.40f, 0.15f, 0.25f, 0.80f)),
    MENU(OrangeTouchLightStyle(0.40f, 0.15f, 0.20f, 0.80f)),
    DIALOG(OrangeTouchLightStyle(0.40f, 0.15f, 0.20f, 0.80f)),
    BUTTON(OrangeTouchLightStyle(0.40f, 0.15f, 0.00f, 1.00f)),
    PANEL(OrangeTouchLightStyle(0.40f, 0.05f, 0.00f, 1.00f)),
}

/**
 * 点触瞬时光波反馈：手指按下时从触点向外扩散瞬时高光涟漪，松手后平滑消散（基于 `Modifier.Node`）。
 */
fun Modifier.orangeTouchLight(
    scene: OrangeTouchLightScene = OrangeTouchLightScene.BUTTON,
    shape: Shape,
    enabled: Boolean? = null,
): Modifier = this
    .clip(shape)
    .then(OrangeTouchLightElement(scene = scene, enabled = enabled))

private data class OrangeTouchLightElement(
    val scene: OrangeTouchLightScene,
    val enabled: Boolean?,
) : ModifierNodeElement<OrangeTouchLightNode>() {
    override fun create(): OrangeTouchLightNode = OrangeTouchLightNode(scene, enabled)

    override fun update(node: OrangeTouchLightNode) {
        node.updateParams(scene, enabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "orangeTouchLight"
        properties["scene"] = scene
        properties["enabled"] = enabled
    }
}

private class OrangeTouchLightNode(
    private var scene: OrangeTouchLightScene,
    private var enabled: Boolean?,
) : DelegatingNode(),
    CompositionLocalConsumerModifierNode,
    PointerInputModifierNode,
    DrawModifierNode {

    private var touchOffset: Offset = Offset.Zero
    private var spreadValue by mutableFloatStateOf(0f)
    private var alphaValue by mutableFloatStateOf(0f)
    private var animJob: Job? = null
    private var cachedCenter: Offset = Offset.Unspecified
    private var cachedRadius: Float = -1f
    private var cachedTint: Color = Color.Unspecified
    private var cachedBrush: Brush? = null

    private fun isEffectActive(): Boolean =
        (enabled != false) &&
            currentValueOf(LocalOrangeTouchLightEnabled) &&
            currentValueOf(LocalOrangeTexturedTier) != OrangeTexturedTier.OFF

    private fun getCachedRadialBrush(tintBase: Color, center: Offset, radius: Float): Brush {
        val existing = cachedBrush
        if (existing != null &&
            cachedTint == tintBase &&
            cachedCenter == center &&
            abs(cachedRadius - radius) <= 1f
        ) {
            return existing
        }
        return Brush.radialGradient(
            colors = listOf(
                tintBase,
                tintBase.copy(alpha = tintBase.alpha * 0.45f),
                Color.Transparent,
            ),
            center = center,
            radius = radius,
        ).also {
            cachedTint = tintBase
            cachedCenter = center
            cachedRadius = radius
            cachedBrush = it
        }
    }

    private fun resetVisualState() {
        animJob?.cancel()
        animJob = null
        alphaValue = 0f
        spreadValue = 0f
    }

    private val pointerNode = delegate(
        SuspendingPointerInputModifierNode {
            awaitPointerEventScope {
                while (true) {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!isEffectActive()) {
                        waitForUpOrCancellation()
                        continue
                    }
                    touchOffset = down.position
                    val isDark = currentValueOf(LocalOrangeIsDark)
                    val peakAlpha = if (isDark) scene.style.darkPeakAlpha else scene.style.lightPeakAlpha
                    val startSpread = scene.style.coreRatio.coerceAtLeast(0.08f)
                    val endSpread = scene.style.coreEndRatio.coerceAtLeast(0.85f)
                    animJob?.cancel()
                    spreadValue = startSpread
                    alphaValue = peakAlpha
                    animJob = coroutineScope.launch {
                        AnimationState(initialValue = startSpread).animateTo(
                            targetValue = endSpread,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                        ) {
                            spreadValue = value
                        }
                    }
                    waitForUpOrCancellation()
                    val fadeStart = alphaValue
                    animJob?.cancel()
                    animJob = coroutineScope.launch {
                        AnimationState(initialValue = fadeStart).animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 360f),
                        ) {
                            alphaValue = value
                        }
                    }
                }
            }
        },
    )

    fun updateParams(newScene: OrangeTouchLightScene, newEnabled: Boolean?) {
        val changed = scene != newScene || enabled != newEnabled
        scene = newScene
        enabled = newEnabled
        if (changed) {
            if (isAttached && !isEffectActive()) {
                resetVisualState()
            }
            invalidateDraw()
        }
    }

    override fun onDetach() {
        resetVisualState()
        cachedBrush = null
        cachedCenter = Offset.Unspecified
        cachedRadius = -1f
        cachedTint = Color.Unspecified
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        pointerNode.onPointerEvent(pointerEvent, pass, bounds)
    }

    override fun onCancelPointerInput() {
        pointerNode.onCancelPointerInput()
        if (isAttached && alphaValue > 0f) {
            val fadeStart = alphaValue
            animJob?.cancel()
            animJob = coroutineScope.launch {
                AnimationState(initialValue = fadeStart).animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = 420f),
                ) {
                    alphaValue = value
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!isEffectActive()) return
        val alpha = alphaValue
        if (alpha > 0.005f) {
            val isDark = currentValueOf(LocalOrangeIsDark)
            val tintBase = if (isDark) Color.White else currentValueOf(LocalOrangeColors).textPrimary
            val effectiveAlpha = if (isDark) alpha else (alpha * 0.28f)
            val maxRadius = hypot(size.width, size.height).coerceAtLeast(32f)
            val radius = (maxRadius * spreadValue).coerceAtLeast(16f)
            drawRect(
                brush = getCachedRadialBrush(tintBase, touchOffset, radius),
                alpha = effectiveAlpha.coerceIn(0f, 1f),
            )
        }
    }
}
