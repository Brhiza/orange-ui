package com.origix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme

enum class OrigixBannerTone {
    Info,
    Success,
    Warning,
    Error,
}

/**
 * OriginOS 7 提示横幅卡片（对标系统 `VBannerTip`）。
 */
@Composable
fun OrigixBannerTip(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: OrigixBannerTone = OrigixBannerTone.Info,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val shape = remember { G2RoundedCornerShape(16.dp) }
    val toneColor = when (tone) {
        OrigixBannerTone.Info -> colors.primary
        OrigixBannerTone.Success -> colors.success
        OrigixBannerTone.Warning -> colors.warning
        OrigixBannerTone.Error -> colors.destructive
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.bannerSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        } else {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(toneColor),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (!title.isNullOrEmpty()) {
                BasicText(
                    text = title,
                    style = OrigixTheme.typography.listTitle.merge(
                        TextStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
                    ),
                )
            }
            BasicText(
                text = message,
                style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
            )
        }

        if (!actionText.isNullOrEmpty() && onAction != null) {
            BasicText(
                text = actionText,
                style = OrigixTheme.typography.button.merge(
                    TextStyle(color = colors.actionLink, fontWeight = FontWeight.SemiBold),
                ),
                modifier = Modifier
                    .clip(G2RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrigixHapticType.Click)
                            onAction()
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        if (onDismiss != null) {
            OrigixCloseIcon(
                color = colors.textTertiary,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrigixHapticType.Click)
                            onDismiss()
                        },
                    )
                    .padding(6.dp),
            )
        }
    }
}

@Composable
private fun OrigixCloseIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.6.dp.toPx()
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width, 0f),
            end = Offset(0f, size.height),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
