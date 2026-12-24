package com.orange.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 斜向扫光骨架屏占位块（在绘制阶段按实际宽度映射归一化相位，兼容平板/折叠屏宽屏且零组合期重组）。
 */
@Composable
fun OrangeSkeleton(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    val colors = OrangeTheme.colors
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val base = lerp(colors.cardSurface, colors.textPrimary, 0.08f)
    val highlight = lerp(colors.cardSurface, colors.textPrimary, 0.16f)

    val transition = rememberInfiniteTransition(label = "orange_skeleton")
    val phase = transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "skeleton_phase",
    )

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val band = w * 0.48f
                val shimmerBrush = Brush.linearGradient(
                    colors = listOf(base, highlight, base),
                    start = Offset.Zero,
                    end = Offset(band, size.height),
                )
                val bandSize = Size(band, size.height)
                onDrawBehind {
                    drawRect(color = base)
                    val startX = phase.value * w - band
                    withTransform({ translate(left = startX) }) {
                        drawRect(brush = shimmerBrush, size = bandSize)
                    }
                }
            },
    )
}

/**
 * 预设骨架屏分组卡片。
 */
@Composable
fun OrangeSkeletonCard(
    modifier: Modifier = Modifier,
    lines: Int = 3,
) {
    OrangeCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeSkeleton(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                cornerRadius = 20.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrangeSkeleton(modifier = Modifier.fillMaxWidth(0.45f).height(14.dp))
                OrangeSkeleton(modifier = Modifier.fillMaxWidth(0.72f).height(11.dp))
            }
        }
        if (lines > 1) {
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(lines - 1) { idx ->
                    val fraction = if (idx == lines - 2) 0.65f else 1f
                    OrangeSkeleton(modifier = Modifier.fillMaxWidth(fraction).height(12.dp))
                }
            }
        }
    }
}
