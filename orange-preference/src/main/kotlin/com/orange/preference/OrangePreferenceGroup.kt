package com.orange.preference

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
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeDivider

/**
 * OriginOS 7 设置页分组卡片容器（组间外边距 `14.dp`，内部行间自动建议搭配 [OrangePreferenceDivider]）。
 */
@Composable
fun OrangePreferenceCategory(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = OrangeSpacing.CardHorizontalMargin),
    ) {
        if (!title.isNullOrEmpty()) {
            BasicText(
                text = title,
                style = OrangeTheme.typography.sectionHeader.merge(TextStyle(color = colors.textSecondary)),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
        OrangeCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            content = content,
        )
        if (!footer.isNullOrEmpty()) {
            BasicText(
                text = footer,
                style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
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
fun OrangePreferenceDivider() {
    OrangeDivider(
        startIndent = OrangeSpacing.CardPaddingHorizontal,
        endIndent = OrangeSpacing.CardPaddingHorizontal,
    )
}
