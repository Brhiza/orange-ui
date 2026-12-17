package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

@Immutable
data class OrangeActionSheetItem(
    val title: String,
    val subtitle: String? = null,
    val destructive: Boolean = false,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
)

/**
 * OriginOS 7 / Duo 风格同窗液态玻璃底部操作表：
 * 支持标题描述、选项高亮对勾、危险红色选项与底部独立「取消」胶囊，大屏自动居中限宽 `420.dp`。
 */
@Composable
fun OrangeActionSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OrangeActionSheetItem>,
    title: String? = null,
    subtitle: String? = null,
    cancelText: String = "取消",
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val cardShape = remember { G2RoundedCornerShape(22.dp) }

    OrangeOverlayPortal(visible = visible, onDismissRequest = onDismissRequest) { transitionState, useLiveBackdrop ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { if (transitionState.targetState) onDismissRequest() },
                        ),
                )
            }

            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInVertically(OrangeMotion.snappySpring()) { it } + fadeIn(tween(160)),
                exit = slideOutVertically(tween(170)) { it } + fadeOut(tween(140)),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .orangeGlass(
                                level = OrangeGlassLevel.L4,
                                shape = cardShape,
                                cornerRadius = 22.dp,
                                useLiveBackdrop = useLiveBackdrop,
                            ),
                    ) {
                        if (!title.isNullOrEmpty() || !subtitle.isNullOrEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (!title.isNullOrEmpty()) {
                                    BasicText(
                                        text = title,
                                        style = OrangeTheme.typography.sectionHeader.merge(
                                            TextStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
                                        ),
                                    )
                                }
                                if (!subtitle.isNullOrEmpty()) {
                                    BasicText(
                                        text = subtitle,
                                        style = OrangeTheme.typography.caption.merge(
                                            TextStyle(color = colors.textSecondary),
                                        ),
                                    )
                                }
                            }
                            OrangeDivider()
                        }

                        items.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                                    .orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = cardShape)
                                    .alpha(if (item.enabled) 1f else 0.42f)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = item.enabled,
                                        onClick = {
                                            haptics.perform(OrangeHapticType.Click)
                                            onDismissRequest()
                                            item.onClick()
                                        },
                                    )
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (item.leadingIcon != null) {
                                    item.leadingIcon.invoke()
                                    Spacer(Modifier.width(12.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    val textColor = when {
                                        item.destructive -> colors.destructive
                                        item.selected -> colors.primary
                                        else -> colors.textPrimary
                                    }
                                    BasicText(
                                        text = item.title,
                                        style = OrangeTheme.typography.listTitle.merge(
                                            TextStyle(
                                                color = textColor,
                                                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                        ),
                                    )
                                    if (!item.subtitle.isNullOrEmpty()) {
                                        BasicText(
                                            text = item.subtitle,
                                            style = OrangeTheme.typography.listSummary.merge(
                                                TextStyle(color = colors.textSecondary),
                                            ),
                                        )
                                    }
                                }
                                if (item.selected) {
                                    Canvas(modifier = Modifier.size(18.dp)) {
                                        val check = Path().apply {
                                            moveTo(size.width * 0.18f, size.height * 0.52f)
                                            lineTo(size.width * 0.44f, size.height * 0.78f)
                                            lineTo(size.width * 0.85f, size.height * 0.24f)
                                        }
                                        drawPath(
                                            path = check,
                                            color = colors.primary,
                                            style = Stroke(
                                                width = 2.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round,
                                            ),
                                        )
                                    }
                                }
                            }
                            if (index < items.lastIndex) {
                                OrangeDivider(startIndent = 18.dp, endIndent = 18.dp)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .orangeGlass(
                                level = OrangeGlassLevel.L4,
                                shape = cardShape,
                                cornerRadius = 22.dp,
                                useLiveBackdrop = useLiveBackdrop,
                            )
                            .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = cardShape)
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
                        BasicText(
                            text = cancelText,
                            style = OrangeTheme.typography.button.merge(
                                TextStyle(color = colors.primary, fontWeight = FontWeight.SemiBold),
                            ),
                        )
                    }
                }
            }
        }
    }
}
