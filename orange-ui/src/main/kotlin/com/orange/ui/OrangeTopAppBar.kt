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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeTopAppBarScrollBehavior
import com.orange.core.theme.OrangeSpacing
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
    navigationIcon: (@Composable () -> Unit)? = null,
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .orangeProgressiveGlass(
                progress = glassProgress,
                level = OrangeGlassLevel.L1,
                shape = RectangleShape,
                cornerRadius = 0.dp,
                backdropState = backdropState,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = OrangeSpacing.CardHorizontalMargin),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(OrangeSpacing.ToolbarHeight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (navigationIcon != null) {
                    navigationIcon()
                    Spacer(Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    val showInlineTitle = !largeTitle || f > 0.55f
                    if (showInlineTitle) {
                        val alpha = if (largeTitle) ((f - 0.55f) / 0.45f).coerceIn(0f, 1f) else 1f
                        BasicText(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = OrangeTheme.typography.toolbarTitle.merge(
                                TextStyle(color = lerp(Color.Transparent, colors.textToolbar, alpha)),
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }

            if (largeTitle && f < 0.999f) {
                val maxLargeHeight = if (subtitle.isNullOrEmpty()) 52.dp else 68.dp
                val currentLargeHeight = maxLargeHeight * (1f - f)
                val fontSize = lerp(28f, 18f, f)
                val alpha = (1f - f).coerceIn(0f, 1f)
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
        if (glassProgress > 0.04f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(OrangeSpacing.HairlineDivider)
                    .background(colors.divider.copy(alpha = colors.divider.alpha * glassProgress)),
            )
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
