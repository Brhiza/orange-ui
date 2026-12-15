package com.origix.core.adaptive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

enum class OrigixWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

enum class OrigixFoldPosture {
    FLAT,
    BOOK,
    TABLETOP,
}

enum class OrigixHingeOrientation {
    NONE,
    VERTICAL,
    HORIZONTAL,
}

@Immutable
data class OrigixHingeInfo(
    val isSeparating: Boolean = false,
    val orientation: OrigixHingeOrientation = OrigixHingeOrientation.NONE,
    val hingeWidthDp: Dp = 0.dp,
    val hingeHeightDp: Dp = 0.dp,
)

/**
 * 折叠屏与大屏自适应窗口信息。
 * 外屏 / 直板 `< 600dp`；Fold6 展开内屏 `>= 600dp`（支持 `4:6` 双栏分屏、左侧导航栏与真实铰链/悬停姿态避让）。
 */
@Immutable
data class OrigixWindowInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val widthClass: OrigixWidthClass,
    val isFoldInner: Boolean,
    val twoPaneLeftWeight: Float = 0.4f,
    val twoPaneRightWeight: Float = 0.6f,
    val posture: OrigixFoldPosture = OrigixFoldPosture.FLAT,
    val hinge: OrigixHingeInfo = OrigixHingeInfo(),
) {
    val useNavigationRail: Boolean get() = widthClass == OrigixWidthClass.EXPANDED
    val useTwoPaneLayout: Boolean
        get() = widthClass != OrigixWidthClass.COMPACT ||
            posture != OrigixFoldPosture.FLAT ||
            hinge.isSeparating
}

fun classifyOrigixPosture(
    isHalfOpened: Boolean,
    orientation: OrigixHingeOrientation,
): OrigixFoldPosture {
    if (!isHalfOpened) return OrigixFoldPosture.FLAT
    return when (orientation) {
        OrigixHingeOrientation.VERTICAL -> OrigixFoldPosture.BOOK
        OrigixHingeOrientation.HORIZONTAL -> OrigixFoldPosture.TABLETOP
        OrigixHingeOrientation.NONE -> OrigixFoldPosture.FLAT
    }
}

fun classifyOrigixWindow(
    widthDp: Dp,
    heightDp: Dp,
    posture: OrigixFoldPosture = OrigixFoldPosture.FLAT,
    hinge: OrigixHingeInfo = OrigixHingeInfo(),
): OrigixWindowInfo {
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
        posture = posture,
        hinge = hinge,
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun rememberOrigixWindowInfo(): OrigixWindowInfo {
    val config = LocalConfiguration.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val activity = remember(context) { context.findActivity() }
    var hingePair by remember { mutableStateOf(OrigixFoldPosture.FLAT to OrigixHingeInfo()) }

    LaunchedEffect(activity, density) {
        val host = activity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(host)
            .windowLayoutInfo(host)
            .collect { layoutInfo ->
                val feature = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
                if (feature == null) {
                    hingePair = OrigixFoldPosture.FLAT to OrigixHingeInfo()
                } else {
                    val orientation = when (feature.orientation) {
                        FoldingFeature.Orientation.VERTICAL -> OrigixHingeOrientation.VERTICAL
                        FoldingFeature.Orientation.HORIZONTAL -> OrigixHingeOrientation.HORIZONTAL
                        else -> OrigixHingeOrientation.NONE
                    }
                    val posture = classifyOrigixPosture(
                        isHalfOpened = feature.state == FoldingFeature.State.HALF_OPENED,
                        orientation = orientation,
                    )
                    val hingeInfo = with(density) {
                        OrigixHingeInfo(
                            isSeparating = feature.isSeparating,
                            orientation = orientation,
                            hingeWidthDp = feature.bounds.width().toDp(),
                            hingeHeightDp = feature.bounds.height().toDp(),
                        )
                    }
                    hingePair = posture to hingeInfo
                }
            }
    }

    val w = config.screenWidthDp.dp
    val h = config.screenHeightDp.dp
    return remember(w, h, hingePair) {
        classifyOrigixWindow(
            widthDp = w,
            heightDp = h,
            posture = hingePair.first,
            hinge = hingePair.second,
        )
    }
}
