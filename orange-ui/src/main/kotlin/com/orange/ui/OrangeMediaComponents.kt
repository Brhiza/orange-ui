package com.orange.ui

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * Compact voice/audio capsule bar with play-pause glyph, linear track, duration, and speed cycle pill.
 */
@Composable
fun OrangeAudioPlayerBar(
    title: String,
    durationLabel: String,
    progress: Float,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier,
    playbackSpeed: String = "1.0x",
    onCycleSpeed: (() -> Unit)? = null,
    onSeek: ((Float) -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val isZh = OrangeTheme.strings.isChineseLocale()
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val cardShape = remember { G2RoundedCornerShape(18.dp) }
    val btnShape = remember { G2RoundedCornerShape(20.dp) }
    val speedShape = remember { G2RoundedCornerShape(10.dp) }
    val playPath = remember { Path() }
    val safeProgress = progress.coerceFiniteIn(0f, 1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .semantics {
                    contentDescription = when {
                        isZh && isPlaying -> "暂停"
                        isZh -> "播放"
                        isPlaying -> "Pause"
                        else -> "Play"
                    }
                }
                .clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    haptics.perform(OrangeHapticType.Click)
                    onTogglePlay()
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .orangeLiquidPress(spec = OrangeLiquidSpec.Button)
                    .clip(btnShape)
                    .background(colors.primary)
                    .orangeHoverFocus(
                        cornerRadius = 20.dp,
                        hoverColor = colors.onPrimary.copy(alpha = 0.14f),
                        focusRingColor = colors.focusRing,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    if (isPlaying) {
                        val barW = size.width * 0.24f
                        drawRect(color = colors.onPrimary, topLeft = Offset(size.width * 0.18f, 0f), size = Size(barW, size.height))
                        drawRect(color = colors.onPrimary, topLeft = Offset(size.width * 0.58f, 0f), size = Size(barW, size.height))
                    } else {
                        playPath.reset()
                        playPath.moveTo(size.width * 0.22f, size.height * 0.12f)
                        playPath.lineTo(size.width * 0.88f, size.height * 0.5f)
                        playPath.lineTo(size.width * 0.22f, size.height * 0.88f)
                        playPath.close()
                        drawPath(path = playPath, color = colors.onPrimary)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = title,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = typography.listTitle.copy(fontSize = 14.sp, color = colors.textPrimary),
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicText(
                    text = durationLabel,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = typography.listSummary.copy(fontSize = 11.sp, color = colors.textSecondary),
                )
            }
            if (onSeek != null) {
                OrangeSlider(
                    value = safeProgress,
                    onValueChange = onSeek,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                OrangeLinearProgressIndicator(progress = safeProgress, height = 5.dp)
            }
        }

        if (onCycleSpeed != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Tick)
                        onCycleSpeed()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(speedShape)
                        .background(colors.buttonGrayFill)
                        .orangeHoverFocus(
                            cornerRadius = 10.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                        )
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    BasicText(
                        text = playbackSpeed,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.buttonGrayText,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * File/attachment row displaying file extension badge, size, optional upload progress, and action button.
 */
@Composable
fun OrangeFileTile(
    fileName: String,
    metaLabel: String,
    modifier: Modifier = Modifier,
    badgeText: String = "FILE",
    progress: Float? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val isZh = OrangeTheme.strings.isChineseLocale()
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val cardShape = remember { G2RoundedCornerShape(16.dp) }
    val badgeShape = remember { G2RoundedCornerShape(11.dp) }
    val actionShape = remember { G2RoundedCornerShape(10.dp) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(badgeShape)
                .background(colors.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = badgeText.take(4),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = typography.listSummary.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                ),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(
                text = fileName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = typography.listTitle.copy(fontSize = 14.sp, color = colors.textPrimary),
            )
            BasicText(
                text = metaLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = typography.listSummary.copy(fontSize = 12.sp, color = colors.textSecondary),
            )
            if (progress != null) {
                OrangeLinearProgressIndicator(progress = progress.coerceFiniteIn(0f, 1f), height = 4.dp)
            }
        }

        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Click)
                        onActionClick()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(actionShape)
                        .background(colors.buttonGrayFill)
                        .orangeHoverFocus(
                            cornerRadius = 10.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    BasicText(
                        text = actionLabel,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = typography.listSummary.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.buttonGrayText,
                        ),
                    )
                }
            }
        }
    }
}
