package com.orange.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.LocalOrangeSuppressStatusBarsPadding
import com.orange.core.motion.OrangeTopAppBarScrollBehavior
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeProgressiveGlass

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
    val windowInfo = OrangeTheme.windowInfo
    val suppressStatusBars = LocalOrangeSuppressStatusBarsPadding.current
    val density = LocalDensity.current
    val maxLargeHeight = if (subtitle.isNullOrEmpty()) 52.dp else 68.dp
    val effectiveCompact = compact || windowInfo.adaptiveSpec.useCompactTopBar
    val hasLargeTitle = largeTitle && titleContent == null && !windowInfo.adaptiveSpec.useCompactTopBar

    if (scrollBehavior != null && hasLargeTitle) {
        val targetLimitPx = -with(density) { maxLargeHeight.toPx().coerceAtLeast(1f) }
        SideEffect {
            if (scrollBehavior.state.heightOffsetLimit != targetLimitPx) {
                scrollBehavior.state.heightOffsetLimit = targetLimitPx
                scrollBehavior.state.heightOffset = scrollBehavior.state.heightOffset.coerceIn(targetLimitPx, 0f)
            }
        }
    }

    val f = (scrollBehavior?.state?.collapsedFraction ?: collapseFraction).coerceIn(0f, 1f)
    val overlap = if (scrollBehavior != null) {
        scrollBehavior.state.overlappedFraction.coerceIn(0f, 1f)
    } else if (largeTitle) {
        f
    } else {
        0f
    }
    val glassProgress = if (glassOnScroll) overlap else 0f
    val glassTier = OrangeTheme.texturedTier
    val inlineAlpha = if (hasLargeTitle) ((f - 0.12f) / 0.26f).coerceIn(0f, 1f) else 1f
    val barHeight = if (effectiveCompact) OrangeSpacing.ToolbarCompactHeight else OrangeSpacing.ToolbarHeight
    val horizontalPad = if (effectiveCompact) 10.dp else OrangeSpacing.CardHorizontalMargin
    val bgMod = if (containerColor != Color.Transparent) {
        Modifier.background(containerColor)
    } else if (glassProgress > 0.01f) {
        Modifier.background(
            Brush.verticalGradient(
                0f to colors.pageBackground.copy(alpha = 0.94f * glassProgress),
                0.76f to colors.pageBackground.copy(alpha = 0.84f * glassProgress),
                1f to colors.pageBackground.copy(alpha = 0.36f * glassProgress),
            ),
        )
    } else {
        Modifier
    }
    val statusPadMod = if (applyStatusBarsPadding && !suppressStatusBars) Modifier.statusBarsPadding() else Modifier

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
                    .then(statusPadMod)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = horizontalPad),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight),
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
                            if (inlineAlpha > 0f && title.isNotEmpty()) {
                                val titleStyle = if (effectiveCompact) {
                                    OrangeTheme.typography.toolbarTitleCompact
                                } else {
                                    OrangeTheme.typography.toolbarTitle
                                }
                                OrangeText(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.textToolbar.copy(alpha = colors.textToolbar.alpha * inlineAlpha),
                                    style = titleStyle,
                                    modifier = Modifier.semantics { heading() },
                                )
                                if (!subtitle.isNullOrEmpty() && (!hasLargeTitle || f > 0.72f)) {
                                    val subAlpha = if (hasLargeTitle) ((f - 0.72f) / 0.28f).coerceIn(0f, 1f) else 1f
                                    OrangeText(
                                        text = subtitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = colors.textSecondary.copy(alpha = colors.textSecondary.alpha * subAlpha),
                                        style = OrangeTheme.typography.subtitle,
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

                if (hasLargeTitle && f < 1f) {
                    val currentLargeHeight = maxLargeHeight * (1f - f)
                    val fontSize = lerp(28f, 18f, f)
                    val alpha = 1f - inlineAlpha
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(currentLargeHeight)
                            .clipToBounds()
                            .padding(horizontal = 6.dp),
                        verticalArrangement = Arrangement.Top,
                    ) {
                        OrangeText(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textToolbar.copy(alpha = colors.textToolbar.alpha * alpha),
                            style = OrangeTheme.typography.largeTitle.copy(
                                fontSize = TextUnit(fontSize, TextUnitType.Sp),
                            ),
                            modifier = Modifier.semantics { heading() },
                        )
                        if (!subtitle.isNullOrEmpty()) {
                            OrangeText(
                                text = subtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.textSecondary.copy(alpha = colors.textSecondary.alpha * alpha),
                                style = OrangeTheme.typography.subtitle,
                            )
                        }
                    }
                }
            }
        }
        if (showBottomDivider || glassProgress > 0.04f) {
            val lineAlpha = if (showBottomDivider) colors.divider.alpha else (colors.divider.alpha * 0.45f) * glassProgress
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(OrangeSpacing.HairlineDivider)
                    .background(colors.divider.copy(alpha = lineAlpha)),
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
