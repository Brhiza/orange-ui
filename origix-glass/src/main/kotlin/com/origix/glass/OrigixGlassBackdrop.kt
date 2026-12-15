package com.origix.glass

import androidx.compose.runtime.Composable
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
 * 背景区域挂载 [Modifier.origixGlassSource]，上层悬浮组件挂载 [Modifier.origixGlass]。
 */
@Stable
class OrigixGlassBackdropState internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    internal var sourceOffsetInWindow by mutableStateOf(Offset.Zero)
}

val LocalOrigixGlassBackdrop = compositionLocalOf<OrigixGlassBackdropState?> { null }

@Composable
fun rememberOrigixGlassBackdrop(): OrigixGlassBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { OrigixGlassBackdropState(layer) }
}

/**
 * 将被液态玻璃组件覆盖的背景内容录制到离屏 [GraphicsLayer] 中，供实时折射与模糊采样。
 */
fun Modifier.origixGlassSource(
    state: OrigixGlassBackdropState,
): Modifier = this
    .onGloballyPositioned { coords ->
        state.sourceOffsetInWindow = coords.positionInWindow()
    }
    .drawWithContent {
        state.graphicsLayer.record {
            this@drawWithContent.drawContent()
        }
        drawLayer(state.graphicsLayer)
    }
