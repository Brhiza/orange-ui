package com.origix.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Immutable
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
import com.origix.core.theme.LocalOrigixIsDark
import com.origix.core.theme.LocalOrigixTexturedTier
import com.origix.core.theme.LocalOrigixTouchLightEnabled
import com.origix.core.theme.OrigixTexturedTier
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
 * 点触瞬时光波反馈：手指按下时从触点向外扩散瞬时高光涟漪，松手后平滑消散（基于 `Modifier.Node`）。
 */
fun Modifier.origixTouchLight(
    scene: OrigixTouchLightScene = OrigixTouchLightScene.BUTTON,
    shape: Shape,
    enabled: Boolean? = null,
): Modifier = this
    .clip(shape)
    .then(OrigixTouchLightElement(scene = scene, enabled = enabled))

private data class OrigixTouchLightElement(
    val scene: OrigixTouchLightScene,
    val enabled: Boolean?,
) : ModifierNodeElement<OrigixTouchLightNode>() {
    override fun create(): OrigixTouchLightNode = OrigixTouchLightNode(scene, enabled)

    override fun update(node: OrigixTouchLightNode) {
        node.updateParams(scene, enabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "origixTouchLight"
        properties["scene"] = scene
        properties["enabled"] = enabled
    }
}

private class OrigixTouchLightNode(
    private var scene: OrigixTouchLightScene,
    private var enabled: Boolean?,
) : DelegatingNode(),
    CompositionLocalConsumerModifierNode,
    PointerInputModifierNode,
    DrawModifierNode {

    private var touchOffset: Offset = Offset.Zero
    private val spreadProgress = Animatable(0f)
    private val alphaAnim = Animatable(0f)

    private fun isEffectActive(): Boolean =
        (enabled ?: currentValueOf(LocalOrigixTouchLightEnabled)) &&
            currentValueOf(LocalOrigixTexturedTier) != OrigixTexturedTier.OFF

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
                    val isDark = currentValueOf(LocalOrigixIsDark)
                    val peakAlpha = if (isDark) scene.style.darkPeakAlpha else scene.style.lightPeakAlpha
                    coroutineScope.launch {
                        spreadProgress.snapTo(scene.style.coreRatio.coerceAtLeast(0.08f))
                        alphaAnim.snapTo(peakAlpha)
                        spreadProgress.animateTo(
                            targetValue = scene.style.coreEndRatio.coerceAtLeast(0.85f),
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                        )
                    }
                    waitForUpOrCancellation()
                    coroutineScope.launch {
                        alphaAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 360f),
                        )
                    }
                }
            }
        },
    )

    fun updateParams(newScene: OrigixTouchLightScene, newEnabled: Boolean?) {
        val changed = scene != newScene || enabled != newEnabled
        scene = newScene
        enabled = newEnabled
        if (changed) {
            if (isAttached && !isEffectActive()) {
                coroutineScope.launch { alphaAnim.snapTo(0f) }
            }
            invalidateDraw()
        }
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
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!isEffectActive()) return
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
