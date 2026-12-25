package com.orange.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeEdgeFade
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import kotlinx.coroutines.delay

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
    val bubbleShape = remember(isOutgoing) {
        if (isOutgoing) {
            G2RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 6.dp, bottomStart = 18.dp)
        } else {
            G2RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp)
        }
    }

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
                .clip(bubbleShape)
                .background(bubbleBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SelectionContainer {
                    BasicText(
                        text = text,
                        style = typography.body.copy(color = textColor, lineHeight = 20.sp),
                    )
                }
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
    label: String = OrangeTheme.strings.generatingReply,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val pillShape = remember { G2RoundedCornerShape(16.dp) }
    val dotShape = remember { G2RoundedCornerShape(4.dp) }
    val transition = rememberInfiniteTransition(label = "orangeTypingDots")
    val dot0 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0),
        ),
        label = "dot0",
    )
    val dot1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(160),
        ),
        label = "dot1",
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(320),
        ),
        label = "dot2",
    )
    val alphas = listOf(dot0, dot1, dot2)

    Row(
        modifier = modifier
            .semantics { liveRegion = LiveRegionMode.Polite }
            .clip(pillShape)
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
                    .clip(dotShape)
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
 * Monospace code block with language badge, selectable code text, and auto-resetting clipboard copy pill.
 */
@Composable
fun OrangeCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    language: String = "Kotlin",
    onCopy: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val containerShape = remember { G2RoundedCornerShape(16.dp) }
    val copyShape = remember { G2RoundedCornerShape(9.dp) }
    val codeScrollState = rememberScrollState()
    var copied by remember(code) { mutableStateOf(false) }

    LaunchedEffect(copied, code) {
        if (copied) {
            delay(2000L)
            copied = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.inputSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.textPrimary.copy(alpha = 0.06f))
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = language,
                modifier = Modifier.weight(1f),
                style = typography.listSummary.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary.copy(alpha = 0.80f),
                ),
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = if (copied) strings.copied else strings.copy
                    }
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Click)
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                        onCopy?.invoke()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(copyShape)
                        .background(if (copied) colors.success.copy(alpha = 0.16f) else colors.cardSurface)
                        .orangeHoverFocus(
                            cornerRadius = 9.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    BasicText(
                        text = if (copied) strings.copied else strings.copy,
                        style = typography.listSummary.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (copied) colors.success else colors.primary,
                        ),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .orangeEdgeFade(
                    fadeStart = codeScrollState.canScrollBackward,
                    fadeEnd = codeScrollState.canScrollForward,
                    fadeWidth = 20.dp,
                )
                .horizontalScroll(codeScrollState)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            SelectionContainer {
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
}
