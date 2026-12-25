package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
data class OrangeMenuItem(
    val title: String,
    val subtitle: String? = null,
    val destructive: Boolean = false,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val trailingContent: (@Composable () -> Unit)? = null,
) {
    constructor(
        title: String,
        subtitle: String? = null,
        destructive: Boolean = false,
        leadingIcon: (@Composable () -> Unit)? = null,
        enabled: Boolean = true,
        selected: Boolean = false,
        trailingContent: (@Composable () -> Unit)? = null,
        click: () -> Unit,
    ) : this(title, subtitle, destructive, leadingIcon, click, enabled, selected, trailingContent)

    @Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
    constructor(
        title: String,
        subtitle: String? = null,
        destructive: Boolean = false,
        leadingIcon: (@Composable () -> Unit)? = null,
        onClick: () -> Unit,
    ) : this(title, subtitle, destructive, leadingIcon, onClick, enabled = true)

    @Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
    fun copy(
        title: String = this.title,
        subtitle: String? = this.subtitle,
        destructive: Boolean = this.destructive,
        leadingIcon: (@Composable () -> Unit)? = this.leadingIcon,
        onClick: () -> Unit = this.onClick,
    ): OrangeMenuItem = copy(title, subtitle, destructive, leadingIcon, onClick, enabled, selected, trailingContent)
}

internal data class OrangeAnchoredMenuPlacement(
    val offset: IntOffset,
    val transformOrigin: TransformOrigin,
    val flippedAbove: Boolean,
)

/**
 * 锚点自适应防溢出菜单定位与缩放原点计算：
 * - 优先在锚点下方展开；若下方越出可视安全区且上方空间更充分，自动向上翻转并将缩放原点设到底边；
 * - 根据锚点水平中心相对菜单的位置动态对齐水平缩放轴，使菜单从触发按钮处原地弹开。
 */
internal fun calculateAnchoredMenuPlacement(
    anchorLeft: Int,
    anchorTop: Int,
    anchorRight: Int,
    anchorBottom: Int,
    menuWidth: Int,
    menuHeight: Int,
    windowWidth: Int,
    windowHeight: Int,
    marginPx: Int,
    gapPx: Int,
    preferEndAlignment: Boolean = false,
    topInsetPx: Int = 0,
    bottomInsetPx: Int = 0,
    leftInsetPx: Int = 0,
    rightInsetPx: Int = 0,
): OrangeAnchoredMenuPlacement {
    val minX = marginPx + leftInsetPx
    val maxX = max(minX, windowWidth - marginPx - rightInsetPx - menuWidth)
    val rawX = if (preferEndAlignment) anchorRight - menuWidth else anchorLeft
    val x = rawX.coerceIn(minX, maxX)

    val belowY = anchorBottom + gapPx
    val aboveY = anchorTop - gapPx - menuHeight
    val minY = marginPx + topInsetPx
    val bottomEdge = windowHeight - marginPx - bottomInsetPx
    val maxY = max(minY, bottomEdge - menuHeight)
    val spaceBelow = bottomEdge - belowY
    val spaceAbove = anchorTop - gapPx - minY
    val flippedAbove = !(menuHeight <= spaceBelow || spaceBelow >= spaceAbove)
    val y = if (!flippedAbove) {
        belowY.coerceIn(minY, maxY)
    } else {
        aboveY.coerceIn(minY, maxY)
    }
    val anchorCenterX = (anchorLeft + anchorRight) * 0.5f
    val pivotX = if (menuWidth > 0) {
        ((anchorCenterX - x) / menuWidth.toFloat()).coerceIn(0.08f, 0.92f)
    } else {
        if (preferEndAlignment) 0.92f else 0.08f
    }
    val pivotY = if (flippedAbove) 1f else 0f
    return OrangeAnchoredMenuPlacement(
        offset = IntOffset(x, y),
        transformOrigin = TransformOrigin(pivotX, pivotY),
        flippedAbove = flippedAbove,
    )
}

internal fun calculateAnchoredMenuOffset(
    anchorLeft: Int,
    anchorTop: Int,
    anchorRight: Int,
    anchorBottom: Int,
    menuWidth: Int,
    menuHeight: Int,
    windowWidth: Int,
    windowHeight: Int,
    marginPx: Int,
    gapPx: Int,
    preferEndAlignment: Boolean = false,
): IntOffset = calculateAnchoredMenuPlacement(
    anchorLeft = anchorLeft,
    anchorTop = anchorTop,
    anchorRight = anchorRight,
    anchorBottom = anchorBottom,
    menuWidth = menuWidth,
    menuHeight = menuHeight,
    windowWidth = windowWidth,
    windowHeight = windowHeight,
    marginPx = marginPx,
    gapPx = gapPx,
    preferEndAlignment = preferEndAlignment,
).offset

/**
 * 物理遮挡竖向铰链避让：
 * - 非遮挡或非竖向铰链时原样返回 [x]，确保直板/无缝折叠屏行为完全不变；
 * - 激活时根据锚点水平中心判断所属半屏，将菜单水平坐标钳制在该半屏安全区内；
 * - 若该半屏可用宽度不足以容纳 [menuWidth]，回退返回原 [x]，避免跨半屏远离锚点或越界。
 */
internal fun clampPopupXForVerticalHinge(
    x: Int,
    anchorCenterX: Float,
    menuWidth: Int,
    windowWidth: Int,
    marginPx: Int,
    hingeLeftPx: Int,
    hingeRightPx: Int,
    hasOccludingVerticalHinge: Boolean,
    leftInsetPx: Int = 0,
    rightInsetPx: Int = 0,
): Int {
    if (!hasOccludingVerticalHinge || windowWidth <= 0 || menuWidth <= 0) return x
    if (hingeRightPx <= 0 || hingeLeftPx >= windowWidth) return x
    val hingeStart = hingeLeftPx.coerceIn(0, windowWidth)
    val hingeEnd = hingeRightPx.coerceIn(hingeStart, windowWidth)
    if (hingeStart <= 0 && hingeEnd >= windowWidth) return x
    val hingeCenter = (hingeStart + hingeEnd) * 0.5f
    val anchorOnLeftHalf = anchorCenterX <= hingeCenter
    val halfMinX = if (anchorOnLeftHalf) marginPx + leftInsetPx else hingeEnd + marginPx
    val halfMaxRight = if (anchorOnLeftHalf) hingeStart - marginPx else windowWidth - marginPx - rightInsetPx
    if (halfMaxRight - halfMinX < menuWidth) return x
    return x.coerceIn(halfMinX, halfMaxRight - menuWidth)
}

internal fun resolveStandaloneAnchoredPopupPosition(
    anchorBoundsInWindow: Rect,
    menuWidth: Int,
    menuHeight: Int,
    windowWidth: Int,
    windowHeight: Int,
    marginPx: Int,
    gapPx: Int,
    preferEndAlignment: Boolean,
    topInsetPx: Int = 0,
    bottomInsetPx: Int = 0,
    leftInsetPx: Int = 0,
    rightInsetPx: Int = 0,
    hasOccludingVerticalHinge: Boolean = false,
    hingeLeftPx: Int = 0,
    hingeRightPx: Int = 0,
): IntOffset {
    val placement = calculateAnchoredMenuPlacement(
        anchorLeft = anchorBoundsInWindow.left.toInt(),
        anchorTop = anchorBoundsInWindow.top.toInt(),
        anchorRight = anchorBoundsInWindow.right.toInt(),
        anchorBottom = anchorBoundsInWindow.bottom.toInt(),
        menuWidth = menuWidth,
        menuHeight = menuHeight,
        windowWidth = windowWidth,
        windowHeight = windowHeight,
        marginPx = marginPx,
        gapPx = gapPx,
        preferEndAlignment = preferEndAlignment,
        topInsetPx = topInsetPx,
        bottomInsetPx = bottomInsetPx,
        leftInsetPx = leftInsetPx,
        rightInsetPx = rightInsetPx,
    )
    if (!hasOccludingVerticalHinge) return placement.offset
    val anchorCenterX = (anchorBoundsInWindow.left + anchorBoundsInWindow.right) * 0.5f
    val clampedX = clampPopupXForVerticalHinge(
        x = placement.offset.x,
        anchorCenterX = anchorCenterX,
        menuWidth = menuWidth,
        windowWidth = windowWidth,
        marginPx = marginPx,
        hingeLeftPx = hingeLeftPx,
        hingeRightPx = hingeRightPx,
        hasOccludingVerticalHinge = true,
        leftInsetPx = leftInsetPx,
        rightInsetPx = rightInsetPx,
    )
    return IntOffset(clampedX, placement.offset.y)
}

/**
 * 同窗自适应锚点气泡容器（支持 L4 实时玻璃折射、纯色背景、自动防溢出翻转与滚动限高）。
 * [scrollable] 为静态内容提供内置滚动。LazyColumn 等滚动内容可直接传入。
 */
@Composable
fun OrangePopover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    anchorBoundsInWindow: Rect? = null,
    fallbackOffset: IntOffset = IntOffset.Zero,
    preferEndAlignment: Boolean = false,
    minWidth: Dp = OrangeSpacing.PopupMenuMinWidth,
    maxWidth: Dp = OrangeSpacing.PopupMenuMaxWidth,
    maxHeight: Dp = 360.dp,
    useGlass: Boolean = true,
    containerColor: Color? = null,
    border: BorderStroke? = null,
    scrollable: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrangeOverlayHost.current
    val shape = remember { G2RoundedCornerShape(OrangeSpacing.PopupMenuCornerRadius) }
    val borderMod = if (border != null) Modifier.border(border, shape) else Modifier
    val fallbackColors = OrangeTheme.colors
    val heightCap = maxHeight
    val safeInsets = WindowInsets.safeDrawing

    @Composable
    fun buildSurfaceModifier(liveBackdrop: Boolean): Modifier = if (useGlass && containerColor == null) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L4,
            shape = shape,
            cornerRadius = OrangeSpacing.PopupMenuCornerRadius,
            useLiveBackdrop = liveBackdrop,
        )
    } else {
        Modifier
            .clip(shape)
            .background(containerColor ?: fallbackColors.floatingSurface, shape)
    }

    if (overlayHost == null || anchorBoundsInWindow == null) {
        if (!expanded) return
        val windowInfo = OrangeTheme.windowInfo
        val density = LocalDensity.current
        val positionProvider = if (anchorBoundsInWindow != null) {
            val avoidVerticalHinge = windowInfo.hasOccludingHinge &&
                windowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL
            remember(anchorBoundsInWindow, preferEndAlignment, windowInfo.hinge, avoidVerticalHinge, density) {
                object : PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: IntRect,
                        windowSize: IntSize,
                        layoutDirection: LayoutDirection,
                        popupContentSize: IntSize,
                    ): IntOffset {
                        val marginPx = with(density) { 12.dp.roundToPx() }
                        val gapPx = with(density) { 6.dp.roundToPx() }
                        val leftInsetPx = safeInsets.getLeft(density, layoutDirection)
                        val rightInsetPx = safeInsets.getRight(density, layoutDirection)
                        val topInsetPx = safeInsets.getTop(density)
                        val bottomInsetPx = safeInsets.getBottom(density)
                        val hingeLeftPx = if (avoidVerticalHinge) {
                            with(density) { windowInfo.hinge.boundsLeftDp.toPx() }.roundToInt()
                        } else {
                            0
                        }
                        val hingeRightPx = if (avoidVerticalHinge) {
                            with(density) {
                                (windowInfo.hinge.boundsLeftDp + windowInfo.hinge.hingeWidthDp).toPx()
                            }.roundToInt()
                        } else {
                            0
                        }
                        return resolveStandaloneAnchoredPopupPosition(
                            anchorBoundsInWindow = anchorBoundsInWindow,
                            menuWidth = popupContentSize.width,
                            menuHeight = popupContentSize.height,
                            windowWidth = windowSize.width,
                            windowHeight = windowSize.height,
                            marginPx = marginPx,
                            gapPx = gapPx,
                            preferEndAlignment = preferEndAlignment,
                            topInsetPx = topInsetPx,
                            bottomInsetPx = bottomInsetPx,
                            leftInsetPx = leftInsetPx,
                            rightInsetPx = rightInsetPx,
                            hasOccludingVerticalHinge = avoidVerticalHinge,
                            hingeLeftPx = hingeLeftPx,
                            hingeRightPx = hingeRightPx,
                        )
                    }
                }
            }
        } else {
            null
        }
        val popupContent: @Composable () -> Unit = {
            BoxWithConstraints {
                val heightLimit = heightCap.coerceAtMost((this.maxHeight - 24.dp).coerceAtLeast(0.dp))
                val scrollMod = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
                Column(
                    modifier = modifier
                        .widthIn(min = minWidth, max = maxWidth)
                        .heightIn(max = heightLimit)
                        .then(buildSurfaceModifier(liveBackdrop = false))
                        .then(borderMod)
                        .then(scrollMod)
                        .padding(vertical = 6.dp),
                    content = content,
                )
            }
        }
        if (positionProvider != null) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(focusable = true),
                content = popupContent,
            )
        } else {
            Popup(
                offset = fallbackOffset,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(focusable = true),
                content = popupContent,
            )
        }
        return
    }

    val overlayId = remember { Any() }
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = expanded
    val shouldRender = transitionState.currentState || transitionState.targetState || !transitionState.isIdle
    val latestOnDismiss by rememberUpdatedState(onDismissRequest)
    val latestModifier by rememberUpdatedState(modifier)
    val latestAnchorBounds by rememberUpdatedState(anchorBoundsInWindow)
    val latestPreferEndAlignment by rememberUpdatedState(preferEndAlignment)
    val latestMinWidth by rememberUpdatedState(minWidth)
    val latestMaxWidth by rememberUpdatedState(maxWidth)
    val latestHeightCap by rememberUpdatedState(heightCap)
    val latestUseGlass by rememberUpdatedState(useGlass)
    val latestContainerColor by rememberUpdatedState(containerColor)
    val latestBorder by rememberUpdatedState(border)
    val latestScrollable by rememberUpdatedState(scrollable)
    val latestContent by rememberUpdatedState(content)
    val dismissCallback = remember { { latestOnDismiss() } }

    val overlayContent = remember<@Composable () -> Unit> {
        {
            val density = LocalDensity.current
            val layoutDirection = LocalLayoutDirection.current
            val rootView = LocalView.current.rootView
            val rootViewHeight = rootView?.height ?: 0
            val rootViewWidth = rootView?.width ?: 0
            val marginPx = with(density) { 12.dp.roundToPx() }
            val gapPx = with(density) { 6.dp.roundToPx() }
            var hostOrigin by remember { mutableStateOf<Offset?>(null) }
            var menuSize by remember { mutableStateOf(IntSize.Zero) }
            val scrollMod = if (latestScrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
            val localBorder = latestBorder
            val localBorderMod = if (localBorder != null) Modifier.border(localBorder, shape) else Modifier
            val anchorBounds = latestAnchorBounds ?: Rect.Zero

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { hostOrigin = it.positionInWindow() }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { if (transitionState.targetState) latestOnDismiss() },
                    ),
            ) {
                val resolvedOrigin = hostOrigin ?: Offset.Zero
                val topInsetPx = (safeInsets.getTop(density) - resolvedOrigin.y.toInt()).coerceAtLeast(0)
                val hostBottomPx = resolvedOrigin.y.toInt() + constraints.maxHeight
                val bottomClipPx = if (rootViewHeight > 0) (rootViewHeight - hostBottomPx).coerceAtLeast(0) else 0
                val bottomInsetPx = (safeInsets.getBottom(density) - bottomClipPx).coerceAtLeast(0)
                val leftInsetPx = (safeInsets.getLeft(density, layoutDirection) - resolvedOrigin.x.toInt()).coerceAtLeast(0)
                val hostRightPx = resolvedOrigin.x.toInt() + constraints.maxWidth
                val rightClipPx = if (rootViewWidth > 0) (rootViewWidth - hostRightPx).coerceAtLeast(0) else 0
                val rightInsetPx = (safeInsets.getRight(density, layoutDirection) - rightClipPx).coerceAtLeast(0)
                val safeHeight = (constraints.maxHeight - 2 * marginPx - topInsetPx - bottomInsetPx).coerceAtLeast(0)
                val heightLimit = with(density) { latestHeightCap.coerceAtMost(safeHeight.toDp()) }
                val windowInfo = OrangeTheme.windowInfo
                val avoidVerticalHinge = windowInfo.hasOccludingHinge &&
                    windowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL
                val anchorLeft = (anchorBounds.left - resolvedOrigin.x).toInt()
                val anchorTop = (anchorBounds.top - resolvedOrigin.y).toInt()
                val anchorRight = (anchorBounds.right - resolvedOrigin.x).toInt()
                val anchorBottom = (anchorBounds.bottom - resolvedOrigin.y).toInt()
                val anchorCenterX = (anchorLeft + anchorRight) * 0.5f
                val hingeLeftPx = if (avoidVerticalHinge) {
                    with(density) { windowInfo.hinge.boundsLeftDp.toPx() - resolvedOrigin.x }.roundToInt()
                } else {
                    0
                }
                val hingeRightPx = if (avoidVerticalHinge) {
                    with(density) {
                        (windowInfo.hinge.boundsLeftDp + windowInfo.hinge.hingeWidthDp).toPx() - resolvedOrigin.x
                    }.roundToInt()
                } else {
                    0
                }
                val availableHalfWidthPx = if (avoidVerticalHinge && hingeRightPx > 0 && hingeLeftPx < constraints.maxWidth) {
                    val hingeStart = hingeLeftPx.coerceIn(0, constraints.maxWidth)
                    val hingeEnd = hingeRightPx.coerceIn(hingeStart, constraints.maxWidth)
                    if (anchorCenterX <= (hingeStart + hingeEnd) * 0.5f) {
                        hingeStart - marginPx - (marginPx + leftInsetPx)
                    } else {
                        (constraints.maxWidth - marginPx - rightInsetPx) - (hingeEnd + marginPx)
                    }
                } else {
                    Int.MAX_VALUE
                }
                val effectiveMaxWidth = if (availableHalfWidthPx < Int.MAX_VALUE && availableHalfWidthPx > 0) {
                    latestMaxWidth.coerceAtMost(with(density) { availableHalfWidthPx.toDp() })
                } else {
                    latestMaxWidth
                }
                val effectiveMinWidth = latestMinWidth.coerceAtMost(effectiveMaxWidth)
                val basePlacement = calculateAnchoredMenuPlacement(
                    anchorLeft = anchorLeft,
                    anchorTop = anchorTop,
                    anchorRight = anchorRight,
                    anchorBottom = anchorBottom,
                    menuWidth = menuSize.width,
                    menuHeight = menuSize.height.coerceAtMost(safeHeight),
                    windowWidth = constraints.maxWidth,
                    windowHeight = constraints.maxHeight,
                    marginPx = marginPx,
                    gapPx = gapPx,
                    preferEndAlignment = latestPreferEndAlignment,
                    topInsetPx = topInsetPx,
                    bottomInsetPx = bottomInsetPx,
                    leftInsetPx = leftInsetPx,
                    rightInsetPx = rightInsetPx,
                )
                val placement = if (avoidVerticalHinge) {
                    val clampedX = clampPopupXForVerticalHinge(
                        x = basePlacement.offset.x,
                        anchorCenterX = anchorCenterX,
                        menuWidth = menuSize.width,
                        windowWidth = constraints.maxWidth,
                        marginPx = marginPx,
                        hingeLeftPx = hingeLeftPx,
                        hingeRightPx = hingeRightPx,
                        hasOccludingVerticalHinge = true,
                        leftInsetPx = leftInsetPx,
                        rightInsetPx = rightInsetPx,
                    )
                    if (clampedX != basePlacement.offset.x) {
                        val pivotX = if (menuSize.width > 0) {
                            ((anchorCenterX - clampedX) / menuSize.width.toFloat()).coerceIn(0.08f, 0.92f)
                        } else {
                            basePlacement.transformOrigin.pivotFractionX
                        }
                        basePlacement.copy(
                            offset = IntOffset(clampedX, basePlacement.offset.y),
                            transformOrigin = TransformOrigin(pivotX, basePlacement.transformOrigin.pivotFractionY),
                        )
                    } else {
                        basePlacement
                    }
                } else {
                    basePlacement
                }
                val positioned = menuSize != IntSize.Zero && hostOrigin != null
                Box(
                    modifier = Modifier
                        .absoluteOffset { placement.offset }
                        .alpha(if (positioned) 1f else 0f),
                ) {
                    AnimatedVisibility(
                        visibleState = transitionState,
                        enter = fadeIn(tween(150)) + scaleIn(
                            initialScale = 0.84f,
                            transformOrigin = placement.transformOrigin,
                            animationSpec = OrangeMotion.snappySpring(),
                        ),
                        exit = fadeOut(tween(130)) + scaleOut(
                            targetScale = 0.90f,
                            transformOrigin = placement.transformOrigin,
                            animationSpec = tween(130),
                        ),
                    ) {
                        val surfaceMod = if (latestUseGlass && latestContainerColor == null) {
                            Modifier.orangeGlass(
                                level = OrangeGlassLevel.L4,
                                shape = shape,
                                cornerRadius = OrangeSpacing.PopupMenuCornerRadius,
                                useLiveBackdrop = true,
                            )
                        } else {
                            Modifier
                                .clip(shape)
                                .background(latestContainerColor ?: OrangeTheme.colors.floatingSurface, shape)
                        }
                        Column(
                            modifier = latestModifier
                                .onSizeChanged { menuSize = it }
                                .widthIn(min = effectiveMinWidth, max = effectiveMaxWidth)
                                .heightIn(max = heightLimit)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {},
                                )
                                .then(surfaceMod)
                                .then(localBorderMod)
                                .then(scrollMod)
                                .padding(vertical = 6.dp),
                            content = latestContent,
                        )
                    }
                }
            }
        }
    }

    SideEffect {
        if (shouldRender) {
            overlayHost.upsert(overlayId, dismissCallback, transitionState, OrangeOverlayPriority.Popup, overlayContent)
        }
    }
    DisposableEffect(overlayHost, shouldRender) {
        onDispose {
            if (shouldRender) {
                overlayHost.remove(overlayId)
            }
        }
    }
}

/**
 * 同窗自适应锚点玻璃菜单容器，供 [OrangePopupMenu] 与 [OrangeDropdown] 共用。
 */
@Composable
internal fun OrangeAnchoredOverlayMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    anchorBoundsInWindow: Rect?,
    fallbackOffset: IntOffset = IntOffset.Zero,
    preferEndAlignment: Boolean = false,
    minWidth: Dp = OrangeSpacing.PopupMenuMinWidth,
    maxWidth: Dp = OrangeSpacing.PopupMenuMaxWidth,
    content: @Composable ColumnScope.() -> Unit,
) = OrangePopover(
    expanded = expanded,
    onDismissRequest = onDismissRequest,
    anchorBoundsInWindow = anchorBoundsInWindow,
    fallbackOffset = fallbackOffset,
    preferEndAlignment = preferEndAlignment,
    minWidth = minWidth,
    maxWidth = maxWidth,
    scrollable = true,
    content = content,
)

/**
 * OriginOS 7 弹出菜单（G2 `17.dp` 圆角、单行最小高度 `48.dp`、`L4` 液态玻璃质感）。
 * 传入 [anchorBoundsInWindow] 且处于脚手架内时，自动启用同窗实时折射与防溢出翻转定位。
 */
@Composable
fun OrangePopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OrangeMenuItem>,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset.Zero,
    anchorBoundsInWindow: Rect? = null,
    preferEndAlignment: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()

    OrangePopover(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        anchorBoundsInWindow = anchorBoundsInWindow,
        fallbackOffset = offset,
        preferEndAlignment = preferEndAlignment,
        scrollable = true,
    ) {
        items.forEachIndexed { index, item ->
            val titleColor = when {
                !item.enabled -> colors.textDisabled
                item.destructive -> colors.destructive
                item.selected -> colors.primary
                else -> colors.textPrimary
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = OrangeSpacing.PopupMenuItemMinHeight)
                    .orangeTouchLight(
                        scene = OrangeTouchLightScene.MENU,
                        shape = androidx.compose.ui.graphics.RectangleShape,
                        enabled = if (item.enabled) null else false,
                    )
                    .semantics {
                        role = Role.Button
                        if (item.selected) selected = true
                    }
                    .clickable(
                        enabled = item.enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!expanded) return@clickable
                            haptics.perform(OrangeHapticType.Click)
                            onDismissRequest()
                            item.onClick()
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (item.leadingIcon != null) {
                    item.leadingIcon.invoke()
                    Spacer(Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    OrangeText(
                        text = item.title,
                        color = titleColor,
                        style = OrangeTheme.typography.listTitle.merge(
                            TextStyle(fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium),
                        ),
                    )
                    if (!item.subtitle.isNullOrEmpty()) {
                        OrangeText(
                            text = item.subtitle,
                            color = if (item.enabled) colors.textSecondary else colors.textDisabled,
                            style = OrangeTheme.typography.listSummary,
                        )
                    }
                }
                if (item.trailingContent != null) {
                    Spacer(Modifier.width(8.dp))
                    item.trailingContent.invoke()
                }
            }
            if (index < items.lastIndex) {
                OrangeDivider(startIndent = 16.dp, endIndent = 16.dp)
            }
        }
    }
}

/**
 * 免样板代码的锚点菜单容器：自动测量锚点位置并托管 [OrangePopupMenu] 展开定位。
 */
@Composable
fun OrangeContextMenuBox(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OrangeMenuItem>,
    modifier: Modifier = Modifier,
    preferEndAlignment: Boolean = true,
    anchorContent: @Composable () -> Unit,
) {
    var anchorBounds by remember { mutableStateOf<Rect?>(null) }
    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            anchorBounds = coords.boundsInWindow()
        },
    ) {
        anchorContent()
        OrangePopupMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            items = items,
            anchorBoundsInWindow = anchorBounds,
            preferEndAlignment = preferEndAlignment,
        )
    }
}
