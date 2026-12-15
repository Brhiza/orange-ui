package com.origix.preference

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixDivider

/**
 * OriginOS 7 设置页分组卡片容器（组间外边距 `14.dp`，内部行间自动建议搭配 [OrigixPreferenceDivider]）。
 */
@Composable
fun OrigixPreferenceCategory(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrigixTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = OrigixSpacing.CardHorizontalMargin),
    ) {
        if (!title.isNullOrEmpty()) {
            BasicText(
                text = title,
                style = OrigixTheme.typography.sectionHeader.merge(TextStyle(color = colors.textSecondary)),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
        OrigixCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            content = content,
        )
        if (!footer.isNullOrEmpty()) {
            BasicText(
                text = footer,
                style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        } else {
            Spacer(Modifier.height(10.dp))
        }
    }
}

/**
 * 设置项之间 `14.dp` 缩进的 `0.33.dp` 细分割线。
 */
@Composable
fun OrigixPreferenceDivider() {
    OrigixDivider(
        startIndent = OrigixSpacing.CardPaddingHorizontal,
        endIndent = OrigixSpacing.CardPaddingHorizontal,
    )
}
