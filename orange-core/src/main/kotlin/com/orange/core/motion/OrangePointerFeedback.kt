package com.orange.core.motion

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * 为大屏/平板键鼠场景提供零重组的悬停高亮与键盘焦点边框（须置于 `clickable` / `focusable` 之前以监听子焦点节点）。
 */
fun Modifier.orangeHoverFocus(
    cornerRadius: Dp = 12.dp,
    hoverColor: Color = Color.Black.copy(alpha = 0.05f),
    focusRingColor: Color = Color(0xFF0A59F7).copy(alpha = 0.72f),
    enabled: Boolean = true,
): Modifier = this then OrangeHoverFocusElement(
    cornerRadius = cornerRadius,
    hoverColor = hoverColor,
    focusRingColor = focusRingColor,
    enabled = enabled,
)

private data class OrangeHoverFocusElement(
    val cornerRadius: Dp,
    val hoverColor: Color,
    val focusRingColor: Color,
    val enabled: Boolean,
) : ModifierNodeElement<OrangeHoverFocusNode>() {
    override fun create(): OrangeHoverFocusNode = OrangeHoverFocusNode(
        cornerRadius = cornerRadius,
        hoverColor = hoverColor,
        focusRingColor = focusRingColor,
        enabled = enabled,
    )

    override fun update(node: OrangeHoverFocusNode) {
        node.updateParams(cornerRadius, hoverColor, focusRingColor, enabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "orangeHoverFocus"
        properties["cornerRadius"] = cornerRadius
        properties["enabled"] = enabled
    }
}

private class OrangeHoverFocusNode(
    private var cornerRadius: Dp,
    private var hoverColor: Color,
    private var focusRingColor: Color,
    private var enabled: Boolean,
) : Modifier.Node(), PointerInputModifierNode, FocusEventModifierNode, DrawModifierNode {

    private var hovered: Boolean = false
    private var focused: Boolean = false

    fun updateParams(
        newCornerRadius: Dp,
        newHoverColor: Color,
        newFocusRingColor: Color,
        newEnabled: Boolean,
    ) {
        val visualChanged = cornerRadius != newCornerRadius ||
            hoverColor != newHoverColor ||
            focusRingColor != newFocusRingColor ||
            enabled != newEnabled
        cornerRadius = newCornerRadius
        hoverColor = newHoverColor
        focusRingColor = newFocusRingColor
        enabled = newEnabled
        if (!newEnabled) {
            hovered = false
            focused = false
        }
        if (visualChanged) invalidateDraw()
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (pass != PointerEventPass.Main || !enabled) return
        when (pointerEvent.type) {
            PointerEventType.Enter -> if (!hovered) {
                hovered = true
                invalidateDraw()
            }
            PointerEventType.Exit -> if (hovered) {
                hovered = false
                invalidateDraw()
            }
        }
    }

    override fun onCancelPointerInput() {
        if (hovered) {
            hovered = false
            invalidateDraw()
        }
    }

    override fun onFocusEvent(focusState: FocusState) {
        val nextFocused = enabled && focusState.isFocused
        if (focused != nextFocused) {
            focused = nextFocused
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (!enabled) return
        val rPx = cornerRadius.toPx().coerceAtLeast(0f)
        val radius = CornerRadius(rPx, rPx)
        if (hovered) {
            drawRoundRect(color = hoverColor, cornerRadius = radius)
        }
        if (focused) {
            val strokePx = 2.dp.toPx()
            drawRoundRect(
                color = focusRingColor,
                cornerRadius = radius,
                style = Stroke(width = strokePx),
            )
        }
    }
}
