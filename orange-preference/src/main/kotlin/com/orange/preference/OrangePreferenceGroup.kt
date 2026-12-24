package com.orange.preference

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeText

/**
 * OriginOS 7 设置页分组卡片容器（组间外边距遵循 [OrangeSpacing.CardSectionGap]，内部行间建议搭配 [OrangePreferenceDivider]）。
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
            OrangeText(
                text = title,
                color = colors.textSecondary,
                style = OrangeTheme.typography.sectionHeader,
                modifier = Modifier
                    .padding(horizontal = OrangeSpacing.CardPaddingHorizontal, vertical = 6.dp)
                    .semantics { heading() },
            )
        }
        OrangeCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            content = content,
        )
        if (!footer.isNullOrEmpty()) {
            OrangeText(
                text = footer,
                color = colors.textSecondary,
                style = OrangeTheme.typography.listSummary,
                modifier = Modifier.padding(
                    start = OrangeSpacing.CardPaddingHorizontal,
                    end = OrangeSpacing.CardPaddingHorizontal,
                    top = 6.dp,
                ),
            )
        }
        Spacer(Modifier.height(OrangeSpacing.CardSectionGap))
    }
}

/**
 * 设置项之间默认 `14.dp` 缩进的 `0.33.dp` 细分割线。
 */
@Composable
fun OrangePreferenceDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = OrangeSpacing.CardPaddingHorizontal,
    endIndent: Dp = OrangeSpacing.CardPaddingHorizontal,
) {
    OrangeDivider(
        modifier = modifier,
        startIndent = startIndent,
        endIndent = endIndent,
    )
}
