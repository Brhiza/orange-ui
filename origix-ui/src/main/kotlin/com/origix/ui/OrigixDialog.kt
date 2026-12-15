package com.origix.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass

/**
 * OriginOS 7 对话框（G2 `30.dp` 圆角、`L4` 液态玻璃质感、折叠屏 `_4_fold` 限宽与间距自适应）。
 * 在 `OrigixScaffold` / `OrigixAdaptiveScaffold` 内自动使用同窗宿主以呈现真实实时 AGSL 折射。
 */
@Composable
fun OrigixDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = onDismissRequest,
    destructiveConfirm: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrigixOverlayHost.current
    if (overlayHost == null) {
        if (!visible) return
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            OrigixDialogCard(
                title = title,
                confirmText = confirmText,
                onConfirm = onConfirm,
                dismissText = dismissText,
                onDismiss = onDismiss,
                destructiveConfirm = destructiveConfirm,
                useLiveBackdrop = false,
                content = content,
            )
        }
        return
    }

    val overlayId = remember { Any() }
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val shouldRender = transitionState.currentState || transitionState.targetState

    val overlayContent: @Composable () -> Unit = {
        val colors = OrigixTheme.colors
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentAlignment = Alignment.Center,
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
                            onClick = onDismissRequest,
                        ),
                )
            }
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(200)) + scaleIn(
                    initialScale = 0.90f,
                    animationSpec = OrigixMotion.snappySpring(),
                ),
                exit = fadeOut(tween(140)) + scaleOut(
                    targetScale = 0.94f,
                    animationSpec = tween(140),
                ),
            ) {
                Box(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                ) {
                    OrigixDialogCard(
                        title = title,
                        confirmText = confirmText,
                        onConfirm = onConfirm,
                        dismissText = dismissText,
                        onDismiss = onDismiss,
                        destructiveConfirm = destructiveConfirm,
                        useLiveBackdrop = true,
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

@Composable
private fun OrigixDialogCard(
    title: String?,
    confirmText: String?,
    onConfirm: (() -> Unit)?,
    dismissText: String?,
    onDismiss: (() -> Unit)?,
    destructiveConfirm: Boolean,
    useLiveBackdrop: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo
    val shape = remember { G2RoundedCornerShape(OrigixSpacing.DialogCornerRadius) }
    val outerMargin = if (windowInfo.isFoldInner) OrigixSpacing.DialogMarginFold else OrigixSpacing.DialogMarginPhone

    Column(
        modifier = Modifier
            .padding(horizontal = outerMargin)
            .widthIn(max = OrigixSpacing.DialogMaxWidthFold)
            .fillMaxWidth()
            .origixGlass(
                level = OrigixGlassLevel.L4,
                shape = shape,
                cornerRadius = OrigixSpacing.DialogCornerRadius,
                useLiveBackdrop = useLiveBackdrop,
            )
            .padding(24.dp),
    ) {
        if (!title.isNullOrEmpty()) {
            BasicText(
                text = title,
                style = OrigixTheme.typography.dialogTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            Spacer(Modifier.height(12.dp))
        }

        content()

        if (confirmText != null || dismissText != null) {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (dismissText != null && onDismiss != null) {
                    OrigixButton(
                        text = dismissText,
                        onClick = onDismiss,
                        style = OrigixButtonStyle.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (confirmText != null && onConfirm != null) {
                    OrigixButton(
                        text = confirmText,
                        onClick = onConfirm,
                        style = if (destructiveConfirm) OrigixButtonStyle.Destructive else OrigixButtonStyle.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
