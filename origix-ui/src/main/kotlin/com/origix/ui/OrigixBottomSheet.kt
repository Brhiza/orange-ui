package com.origix.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2TopRoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * OriginOS 7 底部弹出面板（顶部 G2 `28.dp` 圆角、`L4` 液态玻璃质感、支持下拉阻尼关闭）。
 */
@Composable
fun OrigixBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo
    val shape = remember { G2TopRoundedCornerShape(OrigixSpacing.SheetTopCornerRadius) }
    val dragOffsetY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (windowInfo.isFoldInner) 540.dp else 1000.dp)
                    .fillMaxWidth()
                    .offset { IntOffset(0, dragOffsetY.value.roundToInt().coerceAtLeast(0)) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .origixGlass(
                        level = OrigixGlassLevel.L4,
                        shape = shape,
                        cornerRadius = OrigixSpacing.SheetTopCornerRadius,
                    )
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    if (dragOffsetY.value > 180f) {
                                        onDismissRequest()
                                    } else {
                                        dragOffsetY.animateTo(0f, OrigixMotion.defaultSpring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { dragOffsetY.animateTo(0f, OrigixMotion.defaultSpring()) }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    val next = (dragOffsetY.value + dragAmount).coerceAtLeast(0f)
                                    dragOffsetY.snapTo(next)
                                }
                            },
                        )
                    }
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(OrigixSpacing.SheetHandleWidth, OrigixSpacing.SheetHandleHeight)
                        .clip(CircleShape)
                        .background(colors.divider),
                )
                Spacer(Modifier.height(14.dp))
                if (!title.isNullOrEmpty()) {
                    BasicText(
                        text = title,
                        style = OrigixTheme.typography.dialogTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    Spacer(Modifier.height(12.dp))
                }
                content()
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
