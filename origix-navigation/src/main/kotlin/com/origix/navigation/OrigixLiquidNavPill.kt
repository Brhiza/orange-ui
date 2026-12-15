package com.origix.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.origix.core.motion.OrigixMotion
import com.origix.core.theme.OrigixTheme
import kotlin.math.floor

internal fun resolveScrubTargetIndex(
    positionPx: Float,
    slotSizePx: Float,
    gapPx: Float,
    itemCount: Int,
): Int {
    if (itemCount <= 1 || slotSizePx <= 0f) return 0
    val step = (slotSizePx + gapPx).coerceAtLeast(1f)
    val index = floor(positionPx / step).toInt()
    return index.coerceIn(0, itemCount - 1)
}

internal fun clampScrubOffset(
    pointerCenterPx: Float,
    slotSizePx: Float,
    gapPx: Float,
    itemCount: Int,
): Float {
    if (itemCount <= 1 || slotSizePx <= 0f) return 0f
    val maxOffset = (itemCount - 1) * (slotSizePx + gapPx)
    return (pointerCenterPx - slotSizePx * 0.5f).coerceIn(0f, maxOffset)
}

/**
 * 液态透镜指示胶囊：滑动切页时按运动方向产生轻微形变拉伸并点亮玻璃边缘高光。
 */
@Composable
internal fun OrigixLiquidSelectionPill(
    modifier: Modifier,
    shape: Shape,
    isDragging: Boolean,
    stretchHorizontal: Boolean,
) {
    val colors = OrigixTheme.colors
    val isDark = OrigixTheme.isDark
    val scaleXTarget = when {
        !isDragging -> 1f
        stretchHorizontal -> 1.07f
        else -> 1.04f
    }
    val scaleYTarget = when {
        !isDragging -> 1f
        stretchHorizontal -> 1.04f
        else -> 1.07f
    }
    val animScaleX by animateFloatAsState(
        targetValue = scaleXTarget,
        animationSpec = OrigixMotion.snappySpring(),
        label = "liquid_pill_sx",
    )
    val animScaleY by animateFloatAsState(
        targetValue = scaleYTarget,
        animationSpec = OrigixMotion.snappySpring(),
        label = "liquid_pill_sy",
    )
    val rimColor = if (isDark) {
        Color.White.copy(alpha = if (isDragging) 0.36f else 0.16f)
    } else {
        Color.White.copy(alpha = if (isDragging) 0.72f else 0.42f)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = animScaleX
                scaleY = animScaleY
            }
            .clip(shape)
            .background(colors.navSelectionPill)
            .border(width = 1.dp, color = rimColor, shape = shape),
    )
}
