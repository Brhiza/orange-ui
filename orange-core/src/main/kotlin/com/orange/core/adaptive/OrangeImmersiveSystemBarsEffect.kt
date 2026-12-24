package com.orange.core.adaptive

import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.WeakHashMap

internal data class ImmersiveBarSnapshot(
    val prevBehavior: Int,
    val prevStatusVisible: Boolean,
    val prevNavVisible: Boolean,
)

internal class ImmersiveBarRefTracker<K : Any> {
    private class Entry(
        var refCount: Int,
        val snapshot: ImmersiveBarSnapshot,
    )

    private val entries = WeakHashMap<K, Entry>()

    fun acquire(key: K, captureSnapshot: () -> ImmersiveBarSnapshot): Boolean {
        val existing = entries[key]
        if (existing != null) {
            existing.refCount += 1
            return false
        }
        entries[key] = Entry(refCount = 1, snapshot = captureSnapshot())
        return true
    }

    fun release(key: K): ImmersiveBarSnapshot? {
        val existing = entries[key] ?: return null
        existing.refCount -= 1
        if (existing.refCount <= 0) {
            entries.remove(key)
            return existing.snapshot
        }
        return null
    }

    internal fun activeCount(key: K): Int = entries[key]?.refCount ?: 0
}

private val windowImmersiveTracker = ImmersiveBarRefTracker<Window>()

/**
 * 矮屏横屏/全屏画布沉浸系统栏副作用：
 * 进入 [active] 时按窗口引用计数隐藏状态栏与导航栏（含平板/模拟器的底部任务栏），
 * 仅当最后一个持有者退出或销毁时按进入前快照恢复原始可见性与行为。
 */
@Composable
fun OrangeImmersiveSystemBarsEffect(active: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, active) {
        val window = view.context.findOrangeActivity()?.window
        if (!active || window == null) {
            return@DisposableEffect onDispose { }
        }
        val decorView = window.decorView
        val controller = WindowCompat.getInsetsController(window, decorView)
        val shouldHide = windowImmersiveTracker.acquire(window) {
            val rootInsets = ViewCompat.getRootWindowInsets(decorView)
            ImmersiveBarSnapshot(
                prevBehavior = controller.systemBarsBehavior,
                prevStatusVisible = rootInsets?.isVisible(WindowInsetsCompat.Type.statusBars()) ?: true,
                prevNavVisible = rootInsets?.isVisible(WindowInsetsCompat.Type.navigationBars()) ?: true,
            )
        }
        if (shouldHide) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            val snapshot = windowImmersiveTracker.release(window) ?: return@onDispose
            var restoreMask = 0
            if (snapshot.prevStatusVisible) {
                restoreMask = restoreMask or WindowInsetsCompat.Type.statusBars()
            }
            if (snapshot.prevNavVisible) {
                restoreMask = restoreMask or WindowInsetsCompat.Type.navigationBars()
            }
            if (restoreMask != 0) {
                controller.show(restoreMask)
            }
            controller.systemBarsBehavior = snapshot.prevBehavior
        }
    }
}
