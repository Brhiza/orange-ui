package com.origix.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme

/**
 * OriginOS 7 顶栏（对标 `VToolbar`：`64.dp` 标准高度、大标题 `28.sp` 折叠过渡至 `18.sp`）。
 */
@Composable
fun OrigixTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    collapseFraction: Float = 1f,
    largeTitle: Boolean = false,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = OrigixTheme.colors
    val f = collapseFraction.coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = OrigixSpacing.CardHorizontalMargin),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(OrigixSpacing.ToolbarHeight),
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
                        style = OrigixTheme.typography.toolbarTitle.merge(
                            TextStyle(color = lerp(Color.Transparent, colors.textToolbar, alpha)),
                        ),
                    )
                    if (!subtitle.isNullOrEmpty() && !largeTitle) {
                        BasicText(
                            text = subtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = OrigixTheme.typography.subtitle.merge(TextStyle(color = colors.textSecondary)),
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

        if (largeTitle && f < 0.99f) {
            val fontSize = lerp(28f, 18f, f)
            val alpha = (1f - f).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .padding(bottom = (10f * alpha).dp),
            ) {
                BasicText(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrigixTheme.typography.largeTitle.copy(
                        fontSize = androidx.compose.ui.unit.TextUnit(fontSize, androidx.compose.ui.unit.TextUnitType.Sp),
                        color = colors.textToolbar.copy(alpha = alpha),
                    ),
                )
                if (!subtitle.isNullOrEmpty()) {
                    BasicText(
                        text = subtitle,
                        maxLines = 1,
                        style = OrigixTheme.typography.subtitle.merge(
                            TextStyle(color = colors.textSecondary.copy(alpha = alpha)),
                        ),
                    )
                }
            }
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
