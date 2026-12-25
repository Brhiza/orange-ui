package com.orange.core.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowMetricsCalculator

enum class OrangeWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

enum class OrangeHeightClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

enum class OrangeFormFactor {
    PHONE_PORTRAIT,
    PHONE_LANDSCAPE,
    FOLDABLE,
    TABLET,
}

enum class OrangeContentWidthPolicy {
    Form,
    Reading,
    Content,
    FullBleed,
}

/** 用于半折叠 `TABLETOP` 下半屏等场景，抑制下半屏顶栏重复预留系统状态栏高度。 */
val LocalOrangeSuppressStatusBarsPadding = staticCompositionLocalOf { false }

/**
 * 多端统一自适应规格（直板竖屏 · 横屏矮屏 · 折叠屏展开 · 平板竖/横屏），
 * 集中收敛页边距、阅读/表单限宽、弹窗/面板尺寸、导航紧凑模式与推荐列数。
 */
@Immutable
data class OrangeAdaptiveSpec(
    val formFactor: OrangeFormFactor,
    val horizontalMargin: Dp,
    val contentMaxWidth: Dp,
    val formMaxWidth: Dp,
    val dialogMargin: Dp,
    val dialogMaxWidth: Dp,
    val sheetMaxWidth: Dp,
    val actionSheetMaxWidth: Dp,
    val sidePanelWidthFraction: Float,
    val sidePanelMaxWidth: Dp,
    val snackbarMaxWidth: Dp,
    val toastMaxWidth: Dp,
    val recommendedColumns: Int,
    val useCompactTopBar: Boolean,
    val useCompactNavRail: Boolean,
    val readingMaxWidth: Dp = 680.dp,
) {
    fun maxWidthFor(policy: OrangeContentWidthPolicy): Dp = when (policy) {
        OrangeContentWidthPolicy.Form -> formMaxWidth
        OrangeContentWidthPolicy.Reading -> readingMaxWidth
        OrangeContentWidthPolicy.Content -> contentMaxWidth
        OrangeContentWidthPolicy.FullBleed -> Dp.Unspecified
    }
}

fun classifyOrangeHeight(heightDp: Dp): OrangeHeightClass = when {
    heightDp < 480.dp -> OrangeHeightClass.COMPACT
    heightDp < 900.dp -> OrangeHeightClass.MEDIUM
    else -> OrangeHeightClass.EXPANDED
}

private fun resolveOrangeFormFactor(
    widthDp: Dp,
    heightDp: Dp,
    widthClass: OrangeWidthClass,
    heightClass: OrangeHeightClass,
): OrangeFormFactor = when {
    heightClass == OrangeHeightClass.COMPACT -> OrangeFormFactor.PHONE_LANDSCAPE
    widthClass == OrangeWidthClass.COMPACT -> OrangeFormFactor.PHONE_PORTRAIT
    (widthDp >= 900.dp && heightDp >= 500.dp) ||
        (minOf(widthDp, heightDp) >= 600.dp && maxOf(widthDp, heightDp) >= 1000.dp) -> OrangeFormFactor.TABLET
    else -> OrangeFormFactor.FOLDABLE
}

fun resolveOrangeAdaptiveSpec(
    widthDp: Dp,
    heightDp: Dp,
    widthClass: OrangeWidthClass,
    heightClass: OrangeHeightClass,
): OrangeAdaptiveSpec {
    val formFactor = resolveOrangeFormFactor(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = widthClass,
        heightClass = heightClass,
    )
    val compactHeight = heightClass == OrangeHeightClass.COMPACT
    return when (formFactor) {
        OrangeFormFactor.PHONE_PORTRAIT -> OrangeAdaptiveSpec(
            formFactor = formFactor,
            horizontalMargin = 14.dp,
            contentMaxWidth = Dp.Unspecified,
            formMaxWidth = Dp.Unspecified,
            dialogMargin = 16.dp,
            dialogMaxWidth = 400.dp,
            sheetMaxWidth = 1000.dp,
            actionSheetMaxWidth = 420.dp,
            sidePanelWidthFraction = 0.80f,
            sidePanelMaxWidth = 320.dp,
            snackbarMaxWidth = 440.dp,
            toastMaxWidth = 320.dp,
            recommendedColumns = 1,
            useCompactTopBar = compactHeight,
            useCompactNavRail = compactHeight,
            readingMaxWidth = Dp.Unspecified,
        )
        OrangeFormFactor.PHONE_LANDSCAPE -> OrangeAdaptiveSpec(
            formFactor = formFactor,
            horizontalMargin = 16.dp,
            contentMaxWidth = 760.dp,
            formMaxWidth = 560.dp,
            dialogMargin = 16.dp,
            dialogMaxWidth = 400.dp,
            sheetMaxWidth = 520.dp,
            actionSheetMaxWidth = 420.dp,
            sidePanelWidthFraction = 0.52f,
            sidePanelMaxWidth = 360.dp,
            snackbarMaxWidth = 440.dp,
            toastMaxWidth = 320.dp,
            recommendedColumns = 2,
            useCompactTopBar = true,
            useCompactNavRail = true,
            readingMaxWidth = 640.dp,
        )
        OrangeFormFactor.FOLDABLE -> OrangeAdaptiveSpec(
            formFactor = formFactor,
            horizontalMargin = 18.dp,
            contentMaxWidth = 840.dp,
            formMaxWidth = 560.dp,
            dialogMargin = 28.dp,
            dialogMaxWidth = 440.dp,
            sheetMaxWidth = 560.dp,
            actionSheetMaxWidth = 420.dp,
            sidePanelWidthFraction = 0.56f,
            sidePanelMaxWidth = 360.dp,
            snackbarMaxWidth = 440.dp,
            toastMaxWidth = 360.dp,
            recommendedColumns = 2,
            useCompactTopBar = compactHeight,
            useCompactNavRail = compactHeight,
            readingMaxWidth = 680.dp,
        )
        OrangeFormFactor.TABLET -> OrangeAdaptiveSpec(
            formFactor = formFactor,
            horizontalMargin = 24.dp,
            contentMaxWidth = 980.dp,
            formMaxWidth = 560.dp,
            dialogMargin = 32.dp,
            dialogMaxWidth = 480.dp,
            sheetMaxWidth = 600.dp,
            actionSheetMaxWidth = 460.dp,
            sidePanelWidthFraction = 0.42f,
            sidePanelMaxWidth = 400.dp,
            snackbarMaxWidth = 480.dp,
            toastMaxWidth = 360.dp,
            recommendedColumns = 3,
            useCompactTopBar = compactHeight,
            useCompactNavRail = compactHeight,
            readingMaxWidth = 720.dp,
        )
    }
}

fun resolveOrangeSidePanelWidth(
    availableWidth: Dp,
    spec: OrangeAdaptiveSpec,
    widthFractionOverride: Float? = null,
    maxWidthOverride: Dp = Dp.Unspecified,
): Dp {
    val safeAvailable = availableWidth.coerceAtLeast(0.dp)
    val fraction = (widthFractionOverride ?: spec.sidePanelWidthFraction).coerceIn(0.35f, 1f)
    val maxCap = if (maxWidthOverride != Dp.Unspecified) maxWidthOverride else spec.sidePanelMaxWidth
    return (safeAvailable * fraction).coerceAtMost(maxCap).coerceAtMost(safeAvailable)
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
    val boundsLeftDp: Dp = 0.dp,
    val boundsTopDp: Dp = 0.dp,
    val isOccluding: Boolean = false,
)

@Immutable
data class OrangeSafePaneRegion(
    val startOffsetDp: Dp,
    val widthDp: Dp,
    val isConstrained: Boolean,
)

fun resolveOrangeVerticalHingeSafeRegion(
    containerWidthDp: Dp,
    containerLeftDp: Dp,
    hinge: OrangeHingeInfo,
    preferEndSide: Boolean = true,
    minRegionWidthDp: Dp = 280.dp,
): OrangeSafePaneRegion {
    val safeContainer = containerWidthDp.coerceAtLeast(0.dp)
    val isActiveVerticalHinge = hinge.isSeparating &&
        hinge.orientation == OrangeHingeOrientation.VERTICAL &&
        (hinge.isOccluding || hinge.hingeWidthDp > 0.dp)
    if (!isActiveVerticalHinge) {
        return OrangeSafePaneRegion(
            startOffsetDp = 0.dp,
            widthDp = safeContainer,
            isConstrained = false,
        )
    }
    val hingeStartLocal = (hinge.boundsLeftDp - containerLeftDp).coerceIn(0.dp, safeContainer)
    val hingeEndLocal = (hinge.boundsLeftDp + hinge.hingeWidthDp.coerceAtLeast(0.dp) - containerLeftDp)
        .coerceIn(hingeStartLocal, safeContainer)
    val startRegion = OrangeSafePaneRegion(
        startOffsetDp = 0.dp,
        widthDp = hingeStartLocal,
        isConstrained = true,
    )
    val endRegion = OrangeSafePaneRegion(
        startOffsetDp = hingeEndLocal,
        widthDp = safeContainer - hingeEndLocal,
        isConstrained = true,
    )
    val preferred = if (preferEndSide) endRegion else startRegion
    val fallback = if (preferEndSide) startRegion else endRegion
    return when {
        preferred.widthDp >= minRegionWidthDp -> preferred
        fallback.widthDp >= minRegionWidthDp -> fallback
        else -> OrangeSafePaneRegion(
            startOffsetDp = 0.dp,
            widthDp = safeContainer,
            isConstrained = false,
        )
    }
}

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
    val heightClass: OrangeHeightClass = classifyOrangeHeight(heightDp),
) {
    /** 是否处于折叠屏展开、平板或桌面等大屏环境（`>= 600dp`）。 */
    val isLargeScreen: Boolean get() = widthClass != OrangeWidthClass.COMPACT

    /** 是否处于 `>= 840dp` 扩展宽度档位。 */
    val isExpanded: Boolean get() = widthClass == OrangeWidthClass.EXPANDED

    /** 是否处于矮屏横屏环境（`< 480dp`）。 */
    val isCompactHeight: Boolean get() = heightClass == OrangeHeightClass.COMPACT

    /** 当前窗口是否宽大于高。 */
    val isLandscape: Boolean get() = widthDp > heightDp

    /** 是否应采用平板/桌面左侧常驻宽侧栏与左栏封顶布局（`>= 900dp` 且高度 `>= 500dp`，避开 Fold6 841dp 内屏及横屏手机）。 */
    val usePermanentSidebar: Boolean get() = widthDp >= 900.dp && heightDp >= 500.dp

    val useNavigationRail: Boolean get() = widthClass != OrangeWidthClass.COMPACT

    /** 当前窗口对应的多端统一自适应规格（构造时缓存，避免高频读取重复分配）。 */
    val adaptiveSpec: OrangeAdaptiveSpec = resolveOrangeAdaptiveSpec(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = widthClass,
        heightClass = heightClass,
    )

    /** 当前识别出的设备形态。 */
    val formFactor: OrangeFormFactor
        get() = adaptiveSpec.formFactor

    /** 是否应使用左右双栏布局（排除竖折机窄屏 `TABLETOP` 形态）。 */
    val useHorizontalTwoPane: Boolean
        get() = widthClass != OrangeWidthClass.COMPACT ||
            (posture == OrangeFoldPosture.BOOK && hinge.orientation == OrangeHingeOrientation.VERTICAL)

    /** 是否处于悬停上下双栏布局（`TABLETOP`）。 */
    val useTabletopTwoPane: Boolean
        get() = posture == OrangeFoldPosture.TABLETOP &&
            hinge.orientation == OrangeHingeOrientation.HORIZONTAL

    val useTwoPaneLayout: Boolean
        get() = useHorizontalTwoPane || useTabletopTwoPane

    /** 是否为近似正方形的大屏/折叠屏展开窗口。 */
    val isSquareLike: Boolean
        get() = widthDp >= 600.dp &&
            heightDp >= 600.dp &&
            (widthDp.value / heightDp.value.coerceAtLeast(1f)) in 0.78f..1.28f

    /** 是否存在会分隔/遮挡内容的有效铰链区域。 */
    val hasOccludingHinge: Boolean
        get() = hinge.isSeparating && (
            hinge.isOccluding ||
                (hinge.orientation == OrangeHingeOrientation.VERTICAL && hinge.hingeWidthDp > 0.dp) ||
                (hinge.orientation == OrangeHingeOrientation.HORIZONTAL && hinge.hingeHeightDp > 0.dp)
            )

    /** 是否优先采用侧边面板（而非底部弹层）。 */
    val preferSideSheet: Boolean
        get() = widthDp >= 600.dp && heightClass != OrangeHeightClass.COMPACT

    fun canFitTwoPane(
        minMasterWidth: Dp = 280.dp,
        minDetailWidth: Dp = 360.dp,
        gap: Dp = 1.dp,
    ): Boolean = widthDp >= (minMasterWidth + minDetailWidth + gap)

    fun canFitSupportingPane(
        minMainWidth: Dp = 420.dp,
        supportingWidth: Dp = 300.dp,
        gap: Dp = 1.dp,
    ): Boolean = widthDp >= (minMainWidth + supportingWidth + gap)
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
    val heightClass = classifyOrangeHeight(heightDp)
    val formFactor = resolveOrangeFormFactor(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = widthClass,
        heightClass = heightClass,
    )
    return OrangeWindowInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = widthClass,
        isFoldInner = formFactor == OrangeFormFactor.FOLDABLE,
        posture = posture,
        hinge = hinge,
        heightClass = heightClass,
    )
}

internal fun resolveWindowDensityScale(localDensity: Float, configDensityDpi: Int): Float {
    val raw = when {
        localDensity.isFinite() && localDensity > 0f -> localDensity
        configDensityDpi > 0 -> configDensityDpi / 160f
        else -> 1f
    }
    return raw.coerceAtLeast(0.5f)
}

@Immutable
private data class RawHingeMetrics(
    val posture: OrangeFoldPosture = OrangeFoldPosture.FLAT,
    val isSeparating: Boolean = false,
    val isOccluding: Boolean = false,
    val orientation: OrangeHingeOrientation = OrangeHingeOrientation.NONE,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val leftPx: Int = 0,
    val topPx: Int = 0,
)

@Composable
fun rememberOrangeWindowInfo(): OrangeWindowInfo {
    val config = LocalConfiguration.current
    val context = LocalContext.current
    val localDensity = LocalDensity.current.density
    val densityScale = resolveWindowDensityScale(localDensity, config.densityDpi)
    val activity = remember(context) { context.findOrangeActivity() }
    var rawHinge by remember(activity) { mutableStateOf(RawHingeMetrics()) }

    LaunchedEffect(activity) {
        val host = activity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(host)
            .windowLayoutInfo(host)
            .collect { layoutInfo ->
                val feature = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
                if (feature == null) {
                    rawHinge = RawHingeMetrics()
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
                    rawHinge = RawHingeMetrics(
                        posture = posture,
                        isSeparating = feature.isSeparating,
                        isOccluding = feature.occlusionType == FoldingFeature.OcclusionType.FULL,
                        orientation = orientation,
                        widthPx = feature.bounds.width(),
                        heightPx = feature.bounds.height(),
                        leftPx = feature.bounds.left,
                        topPx = feature.bounds.top,
                    )
                }
            }
    }

    val hingePair = remember(rawHinge, densityScale) {
        rawHinge.posture to OrangeHingeInfo(
            isSeparating = rawHinge.isSeparating,
            orientation = rawHinge.orientation,
            hingeWidthDp = (rawHinge.widthPx / densityScale).dp,
            hingeHeightDp = (rawHinge.heightPx / densityScale).dp,
            boundsLeftDp = (rawHinge.leftPx / densityScale).dp,
            boundsTopDp = (rawHinge.topPx / densityScale).dp,
            isOccluding = rawHinge.isOccluding,
        )
    }

    val windowBounds = remember(activity, config) {
        activity?.let {
            runCatching {
                WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(it).bounds
            }.getOrNull()
        }
    }
    val (w, h) = if (windowBounds != null && windowBounds.width() > 0 && windowBounds.height() > 0) {
        (windowBounds.width() / densityScale).dp to (windowBounds.height() / densityScale).dp
    } else {
        config.screenWidthDp.dp to config.screenHeightDp.dp
    }
    return remember(w, h, hingePair) {
        classifyOrangeWindow(
            widthDp = w,
            heightDp = h,
            posture = hingePair.first,
            hinge = hingePair.second,
        )
    }
}
