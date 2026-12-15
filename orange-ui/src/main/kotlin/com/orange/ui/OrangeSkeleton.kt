package com.orange.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 斜向扫光骨架屏占位块（自动适配浅色与纯黑 OLED 深色模式）。
 */
@Composable
fun OrangeSkeleton(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    val isDark = OrangeTheme.isDark
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val base = if (isDark) Color(0xFF2A2A2D) else Color(0xFFE7E7EC)
    val highlight = if (isDark) Color(0xFF3E3E44) else Color(0xFFF6F6FA)

    val transition = rememberInfiniteTransition(label = "orange_skeleton")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "skeleton_shift",
    )

    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 180f),
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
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
