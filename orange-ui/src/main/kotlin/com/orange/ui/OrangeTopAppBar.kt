package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeTopAppBarScrollBehavior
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
    val hasLargeTitle = largeTitle && titleContent == null
    val inlineAlpha = if (hasLargeTitle) ((f - 0.12f) / 0.26f).coerceIn(0f, 1f) else 1f
    val barHeight = if (compact) OrangeSpacing.ToolbarCompactHeight else OrangeSpacing.ToolbarHeight
    val horizontalPad = if (compact) 10.dp else OrangeSpacing.CardHorizontalMargin
    val bgMod = if (containerColor != Color.Transparent) {
        Modifier.background(containerColor)
    } else if (glassProgress > 0.01f) {
        Modifier.background(
            Brush.verticalGradient(
                0f to colors.pageBackground.copy(alpha = 0.62f * glassProgress),
                0.72f to colors.pageBackground.copy(alpha = 0.42f * glassProgress),
                1f to colors.pageBackground.copy(alpha = 0.18f * glassProgress),
            ),
        )
    } else {
        Modifier
    }
    val statusPadMod = if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier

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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(statusPadMod)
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
                    Spacer(Modifier.width(if (compact) 8.dp else 10.dp))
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
                            val titleStyle = if (compact) {
                                OrangeTheme.typography.toolbarTitleCompact
                            } else {
                                OrangeTheme.typography.toolbarTitle
                            }
                            BasicText(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = titleStyle.merge(
                                    TextStyle(color = colors.textToolbar.copy(alpha = colors.textToolbar.alpha * inlineAlpha)),
                                ),
                            )
                            if (!subtitle.isNullOrEmpty() && !largeTitle) {
                                BasicText(
                                    text = subtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = OrangeTheme.typography.subtitle.merge(TextStyle(color = colors.textSecondary)),
                                )
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }

            if (hasLargeTitle && f < 1f) {
                val maxLargeHeight = if (subtitle.isNullOrEmpty()) 52.dp else 68.dp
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
                    BasicText(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.largeTitle.copy(
                            fontSize = TextUnit(fontSize, TextUnitType.Sp),
                            color = colors.textToolbar.copy(alpha = alpha),
                        ),
                    )
                    if (!subtitle.isNullOrEmpty()) {
                        BasicText(
                            text = subtitle,
                            maxLines = 1,
                            style = OrangeTheme.typography.subtitle.merge(
                                TextStyle(color = colors.textSecondary.copy(alpha = alpha)),
                            ),
                        )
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
