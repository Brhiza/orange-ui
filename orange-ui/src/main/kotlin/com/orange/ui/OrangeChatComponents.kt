package com.orange.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * Conversational AI or user chat bubble with asymmetric tail corners and metadata row.
 */
@Composable
fun OrangeChatBubble(
    text: String,
    isOutgoing: Boolean,
    modifier: Modifier = Modifier,
    senderLabel: String = "",
    timestamp: String = "",
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val bubbleBg = if (isOutgoing) colors.primary else colors.cardSurface
    val textColor = if (isOutgoing) colors.onPrimary else colors.textPrimary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start,
    ) {
        if (senderLabel.isNotEmpty()) {
            BasicText(
                text = senderLabel,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                style = typography.listSummary.copy(fontSize = 11.sp, color = colors.textSecondary),
            )
        }
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(G2RoundedCornerShape(18.dp))
                .background(bubbleBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicText(
                    text = text,
                    style = typography.body.copy(color = textColor, lineHeight = 20.sp),
                )
                if (timestamp.isNotEmpty()) {
                    BasicText(
                        text = timestamp,
                        modifier = Modifier.align(Alignment.End),
                        style = typography.listSummary.copy(
                            fontSize = 10.sp,
                            color = if (isOutgoing) colors.onPrimary.copy(alpha = 0.78f) else colors.textSecondary,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Three-dot streaming typing indicator inside a compact OriginOS 7 pill.
 */
@Composable
fun OrangeTypingIndicator(
    modifier: Modifier = Modifier,
    label: String = "正在生成回复",
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val transition = rememberInfiniteTransition(label = "orangeTypingDots")
    val dot0 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, delayMillis = 0),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot0",
    )
    val dot1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, delayMillis = 160),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot1",
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, delayMillis = 320),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot2",
    )
    val alphas = listOf(dot0, dot1, dot2)

    Row(
        modifier = modifier
            .clip(G2RoundedCornerShape(16.dp))
            .background(colors.cardSurface)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        alphas.forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer { this.alpha = alpha }
                    .clip(G2RoundedCornerShape(4.dp))
                    .background(colors.primary),
            )
        }
        if (label.isNotEmpty()) {
            Spacer(modifier = Modifier.width(4.dp))
            BasicText(
                text = label,
                style = typography.listSummary.copy(fontSize = 12.sp, color = colors.textSecondary),
            )
        }
    }
}

/**
 * Monospace code block with language badge and stateful clipboard copy pill.
 */
@Composable
fun OrangeCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    language: String = "Kotlin",
    onCopy: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(G2RoundedCornerShape(16.dp))
            .background(colors.inputSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.buttonGrayFill.copy(alpha = 0.65f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = language,
                modifier = Modifier.weight(1f),
                style = typography.listSummary.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                ),
            )
            Box(
                modifier = Modifier
                    .clip(G2RoundedCornerShape(9.dp))
                    .background(if (copied) colors.success.copy(alpha = 0.16f) else colors.cardSurface)
                    .orangeHoverFocus(
                        cornerRadius = 9.dp,
                        hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                        focusRingColor = colors.primary,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Click)
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                        onCopy?.invoke()
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                BasicText(
                    text = if (copied) "已复制" else "复制",
                    style = typography.listSummary.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (copied) colors.success else colors.primary,
                    ),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            BasicText(
                text = code,
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = colors.textPrimary,
                ),
            )
        }
    }
}
