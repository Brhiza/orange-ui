package com.orange.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import kotlinx.coroutines.delay

enum class OrangeSnackbarDuration(val durationMs: Long) {
    Short(2400L),
    Long(4200L),
    Indefinite(-1L),
}

@Immutable
data class OrangeSnackbarData(
    val id: Long,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val duration: OrangeSnackbarDuration = OrangeSnackbarDuration.Short,
    val accentColor: Color? = null,
)

/**
 * OriginOS 7 提示条宿主状态，支持自动定时消失与操作回调。
 */
@Stable
class OrangeSnackbarHostState {
    private var nextId by mutableLongStateOf(0L)
    var currentData by mutableStateOf<OrangeSnackbarData?>(null)
        private set

    fun show(
        message: String,
        actionLabel: String? = null,
        duration: OrangeSnackbarDuration = OrangeSnackbarDuration.Short,
        accentColor: Color? = null,
        onAction: (() -> Unit)? = null,
    ) {
        nextId += 1L
        currentData = OrangeSnackbarData(
            id = nextId,
            message = message,
            actionLabel = actionLabel,
            onAction = onAction,
            duration = duration,
            accentColor = accentColor,
        )
    }

    fun dismiss() {
        currentData = null
    }
}

@Composable
fun rememberOrangeSnackbarHostState(): OrangeSnackbarHostState = remember { OrangeSnackbarHostState() }

/**
 * OriginOS 7 悬浮提示条宿主（`L4` 液态玻璃胶囊 + 弹簧进出场）。
 */
@Composable
fun OrangeSnackbarHost(
    hostState: OrangeSnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val active = hostState.currentData
    LaunchedEffect(active?.id) {
        if (active != null && active.duration.durationMs > 0L) {
            delay(active.duration.durationMs)
            if (hostState.currentData?.id == active.id) {
                hostState.dismiss()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = active,
            transitionSpec = {
                (slideInVertically(OrangeMotion.snappySpring()) { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 2 } + fadeOut())
            },
            label = "orange_snackbar",
        ) { data ->
            if (data != null) {
                OrangeSnackbarPill(
                    data = data,
                    onDismiss = { hostState.dismiss() },
                )
            }
        }
    }
}

@Composable
private fun OrangeSnackbarPill(
    data: OrangeSnackbarData,
    onDismiss: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember { G2RoundedCornerShape(18.dp) }

    Row(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .orangeGlass(
                level = OrangeGlassLevel.L4,
                shape = shape,
                cornerRadius = 18.dp,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (data.accentColor != null) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(data.accentColor),
            )
        }
        BasicText(
            text = data.message,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
            modifier = Modifier.weight(1f),
        )
        if (!data.actionLabel.isNullOrEmpty()) {
            Spacer(Modifier.width(4.dp))
            BasicText(
                text = data.actionLabel,
                style = OrangeTheme.typography.button.merge(
                    TextStyle(
                        color = colors.actionLink,
                        fontWeight = FontWeight.SemiBold,
                    ),
                ),
                modifier = Modifier
                    .clip(G2RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            data.onAction?.invoke()
                            onDismiss()
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

/**
 * 轻量悬浮 Toast 胶囊（对标 `VToast`，自动延时消失）。
 */
@Composable
fun OrangeToast(
    visible: Boolean,
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 2000L,
    backdropState: OrangeGlassBackdropState? = null,
) {
    val colors = OrangeTheme.colors
    val shape = remember { G2RoundedCornerShape(22.dp) }

    LaunchedEffect(visible, message) {
        if (visible) {
            delay(durationMs)
            onDismiss()
        }
    }

    AnimatedVisibility(
        modifier = modifier,
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.94f, animationSpec = OrangeMotion.snappySpring()),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .orangeGlass(
                    level = OrangeGlassLevel.L4,
                    shape = shape,
                    cornerRadius = 22.dp,
                    backdropState = backdropState,
                )
                .padding(horizontal = 20.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = message,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
            )
        }
    }
}
