package com.orange.core.adaptive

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

enum class OrangeWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

enum class OrangeFoldPosture {
    FLAT,
    BOOK,
    TABLETOP,
}

enum class OrangeHingeOrientation {
    NONE,
    VERTICAL,
    HORIZONTAL,
}

@Immutable
data class OrangeHingeInfo(
    val isSeparating: Boolean = false,
    val orientation: OrangeHingeOrientation = OrangeHingeOrientation.NONE,
    val hingeWidthDp: Dp = 0.dp,
    val hingeHeightDp: Dp = 0.dp,
)

/**
 * 自适应窗口信息（直板手机 `< 600dp`、折叠屏内屏 `600–899dp`、宽屏平板/桌面 `>= 900dp`）。
 */
@Immutable
data class OrangeWindowInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val widthClass: OrangeWidthClass,
    val isFoldInner: Boolean,
    val twoPaneLeftWeight: Float = 0.4f,
    val twoPaneRightWeight: Float = 0.6f,
    val posture: OrangeFoldPosture = OrangeFoldPosture.FLAT,
    val hinge: OrangeHingeInfo = OrangeHingeInfo(),
) {
    /** 是否处于折叠屏展开、平板或桌面等大屏环境（`>= 600dp`）。 */
    val isLargeScreen: Boolean get() = widthClass != OrangeWidthClass.COMPACT

    /** 是否处于 `>= 840dp` 扩展宽度档位。 */
    val isExpanded: Boolean get() = widthClass == OrangeWidthClass.EXPANDED

    /** 是否应采用平板/桌面左侧常驻宽侧栏与左栏封顶布局（`>= 900dp`，避开 Fold6 841dp 展开内屏）。 */
    val usePermanentSidebar: Boolean get() = widthDp >= 900.dp

    val useNavigationRail: Boolean get() = widthClass != OrangeWidthClass.COMPACT
    val useTwoPaneLayout: Boolean
        get() = widthClass != OrangeWidthClass.COMPACT ||
            posture != OrangeFoldPosture.FLAT ||
            hinge.isSeparating
}

fun classifyOrangePosture(
    isHalfOpened: Boolean,
    orientation: OrangeHingeOrientation,
): OrangeFoldPosture {
    if (!isHalfOpened) return OrangeFoldPosture.FLAT
    return when (orientation) {
        OrangeHingeOrientation.VERTICAL -> OrangeFoldPosture.BOOK
        OrangeHingeOrientation.HORIZONTAL -> OrangeFoldPosture.TABLETOP
        OrangeHingeOrientation.NONE -> OrangeFoldPosture.FLAT
    }
}

fun classifyOrangeWindow(
    widthDp: Dp,
    heightDp: Dp,
    posture: OrangeFoldPosture = OrangeFoldPosture.FLAT,
    hinge: OrangeHingeInfo = OrangeHingeInfo(),
): OrangeWindowInfo {
    val widthClass = when {
        widthDp < 600.dp -> OrangeWidthClass.COMPACT
        widthDp < 840.dp -> OrangeWidthClass.MEDIUM
        else -> OrangeWidthClass.EXPANDED
    }
    return OrangeWindowInfo(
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
fun rememberOrangeWindowInfo(): OrangeWindowInfo {
    val config = LocalConfiguration.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val activity = remember(context) { context.findActivity() }
    var hingePair by remember { mutableStateOf(OrangeFoldPosture.FLAT to OrangeHingeInfo()) }

    LaunchedEffect(activity, density) {
        val host = activity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(host)
            .windowLayoutInfo(host)
            .collect { layoutInfo ->
                val feature = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
                if (feature == null) {
                    hingePair = OrangeFoldPosture.FLAT to OrangeHingeInfo()
                } else {
                    val orientation = when (feature.orientation) {
                        FoldingFeature.Orientation.VERTICAL -> OrangeHingeOrientation.VERTICAL
                        FoldingFeature.Orientation.HORIZONTAL -> OrangeHingeOrientation.HORIZONTAL
                        else -> OrangeHingeOrientation.NONE
                    }
                    val posture = classifyOrangePosture(
                        isHalfOpened = feature.state == FoldingFeature.State.HALF_OPENED,
                        orientation = orientation,
                    )
                    val hingeInfo = with(density) {
                        OrangeHingeInfo(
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
        classifyOrangeWindow(
            widthDp = w,
            heightDp = h,
            posture = hingePair.first,
            hinge = hingePair.second,
        )
    }
}
