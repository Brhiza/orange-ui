package com.orange.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

@Immutable
internal data class OrangeNavEntry<T : Any>(
    val id: Long,
    val route: T,
)

internal fun findRemovableStateIds(
    seenIds: Set<Long>,
    keepIds: Set<Long>,
): Set<Long> = seenIds.filterTo(HashSet()) { it !in keepIds }

/**
 * OriginOS 7 轻量导航栈状态，支持唯一条目 ID（避免重复路由跳帧）、推入、弹栈、替换、`popUpTo` 与返回根目录。
 */
@Stable
class OrangeNavStackState<T : Any> internal constructor(
    initialEntries: List<OrangeNavEntry<T>>,
    nextId: Long,
    initialDirection: Int,
) {
    constructor(initialRoute: T) : this(
        initialEntries = listOf(OrangeNavEntry(id = 1L, route = initialRoute)),
        nextId = 2L,
        initialDirection = 1,
    )

    private var nextId: Long = nextId.coerceAtLeast((initialEntries.maxOfOrNull { it.id } ?: 0L) + 1L)
    internal val internalEntries = mutableStateListOf<OrangeNavEntry<T>>().apply { addAll(initialEntries) }
    internal var lastNavDirection by mutableIntStateOf(initialDirection)
        private set

    internal val entryStack: List<OrangeNavEntry<T>> get() = internalEntries.toList()
    internal val currentEntry: OrangeNavEntry<T> get() = internalEntries.last()
    internal val nextEntryId: Long get() = nextId

    val backStack: List<T> get() = internalEntries.map { it.route }
    val currentRoute: T get() = internalEntries.last().route
    val canPop: Boolean get() = internalEntries.size > 1
    val depth: Int get() = internalEntries.size

    fun push(route: T) {
        lastNavDirection = 1
        internalEntries.add(OrangeNavEntry(id = nextId++, route = route))
    }

    fun pop(): Boolean {
        if (internalEntries.size <= 1) return false
        lastNavDirection = -1
        internalEntries.removeAt(internalEntries.lastIndex)
        return true
    }

    fun replace(route: T) {
        lastNavDirection = 1
        val newEntry = OrangeNavEntry(id = nextId++, route = route)
        if (internalEntries.isEmpty()) {
            internalEntries.add(newEntry)
        } else {
            internalEntries[internalEntries.lastIndex] = newEntry
        }
    }

    /**
     * 弹出至最后一个匹配 [predicate] 的条目。为保证导航栈永不为空，即使 [inclusive] 为 `true`，根条目仍会保留。
     */
    fun popUpTo(inclusive: Boolean = false, predicate: (T) -> Boolean): Boolean {
        val targetIndex = internalEntries.indexOfLast { predicate(it.route) }
        if (targetIndex < 0) return false
        val endKeepIndex = if (inclusive) targetIndex - 1 else targetIndex
        val keepCount = (endKeepIndex + 1).coerceAtLeast(1)
        if (keepCount >= internalEntries.size) return false
        lastNavDirection = -1
        while (internalEntries.size > keepCount) {
            internalEntries.removeAt(internalEntries.lastIndex)
        }
        return true
    }

    fun clearAndNavigate(route: T) {
        lastNavDirection = 1
        internalEntries.clear()
        internalEntries.add(OrangeNavEntry(id = nextId++, route = route))
    }

    fun popToRoot() {
        if (internalEntries.size <= 1) return
        lastNavDirection = -1
        val root = internalEntries.first()
        internalEntries.clear()
        internalEntries.add(root)
    }

    companion object {
        /**
         * 构造支持自定义路由序列化的 [Saver]，适用于任意 `@Immutable` 路由对象。
         */
        @Suppress("UNCHECKED_CAST")
        fun <T : Any, S : Any> saver(
            routeSaver: Saver<T, S>,
            fallbackRoute: T,
        ): Saver<OrangeNavStackState<T>, Any> = listSaver(
            save = { state ->
                val saved = ArrayList<Any>(2 + state.internalEntries.size * 2)
                saved.add(state.nextEntryId)
                saved.add(state.lastNavDirection)
                for (entry in state.internalEntries) {
                    val encoded = with(routeSaver) { save(entry.route) } ?: return@listSaver emptyList()
                    if (!canBeSaved(encoded)) return@listSaver emptyList()
                    saved.add(entry.id)
                    saved.add(encoded)
                }
                saved
            },
            restore = { list ->
                if (list.size < 4 || list.size % 2 != 0) {
                    OrangeNavStackState(fallbackRoute)
                } else {
                    val restoredNextId = list[0] as? Long ?: return@listSaver OrangeNavStackState(fallbackRoute)
                    val restoredDir = list[1] as? Int ?: 1
                    val restoredEntries = ArrayList<OrangeNavEntry<T>>((list.size - 2) / 2)
                    var i = 2
                    while (i + 1 < list.size) {
                        val id = list[i] as? Long ?: return@listSaver OrangeNavStackState(fallbackRoute)
                        val raw = list[i + 1] as? S ?: return@listSaver OrangeNavStackState(fallbackRoute)
                        val route = routeSaver.restore(raw) ?: return@listSaver OrangeNavStackState(fallbackRoute)
                        restoredEntries.add(OrangeNavEntry(id = id, route = route))
                        i += 2
                    }
                    if (restoredEntries.isEmpty()) {
                        OrangeNavStackState(fallbackRoute)
                    } else {
                        OrangeNavStackState(restoredEntries, restoredNextId, restoredDir)
                    }
                }
            },
        )

        /**
         * 构造面向可写入 `Bundle` 路由（如 `String`、枚举、基本类型、`Parcelable`、`Serializable`）的 [Saver]。
         * 若栈内存在不可序列化的路由，自动回退为安全空列表并恢复 [fallbackRoute] 而非崩溃。
         */
        @Suppress("UNCHECKED_CAST")
        fun <T : Any> autoSaver(
            fallbackRoute: T,
            canSave: SaverScope.(Any) -> Boolean = { canBeSaved(it) },
        ): Saver<OrangeNavStackState<T>, Any> = listSaver(
            save = { state ->
                val saved = ArrayList<Any>(2 + state.internalEntries.size * 2)
                saved.add(state.nextEntryId)
                saved.add(state.lastNavDirection)
                for (entry in state.internalEntries) {
                    if (!canSave(entry.route)) return@listSaver emptyList()
                    saved.add(entry.id)
                    saved.add(entry.route)
                }
                saved
            },
            restore = { list ->
                if (list.size < 4 || list.size % 2 != 0) {
                    OrangeNavStackState(fallbackRoute)
                } else {
                    val restoredNextId = list[0] as? Long ?: return@listSaver OrangeNavStackState(fallbackRoute)
                    val restoredDir = list[1] as? Int ?: 1
                    val restoredEntries = ArrayList<OrangeNavEntry<T>>((list.size - 2) / 2)
                    var i = 2
                    while (i + 1 < list.size) {
                        val id = list[i] as? Long ?: return@listSaver OrangeNavStackState(fallbackRoute)
                        val route = list[i + 1] as? T ?: return@listSaver OrangeNavStackState(fallbackRoute)
                        restoredEntries.add(OrangeNavEntry(id = id, route = route))
                        i += 2
                    }
                    if (restoredEntries.isEmpty()) {
                        OrangeNavStackState(fallbackRoute)
                    } else {
                        OrangeNavStackState(restoredEntries, restoredNextId, restoredDir)
                    }
                }
            },
        )
    }
}

/**
 * 记住可跨折叠/旋转/进程重建恢复的导航栈（对 `String`、枚举、`Parcelable`、`Serializable` 自动生效；
 * 非可序列化路由安全降级为重建至 [initialRoute]，不会抛出 `IllegalArgumentException`）。
 */
@Composable
fun <T : Any> rememberOrangeNavStack(initialRoute: T): OrangeNavStackState<T> =
    rememberSaveableOrangeNavStack(initialRoute)

/**
 * 显式创建可持久化保存的导航栈。
 */
@Composable
fun <T : Any> rememberSaveableOrangeNavStack(initialRoute: T): OrangeNavStackState<T> {
    val registry = LocalSaveableStateRegistry.current
    val saver = remember(initialRoute, registry) {
        OrangeNavStackState.autoSaver(
            fallbackRoute = initialRoute,
            canSave = { value -> registry?.canBeSaved(value) ?: true },
        )
    }
    return rememberSaveable(saver = saver) { OrangeNavStackState(initialRoute) }
}

/**
 * 使用自定义 [routeSaver] 创建可持久化保存的导航栈。
 */
@Composable
fun <T : Any, S : Any> rememberSaveableOrangeNavStack(
    initialRoute: T,
    routeSaver: Saver<T, S>,
): OrangeNavStackState<T> {
    val saver = remember(initialRoute, routeSaver) {
        OrangeNavStackState.saver(routeSaver = routeSaver, fallbackRoute = initialRoute)
    }
    return rememberSaveable(saver = saver) { OrangeNavStackState(initialRoute) }
}

/**
 * OriginOS 7 导航容器：
 * - 使用 `SaveableStateHolder` 按唯一 `entry.id` 保留页面状态与滚动位置，并在退场动画完成后自动清理已出栈条目防内存/Bundle 泄漏；
 * - 预测性返回手势期间保持当前页面持续挂载不重建，防止快速滑返时重复挂载相同键，提交时平滑接续位移无跳帧。
 */
@Composable
fun <T : Any> OrangeNavHost(
    state: OrangeNavStackState<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val stateHolder = rememberSaveableStateHolder()
    val layoutDirection = LocalLayoutDirection.current
    val seenIds = remember(state, stateHolder) { mutableSetOf<Long>() }
    var predictiveProgress by remember(state) { mutableFloatStateOf(0f) }
    var predictiveEdgeSign by remember(state) { mutableFloatStateOf(1f) }
    var isPredictiveGesture by remember(state) { mutableStateOf(false) }
    var committedProgress by remember(state) { mutableFloatStateOf(0f) }
    var committedEdgeSign by remember(state) { mutableFloatStateOf(1f) }
    var committedPreviewEntry by remember(state) { mutableStateOf<OrangeNavEntry<T>?>(null) }
    val previewShape = remember { G2RoundedCornerShape(24.dp) }

    val transition = updateTransition(
        targetState = state.currentEntry,
        label = "orange_nav_host",
    )
    val isTransitionIdle = transition.currentState.id == transition.targetState.id && !transition.isRunning

    val entries = state.internalEntries
    val previousEntry = if (entries.size >= 2) entries[entries.lastIndex - 1] else null

    LaunchedEffect(entries.size, transition.currentState.id, transition.targetState.id, isTransitionIdle) {
        val currentIds = HashSet<Long>(entries.size + 2)
        for (entry in entries) currentIds.add(entry.id)
        seenIds.addAll(currentIds)
        seenIds.add(transition.currentState.id)
        seenIds.add(transition.targetState.id)
        if (committedPreviewEntry != null && (
                isTransitionIdle ||
                    transition.currentState.id == committedPreviewEntry?.id ||
                    transition.targetState.id == committedPreviewEntry?.id
                )
        ) {
            committedPreviewEntry = null
        }
        if (isTransitionIdle) {
            committedProgress = 0f
            val keepIds = HashSet<Long>(currentIds.size + 2).apply {
                addAll(currentIds)
                add(transition.currentState.id)
                add(transition.targetState.id)
            }
            val removable = findRemovableStateIds(seenIds, keepIds)
            for (removedId in removable) {
                stateHolder.removeState(removedId)
                seenIds.remove(removedId)
            }
        }
    }

    PredictiveBackHandler(enabled = state.canPop) { progressFlow ->
        isPredictiveGesture = true
        try {
            progressFlow.collect { event ->
                predictiveProgress = event.progress.coerceIn(0f, 1f)
                val fromRightEdge = event.swipeEdge == 1
                val baseSign = if (fromRightEdge) -1f else 1f
                predictiveEdgeSign = if (layoutDirection == LayoutDirection.Rtl) -baseSign else baseSign
            }
            committedProgress = predictiveProgress
            committedEdgeSign = predictiveEdgeSign
            committedPreviewEntry = previousEntry
            state.pop()
        } catch (_: CancellationException) {
            committedProgress = 0f
            committedPreviewEntry = null
        } finally {
            isPredictiveGesture = false
            predictiveProgress = 0f
        }
    }

    val candidatePreview = if (isPredictiveGesture) {
        previousEntry
    } else {
        committedPreviewEntry?.takeIf { preview -> entries.any { it.id == preview.id } }
    }
    val candidateInTransition = candidatePreview != null && (
        transition.currentState.id == candidatePreview.id ||
            transition.targetState.id == candidatePreview.id
        )
    val isCommitHandoffFrame = !isPredictiveGesture && candidatePreview != null && !candidateInTransition && committedProgress > 0f
    val previewEntry = if (candidatePreview != null && !candidateInTransition) candidatePreview else null
    val activePreviewProgress = if (isPredictiveGesture) predictiveProgress else committedProgress
    val activePreviewEdgeSign = if (isPredictiveGesture) predictiveEdgeSign else committedEdgeSign

    Box(modifier = modifier.fillMaxSize()) {
        // 预测性返回期间与提交交接首帧在底层绘制上一页预览，仅当其未处于 AnimatedContent 过渡中时挂载以防重复 key
        if (previewEntry != null) {
            key(previewEntry.id) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clearAndSetSemantics {}
                        .graphicsLayer {
                            translationX = -size.width * 0.22f * activePreviewEdgeSign * (1f - activePreviewProgress)
                        }
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent().changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    stateHolder.SaveableStateProvider(previewEntry.id) {
                        content(previewEntry.route)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.22f * (1f - activePreviewProgress))),
                    )
                }
            }
        }

        transition.AnimatedContent(
            contentKey = { it.id },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val showGestureTransform = (isPredictiveGesture && previousEntry != null) || isCommitHandoffFrame
                    if (showGestureTransform) {
                        val scale = 1f - 0.08f * activePreviewProgress
                        scaleX = scale
                        scaleY = scale
                        translationX = size.width * 0.16f * activePreviewEdgeSign * activePreviewProgress
                        clip = activePreviewProgress > 0.01f
                        shape = previewShape
                    }
                },
            transitionSpec = {
                val forward = state.lastNavDirection >= 0
                val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1 else 1
                val handoff = !forward && committedProgress > 0f
                if (forward) {
                    (slideInHorizontally(OrangeMotion.snappySpring()) { it * rtlSign } + fadeIn(tween(160))) togetherWith
                        (slideOutHorizontally(OrangeMotion.snappySpring()) { -(it * 0.26f).toInt() * rtlSign } + fadeOut(tween(160)))
                } else if (handoff) {
                    val remaining = (1f - committedProgress).coerceIn(0f, 1f)
                    val edgeSign = committedEdgeSign
                    (slideInHorizontally(OrangeMotion.snappySpring()) { -(it * 0.22f * remaining * edgeSign).roundToInt() } + fadeIn(tween(120))) togetherWith
                        (slideOutHorizontally(OrangeMotion.snappySpring()) { (it * edgeSign).roundToInt() } + scaleOut(targetScale = 0.92f, animationSpec = tween(140)) + fadeOut(tween(140)))
                } else {
                    (slideInHorizontally(OrangeMotion.snappySpring()) { -(it * 0.26f).toInt() * rtlSign } + fadeIn(tween(160))) togetherWith
                        (slideOutHorizontally(OrangeMotion.snappySpring()) { it * rtlSign } + fadeOut(tween(160)))
                }
            },
        ) { entry ->
            stateHolder.SaveableStateProvider(entry.id) {
                content(entry.route)
            }
        }
    }
}
