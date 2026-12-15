package com.origix.core.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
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
 * 禁用系统原生 Stretch 拉伸效果，配合 [Modifier.origixOverScroll] 实现 OriginOS 弹簧越界回弹。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrigixNoSystemOverscroll(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOverscrollConfiguration provides null, content = content)
}

/**
 * 垂直列表弹簧越界回弹修饰符（对标 MIUIX `overScrollVertical`），支持拖拉阻尼与松手惯性回弹。
 */
fun Modifier.origixOverScroll(
    enabled: Boolean = true,
    maxOverScroll: Dp = 120.dp,
): Modifier = composed {
    if (!enabled) return@composed this
    val density = LocalDensity.current
    val maxPx = with(density) { maxOverScroll.toPx().coerceAtLeast(1f) }
    val scope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    var rawDragPx by remember { mutableFloatStateOf(0f) }
    var viewportHeightPx by remember { mutableFloatStateOf(1600f) }

    val connection = remember(maxPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || rawDragPx == 0f || available.y == 0f) {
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
                scope.launch { offsetY.snapTo(mapped) }
                return Offset(0f, consumedY)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput || abs(available.y) < 0.01f) {
                    return Offset.Zero
                }
                rawDragPx += available.y
                val mapped = calculateOverScrollOffset(rawDragPx, viewportHeightPx, maxPx)
                scope.launch { offsetY.snapTo(mapped) }
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (rawDragPx != 0f || abs(offsetY.value) > 0.5f) {
                    rawDragPx = 0f
                    scope.launch {
                        offsetY.animateTo(0f, OrigixMotion.snappySpring())
                    }
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                rawDragPx = 0f
                if (abs(available.y) > 450f) {
                    val bounceTarget = calculateOverScrollOffset(
                        rawDragPx = available.y * 0.045f,
                        viewportPx = viewportHeightPx,
                        maxOverScrollPx = maxPx * 0.55f,
                    )
                    scope.launch {
                        offsetY.animateTo(bounceTarget, OrigixMotion.snappySpring())
                        offsetY.animateTo(0f, OrigixMotion.snappySpring())
                    }
                    return available
                }
                if (abs(offsetY.value) > 0.5f) {
                    scope.launch { offsetY.animateTo(0f, OrigixMotion.snappySpring()) }
                }
                return Velocity.Zero
            }
        }
    }

    this
        .onSizeChanged { size ->
            if (size.height > 0) {
                viewportHeightPx = size.height.toFloat()
            }
        }
        .nestedScroll(connection)
        .graphicsLayer {
            translationY = offsetY.value
        }
}
