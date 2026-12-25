package com.orange.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isFinite
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalView

internal object OrangeGlassRecordingGuard {
    private val depthLocal = object : ThreadLocal<Int>() {
        override fun initialValue(): Int = 0
    }

    fun current(): Int = depthLocal.get() ?: 0

    fun increment() {
        depthLocal.set(current() + 1)
    }

    fun decrement() {
        val next = (current() - 1).coerceAtLeast(0)
        depthLocal.set(next)
    }
}

internal fun isCompatibleWindowToken(sourceToken: Any?, targetToken: Any?): Boolean {
    if (sourceToken == null && targetToken == null) return true
    if (sourceToken == null || targetToken == null) return false
    return sourceToken == targetToken
}

internal class BackdropRecordTracker {
    var hasRecorded: Boolean = false
        private set
    var recordVersion: Long = 0L
        private set
    private var recordedBy: Any? = null
    private val firstRecordListeners = LinkedHashSet<() -> Unit>()

    fun addFirstRecordListener(listener: () -> Unit) {
        if (!hasRecorded) {
            firstRecordListeners.add(listener)
        }
    }

    fun removeFirstRecordListener(listener: () -> Unit) {
        firstRecordListeners.remove(listener)
    }

    fun markRecorded(source: Any) {
        recordedBy = source
        recordVersion += 1L
        if (!hasRecorded) {
            hasRecorded = true
            if (firstRecordListeners.isNotEmpty()) {
                val snapshot = firstRecordListeners.toList()
                firstRecordListeners.clear()
                snapshot.forEach { it() }
            }
        }
    }

    fun clearRecording(source: Any): Boolean {
        if (recordedBy === source) {
            recordedBy = null
            hasRecorded = false
            recordVersion += 1L
            return true
        }
        return false
    }
}

/**
 * 实时液态玻璃背景采样式状态容器。
 * 背景区域挂载 [OrangeGlassSourceBox]（或 [Modifier.orangeGlassSource]），上层同级悬浮组件挂载 [Modifier.orangeGlass]。
 */
@Stable
class OrangeGlassBackdropState internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    // 严格仅在 onGloballyPositioned 布局阶段更新，避免绘制阶段写入 Snapshot 状态
    internal var sourceOffsetInWindow by mutableStateOf(Offset.Unspecified)
    internal var recordingDepth: Int = 0
    internal var windowToken: Any? = null
    private val tracker = BackdropRecordTracker()

    // 非 Snapshot 普通标志位与版本号，避免在 draw() 中触发 Snapshot 写状态警告与额外重绘帧
    internal val hasRecorded: Boolean
        get() = tracker.hasRecorded

    /** 背景图层成功录制或失效时递增，供消费端跳过无变化的重复离屏回放。 */
    val recordVersion: Long
        get() = tracker.recordVersion

    internal fun addFirstRecordListener(listener: () -> Unit) = tracker.addFirstRecordListener(listener)

    internal fun removeFirstRecordListener(listener: () -> Unit) = tracker.removeFirstRecordListener(listener)

    internal fun markRecorded(source: Any) = tracker.markRecorded(source)

    internal fun clearRecording(source: Any) {
        if (tracker.clearRecording(source)) {
            windowToken = null
        }
    }
}

val LocalOrangeGlassBackdrop = compositionLocalOf<OrangeGlassBackdropState?> { null }
internal val LocalOrangeRecordingSubtree = compositionLocalOf { false }

@Composable
fun rememberOrangeGlassBackdrop(): OrangeGlassBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { OrangeGlassBackdropState(layer) }
}

/**
 * 安全的实时液态玻璃背景源容器：
 * 录制子树内暂停所有实时玻璃采样，避免不同背景源之间形成渲染循环。
 */
@Composable
fun OrangeGlassSourceBox(
    state: OrangeGlassBackdropState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(
        LocalOrangeGlassBackdrop provides null,
        LocalOrangeRecordingSubtree provides (enabled || LocalOrangeRecordingSubtree.current),
    ) {
        Box(
            modifier = modifier.orangeGlassSource(state, enabled = enabled),
            content = content,
        )
    }
}

/**
 * 将被液态玻璃组件覆盖的背景内容录制到离屏 [GraphicsLayer] 中，供同级上层浮层实时折射与模糊采样。
 * 已通过全局绘制重入守卫阻止跨源递归录制（嵌套场景仍推荐优先使用 [OrangeGlassSourceBox]）。
 */
fun Modifier.orangeGlassSource(
    state: OrangeGlassBackdropState,
    enabled: Boolean = true,
): Modifier = this.then(OrangeGlassSourceElement(state, enabled))

@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
fun Modifier.orangeGlassSource(state: OrangeGlassBackdropState): Modifier =
    orangeGlassSource(state, enabled = true)

private data class OrangeGlassSourceElement(
    val state: OrangeGlassBackdropState,
    val enabled: Boolean,
) : ModifierNodeElement<OrangeGlassSourceNode>() {
    override fun create() = OrangeGlassSourceNode(state, enabled)

    override fun update(node: OrangeGlassSourceNode) {
        node.update(state, enabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "orangeGlassSource"
        properties["enabled"] = enabled
    }
}

private class OrangeGlassSourceNode(
    private var state: OrangeGlassBackdropState,
    private var enabled: Boolean,
) : Modifier.Node(),
    CompositionLocalConsumerModifierNode,
    DrawModifierNode,
    GlobalPositionAwareModifierNode {
    private var sourcePosition = Offset.Unspecified

    fun update(state: OrangeGlassBackdropState, enabled: Boolean) {
        val changed = this.state !== state || this.enabled != enabled
        if (this.state !== state || !enabled) this.state.clearRecording(this)
        this.state = state
        this.enabled = enabled
        if (enabled && sourcePosition.isFinite) {
            state.sourceOffsetInWindow = sourcePosition
        }
        if (changed) invalidateDraw()
    }

    override fun onDetach() {
        state.clearRecording(this)
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val position = coordinates.positionInWindow()
        if (position.isFinite) {
            sourcePosition = position
            if (enabled) {
                state.sourceOffsetInWindow = position
                state.windowToken = currentValueOf(LocalView).windowToken
            }
        }
    }

    override fun ContentDrawScope.draw() {
        if (!enabled || size.width < 1f || size.height < 1f || state.graphicsLayer.isReleased) {
            state.clearRecording(this@OrangeGlassSourceNode)
            drawContent()
            return
        }
        // 直接使用 Modifier.orangeGlassSource 嵌套时阻断跨源递归录制
        if (OrangeGlassRecordingGuard.current() > 0) {
            drawContent()
            return
        }
        state.windowToken = currentValueOf(LocalView).windowToken
        OrangeGlassRecordingGuard.increment()
        state.recordingDepth += 1
        try {
            state.graphicsLayer.record {
                this@draw.drawContent()
            }
            state.markRecorded(this@OrangeGlassSourceNode)
        } finally {
            state.recordingDepth -= 1
            OrangeGlassRecordingGuard.decrement()
        }
        drawLayer(state.graphicsLayer)
    }
}

/** Retains the original positional call and JVM signature. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeGlassSourceBox(
    state: OrangeGlassBackdropState,
    modifier: Modifier = Modifier,
    legacyContent: @Composable BoxScope.() -> Unit,
) = OrangeGlassSourceBox(
    state = state,
    modifier = modifier,
    content = legacyContent,
    enabled = true,
)
