package com.origix.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Immutable
data class OrigixSwipeAction(
    val label: String,
    val backgroundColor: Color,
    val contentColor: Color = Color.White,
    val onClick: () -> Unit,
)

/**
 * OriginOS 7 侧滑操作行（对标系统 `VSideSlip`），支持左滑弹性展开胶囊动作按钮与吸附回弹。
 */
@Composable
fun OrigixSwipeActionRow(
    actions: List<OrigixSwipeAction>,
    modifier: Modifier = Modifier,
    actionWidth: Dp = 74.dp,
    cornerRadius: Dp = OrigixSpacing.CardCornerRadius,
    content: @Composable () -> Unit,
) {
    if (actions.isEmpty()) {
        content()
        return
    }
    val haptics = rememberOrigixHaptics()
    val density = LocalDensity.current
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val actionShape = remember { G2RoundedCornerShape(14.dp) }
    val totalRevealPx = with(density) { (actionWidth * actions.size + 8.dp).toPx().coerceAtLeast(1f) }
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions.forEach { action ->
                Box(
                    modifier = Modifier
                        .width(actionWidth - 4.dp)
                        .height(48.dp)
                        .clip(actionShape)
                        .background(action.backgroundColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrigixHapticType.Click)
                                scope.launch { offsetX.animateTo(0f, OrigixMotion.snappySpring()) }
                                action.onClick()
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = action.label,
                        style = OrigixTheme.typography.button.merge(
                            TextStyle(color = action.contentColor, fontWeight = FontWeight.SemiBold),
                        ),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(totalRevealPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                val open = offsetX.value < -totalRevealPx * 0.45f
                                if (open) haptics.perform(OrigixHapticType.Tick)
                                offsetX.animateTo(
                                    targetValue = if (open) -totalRevealPx else 0f,
                                    animationSpec = OrigixMotion.snappySpring(),
                                )
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, OrigixMotion.snappySpring()) }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(-totalRevealPx * 1.1f, 0f)
                                offsetX.snapTo(next)
                            }
                        },
                    )
                },
        ) {
            content()
        }
    }
}
