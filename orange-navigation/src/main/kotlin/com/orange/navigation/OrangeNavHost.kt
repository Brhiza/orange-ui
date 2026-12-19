package com.orange.navigation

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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import kotlin.coroutines.cancellation.CancellationException

@Immutable
internal data class OrangeNavEntry<T : Any>(
    val id: Long,
    val route: T,
)

/**
 * OriginOS 7 轻量导航栈状态，支持唯一条目 ID（避免重复路由跳帧）、推入、弹栈、替换、`popUpTo` 与返回根目录。
 */
@Stable
class OrangeNavStackState<T : Any>(initialRoute: T) {
    private var nextId: Long = 1L
    private val entries = mutableStateListOf(OrangeNavEntry(id = nextId++, route = initialRoute))
    internal var lastNavDirection by mutableIntStateOf(1)
        private set

    internal val entryStack: List<OrangeNavEntry<T>> get() = entries.toList()
    internal val currentEntry: OrangeNavEntry<T> get() = entries.last()

    val backStack: List<T> get() = entries.map { it.route }
    val currentRoute: T get() = entries.last().route
    val canPop: Boolean get() = entries.size > 1
    val depth: Int get() = entries.size

    fun push(route: T) {
        lastNavDirection = 1
        entries.add(OrangeNavEntry(id = nextId++, route = route))
    }

    fun pop(): Boolean {
        if (entries.size <= 1) return false
        lastNavDirection = -1
        entries.removeAt(entries.lastIndex)
        return true
    }

    fun replace(route: T) {
        lastNavDirection = 1
        val newEntry = OrangeNavEntry(id = nextId++, route = route)
        if (entries.isEmpty()) {
            entries.add(newEntry)
        } else {
            entries[entries.lastIndex] = newEntry
        }
    }

    fun popUpTo(inclusive: Boolean = false, predicate: (T) -> Boolean): Boolean {
        val targetIndex = entries.indexOfLast { predicate(it.route) }
        if (targetIndex < 0) return false
        val endKeepIndex = if (inclusive) targetIndex - 1 else targetIndex
        val keepCount = (endKeepIndex + 1).coerceAtLeast(1)
        if (keepCount >= entries.size) return false
        lastNavDirection = -1
        while (entries.size > keepCount) {
            entries.removeAt(entries.lastIndex)
        }
        return true
    }

    fun clearAndNavigate(route: T) {
        lastNavDirection = 1
        entries.clear()
        entries.add(OrangeNavEntry(id = nextId++, route = route))
    }

    fun popToRoot() {
        if (entries.size <= 1) return
        lastNavDirection = -1
        val root = entries.first()
        entries.clear()
        entries.add(root)
    }
}

@Composable
fun <T : Any> rememberOrangeNavStack(initialRoute: T): OrangeNavStackState<T> =
    remember { OrangeNavStackState(initialRoute) }

/**
 * OriginOS 7 导航容器：
 * - 使用 `SaveableStateHolder` 按唯一 `entry.id` 保留页面状态与滚动位置；
 * - 预测性返回手势期间保持当前页面持续挂载不重建，支持左右边缘与 RTL 方向，取消手势零闪断。
 */
@Composable
fun <T : Any> OrangeNavHost(
    state: OrangeNavStackState<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val stateHolder = rememberSaveableStateHolder()
    val layoutDirection = LocalLayoutDirection.current
    var predictiveProgress by remember { mutableFloatStateOf(0f) }
    var predictiveEdgeSign by remember { mutableFloatStateOf(1f) }
    var isPredictiveGesture by remember { mutableStateOf(false) }
    val previewShape = remember { G2RoundedCornerShape(24.dp) }

    PredictiveBackHandler(enabled = state.canPop) { progressFlow ->
        isPredictiveGesture = true
        try {
            progressFlow.collect { event ->
                predictiveProgress = event.progress.coerceIn(0f, 1f)
                val fromRightEdge = event.swipeEdge == 1
                val baseSign = if (fromRightEdge) -1f else 1f
                predictiveEdgeSign = if (layoutDirection == LayoutDirection.Rtl) -baseSign else baseSign
            }
            state.pop()
        } catch (_: CancellationException) {
            // Cancelled gesture simply restores position without popping.
        } finally {
            isPredictiveGesture = false
            predictiveProgress = 0f
        }
    }

    val entryStack = state.entryStack
    val previousEntry = if (entryStack.size >= 2) entryStack[entryStack.lastIndex - 1] else null

    Box(modifier = modifier.fillMaxSize()) {
        // 预测性返回期间在底层绘制上一页预览，不卸载顶层 AnimatedContent
        if (isPredictiveGesture && previousEntry != null) {
            key(previousEntry.id) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = -size.width * 0.22f * predictiveEdgeSign * (1f - predictiveProgress)
                        }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    stateHolder.SaveableStateProvider(previousEntry.id) {
                        content(previousEntry.route)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.22f * (1f - predictiveProgress))),
                    )
                }
            }
        }

        AnimatedContent(
            targetState = state.currentEntry,
            contentKey = { it.id },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (isPredictiveGesture && previousEntry != null) {
                        val scale = 1f - 0.08f * predictiveProgress
                        scaleX = scale
                        scaleY = scale
                        translationX = size.width * 0.16f * predictiveEdgeSign * predictiveProgress
                        clip = predictiveProgress > 0.01f
                        shape = previewShape
                    }
                },
            transitionSpec = {
                val forward = state.lastNavDirection >= 0
                val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1 else 1
                if (forward) {
                    (slideInHorizontally(OrangeMotion.snappySpring()) { it * rtlSign } + fadeIn(tween(160))) togetherWith
                        (slideOutHorizontally(OrangeMotion.snappySpring()) { -(it * 0.26f).toInt() * rtlSign } + fadeOut(tween(160)))
                } else {
                    (slideInHorizontally(OrangeMotion.snappySpring()) { -(it * 0.26f).toInt() * rtlSign } + fadeIn(tween(160))) togetherWith
                        (slideOutHorizontally(OrangeMotion.snappySpring()) { it * rtlSign } + fadeOut(tween(160)))
                }
            },
            label = "orange_nav_host",
        ) { entry ->
            stateHolder.SaveableStateProvider(entry.id) {
                content(entry.route)
            }
        }
    }
}
