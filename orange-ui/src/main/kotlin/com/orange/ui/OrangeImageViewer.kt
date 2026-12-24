package com.orange.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeColors
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.LocalOrangeIsDark
import com.orange.core.theme.OrangeTheme
import com.orange.core.theme.darkOrangeColorScheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlin.math.abs
import kotlin.math.roundToInt

private tailrec fun Context.findActivityWindow(): Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.findActivityWindow()
    else -> null
}

internal fun clampViewerPan(
    pan: Offset,
    containerWidth: Float,
    containerHeight: Float,
    zoom: Float,
): Offset {
    if (zoom <= 1f || containerWidth <= 0f || containerHeight <= 0f) return Offset.Zero
    val maxX = containerWidth * (zoom - 1f) * 0.5f
    val maxY = containerHeight * (zoom - 1f) * 0.5f
    return Offset(
        x = pan.x.coerceIn(-maxX, maxX),
        y = pan.y.coerceIn(-maxY, maxY),
    )
}

internal fun computeFocusedZoomPan(
    pan: Offset,
    panChange: Offset,
    centroid: Offset,
    containerWidth: Float,
    containerHeight: Float,
    currentScale: Float,
    nextScale: Float,
): Offset {
    if (nextScale <= 1f || currentScale <= 0f || containerWidth <= 0f || containerHeight <= 0f) {
        return Offset.Zero
    }
    val focused = if (centroid != Offset.Unspecified) {
        val center = Offset(containerWidth * 0.5f, containerHeight * 0.5f)
        val cFromCenter = centroid - center
        val ratio = nextScale / currentScale
        (pan + panChange - cFromCenter) * ratio + cFromCenter
    } else {
        pan + panChange
    }
    return clampViewerPan(focused, containerWidth, containerHeight, nextScale)
}

/**
 * 同窗全屏媒体 / 大图预览浮层（零外部图片加载器依赖，任意内容插槽）：
 * - 支持双指捏合缩放（`1x..4x`）、放大后拖拽平移与双击快速放大/还原；
 * - 未放大时支持下拉手势动态淡出背景并松手关闭。
 */
@Composable
fun OrangeImageViewer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    bottomActions: (@Composable RowScope.() -> Unit)? = null,
    dismissOnBackPress: Boolean = true,
    content: @Composable () -> Unit,
) {
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val headerPillShape = remember { G2RoundedCornerShape(20.dp) }
    val darkViewerColors = remember { darkOrangeColorScheme() }

    OrangeOverlayPortal(
        visible = visible,
        onDismissRequest = { if (dismissOnBackPress) onDismissRequest() },
    ) { transitionState, _ ->
        val view = LocalView.current
        DisposableEffect(view, visible) {
            val window = view.context.findActivityWindow()
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val prevLightStatus = controller?.isAppearanceLightStatusBars
            val prevLightNav = controller?.isAppearanceLightNavigationBars
            if (visible && controller != null) {
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
            onDispose {
                if (controller != null) {
                    if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
                    if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
                }
            }
        }

        val density = LocalDensity.current
        val dismissThresholdPx = with(density) { 88.dp.toPx() }
        val flingDismissVelocityPx = with(density) { 600.dp.toPx() }
        val fadeRangePx = with(density) { 280.dp.toPx().coerceAtLeast(1f) }
        val latestOnDismiss by rememberUpdatedState(onDismissRequest)

        var scale by remember { mutableFloatStateOf(1f) }
        var pan by remember { mutableStateOf(Offset.Zero) }
        var dismissDragY by remember { mutableFloatStateOf(0f) }
        var isDismissDragging by remember { mutableStateOf(false) }
        var containerSize by remember { mutableStateOf(IntSize.Zero) }

        val renderedDragY by animateFloatAsState(
            targetValue = dismissDragY,
            animationSpec = OrangeMotion.snappySpring(),
            label = "viewer_drag_y",
        )
        val effectiveDragY = if (isDismissDragging) dismissDragY else renderedDragY

        LaunchedEffect(visible) {
            if (visible) {
                scale = 1f
                pan = Offset.Zero
                dismissDragY = 0f
                isDismissDragging = false
            }
        }

        val backdropAlpha = (1f - abs(effectiveDragY) / fadeRangePx).coerceIn(0.28f, 1f)
        val hudBorderColor = Color.White.copy(alpha = 0.22f)

        AnimatedVisibility(
            visibleState = transitionState,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
        ) {
            CompositionLocalProvider(
                LocalOrangeIsDark provides true,
                LocalOrangeColors provides darkViewerColors,
                LocalOrangeContentColor provides Color.White,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.94f * backdropAlpha))
                        .onSizeChanged { containerSize = it },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = { tapOffset ->
                                        haptics.perform(OrangeHapticType.Click)
                                        if (scale > 1.15f) {
                                            scale = 1f
                                            pan = Offset.Zero
                                        } else {
                                            val nextScale = 2.4f
                                            pan = computeFocusedZoomPan(
                                                pan = pan,
                                                panChange = Offset.Zero,
                                                centroid = tapOffset,
                                                containerWidth = containerSize.width.toFloat(),
                                                containerHeight = containerSize.height.toFloat(),
                                                currentScale = scale,
                                                nextScale = nextScale,
                                            )
                                            scale = nextScale
                                        }
                                    },
                                )
                            }
                            .pointerInput(dismissThresholdPx, flingDismissVelocityPx) {
                                awaitEachGesture {
                                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                                    val velocityTracker = VelocityTracker()
                                    velocityTracker.addPosition(firstDown.uptimeMillis, firstDown.position)
                                    val touchSlop = viewConfiguration.touchSlop
                                    var totalDx = 0f
                                    var totalDy = 0f
                                    var lockedMode = 0 // 0=undecided, 1=dismiss, 2=pass-through, 3=transform
                                    do {
                                        val event = awaitPointerEvent()
                                        val pressedCount = event.changes.count { it.pressed }
                                        if (pressedCount >= 2) {
                                            if (lockedMode == 1) {
                                                isDismissDragging = false
                                                dismissDragY = 0f
                                            }
                                            lockedMode = 3
                                            val zoomChange = event.calculateZoom()
                                            val panChange = event.calculatePan()
                                            val centroid = event.calculateCentroid(useCurrent = true)
                                            val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                            pan = computeFocusedZoomPan(
                                                pan = pan,
                                                panChange = panChange,
                                                centroid = centroid,
                                                containerWidth = containerSize.width.toFloat(),
                                                containerHeight = containerSize.height.toFloat(),
                                                currentScale = scale,
                                                nextScale = nextScale,
                                            )
                                            scale = nextScale
                                            event.changes.forEach { it.consume() }
                                        } else if (pressedCount == 1) {
                                            val activeChange = event.changes.firstOrNull { it.pressed }
                                            if (activeChange != null) {
                                                velocityTracker.addPosition(activeChange.uptimeMillis, activeChange.position)
                                            }
                                            val panChange = event.calculatePan()
                                            if (scale > 1.05f) {
                                                lockedMode = 3
                                                pan = clampViewerPan(
                                                    pan = pan + panChange,
                                                    containerWidth = containerSize.width.toFloat(),
                                                    containerHeight = containerSize.height.toFloat(),
                                                    zoom = scale,
                                                )
                                                event.changes.forEach { it.consume() }
                                            } else {
                                                totalDx += panChange.x
                                                totalDy += panChange.y
                                                if (lockedMode == 0 && (abs(totalDx) > touchSlop || abs(totalDy) > touchSlop)) {
                                                    lockedMode = if (abs(totalDy) > abs(totalDx) && totalDy > 0f) 1 else 2
                                                }
                                                if (lockedMode == 1) {
                                                    isDismissDragging = true
                                                    dismissDragY = (dismissDragY + panChange.y).coerceAtLeast(-dismissThresholdPx * 0.35f)
                                                    event.changes.forEach { it.consume() }
                                                }
                                            }
                                        }
                                    } while (event.changes.any { it.pressed })

                                    if (lockedMode == 1) {
                                        val velocityY = velocityTracker.calculateVelocity().y
                                        if (scale <= 1.05f && (dismissDragY > dismissThresholdPx || velocityY > flingDismissVelocityPx)) {
                                            haptics.perform(OrangeHapticType.Click)
                                            isDismissDragging = false
                                            latestOnDismiss()
                                        } else {
                                            isDismissDragging = false
                                            dismissDragY = 0f
                                        }
                                    }
                                }
                            }
                            .offset { IntOffset(0, effectiveDragY.roundToInt()) }
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = pan.x
                                translationY = pan.y
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        content()
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!title.isNullOrEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .orangeGlass(
                                        level = OrangeGlassLevel.L3,
                                        shape = headerPillShape,
                                        cornerRadius = 20.dp,
                                        useLiveBackdrop = false,
                                    )
                                    .border(1.dp, hudBorderColor, headerPillShape)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                BasicText(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = OrangeTheme.typography.sectionHeader.merge(
                                        TextStyle(color = Color.White, fontWeight = FontWeight.SemiBold),
                                    ),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                        } else {
                            Box(modifier = Modifier.size(1.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .orangeGlass(
                                    level = OrangeGlassLevel.L3,
                                    shape = CircleShape,
                                    cornerRadius = 24.dp,
                                    useLiveBackdrop = false,
                                )
                                .border(1.dp, hudBorderColor, CircleShape)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = strings.closePreview
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        haptics.perform(OrangeHapticType.Click)
                                        latestOnDismiss()
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(14.dp)) {
                                val stroke = 2.dp.toPx()
                                drawLine(Color.White, Offset.Zero, Offset(size.width, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                                drawLine(Color.White, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                            }
                        }
                    }

                    if (bottomActions != null) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .displayCutoutPadding()
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                                .orangeGlass(
                                    level = OrangeGlassLevel.L3,
                                    shape = headerPillShape,
                                    cornerRadius = 20.dp,
                                    useLiveBackdrop = false,
                                )
                                .border(1.dp, hudBorderColor, headerPillShape)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            content = bottomActions,
                        )
                    }
                }
            }
        }
    }
}
