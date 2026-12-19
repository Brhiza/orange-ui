package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass

/**
 * 同窗 L4 液态玻璃全屏加载遮罩，支持提示文案、可选取消按钮与 `Esc`/点击外部退层。
 */
@Composable
fun OrangeLoadingOverlay(
    visible: Boolean,
    message: String = "处理中…",
    modifier: Modifier = Modifier,
    dismissible: Boolean = true,
    useGlass: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    cancelText: String? = null,
    onDismissRequest: () -> Unit = {},
) {
    val colors = OrangeTheme.colors
    val cardShape = remember { G2RoundedCornerShape(24.dp) }

    OrangeOverlayPortal(
        visible = visible,
        onDismissRequest = { if (dismissible) onDismissRequest() },
    ) { transitionState, useLiveBackdrop ->
        val cardSurfaceMod = if (useGlass) {
            Modifier.orangeGlass(
                level = OrangeGlassLevel.L4,
                shape = cardShape,
                cornerRadius = 24.dp,
                useLiveBackdrop = useLiveBackdrop,
                backdropState = backdropState,
            )
        } else {
            Modifier
                .clip(cardShape)
                .background(colors.floatingSurface)
        }

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (dismissible && transitionState.targetState) {
                                    onDismissRequest()
                                }
                            },
                        ),
                )
            }

            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.92f, animationSpec = OrangeMotion.snappySpring()),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.92f, animationSpec = tween(140)),
            ) {
                Box(
                    modifier = Modifier
                        .displayCutoutPadding()
                        .imePadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(min = 180.dp, max = 280.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            )
                            .then(cardSurfaceMod)
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CompositionLocalProvider(LocalOrangeContentColor provides colors.textPrimary) {
                            OrangeCircularProgressIndicator(size = 34.dp, strokeWidth = 3.2.dp)
                            if (message.isNotEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                BasicText(
                                    text = message,
                                    style = TextStyle(
                                        color = colors.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                    ),
                                )
                            }
                            if (!cancelText.isNullOrEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                OrangeButton(
                                    text = cancelText,
                                    style = OrangeButtonStyle.Secondary,
                                    cornerRadius = 16.dp,
                                    onClick = {
                                        if (transitionState.targetState) onDismissRequest()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
