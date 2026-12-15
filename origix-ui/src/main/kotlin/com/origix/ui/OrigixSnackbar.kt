package com.origix.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixMotion
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass
import kotlinx.coroutines.delay

enum class OrigixSnackbarDuration(val durationMs: Long) {
    Short(2400L),
    Long(4200L),
    Indefinite(-1L),
}

@Immutable
data class OrigixSnackbarData(
    val id: Long,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val duration: OrigixSnackbarDuration = OrigixSnackbarDuration.Short,
    val accentColor: Color? = null,
)

/**
 * OriginOS 7 提示条宿主状态，支持自动定时消失与操作回调。
 */
@Stable
class OrigixSnackbarHostState {
    private var nextId by mutableLongStateOf(0L)
    var currentData by mutableStateOf<OrigixSnackbarData?>(null)
        private set

    fun show(
        message: String,
        actionLabel: String? = null,
        duration: OrigixSnackbarDuration = OrigixSnackbarDuration.Short,
        accentColor: Color? = null,
        onAction: (() -> Unit)? = null,
    ) {
        nextId += 1L
        currentData = OrigixSnackbarData(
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
fun rememberOrigixSnackbarHostState(): OrigixSnackbarHostState = remember { OrigixSnackbarHostState() }

/**
 * OriginOS 7 悬浮提示条宿主（`L4` 液态玻璃胶囊 + 弹簧进出场）。
 */
@Composable
fun OrigixSnackbarHost(
    hostState: OrigixSnackbarHostState,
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
                (slideInVertically(OrigixMotion.snappySpring()) { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 2 } + fadeOut())
            },
            label = "origix_snackbar",
        ) { data ->
            if (data != null) {
                OrigixSnackbarPill(
                    data = data,
                    onDismiss = { hostState.dismiss() },
                )
            }
        }
    }
}

@Composable
private fun OrigixSnackbarPill(
    data: OrigixSnackbarData,
    onDismiss: () -> Unit,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val shape = remember { G2RoundedCornerShape(18.dp) }

    Row(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .origixGlass(
                level = OrigixGlassLevel.L4,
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
            style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
            modifier = Modifier.weight(1f),
        )
        if (!data.actionLabel.isNullOrEmpty()) {
            Spacer(Modifier.width(4.dp))
            BasicText(
                text = data.actionLabel,
                style = OrigixTheme.typography.button.merge(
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
                            haptics.perform(OrigixHapticType.Click)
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
fun OrigixToast(
    visible: Boolean,
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 2000L,
    backdropState: OrigixGlassBackdropState? = null,
) {
    val colors = OrigixTheme.colors
    val shape = remember { G2RoundedCornerShape(22.dp) }

    LaunchedEffect(visible, message) {
        if (visible) {
            delay(durationMs)
            onDismiss()
        }
    }

    if (visible) {
        Box(
            modifier = modifier
                .origixGlass(
                    level = OrigixGlassLevel.L4,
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
                style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
            )
        }
    }
}
