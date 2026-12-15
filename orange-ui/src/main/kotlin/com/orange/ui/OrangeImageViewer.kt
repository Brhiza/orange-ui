package com.orange.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeColors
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
    content: @Composable () -> Unit,
) {
    val haptics = rememberOrangeHaptics()
    val headerPillShape = remember { G2RoundedCornerShape(20.dp) }
    val darkViewerColors = remember { darkOrangeColorScheme() }

    OrangeOverlayPortal(visible = visible, onDismissRequest = onDismissRequest) { transitionState, _ ->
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

        var scale by remember { mutableFloatStateOf(1f) }
        var pan by remember { mutableStateOf(Offset.Zero) }
        var dismissDragY by remember { mutableFloatStateOf(0f) }
        var containerSize by remember { mutableStateOf(IntSize.Zero) }

        LaunchedEffect(visible) {
            if (visible) {
                scale = 1f
                pan = Offset.Zero
                dismissDragY = 0f
            }
        }

        val backdropAlpha = (1f - abs(dismissDragY) / 560f).coerceIn(0.28f, 1f)
        val hudSurfaceColor = Color(0xB818181C)
        val hudBorderColor = Color.White.copy(alpha = 0.22f)

        AnimatedVisibility(
            visibleState = transitionState,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
        ) {
            CompositionLocalProvider(
                LocalOrangeIsDark provides true,
                LocalOrangeColors provides darkViewerColors,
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
                                    onDoubleTap = {
                                        haptics.perform(OrangeHapticType.Click)
                                        if (scale > 1.15f) {
                                            scale = 1f
                                            pan = Offset.Zero
                                        } else {
                                            scale = 2.4f
                                        }
                                    },
                                )
                            }
                            .pointerInput(Unit) {
                                detectTransformGestures { _, panChange, zoomChange, _ ->
                                    val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
                                    scale = nextScale
                                    pan = clampViewerPan(
                                        pan = pan + panChange,
                                        containerWidth = containerSize.width.toFloat(),
                                        containerHeight = containerSize.height.toFloat(),
                                        zoom = nextScale,
                                    )
                                }
                            }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (scale <= 1.05f && dismissDragY > 180f) {
                                            haptics.perform(OrangeHapticType.Click)
                                            onDismissRequest()
                                        } else {
                                            dismissDragY = 0f
                                        }
                                    },
                                    onDragCancel = { dismissDragY = 0f },
                                    onVerticalDrag = { _, dragAmount ->
                                        if (scale <= 1.05f) {
                                            dismissDragY = (dismissDragY + dragAmount).coerceAtLeast(-60f)
                                        }
                                    },
                                )
                            }
                            .offset { IntOffset(0, dismissDragY.roundToInt()) }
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
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!title.isNullOrEmpty()) {
                            Box(
                                modifier = Modifier
                                    .orangeGlass(
                                        level = OrangeGlassLevel.L3,
                                        shape = headerPillShape,
                                        cornerRadius = 20.dp,
                                        useLiveBackdrop = false,
                                    )
                                    .background(hudSurfaceColor, headerPillShape)
                                    .border(1.dp, hudBorderColor, headerPillShape)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                BasicText(
                                    text = title,
                                    style = OrangeTheme.typography.sectionHeader.merge(
                                        TextStyle(color = Color.White, fontWeight = FontWeight.SemiBold),
                                    ),
                                )
                            }
                        } else {
                            Box(modifier = Modifier.size(1.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .orangeGlass(
                                    level = OrangeGlassLevel.L3,
                                    shape = CircleShape,
                                    cornerRadius = 20.dp,
                                    useLiveBackdrop = false,
                                )
                                .background(hudSurfaceColor, CircleShape)
                                .border(1.dp, hudBorderColor, CircleShape)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "关闭预览"
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        haptics.perform(OrangeHapticType.Click)
                                        onDismissRequest()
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
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                                .orangeGlass(
                                    level = OrangeGlassLevel.L3,
                                    shape = headerPillShape,
                                    cornerRadius = 20.dp,
                                    useLiveBackdrop = false,
                                )
                                .background(hudSurfaceColor, headerPillShape)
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
