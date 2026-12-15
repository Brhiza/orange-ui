package com.origix.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import kotlin.coroutines.cancellation.CancellationException

/**
 * OriginOS 7 轻量导航栈状态，支持推入、弹栈、替换与返回根目录。
 */
@Stable
class OrigixNavStackState<T : Any>(initialRoute: T) {
    private val stack = mutableStateListOf(initialRoute)
    internal var lastNavDirection by mutableIntStateOf(1)
        private set

    val backStack: List<T> get() = stack
    val currentRoute: T get() = stack.last()
    val canPop: Boolean get() = stack.size > 1
    val depth: Int get() = stack.size

    fun push(route: T) {
        lastNavDirection = 1
        stack.add(route)
    }

    fun pop(): Boolean {
        if (stack.size <= 1) return false
        lastNavDirection = -1
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun replace(route: T) {
        lastNavDirection = 1
        if (stack.isEmpty()) {
            stack.add(route)
        } else {
            stack[stack.lastIndex] = route
        }
    }

    fun popToRoot() {
        if (stack.size <= 1) return
        lastNavDirection = -1
        val root = stack.first()
        stack.clear()
        stack.add(root)
    }
}

@Composable
fun <T : Any> rememberOrigixNavStack(initialRoute: T): OrigixNavStackState<T> =
    remember(initialRoute) { OrigixNavStackState(initialRoute) }

/**
 * OriginOS 7 导航容器：
 * - 推入/退出采用视差弹簧滑移动效（上层全幅滑入、下层 26% 视差退让）；
 * - 接入 Android 14+ 原生 `PredictiveBackHandler`，侧滑返回跟手实时位移与微缩放。
 */
@Composable
fun <T : Any> OrigixNavHost(
    state: OrigixNavStackState<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    var predictiveProgress by remember { mutableFloatStateOf(0f) }
    var isPredictiveGesture by remember { mutableStateOf(false) }
    val previewShape = remember { G2RoundedCornerShape(24.dp) }

    PredictiveBackHandler(enabled = state.canPop) { progressFlow ->
        isPredictiveGesture = true
        try {
            progressFlow.collect { event ->
                predictiveProgress = event.progress.coerceIn(0f, 1f)
            }
            isPredictiveGesture = false
            predictiveProgress = 0f
            state.pop()
        } catch (_: CancellationException) {
            isPredictiveGesture = false
            predictiveProgress = 0f
        }
    }

    val backStack = state.backStack
    val previousRoute = if (backStack.size >= 2) backStack[backStack.lastIndex - 1] else null

    Box(modifier = modifier.fillMaxSize()) {
        if (isPredictiveGesture && previousRoute != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = -size.width * 0.22f * (1f - predictiveProgress)
                    },
            ) {
                content(previousRoute)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f * (1f - predictiveProgress))),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - 0.08f * predictiveProgress
                        scaleX = scale
                        scaleY = scale
                        translationX = size.width * 0.16f * predictiveProgress
                        clip = predictiveProgress > 0.01f
                        shape = previewShape
                    },
            ) {
                content(state.currentRoute)
            }
        } else {
            AnimatedContent(
                targetState = state.currentRoute,
                transitionSpec = {
                    val forward = state.lastNavDirection >= 0
                    if (forward) {
                        (slideInHorizontally(OrigixMotion.snappySpring()) { it } + fadeIn(tween(160))) togetherWith
                            (slideOutHorizontally(OrigixMotion.snappySpring()) { -(it * 0.26f).toInt() } + fadeOut(tween(160)))
                    } else {
                        (slideInHorizontally(OrigixMotion.snappySpring()) { -(it * 0.26f).toInt() } + fadeIn(tween(160))) togetherWith
                            (slideOutHorizontally(OrigixMotion.snappySpring()) { it } + fadeOut(tween(160)))
                    }
                },
                label = "origix_nav_host",
            ) { route ->
                content(route)
            }
        }
    }
}
