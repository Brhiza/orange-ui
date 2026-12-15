package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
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
)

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
): OrangeAnchoredMenuPlacement {
    val maxX = max(marginPx, windowWidth - menuWidth - marginPx)
    val rawX = if (preferEndAlignment) anchorRight - menuWidth else anchorLeft
    val x = rawX.coerceIn(marginPx, maxX)

    val belowY = anchorBottom + gapPx
    val aboveY = anchorTop - gapPx - menuHeight
    val spaceBelow = windowHeight - marginPx - belowY
    val spaceAbove = anchorTop - gapPx - marginPx
    val flippedAbove = !(menuHeight <= spaceBelow || spaceBelow >= spaceAbove)
    val y = if (!flippedAbove) {
        belowY.coerceIn(marginPx, max(marginPx, windowHeight - menuHeight - marginPx))
    } else {
        aboveY.coerceIn(marginPx, max(marginPx, windowHeight - menuHeight - marginPx))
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
 * 同窗自适应锚点玻璃菜单容器，供 [OrangePopupMenu] 与 [OrangeDropdown] 共用。
 */
@Composable
internal fun OrangeAnchoredOverlayMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    anchorBoundsInWindow: Rect?,
    fallbackOffset: IntOffset = IntOffset.Zero,
    preferEndAlignment: Boolean = false,
    minWidth: androidx.compose.ui.unit.Dp = OrangeSpacing.PopupMenuMinWidth,
    maxWidth: androidx.compose.ui.unit.Dp = OrangeSpacing.PopupMenuMaxWidth,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrangeOverlayHost.current
    val shape = remember { G2RoundedCornerShape(OrangeSpacing.PopupMenuCornerRadius) }

    if (overlayHost == null || anchorBoundsInWindow == null) {
        if (!expanded) return
        Popup(
            offset = fallbackOffset,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(focusable = true),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = minWidth, max = maxWidth)
                    .orangeGlass(
                        level = OrangeGlassLevel.L4,
                        shape = shape,
                        cornerRadius = OrangeSpacing.PopupMenuCornerRadius,
                        useLiveBackdrop = false,
                    )
                    .padding(vertical = 6.dp),
                content = content,
            )
        }
        return
    }

    val overlayId = remember { Any() }
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = expanded
    val shouldRender = transitionState.currentState || transitionState.targetState

    val overlayContent: @Composable () -> Unit = {
        val density = LocalDensity.current
        val marginPx = with(density) { 12.dp.roundToPx() }
        val gapPx = with(density) { 6.dp.roundToPx() }
        var windowSize by remember { mutableStateOf(IntSize.Zero) }
        var menuSize by remember { mutableStateOf(IntSize.Zero) }

        val placement = if (windowSize.width > 0 && menuSize.width > 0) {
            calculateAnchoredMenuPlacement(
                anchorLeft = anchorBoundsInWindow.left.roundToInt(),
                anchorTop = anchorBoundsInWindow.top.roundToInt(),
                anchorRight = anchorBoundsInWindow.right.roundToInt(),
                anchorBottom = anchorBoundsInWindow.bottom.roundToInt(),
                menuWidth = menuSize.width,
                menuHeight = menuSize.height,
                windowWidth = windowSize.width,
                windowHeight = windowSize.height,
                marginPx = marginPx,
                gapPx = gapPx,
                preferEndAlignment = preferEndAlignment,
            )
        } else {
            OrangeAnchoredMenuPlacement(
                offset = IntOffset(
                    x = anchorBoundsInWindow.left.roundToInt().coerceAtLeast(marginPx),
                    y = anchorBoundsInWindow.bottom.roundToInt() + gapPx,
                ),
                transformOrigin = TransformOrigin(if (preferEndAlignment) 0.92f else 0.08f, 0f),
                flippedAbove = false,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { windowSize = it }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
        ) {
            Box(modifier = Modifier.offset { placement.offset }) {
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
                    Column(
                        modifier = Modifier
                            .onSizeChanged { menuSize = it }
                            .widthIn(min = minWidth, max = maxWidth)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            )
                            .orangeGlass(
                                level = OrangeGlassLevel.L4,
                                shape = shape,
                                cornerRadius = OrangeSpacing.PopupMenuCornerRadius,
                                useLiveBackdrop = true,
                            )
                            .padding(vertical = 6.dp),
                        content = content,
                    )
                }
            }
        }
    }

    if (shouldRender) {
        SideEffect {
            overlayHost.upsert(overlayId, onDismissRequest, overlayContent)
        }
    }
    DisposableEffect(overlayHost, shouldRender) {
        if (shouldRender) {
            overlayHost.upsert(overlayId, onDismissRequest, overlayContent)
        }
        onDispose {
            overlayHost.remove(overlayId)
        }
    }
}

/**
 * OriginOS 7 弹出菜单（G2 `17.dp` 圆角、单行最小高度 `48.dp`、`L4` 液态玻璃质感）。
 * 传入 [anchorBoundsInWindow] 且处于脚手架内时，自动启用同窗实时折射与防溢出翻转定位。
 */
@Composable
fun OrangePopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OrangeMenuItem>,
    offset: IntOffset = IntOffset.Zero,
    anchorBoundsInWindow: Rect? = null,
    preferEndAlignment: Boolean = true,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember { G2RoundedCornerShape(OrangeSpacing.PopupMenuCornerRadius) }

    OrangeAnchoredOverlayMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        anchorBoundsInWindow = anchorBoundsInWindow,
        fallbackOffset = offset,
        preferEndAlignment = preferEndAlignment,
    ) {
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = OrangeSpacing.PopupMenuItemMinHeight)
                    .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            item.onClick()
                            onDismissRequest()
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
                    BasicText(
                        text = item.title,
                        style = OrangeTheme.typography.listTitle.merge(
                            TextStyle(color = if (item.destructive) colors.destructive else colors.textPrimary),
                        ),
                    )
                    if (!item.subtitle.isNullOrEmpty()) {
                        BasicText(
                            text = item.subtitle,
                            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                        )
                    }
                }
            }
            if (index < items.lastIndex) {
                OrangeDivider(startIndent = 16.dp, endIndent = 16.dp)
            }
        }
    }
}
