package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/** Tone presets for [OrangeResultState]. */
enum class OrangeResultTone {
    Success,
    Warning,
    Destructive,
    Info,
}

/**
 * Slim top announcement/notice pill with optional marquee scrolling and close button.
 */
@Composable
fun OrangeNoticeBar(
    text: String,
    modifier: Modifier = Modifier,
    tagLabel: String = "公告",
    toneColor: Color? = null,
    marquee: Boolean = true,
    onActionClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val accent = toneColor ?: colors.warning

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(G2RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.12f))
            .then(
                if (onActionClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Click)
                        onActionClick()
                    }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (tagLabel.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .clip(G2RoundedCornerShape(7.dp))
                    .background(accent)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                BasicText(
                    text = tagLabel,
                    style = typography.listSummary.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary,
                    ),
                )
            }
        }
        BasicText(
            text = text,
            modifier = Modifier
                .weight(1f)
                .then(if (marquee) Modifier.basicMarquee() else Modifier),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = typography.listSummary.copy(fontSize = 13.sp, color = colors.textPrimary),
        )
        if (onDismiss != null) {
            Box(
                modifier = Modifier
                    .clip(G2RoundedCornerShape(8.dp))
                    .orangeHoverFocus(
                        cornerRadius = 8.dp,
                        hoverColor = accent.copy(alpha = 0.18f),
                        focusRingColor = accent,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Tick)
                        onDismiss()
                    }
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                BasicText(
                    text = "关闭",
                    style = typography.listSummary.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                    ),
                )
            }
        }
    }
}

/**
 * Full-width result confirmation pagelet with geometric status badge, message, and actions.
 */
@Composable
fun OrangeResultState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    tone: OrangeResultTone = OrangeResultTone.Success,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val accent = when (tone) {
        OrangeResultTone.Success -> colors.success
        OrangeResultTone.Warning -> colors.warning
        OrangeResultTone.Destructive -> colors.destructive
        OrangeResultTone.Info -> colors.primary
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(G2RoundedCornerShape(22.dp))
            .background(colors.cardSurface)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(G2RoundedCornerShape(28.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(26.dp)) {
                val stroke = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                when (tone) {
                    OrangeResultTone.Success -> {
                        val path = Path().apply {
                            moveTo(size.width * 0.18f, size.height * 0.52f)
                            lineTo(size.width * 0.42f, size.height * 0.76f)
                            lineTo(size.width * 0.84f, size.height * 0.28f)
                        }
                        drawPath(path = path, color = accent, style = stroke)
                    }
                    OrangeResultTone.Destructive -> {
                        drawLine(
                            color = accent,
                            start = Offset(size.width * 0.24f, size.height * 0.24f),
                            end = Offset(size.width * 0.76f, size.height * 0.76f),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = accent,
                            start = Offset(size.width * 0.76f, size.height * 0.24f),
                            end = Offset(size.width * 0.24f, size.height * 0.76f),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round,
                        )
                    }
                    OrangeResultTone.Warning, OrangeResultTone.Info -> {
                        drawLine(
                            color = accent,
                            start = Offset(size.width * 0.5f, size.height * 0.22f),
                            end = Offset(size.width * 0.5f, size.height * 0.58f),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = accent,
                            radius = 1.8.dp.toPx(),
                            center = Offset(size.width * 0.5f, size.height * 0.78f),
                        )
                    }
                }
            }
        }

        BasicText(
            text = title,
            style = typography.dialogTitle.copy(
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            ),
        )
        BasicText(
            text = description,
            style = typography.listSummary.copy(
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            ),
        )

        if (primaryActionLabel != null && onPrimaryAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    OrangeButton(
                        text = secondaryActionLabel,
                        onClick = onSecondaryAction,
                        modifier = Modifier.weight(1f),
                        style = OrangeButtonStyle.Secondary,
                    )
                }
                OrangeButton(
                    text = primaryActionLabel,
                    onClick = onPrimaryAction,
                    modifier = Modifier.weight(1f),
                    style = OrangeButtonStyle.Primary,
                )
            }
        }
    }
}
