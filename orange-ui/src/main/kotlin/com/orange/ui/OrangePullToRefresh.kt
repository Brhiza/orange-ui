package com.orange.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.LocalOrangeTopAppBarState
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * OriginOS 7 阻尼下拉刷新容器：
 * - 空闲态零动画调度；
 * - 同步拖拽偏移避免协程竞争卡死；
 * - 协作父级 `LocalOrangeTopAppBarState` 优先展开折叠顶栏；
 * - 若业务回调未置 `isRefreshing = true` 自动弹性归位，避免永久卡滞。
 */
@Composable
fun OrangePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    triggerDistance: Dp = 80.dp,
    indicatorPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val haptics = rememberOrangeHaptics()
    val density = LocalDensity.current
    val topBarState = LocalOrangeTopAppBarState.current
    val latestOnRefresh by rememberUpdatedState(onRefresh)
    val latestRefreshing by rememberUpdatedState(isRefreshing)
    val latestTopBarState by rememberUpdatedState(topBarState)

    val thresholdPx = with(density) { triggerDistance.toPx().coerceAtLeast(1f) }
    val restOffsetPx = thresholdPx * 0.72f
    val maxPullPx = thresholdPx * 1.65f
    val minPillY = with(density) { 8.dp.roundToPx() }
    val pillLeadPx = with(density) { 18.dp.toPx() }
    val scope = rememberCoroutineScope()

    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    val releaseAnim = remember { Animatable(0f) }
    var animJob by remember { mutableStateOf<Job?>(null) }
    var refreshCheckJob by remember { mutableStateOf<Job?>(null) }
    var triggeredHaptic by remember { mutableStateOf(false) }

    fun animateOffsetTo(target: Float) {
        animJob?.cancel()
        animJob = scope.launch {
            releaseAnim.snapTo(dragOffsetPx)
            releaseAnim.animateTo(target, OrangeMotion.snappySpring()) {
                dragOffsetPx = value
            }
        }
    }

    LaunchedEffect(isRefreshing) {
        refreshCheckJob?.cancel()
        refreshCheckJob = null
        if (isRefreshing) {
            animateOffsetTo(restOffsetPx)
        } else {
            triggeredHaptic = false
            animateOffsetTo(0f)
        }
    }

    val nestedConnection = remember(thresholdPx, enabled) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enabled || source != NestedScrollSource.UserInput || latestRefreshing) return Offset.Zero
                if (dragOffsetPx > 0f && available.y < 0f) {
                    animJob?.cancel()
                    val consumed = available.y.coerceAtLeast(-dragOffsetPx)
                    dragOffsetPx = (dragOffsetPx + consumed).coerceAtLeast(0f)
                    if (dragOffsetPx < thresholdPx) {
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
                if (!enabled || source != NestedScrollSource.UserInput || latestRefreshing || available.y <= 0f) {
                    return Offset.Zero
                }
                val bar = latestTopBarState
                if (bar != null && bar.heightOffset < -0.5f) {
                    return Offset.Zero
                }
                animJob?.cancel()
                val damped = available.y * (1f - (dragOffsetPx / maxPullPx).coerceIn(0f, 0.85f))
                val next = (dragOffsetPx + damped).coerceIn(0f, maxPullPx)
                if (next >= thresholdPx && !triggeredHaptic) {
                    triggeredHaptic = true
                    haptics.perform(OrangeHapticType.Tick)
                }
                dragOffsetPx = next
                return Offset(0f, damped)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!enabled || dragOffsetPx <= 0.5f || latestRefreshing) return Velocity.Zero
                if (dragOffsetPx >= thresholdPx) {
                    latestOnRefresh()
                    animateOffsetTo(restOffsetPx)
                    refreshCheckJob?.cancel()
                    // Allow async callers time to flip isRefreshing=true before auto-settling back.
                    refreshCheckJob = scope.launch {
                        delay(300L)
                        if (!latestRefreshing) {
                            triggeredHaptic = false
                            animateOffsetTo(0f)
                        }
                    }
                } else {
                    triggeredHaptic = false
                    animateOffsetTo(0f)
                }
                return Velocity(0f, available.y)
            }
        }
    }

    val progress = (dragOffsetPx / thresholdPx).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedConnection),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (dragOffsetPx * 0.55f).roundToInt()) },
            content = content,
        )

        if (dragOffsetPx > 2f || isRefreshing) {
            val pillY = (dragOffsetPx * 0.45f - pillLeadPx).roundToInt().coerceAtLeast(minPillY)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(indicatorPadding)
                    .offset { IntOffset(0, pillY) },
            ) {
                PullToRefreshIndicatorPill(
                    isRefreshing = isRefreshing,
                    progress = progress,
                )
            }
        }
    }
}

@Composable
private fun PullToRefreshIndicatorPill(
    isRefreshing: Boolean,
    progress: Float,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val trackColor = colors.sliderTrack
    val primaryColor = colors.primary
    Box(
        modifier = Modifier
            .size(38.dp)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = if (isRefreshing) strings.refreshing else strings.pullToRefresh
            }
            .orangeGlass(
                level = OrangeGlassLevel.L2,
                shape = CircleShape,
                cornerRadius = 19.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isRefreshing) {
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
            Spacer(
                modifier = Modifier
                    .size(20.dp)
                    .drawWithCache {
                        val strokeWidth = 2.4.dp.toPx()
                        val inset = strokeWidth * 0.5f
                        val arcSize = Size((size.width - strokeWidth).coerceAtLeast(0f), (size.height - strokeWidth).coerceAtLeast(0f))
                        val topLeft = Offset(inset, inset)
                        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        onDrawBehind {
                            drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                            drawArc(color = primaryColor, startAngle = spinAngle - 90f, sweepAngle = 240f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                        }
                    },
            )
        } else {
            Spacer(
                modifier = Modifier
                    .size(20.dp)
                    .drawWithCache {
                        val strokeWidth = 2.4.dp.toPx()
                        val inset = strokeWidth * 0.5f
                        val arcSize = Size((size.width - strokeWidth).coerceAtLeast(0f), (size.height - strokeWidth).coerceAtLeast(0f))
                        val topLeft = Offset(inset, inset)
                        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        onDrawBehind {
                            drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                            drawArc(color = primaryColor, startAngle = -90f, sweepAngle = 300f * progress, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                        }
                    },
            )
        }
    }
}
