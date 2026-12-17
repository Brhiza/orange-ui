package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass

/**
 * OriginOS 7 悬浮状态胶囊（画布缩放比例、参数读数等轻量 HUD 指示器）。
 */
@Composable
fun OrangeHudPill(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    useGlass: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    height: Dp = 26.dp,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val bgColor = containerColor ?: colors.toastSurface.copy(alpha = 0.92f)
    val fgColor = contentColor ?: colors.textPrimary
    val edgeColor = borderColor ?: colors.divider
    val surfaceMod = if (useGlass) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L2, shape = CircleShape, cornerRadius = height / 2f)
    } else {
        Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(0.5.dp, edgeColor, CircleShape)
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                haptics.perform(OrangeHapticType.Click)
                onClick()
            },
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .then(surfaceMod)
            .then(clickMod)
            .height(height)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        leadingContent?.invoke()
        OrangeText(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            overflow = TextOverflow.Ellipsis,
            color = fgColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
        trailingContent?.invoke()
    }
}

/**
 * OriginOS 7 悬浮加载胶囊（带环形加载指示与可选取消动作）。
 */
@Composable
fun OrangeLoadingPill(
    text: String,
    modifier: Modifier = Modifier,
    useGlass: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    indicatorColor: Color? = null,
    onCancel: (() -> Unit)? = null,
    cancelText: String = "取消",
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val bgColor = containerColor ?: colors.toastSurface.copy(alpha = 0.92f)
    val fgColor = contentColor ?: colors.textPrimary
    val edgeColor = borderColor ?: colors.divider
    val spinnerColor = indicatorColor ?: colors.primary
    val surfaceMod = if (useGlass) {
        Modifier.orangeGlass(level = OrangeGlassLevel.L3, shape = CircleShape, cornerRadius = 20.dp)
    } else {
        Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(0.5.dp, edgeColor, CircleShape)
    }

    Row(
        modifier = modifier
            .then(surfaceMod)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OrangeCircularProgressIndicator(
            size = 16.dp,
            strokeWidth = 2.dp,
            color = spinnerColor,
            trackColor = spinnerColor.copy(alpha = 0.22f),
        )
        OrangeText(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            overflow = TextOverflow.Ellipsis,
            color = fgColor,
            fontSize = 12.sp,
            maxLines = 1,
            fontWeight = FontWeight.Medium,
        )
        if (onCancel != null) {
            OrangeText(
                text = cancelText,
                color = colors.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onCancel()
                        },
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}
