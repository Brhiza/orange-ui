package com.orange.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * OriginOS 7 阻尼下拉刷新容器（对标 `VSmartRefresh` + MIUIX `PullToRefresh`）。
 * 跨越触发阈值时自动震动反馈并在顶部玻璃胶囊内驻留弧线动画。
 */
@Composable
fun OrangePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    triggerDistance: Dp = 80.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val thresholdPx = with(density) { triggerDistance.toPx().coerceAtLeast(1f) }
    val maxPullPx = thresholdPx * 1.65f
    val scope = rememberCoroutineScope()
    val pullOffset = remember { Animatable(0f) }
    var triggeredHaptic by remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            pullOffset.animateTo(thresholdPx * 0.72f, OrangeMotion.snappySpring())
        } else {
            triggeredHaptic = false
            pullOffset.animateTo(0f, OrangeMotion.snappySpring())
        }
    }

    val nestedConnection = remember(thresholdPx, isRefreshing) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || isRefreshing) return Offset.Zero
                if (pullOffset.value > 0f && available.y < 0f) {
                    val consumed = available.y.coerceAtLeast(-pullOffset.value)
                    scope.launch { pullOffset.snapTo((pullOffset.value + consumed).coerceAtLeast(0f)) }
                    if (pullOffset.value + consumed < thresholdPx) {
                        triggeredHaptic = false
                    }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput || isRefreshing || available.y <= 0f) {
                    return Offset.Zero
                }
                val damped = available.y * (1f - (pullOffset.value / maxPullPx).coerceIn(0f, 0.85f))
                val next = (pullOffset.value + damped).coerceIn(0f, maxPullPx)
                if (next >= thresholdPx && !triggeredHaptic) {
                    triggeredHaptic = true
                    haptics.perform(OrangeHapticType.Tick)
                }
                scope.launch { pullOffset.snapTo(next) }
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullOffset.value <= 0.5f || isRefreshing) return Velocity.Zero
                if (pullOffset.value >= thresholdPx) {
                    onRefresh()
                    pullOffset.animateTo(thresholdPx * 0.72f, OrangeMotion.snappySpring())
                } else {
                    triggeredHaptic = false
                    pullOffset.animateTo(0f, OrangeMotion.snappySpring())
                }
                return available
            }
        }
    }

    val progress = (pullOffset.value / thresholdPx).coerceIn(0f, 1f)
    val spinTransition = rememberInfiniteTransition(label = "pull_refresh_spin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pull_refresh_angle",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedConnection),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (pullOffset.value * 0.55f).roundToInt()) },
            content = content,
        )

        if (pullOffset.value > 2f || isRefreshing) {
            val pillY = (pullOffset.value * 0.45f - 18f).roundToInt().coerceAtLeast(8)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, pillY) }
                    .size(38.dp)
                    .orangeGlass(
                        level = OrangeGlassLevel.L2,
                        shape = CircleShape,
                        cornerRadius = 19.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = colors.sliderTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    if (isRefreshing) {
                        drawArc(
                            color = colors.primary,
                            startAngle = spinAngle - 90f,
                            sweepAngle = 240f,
                            useCenter = false,
                            style = stroke,
                        )
                    } else {
                        drawArc(
                            color = colors.primary,
                            startAngle = -90f,
                            sweepAngle = 300f * progress,
                            useCenter = false,
                            style = stroke,
                        )
                    }
                }
            }
        }
    }
}
