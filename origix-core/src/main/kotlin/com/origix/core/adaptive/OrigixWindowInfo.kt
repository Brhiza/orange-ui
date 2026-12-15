package com.origix.core.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class OrigixWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

/**
 * 折叠屏与大屏自适应窗口信息。
 * 外屏 / 直板 `< 600dp`；Fold6 展开内屏 `>= 600dp`（支持 `4:6` 双栏分屏与左侧导航栏）。
 */
@Immutable
data class OrigixWindowInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val widthClass: OrigixWidthClass,
    val isFoldInner: Boolean,
    val twoPaneLeftWeight: Float = 0.4f,
    val twoPaneRightWeight: Float = 0.6f,
) {
    val useNavigationRail: Boolean get() = widthClass != OrigixWidthClass.COMPACT
    val useTwoPaneLayout: Boolean get() = widthClass != OrigixWidthClass.COMPACT
}

fun classifyOrigixWindow(widthDp: Dp, heightDp: Dp): OrigixWindowInfo {
    val widthClass = when {
        widthDp < 600.dp -> OrigixWidthClass.COMPACT
        widthDp < 840.dp -> OrigixWidthClass.MEDIUM
        else -> OrigixWidthClass.EXPANDED
    }
    return OrigixWindowInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = widthClass,
        isFoldInner = widthDp >= 600.dp,
    )
}

@Composable
fun rememberOrigixWindowInfo(): OrigixWindowInfo {
    val config = LocalConfiguration.current
    val w = config.screenWidthDp.dp
    val h = config.screenHeightDp.dp
    return remember(w, h) { classifyOrigixWindow(w, h) }
}
