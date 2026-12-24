package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme

enum class OrangeBannerTone {
    Info,
    Success,
    Warning,
    Error,
}

/**
 * OriginOS 7 提示横幅卡片（对标系统 `VBannerTip`）。
 */
@Composable
fun OrangeBannerTip(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: OrangeBannerTone = OrangeBannerTone.Info,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val resolvedDismissDescription = dismissContentDescription ?: strings.close
    val haptics = rememberOrangeHaptics()
    val shape = remember { G2RoundedCornerShape(16.dp) }
    val actionShape = remember { G2RoundedCornerShape(10.dp) }
    val toneColor = when (tone) {
        OrangeBannerTone.Info -> colors.info
        OrangeBannerTone.Success -> colors.success
        OrangeBannerTone.Warning -> colors.warning
        OrangeBannerTone.Error -> colors.destructive
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .clip(shape)
            .background(colors.bannerSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalOrangeContentColor provides toneColor) {
                leadingIcon()
            }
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
                    style = OrangeTheme.typography.listTitle.merge(
                        TextStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
                    ),
                )
            }
            BasicText(
                text = message,
                style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
            )
        }

        if (!actionText.isNullOrEmpty() && onAction != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(actionShape)
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onAction()
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = actionText,
                    style = OrangeTheme.typography.button.merge(
                        TextStyle(color = colors.actionLink, fontWeight = FontWeight.SemiBold),
                    ),
                )
            }
        }

        if (onDismiss != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .semantics {
                        contentDescription = resolvedDismissDescription
                        role = Role.Button
                    }
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onDismiss()
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                OrangeCloseIcon(
                    color = colors.textTertiary,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}

@Composable
private fun OrangeCloseIcon(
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
