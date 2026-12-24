package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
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
    backdropState: OrangeGlassBackdropState? = null,
    enabled: Boolean = true,
    announceChanges: Boolean = false,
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
    val fgColor = contentColor ?: if (enabled) colors.textPrimary else colors.textDisabled
    val edgeColor = borderColor ?: colors.divider
    val isInteractive = onClick != null && enabled
    val surfaceMod = if (useGlass) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L2,
            shape = CircleShape,
            cornerRadius = height / 2f,
            backdropState = backdropState,
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(0.5.dp, edgeColor, CircleShape)
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Button,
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

    val pillModifier = Modifier
        .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
        .then(if (isInteractive) Modifier.orangeLiquidPress() else Modifier)
        .then(surfaceMod)
        .then(
            if (announceChanges) {
                Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            } else {
                Modifier
            },
        )
        .defaultMinSize(minHeight = height)
        .padding(horizontal = 9.dp, vertical = 4.dp)

    if (onClick != null) {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .then(clickMod),
            contentAlignment = Alignment.Center,
        ) {
            OrangeAdaptiveLabelRow(
                modifier = pillModifier,
                horizontalSpacing = 5.dp,
            ) {
                CompositionLocalProvider(LocalOrangeContentColor provides fgColor) {
                    if (leadingContent != null) {
                        Box(contentAlignment = Alignment.Center) {
                            leadingContent()
                        }
                    }
                    OrangeText(
                        text = text,
                        modifier = Modifier.layoutId(ORANGE_FLEX_LABEL_ID),
                        overflow = TextOverflow.Ellipsis,
                        color = fgColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (trailingContent != null) {
                        Box(contentAlignment = Alignment.Center) {
                            trailingContent()
                        }
                    }
                }
            }
        }
    } else {
        OrangeAdaptiveLabelRow(
            modifier = modifier.then(pillModifier),
            horizontalSpacing = 5.dp,
        ) {
            CompositionLocalProvider(LocalOrangeContentColor provides fgColor) {
                if (leadingContent != null) {
                    Box(contentAlignment = Alignment.Center) {
                        leadingContent()
                    }
                }
                OrangeText(
                    text = text,
                    modifier = Modifier.layoutId(ORANGE_FLEX_LABEL_ID),
                    overflow = TextOverflow.Ellipsis,
                    color = fgColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                )
                if (trailingContent != null) {
                    Box(contentAlignment = Alignment.Center) {
                        trailingContent()
                    }
                }
            }
        }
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
    backdropState: OrangeGlassBackdropState? = null,
    height: Dp = 36.dp,
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    indicatorColor: Color? = null,
    onCancel: (() -> Unit)? = null,
    cancelText: String? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val resolvedCancelText = cancelText ?: strings.cancel
    val haptics = rememberOrangeHaptics()
    val bgColor = containerColor ?: colors.toastSurface.copy(alpha = 0.92f)
    val fgColor = contentColor ?: if (enabled) colors.textPrimary else colors.textDisabled
    val edgeColor = borderColor ?: colors.divider
    val spinnerColor = indicatorColor ?: colors.primary
    val surfaceMod = if (useGlass) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L3,
            shape = CircleShape,
            cornerRadius = height / 2f,
            backdropState = backdropState,
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(0.5.dp, edgeColor, CircleShape)
    }

    OrangeAdaptiveLabelRow(
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
            .then(surfaceMod)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .defaultMinSize(minHeight = height)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalSpacing = 8.dp,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides fgColor) {
            OrangeCircularProgressIndicator(
                size = 16.dp,
                strokeWidth = 2.dp,
                color = spinnerColor,
                trackColor = spinnerColor.copy(alpha = 0.22f),
            )
            OrangeText(
                text = text,
                modifier = Modifier.layoutId(ORANGE_FLEX_LABEL_ID),
                overflow = TextOverflow.Ellipsis,
                color = fgColor,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false,
                fontWeight = FontWeight.Medium,
            )
            if (onCancel != null) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrangeHapticType.Click)
                                onCancel()
                            },
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OrangeText(
                        text = resolvedCancelText,
                        color = if (enabled) colors.primary else colors.textDisabled,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Immutable
data class OrangeHudSegmentedOption<T>(
    val value: T,
    val label: String,
    val icon: (@Composable (Color) -> Unit)? = null,
)

/**
 * OriginOS 7 悬浮分段切换胶囊（如画布「分屏 | 并排」对比切换），统一 L2 液态玻璃质感、按压与触感反馈。
 */
@Composable
fun <T> OrangeHudSegmentedPill(
    options: List<OrangeHudSegmentedOption<T>>,
    selectedValue: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    useGlass: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    height: Dp = 28.dp,
    activeContainerColor: Color? = null,
    activeContentColor: Color? = null,
) {
    if (options.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val selBg = activeContainerColor ?: colors.primary
    val selFg = activeContentColor ?: colors.onPrimary
    val surfaceMod = if (useGlass) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L2,
            shape = CircleShape,
            cornerRadius = height / 2f,
            backdropState = backdropState,
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(colors.toastSurface.copy(alpha = 0.92f))
            .border(0.5.dp, colors.divider, CircleShape)
    }

    Row(
        modifier = modifier
            .height(height)
            .then(surfaceMod)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { option ->
            val selected = selectedValue == option.value
            val fg = if (selected) selFg else colors.textPrimary
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .defaultMinSize(minWidth = 48.dp)
                    .orangeLiquidPress()
                    .clip(CircleShape)
                    .background(if (selected) selBg else Color.Transparent)
                    .clickable(
                        role = Role.Tab,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.SegmentTick)
                            onSelect(option.value)
                        },
                    )
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                CompositionLocalProvider(LocalOrangeContentColor provides fg) {
                    option.icon?.invoke(fg)
                    OrangeText(
                        text = option.label,
                        color = fg,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
