package com.orange.core.motion

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScrollModifierNode
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp

/**
 * OriginOS 7 阻尼越界映射：按视口尺度平滑收敛至 [maxOverScrollPx]，保持奇对称与单调递增。
 */
internal fun calculateOverScrollOffset(
    rawDragPx: Float,
    viewportPx: Float,
    maxOverScrollPx: Float,
): Float {
    if (rawDragPx == 0f || viewportPx <= 0f || maxOverScrollPx <= 0f) return 0f
    val sign = if (rawDragPx >= 0f) 1f else -1f
    val dampScale = (viewportPx * 0.45f).coerceAtLeast(1f)
    return sign * maxOverScrollPx * (1f - exp(-abs(rawDragPx) / dampScale))
}

/**
 * 禁用系统原生 Stretch 拉伸效果，配合 [Modifier.orangeOverScroll] 实现 OriginOS 弹簧越界回弹。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrangeNoSystemOverscroll(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOverscrollConfiguration provides null, content = content)
}

/**
 * 垂直列表弹簧越界回弹修饰符（对标 MIUIX `overScrollVertical`，基于 `Modifier.Node`）。
 */
fun Modifier.orangeOverScroll(
    enabled: Boolean = true,
    maxOverScroll: Dp = 120.dp,
): Modifier = this then OrangeOverScrollElement(enabled = enabled, maxOverScroll = maxOverScroll)

private data class OrangeOverScrollElement(
    val enabled: Boolean,
    val maxOverScroll: Dp,
) : ModifierNodeElement<OrangeOverScrollNode>() {
    override fun create(): OrangeOverScrollNode = OrangeOverScrollNode(enabled, maxOverScroll)

    override fun update(node: OrangeOverScrollNode) {
        node.updateParams(enabled, maxOverScroll)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "orangeOverScroll"
        properties["enabled"] = enabled
        properties["maxOverScroll"] = maxOverScroll
    }
}

private class OrangeOverScrollNode(
    private var enabled: Boolean,
    private var maxOverScroll: Dp,
) : DelegatingNode(),
    CompositionLocalConsumerModifierNode,
    LayoutModifierNode,
    LayoutAwareModifierNode,
    NestedScrollConnection {

    private var offsetPx by mutableFloatStateOf(0f)
    private var animJob: Job? = null
    private var rawDragPx = 0f
    private var viewportHeightPx = 1600f
    private var maxPx = 360f

    init {
        delegate(nestedScrollModifierNode(this, null))
    }

    private fun animateOffsetTo(target: Float) {
        val start = offsetPx
        animJob?.cancel()
        animJob = coroutineScope.launch {
            AnimationState(initialValue = start).animateTo(target, OrangeMotion.snappySpring()) {
                offsetPx = value
            }
        }
    }

    fun updateParams(newEnabled: Boolean, newMaxOverScroll: Dp) {
        val wasEnabled = enabled
        val maxChanged = maxOverScroll != newMaxOverScroll
        enabled = newEnabled
        maxOverScroll = newMaxOverScroll
        if (!newEnabled && wasEnabled) {
            rawDragPx = 0f
            animJob?.cancel()
            animJob = null
            offsetPx = 0f
        }
        if (maxChanged) invalidateMeasurement()
    }

    override fun onDetach() {
        animJob?.cancel()
        animJob = null
        rawDragPx = 0f
        offsetPx = 0f
    }

    override fun onRemeasured(size: IntSize) {
        if (size.height > 0) {
            viewportHeightPx = size.height.toFloat()
        }
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (!enabled || source != NestedScrollSource.UserInput || rawDragPx == 0f || available.y == 0f) {
            return Offset.Zero
        }
        val reversing = (rawDragPx > 0f && available.y < 0f) || (rawDragPx < 0f && available.y > 0f)
        if (!reversing) return Offset.Zero

        val prevRaw = rawDragPx
        val nextRaw = prevRaw + available.y
        val crossedZero = (prevRaw > 0f && nextRaw <= 0f) || (prevRaw < 0f && nextRaw >= 0f)
        val consumedY = if (crossedZero) -prevRaw else available.y
        rawDragPx = if (crossedZero) 0f else nextRaw
        val mapped = calculateOverScrollOffset(rawDragPx, viewportHeightPx, maxPx)
        animJob?.cancel()
        animJob = null
        offsetPx = mapped
        return Offset(0f, consumedY)
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (!enabled || source != NestedScrollSource.UserInput || abs(available.y) < 0.01f) {
            return Offset.Zero
        }
        if (available.y > 0f && isAttached) {
            val topBarState = currentValueOf(LocalOrangeTopAppBarState)
            if (topBarState != null && topBarState.heightOffset < -0.5f) {
                return Offset.Zero
            }
        }
        rawDragPx += available.y
        val mapped = calculateOverScrollOffset(rawDragPx, viewportHeightPx, maxPx)
        animJob?.cancel()
        animJob = null
        offsetPx = mapped
        return Offset(0f, available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (!enabled) return Velocity.Zero
        if (rawDragPx != 0f || abs(offsetPx) > 0.5f) {
            rawDragPx = 0f
            animateOffsetTo(0f)
            return Velocity(0f, available.y)
        }
        return Velocity.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        if (!enabled) return Velocity.Zero
        rawDragPx = 0f
        if (available.y > 0f && isAttached) {
            val topBarState = currentValueOf(LocalOrangeTopAppBarState)
            if (topBarState != null && topBarState.heightOffset < -0.5f) {
                return Velocity.Zero
            }
        }
        if (abs(available.y) > 450f) {
            val bounceTarget = calculateOverScrollOffset(
                rawDragPx = available.y * 0.045f,
                viewportPx = viewportHeightPx,
                maxOverScrollPx = maxPx * 0.55f,
            )
            val start = offsetPx
            animJob?.cancel()
            animJob = coroutineScope.launch {
                AnimationState(initialValue = start).animateTo(bounceTarget, OrangeMotion.snappySpring()) {
                    offsetPx = value
                }
                AnimationState(initialValue = offsetPx).animateTo(0f, OrangeMotion.snappySpring()) {
                    offsetPx = value
                }
            }
            return Velocity(0f, available.y)
        }
        if (abs(offsetPx) > 0.5f) {
            animateOffsetTo(0f)
        }
        return Velocity.Zero
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        maxPx = maxOverScroll.toPx().coerceAtLeast(1f)
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                translationY = if (enabled) offsetPx else 0f
            }
        }
    }
}
