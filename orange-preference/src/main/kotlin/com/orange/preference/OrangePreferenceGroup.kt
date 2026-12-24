package com.orange.preference

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.adaptive.OrangeWindowInfo
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeText

/**
 * 分组卡片内单个条目的位置，用于决定 OriginOS 7 G2 圆角与底部分割线。
 */
enum class OrangePreferenceCardPosition {
    Single,
    First,
    Middle,
    Last,
}

/**
 * 根据条目索引与总数计算分组卡片圆角位置（`count <= 1` 统一按 [OrangePreferenceCardPosition.Single] 处理）。
 */
fun resolvePreferenceCardPosition(index: Int, count: Int): OrangePreferenceCardPosition = when {
    count <= 1 -> OrangePreferenceCardPosition.Single
    index <= 0 -> OrangePreferenceCardPosition.First
    index >= count - 1 -> OrangePreferenceCardPosition.Last
    else -> OrangePreferenceCardPosition.Middle
}

internal fun resolvePreferenceFormMaxWidth(
    constrainWidthOnLargeScreen: Boolean,
    windowInfo: OrangeWindowInfo,
): Dp = if (constrainWidthOnLargeScreen) {
    windowInfo.adaptiveSpec.maxWidthFor(OrangeContentWidthPolicy.Form)
} else {
    Dp.Unspecified
}

@Composable
internal fun OrangePreferenceFormColumn(
    constrainWidthOnLargeScreen: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val formMaxWidth = resolvePreferenceFormMaxWidth(
        constrainWidthOnLargeScreen = constrainWidthOnLargeScreen,
        windowInfo = OrangeTheme.windowInfo,
    )
    if (formMaxWidth != Dp.Unspecified) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = OrangeSpacing.CardHorizontalMargin)
                    .widthIn(max = formMaxWidth)
                    .fillMaxWidth(),
                content = content,
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = OrangeSpacing.CardHorizontalMargin),
            content = content,
        )
    }
}

@Composable
internal fun OrangePreferenceSectionHeader(title: String) {
    OrangeText(
        text = title,
        color = OrangeTheme.colors.textSecondary,
        style = OrangeTheme.typography.sectionHeader,
        modifier = Modifier
            .padding(horizontal = OrangeSpacing.CardPaddingHorizontal, vertical = 6.dp)
            .semantics { heading() },
    )
}

@Composable
internal fun OrangePreferenceSectionFooter(footer: String) {
    OrangeText(
        text = footer,
        color = OrangeTheme.colors.textSecondary,
        style = OrangeTheme.typography.listSummary,
        modifier = Modifier.padding(
            start = OrangeSpacing.CardPaddingHorizontal,
            end = OrangeSpacing.CardPaddingHorizontal,
            top = 6.dp,
        ),
    )
}

/**
 * OriginOS 7 设置页分组卡片容器（组间外边距遵循 [OrangeSpacing.CardSectionGap]，内部行间建议搭配 [OrangePreferenceDivider]）。
 */
@Composable
fun OrangePreferenceCategory(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    constrainWidthOnLargeScreen: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    OrangePreferenceFormColumn(
        constrainWidthOnLargeScreen = constrainWidthOnLargeScreen,
        modifier = modifier,
    ) {
        if (!title.isNullOrEmpty()) {
            OrangePreferenceSectionHeader(title = title)
        }
        OrangeCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            content = content,
        )
        if (!footer.isNullOrEmpty()) {
            OrangePreferenceSectionFooter(footer = footer)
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
