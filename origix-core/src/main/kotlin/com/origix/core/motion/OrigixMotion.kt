package com.origix.core.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.launch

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
 * 首帧可打断的流体按压缩放修饰符（基于 `Modifier.Node` 零额外重组）。
 */
fun Modifier.origixLiquidPress(
    enabled: Boolean = true,
    spec: OrigixLiquidSpec = OrigixLiquidSpec.Button,
): Modifier = this then OrigixLiquidPressElement(enabled = enabled, spec = spec)

private data class OrigixLiquidPressElement(
    val enabled: Boolean,
    val spec: OrigixLiquidSpec,
) : ModifierNodeElement<OrigixLiquidPressNode>() {
    override fun create(): OrigixLiquidPressNode = OrigixLiquidPressNode(enabled, spec)

    override fun update(node: OrigixLiquidPressNode) {
        node.updateParams(enabled, spec)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "origixLiquidPress"
        properties["enabled"] = enabled
        properties["spec"] = spec
    }
}

private class OrigixLiquidPressNode(
    private var enabled: Boolean,
    private var spec: OrigixLiquidSpec,
) : DelegatingNode(), PointerInputModifierNode, LayoutModifierNode {

    private val scaleAnim = Animatable(1f)

    private val pointerNode = delegate(
        SuspendingPointerInputModifierNode {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    if (!enabled) {
                        waitForUpOrCancellation()
                        continue
                    }
                    coroutineScope.launch {
                        scaleAnim.animateTo(
                            targetValue = spec.pressedScale,
                            animationSpec = spring(dampingRatio = 0.88f, stiffness = spec.pressStiffness),
                        )
                    }
                    waitForUpOrCancellation()
                    coroutineScope.launch {
                        scaleAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = spec.releaseDampingRatio,
                                stiffness = spec.releaseStiffness,
                            ),
                        )
                    }
                }
            }
        },
    )

    fun updateParams(newEnabled: Boolean, newSpec: OrigixLiquidSpec) {
        val enabledChanged = enabled != newEnabled
        enabled = newEnabled
        spec = newSpec
        if (!newEnabled && enabledChanged) {
            pointerNode.resetPointerInputHandler()
            if (isAttached) {
                coroutineScope.launch { scaleAnim.snapTo(1f) }
            }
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

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val s = if (enabled) scaleAnim.value else 1f
                scaleX = s
                scaleY = s
            }
        }
    }
}
