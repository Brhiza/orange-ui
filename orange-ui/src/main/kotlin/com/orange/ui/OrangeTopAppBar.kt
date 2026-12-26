package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.LocalOrangeSuppressStatusBarsPadding
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.OrangeTopAppBarScrollBehavior
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeProgressiveGlass
import kotlin.math.abs
import kotlin.math.roundToInt

internal fun resolveTopAppBarHorizontalPadding(
    effectiveCompact: Boolean,
    hasNavigationIcon: Boolean,
): Pair<Dp, Dp> {
    val startPad = if (effectiveCompact && hasNavigationIcon) 10.dp else OrangeSpacing.CardHorizontalMargin
    return startPad to OrangeSpacing.CardHorizontalMargin
}

/**
 * OriginOS 7 顶栏（对标 `VToolbar`：`64.dp` 标准高度、大标题 `28.sp` 折叠过渡至 `18.sp`、滚动时渐显 L1 液态玻璃）。
 */
@Composable
fun OrangeTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    collapseFraction: Float = 1f,
    largeTitle: Boolean = false,
    scrollBehavior: OrangeTopAppBarScrollBehavior? = null,
    glassOnScroll: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    compact: Boolean = false,
    containerColor: Color = Color.Transparent,
    showBottomDivider: Boolean = false,
    applyStatusBarsPadding: Boolean = true,
    navigationIcon: (@Composable () -> Unit)? = null,
    titleContent: (@Composable RowScope.() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val windowInfo = OrangeTheme.windowInfo
    val suppressStatusBars = LocalOrangeSuppressStatusBarsPadding.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val baseLargeHeight = if (subtitle.isNullOrEmpty()) 52.dp else 68.dp
    // Scale expanded title band with fontScale so large Dynamic Type never clips vertically.
    val fontScaleFactor = density.fontScale.coerceAtLeast(1f)
    val maxLargeHeight = baseLargeHeight * fontScaleFactor
    val maxLargeHeightPx = with(density) { maxLargeHeight.toPx().coerceAtLeast(1f) }
    val effectiveCompact = compact || windowInfo.adaptiveSpec.useCompactTopBar
    val hasLargeTitle = largeTitle && titleContent == null && !windowInfo.adaptiveSpec.useCompactTopBar

    LaunchedEffect(scrollBehavior, hasLargeTitle, maxLargeHeightPx) {
        if (scrollBehavior == null) return@LaunchedEffect
        val targetLimitPx = if (hasLargeTitle) -maxLargeHeightPx else 0f
        if (abs(scrollBehavior.state.heightOffsetLimit - targetLimitPx) > 0.5f) {
            scrollBehavior.state.heightOffsetLimit = targetLimitPx
        }
        scrollBehavior.state.heightOffset = scrollBehavior.state.heightOffset.coerceIn(targetLimitPx, 0f)
    }

    val fractionProvider: () -> Float = remember(scrollBehavior, collapseFraction) {
        { (scrollBehavior?.state?.collapsedFraction ?: collapseFraction).coerceIn(0f, 1f) }
    }
    val glassProgress by remember(scrollBehavior, largeTitle, glassOnScroll, collapseFraction) {
        derivedStateOf {
            if (!glassOnScroll) {
                0f
            } else if (scrollBehavior != null) {
                scrollBehavior.state.overlappedFraction.coerceIn(0f, 1f)
            } else if (largeTitle) {
                collapseFraction.coerceIn(0f, 1f)
            } else {
                0f
            }
        }
    }
    val inlineHeadingActive by remember(hasLargeTitle, fractionProvider) {
        derivedStateOf { !hasLargeTitle || fractionProvider() >= 0.5f }
    }
    val largeTitleVisible by remember(hasLargeTitle, fractionProvider) {
        derivedStateOf { hasLargeTitle && fractionProvider() < 1f }
    }
    val showInlineSubtitle by remember(hasLargeTitle, subtitle, fractionProvider) {
        derivedStateOf { !subtitle.isNullOrEmpty() && (!hasLargeTitle || fractionProvider() > 0.72f) }
    }
    val showDivider by remember(showBottomDivider, glassOnScroll) {
        derivedStateOf { showBottomDivider || (glassOnScroll && glassProgress > 0.04f) }
    }

    val glassTier = OrangeTheme.texturedTier
    val barHeight = if (effectiveCompact) OrangeSpacing.ToolbarCompactHeight else OrangeSpacing.ToolbarHeight
    val (startPad, endPad) = resolveTopAppBarHorizontalPadding(
        effectiveCompact = effectiveCompact,
        hasNavigationIcon = navigationIcon != null,
    )
    val bgMod = if (containerColor != Color.Transparent) {
        Modifier.background(containerColor)
    } else {
        Modifier.drawBehind {
            val p = glassProgress
            if (p > 0.01f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to colors.pageBackground.copy(alpha = 0.94f * p),
                        0.76f to colors.pageBackground.copy(alpha = 0.84f * p),
                        1f to colors.pageBackground.copy(alpha = 0.36f * p),
                    ),
                )
            }
        }
    }
    val cutoutHorizontal = WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
    val statusBars = WindowInsets.statusBars
    val includeStatusBars = applyStatusBarsPadding && !suppressStatusBars
    val topBarInsets = remember(cutoutHorizontal, statusBars, includeStatusBars) {
        if (includeStatusBars) cutoutHorizontal.union(statusBars) else cutoutHorizontal
    }

    val glassMod = if (containerColor.alpha < 1f && glassOnScroll) {
        Modifier.orangeProgressiveGlass(
            progress = glassProgress,
            level = OrangeGlassLevel.L1,
            shape = RectangleShape,
            cornerRadius = 0.dp,
            backdropState = backdropState,
            tier = if (glassTier == OrangeTexturedTier.OFF) glassTier else OrangeTexturedTier.SOFT,
        )
    } else {
        Modifier
    }

    val largeFontPx = typography.largeTitle.fontSize.value.coerceAtLeast(1f)
    val collapsedFontPx = typography.toolbarTitle.fontSize.value.coerceAtLeast(1f)
    val minTitleScale = (collapsedFontPx / largeFontPx).coerceIn(0.4f, 1f)
    val largePivotX = if (isRtl) 1f else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(glassMod)
            .then(bgMod),
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides colors.textToolbar) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(topBarInsets)
                    .padding(start = startPad, end = endPad),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = barHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (navigationIcon != null) {
                        navigationIcon()
                        Spacer(Modifier.width(if (effectiveCompact) 8.dp else 10.dp))
                    }
                    if (titleContent != null) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            content = titleContent,
                        )
                    } else {
                        Column(modifier = Modifier.weight(1f)) {
                            if (title.isNotEmpty()) {
                                val titleStyle = if (effectiveCompact) {
                                    typography.toolbarTitleCompact
                                } else {
                                    typography.toolbarTitle
                                }
                                OrangeText(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.textToolbar,
                                    style = titleStyle,
                                    modifier = Modifier
                                        .graphicsLayer {
                                            val f = fractionProvider()
                                            alpha = if (hasLargeTitle) ((f - 0.12f) / 0.26f).coerceIn(0f, 1f) else 1f
                                        }
                                        .then(
                                            if (inlineHeadingActive) {
                                                Modifier.semantics { heading() }
                                            } else {
                                                Modifier.clearAndSetSemantics {}
                                            },
                                        ),
                                )
                                if (showInlineSubtitle && !subtitle.isNullOrEmpty()) {
                                    OrangeText(
                                        text = subtitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = colors.textSecondary,
                                        style = typography.subtitle,
                                        modifier = Modifier.graphicsLayer {
                                            val f = fractionProvider()
                                            alpha = if (hasLargeTitle) ((f - 0.72f) / 0.28f).coerceIn(0f, 1f) else 1f
                                        },
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (effectiveCompact) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }

                if (largeTitleVisible) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .layout { measurable, constraints ->
                                val f = fractionProvider()
                                val targetH = (maxLargeHeightPx * (1f - f)).roundToInt().coerceAtLeast(0)
                                val placeable = measurable.measure(
                                    constraints.copy(minHeight = 0, maxHeight = targetH),
                                )
                                layout(placeable.width, targetH) {
                                    placeable.placeRelative(0, 0)
                                }
                            }
                            .clipToBounds()
                            .padding(horizontal = 6.dp)
                            .graphicsLayer {
                                val f = fractionProvider()
                                val inlineAlpha = ((f - 0.12f) / 0.26f).coerceIn(0f, 1f)
                                val s = lerp(1f, minTitleScale, f)
                                scaleX = s
                                scaleY = s
                                transformOrigin = TransformOrigin(largePivotX, 0f)
                                alpha = 1f - inlineAlpha
                            }
                            .then(
                                if (!inlineHeadingActive) {
                                    Modifier.semantics { heading() }
                                } else {
                                    Modifier.clearAndSetSemantics {}
                                },
                            ),
                        verticalArrangement = Arrangement.Top,
                    ) {
                        OrangeText(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textToolbar,
                            style = typography.largeTitle,
                        )
                        if (!subtitle.isNullOrEmpty()) {
                            OrangeText(
                                text = subtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.textSecondary,
                                style = typography.subtitle,
                            )
                        }
                    }
                }
            }
        }
        if (showDivider) {
            val lineAlpha = if (showBottomDivider) {
                colors.divider.alpha
            } else {
                (colors.divider.alpha * 0.45f) * glassProgress
            }
            OrangeDivider(
                thickness = OrangeSpacing.HairlineDivider,
                color = colors.divider.copy(alpha = lineAlpha),
            )
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

/** Retains the original positional call and JVM signature. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    collapseFraction: Float = 1f,
    largeTitle: Boolean = false,
    scrollBehavior: OrangeTopAppBarScrollBehavior? = null,
    glassOnScroll: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    legacyActions: @Composable RowScope.() -> Unit = {},
) = OrangeTopAppBar(
    title = title,
    modifier = modifier,
    subtitle = subtitle,
    collapseFraction = collapseFraction,
    largeTitle = largeTitle,
    scrollBehavior = scrollBehavior,
    glassOnScroll = glassOnScroll,
    backdropState = backdropState,
    navigationIcon = navigationIcon,
    actions = legacyActions,
    compact = false,
)

/**
 * 顶栏右侧轻量文字操作胶囊（固定 `32.dp` 高、`CircleShape`、`cardSurface` + `0.5.dp hairline`），
 * 避免各业务页手搓不同高度/描边的顶栏操作按钮。
 */
@Composable
fun OrangeTopActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    containerColor: Color = OrangeTheme.colors.cardSurface,
    contentColor: Color = OrangeTheme.colors.textPrimary,
    borderColor: Color = OrangeTheme.colors.hairline,
) {
    val haptics = rememberOrangeHaptics()
    Row(
        modifier = modifier
            .orangeMinTouchTarget()
            .orangeHoverFocus(cornerRadius = 16.dp, enabled = enabled)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            )
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
            .height(32.dp)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Toolbar)
            .clip(CircleShape)
            .background(containerColor)
            .border(0.5.dp, borderColor, CircleShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalOrangeContentColor provides OrangeTheme.colors.textSecondary) {
                leadingIcon()
            }
        }
        OrangeText(
            text = label,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = OrangeTheme.typography.caption.copy(fontWeight = FontWeight.Medium),
        )
    }
}
