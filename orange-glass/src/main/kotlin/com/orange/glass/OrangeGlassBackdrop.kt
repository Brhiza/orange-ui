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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow

/**
 * 实时液态玻璃背景采样式状态容器。
 * 背景区域挂载 [OrangeGlassSourceBox]（或 [Modifier.orangeGlassSource]），上层同级悬浮组件挂载 [Modifier.orangeGlass]。
 */
@Stable
class OrangeGlassBackdropState internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    internal var sourceOffsetInWindow by mutableStateOf(Offset.Zero)
    internal var recordingDepth: Int = 0
    internal var hasRecorded: Boolean = false
}

val LocalOrangeGlassBackdrop = compositionLocalOf<OrangeGlassBackdropState?> { null }
internal val LocalOrangeActiveSources = compositionLocalOf<Set<OrangeGlassBackdropState>> { emptySet() }

@Composable
fun rememberOrangeGlassBackdrop(): OrangeGlassBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { OrangeGlassBackdropState(layer) }
}

/**
 * 安全的实时液态玻璃背景源容器：
 * 在组合树层级强制屏蔽内部的 [LocalOrangeGlassBackdrop] 并登记活跃源集合，
 * 即使调用方误将同源 [backdropState] 显式传入子树，也从结构上杜绝 RenderThread 递归死循环。
 */
@Composable
fun OrangeGlassSourceBox(
    state: OrangeGlassBackdropState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val activeSources = LocalOrangeActiveSources.current
    CompositionLocalProvider(
        LocalOrangeGlassBackdrop provides null,
        LocalOrangeActiveSources provides (activeSources + state),
    ) {
        Box(
            modifier = modifier.orangeGlassSource(state, enabled = enabled),
            content = content,
        )
    }
}

/**
 * 将被液态玻璃组件覆盖的背景内容录制到离屏 [GraphicsLayer] 中，供同级上层浮层实时折射与模糊采样。
 */
fun Modifier.orangeGlassSource(
    state: OrangeGlassBackdropState,
    enabled: Boolean = true,
): Modifier = this
    .onGloballyPositioned { coords ->
        val pos = coords.positionInWindow()
        if (pos.x.isFinite() && pos.y.isFinite()) {
            state.sourceOffsetInWindow = pos
        }
    }
    .drawWithContent {
        if (!enabled || size.width < 1f || size.height < 1f || state.graphicsLayer.isReleased) {
            state.hasRecorded = false
            drawContent()
            return@drawWithContent
        }
        state.recordingDepth += 1
        try {
            state.graphicsLayer.record {
                this@drawWithContent.drawContent()
            }
            state.hasRecorded = true
        } finally {
            state.recordingDepth -= 1
        }
        drawLayer(state.graphicsLayer)
    }
