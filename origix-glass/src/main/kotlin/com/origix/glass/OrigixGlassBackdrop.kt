package com.origix.glass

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
 * 背景区域挂载 [OrigixGlassSourceBox]（或 [Modifier.origixGlassSource]），上层同级悬浮组件挂载 [Modifier.origixGlass]。
 */
@Stable
class OrigixGlassBackdropState internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    internal var sourceOffsetInWindow by mutableStateOf(Offset.Zero)
    internal var recordingDepth: Int = 0
}

val LocalOrigixGlassBackdrop = compositionLocalOf<OrigixGlassBackdropState?> { null }
internal val LocalOrigixActiveSources = compositionLocalOf<Set<OrigixGlassBackdropState>> { emptySet() }

@Composable
fun rememberOrigixGlassBackdrop(): OrigixGlassBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { OrigixGlassBackdropState(layer) }
}

/**
 * 安全的实时液态玻璃背景源容器：
 * 在组合树层级强制屏蔽内部的 [LocalOrigixGlassBackdrop] 并登记活跃源集合，
 * 即使调用方误将同源 [backdropState] 显式传入子树，也从结构上杜绝 RenderThread 递归死循环。
 */
@Composable
fun OrigixGlassSourceBox(
    state: OrigixGlassBackdropState,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val activeSources = LocalOrigixActiveSources.current
    CompositionLocalProvider(
        LocalOrigixGlassBackdrop provides null,
        LocalOrigixActiveSources provides (activeSources + state),
    ) {
        Box(
            modifier = modifier.origixGlassSource(state),
            content = content,
        )
    }
}

/**
 * 将被液态玻璃组件覆盖的背景内容录制到离屏 [GraphicsLayer] 中，供同级上层浮层实时折射与模糊采样。
 */
fun Modifier.origixGlassSource(
    state: OrigixGlassBackdropState,
): Modifier = this
    .onGloballyPositioned { coords ->
        state.sourceOffsetInWindow = coords.positionInWindow()
    }
    .drawWithContent {
        state.recordingDepth += 1
        try {
            state.graphicsLayer.record {
                this@drawWithContent.drawContent()
            }
        } finally {
            state.recordingDepth -= 1
        }
        drawLayer(state.graphicsLayer)
    }
