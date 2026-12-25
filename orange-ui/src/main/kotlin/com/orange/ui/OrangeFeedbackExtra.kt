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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeEdgeFade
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

private fun contrastRatio(a: Color, b: Color): Float {
    val l1 = maxOf(a.luminance(), b.luminance())
    val l2 = minOf(a.luminance(), b.luminance())
    return (l1 + 0.05f) / (l2 + 0.05f)
}

internal fun resolveReadableTextColor(background: Color, preferred: Color, fallback: Color): Color {
    if (contrastRatio(preferred, background) >= 4.5f) return preferred
    val whiteContrast = contrastRatio(Color.White, background)
    val darkContrast = contrastRatio(Color(0xFF1A1200), background)
    val fallbackContrast = contrastRatio(fallback, background)
    return when {
        fallbackContrast >= whiteContrast && fallbackContrast >= darkContrast -> fallback
        darkContrast >= whiteContrast -> Color(0xFF1A1200)
        else -> Color.White
    }
}

/**
 * Slim top announcement/notice pill with optional marquee scrolling and close button.
 */
@Composable
fun OrangeNoticeBar(
    text: String,
    modifier: Modifier = Modifier,
    tagLabel: String = OrangeTheme.strings.notice,
    toneColor: Color? = null,
    marquee: Boolean = true,
    onActionClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val resolvedDismissDescription = dismissContentDescription ?: strings.closeNotice
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val accent = toneColor ?: colors.warning
    val containerShape = remember { G2RoundedCornerShape(14.dp) }
    val tagShape = remember { G2RoundedCornerShape(7.dp) }
    val dismissShape = remember { G2RoundedCornerShape(8.dp) }
    val tagContentColor = remember(toneColor, accent, colors.onWarning) {
        if (toneColor == null) {
            colors.onWarning
        } else {
            val l = accent.luminance()
            val dark = Color(0xFF1A1200)
            val whiteContrast = 1.05f / (l + 0.05f)
            val darkContrast = (l + 0.05f) / (dark.luminance() + 0.05f)
            if (darkContrast >= whiteContrast) dark else Color.White
        }
    }
    val dismissTextColor = remember(accent, colors.pageBackground, colors.textPrimary) {
        val compositedBg = lerp(colors.pageBackground, accent, 0.12f)
        resolveReadableTextColor(
            background = compositedBg,
            preferred = accent,
            fallback = colors.textPrimary,
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .clip(containerShape)
            .background(accent.copy(alpha = 0.12f))
            .then(
                if (onActionClick != null) {
                    Modifier.clickable(
                        role = Role.Button,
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (tagLabel.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .clip(tagShape)
                    .background(accent)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                BasicText(
                    text = tagLabel,
                    maxLines = 1,
                    softWrap = false,
                    style = typography.listSummary.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tagContentColor,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .orangeEdgeFade(fadeStart = false, fadeEnd = marquee, fadeWidth = 30.dp),
        ) {
            BasicText(
                text = text,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .then(
                        if (marquee) {
                            Modifier.basicMarquee(initialDelayMillis = 3000, velocity = 28.dp)
                        } else {
                            Modifier
                        },
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = typography.listSummary.copy(fontSize = 13.sp, color = colors.textPrimary),
            )
        }
        if (onDismiss != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(dismissShape)
                    .orangeHoverFocus(
                        cornerRadius = 8.dp,
                        hoverColor = accent.copy(alpha = 0.18f),
                        focusRingColor = accent,
                    )
                    .clearAndSetSemantics {
                        contentDescription = resolvedDismissDescription
                        role = Role.Button
                    }
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Tick)
                        onDismiss()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = strings.close,
                    maxLines = 1,
                    softWrap = false,
                    style = typography.listSummary.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = dismissTextColor,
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
    val cardShape = remember { G2RoundedCornerShape(22.dp) }
    val checkPath = remember { Path() }
    val accent = when (tone) {
        OrangeResultTone.Success -> colors.success
        OrangeResultTone.Warning -> colors.warning
        OrangeResultTone.Destructive -> colors.destructive
        OrangeResultTone.Info -> colors.info
    }
    val hasPrimary = !primaryActionLabel.isNullOrEmpty() && onPrimaryAction != null
    val hasSecondary = !secondaryActionLabel.isNullOrEmpty() && onSecondaryAction != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(26.dp)) {
                val stroke = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                when (tone) {
                    OrangeResultTone.Success -> {
                        checkPath.reset()
                        checkPath.moveTo(size.width * 0.18f, size.height * 0.52f)
                        checkPath.lineTo(size.width * 0.42f, size.height * 0.76f)
                        checkPath.lineTo(size.width * 0.84f, size.height * 0.28f)
                        drawPath(path = checkPath, color = accent, style = stroke)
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
                    OrangeResultTone.Warning -> {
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
                    OrangeResultTone.Info -> {
                        drawCircle(
                            color = accent,
                            radius = 1.8.dp.toPx(),
                            center = Offset(size.width * 0.5f, size.height * 0.25f),
                        )
                        drawLine(
                            color = accent,
                            start = Offset(size.width * 0.5f, size.height * 0.44f),
                            end = Offset(size.width * 0.5f, size.height * 0.78f),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }

        BasicText(
            text = title,
            modifier = Modifier.semantics { heading() },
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

        if (hasPrimary || hasSecondary) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (hasSecondary) {
                    OrangeButton(
                        text = secondaryActionLabel,
                        onClick = onSecondaryAction,
                        modifier = Modifier.weight(1f),
                        style = OrangeButtonStyle.Secondary,
                    )
                }
                if (hasPrimary) {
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
}
