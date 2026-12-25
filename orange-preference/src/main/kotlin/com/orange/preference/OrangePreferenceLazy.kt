package com.orange.preference

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.shape.G2TopRoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme

private val SinglePreferenceCardShape = G2RoundedCornerShape(OrangeSpacing.CardCornerRadius)
private val FirstPreferenceCardShape = G2TopRoundedCornerShape(OrangeSpacing.CardCornerRadius)
private val LastPreferenceCardShape = G2RoundedCornerShape(
    topStart = 0.dp,
    topEnd = 0.dp,
    bottomEnd = OrangeSpacing.CardCornerRadius,
    bottomStart = OrangeSpacing.CardCornerRadius,
)

internal fun resolvePreferenceCardShape(position: OrangePreferenceCardPosition): Shape = when (position) {
    OrangePreferenceCardPosition.Single -> SinglePreferenceCardShape
    OrangePreferenceCardPosition.First -> FirstPreferenceCardShape
    OrangePreferenceCardPosition.Middle -> RectangleShape
    OrangePreferenceCardPosition.Last -> LastPreferenceCardShape
}

internal fun shouldShowPreferenceCardBottomDivider(position: OrangePreferenceCardPosition): Boolean =
    position == OrangePreferenceCardPosition.First || position == OrangePreferenceCardPosition.Middle

internal fun shouldEmitPreferenceFooter(footer: String?): Boolean = !footer.isNullOrEmpty()

internal fun shouldApplyPreferenceCardSectionGap(
    position: OrangePreferenceCardPosition,
    footer: String?,
): Boolean = !shouldEmitPreferenceFooter(footer) &&
    (position == OrangePreferenceCardPosition.Last || position == OrangePreferenceCardPosition.Single)

/**
 * 面向 `LazyColumn` 的分组卡片条目包装器，按 [position] 应用 OriginOS 7 G2 首尾圆角与可选缩进分割线。
 */
@Composable
fun OrangePreferenceLazyCardItem(
    position: OrangePreferenceCardPosition,
    modifier: Modifier = Modifier,
    constrainWidthOnLargeScreen: Boolean = false,
    showBottomDivider: Boolean = shouldShowPreferenceCardBottomDivider(position),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val shape = resolvePreferenceCardShape(position)
    OrangePreferenceFormColumn(
        constrainWidthOnLargeScreen = constrainWidthOnLargeScreen,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.cardSurface),
        ) {
            CompositionLocalProvider(LocalOrangeContentColor provides colors.textPrimary) {
                content()
            }
            if (showBottomDivider) {
                OrangePreferenceDivider()
            }
        }
    }
}

/**
 * 在 `LazyColumn` 中声明带视图回收、OriginOS 7 G2 首尾圆角与缩进分割线的设置分组。
 */
fun LazyListScope.orangePreferenceCategory(
    title: String? = null,
    footer: String? = null,
    count: Int,
    key: ((Int) -> Any)? = null,
    constrainWidthOnLargeScreen: Boolean = false,
    itemContent: @Composable ColumnScope.(index: Int) -> Unit,
) {
    if (count <= 0) return
    if (!title.isNullOrEmpty()) {
        item(contentType = "orange_pref_header") {
            OrangePreferenceFormColumn(constrainWidthOnLargeScreen = constrainWidthOnLargeScreen) {
                OrangePreferenceSectionHeader(title = title)
            }
        }
    }
    val hasFooter = shouldEmitPreferenceFooter(footer)
    items(
        count = count,
        key = key,
        contentType = { "orange_pref_item" },
    ) { index ->
        val position = resolvePreferenceCardPosition(index = index, count = count)
        OrangePreferenceLazyCardItem(
            position = position,
            modifier = if (shouldApplyPreferenceCardSectionGap(position = position, footer = footer)) {
                Modifier.padding(bottom = OrangeSpacing.CardSectionGap)
            } else {
                Modifier
            },
            constrainWidthOnLargeScreen = constrainWidthOnLargeScreen,
        ) {
            itemContent(index)
        }
    }
    if (hasFooter) {
        item(contentType = "orange_pref_footer") {
            OrangePreferenceFormColumn(constrainWidthOnLargeScreen = constrainWidthOnLargeScreen) {
                OrangePreferenceSectionFooter(footer = footer.orEmpty())
                Spacer(Modifier.height(OrangeSpacing.CardSectionGap))
            }
        }
    }
}
