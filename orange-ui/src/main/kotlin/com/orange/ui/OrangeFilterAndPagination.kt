package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/** Filter chip descriptor for [OrangeFilterBar]. */
@Immutable
data class OrangeFilterOption(
    val id: String,
    val label: String,
    val count: Int? = null,
)

/** Pagination token item produced by [buildPaginationTokens]. */
sealed interface OrangePaginationToken {
    data class Page(val number: Int) : OrangePaginationToken
    data object Ellipsis : OrangePaginationToken
}

internal fun buildPaginationTokens(
    currentPage: Int,
    totalPages: Int,
): List<OrangePaginationToken> {
    val safeTotal = totalPages.coerceAtLeast(1)
    val safeCurrent = currentPage.coerceIn(1, safeTotal)
    if (safeTotal <= 5) {
        return (1..safeTotal).map { OrangePaginationToken.Page(it) }
    }
    val visible = sortedSetOf(1, safeTotal, safeCurrent)
    if (safeCurrent - 1 > 1) visible.add(safeCurrent - 1)
    if (safeCurrent + 1 < safeTotal) visible.add(safeCurrent + 1)

    val tokens = mutableListOf<OrangePaginationToken>()
    var previous: Int? = null
    for (page in visible) {
        if (previous != null && page - previous > 1) {
            tokens.add(OrangePaginationToken.Ellipsis)
        }
        tokens.add(OrangePaginationToken.Page(page))
        previous = page
    }
    return tokens
}

/**
 * Horizontal multi-option filter pill strip with optional count badges.
 */
@Composable
fun OrangeFilterBar(
    options: List<OrangeFilterOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val selected = option.id == selectedId
            val labelText = if (option.count != null) "${option.label} (${option.count})" else option.label
            Box(
                modifier = Modifier
                    .clip(G2RoundedCornerShape(14.dp))
                    .background(if (selected) colors.primary else colors.buttonGrayFill)
                    .orangeHoverFocus(
                        cornerRadius = 14.dp,
                        hoverColor = colors.cardPressed.copy(alpha = 0.4f),
                        focusRingColor = colors.primary,
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.SegmentTick)
                        onSelect(option.id)
                    }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
            ) {
                BasicText(
                    text = labelText,
                    maxLines = 1,
                    style = typography.listSummary.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.onPrimary else colors.buttonGrayText,
                    ),
                )
            }
        }
    }
}

/**
 * Compact numbered pagination pill strip with smart ellipsis collapsing.
 */
@Composable
fun OrangePagination(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val safeTotal = totalPages.coerceAtLeast(1)
    val safeCurrent = currentPage.coerceIn(1, safeTotal)
    val tokens = remember(safeCurrent, safeTotal) { buildPaginationTokens(safeCurrent, safeTotal) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PaginationArrowButton(
            glyph = "‹",
            enabled = safeCurrent > 1,
            onClick = {
                haptics.perform(OrangeHapticType.Tick)
                onPageChange(safeCurrent - 1)
            },
        )

        tokens.forEach { token ->
            when (token) {
                is OrangePaginationToken.Ellipsis -> {
                    BasicText(
                        text = "…",
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = typography.listSummary.copy(color = colors.textSecondary),
                    )
                }
                is OrangePaginationToken.Page -> {
                    val active = token.number == safeCurrent
                    Box(
                        modifier = Modifier
                            .clip(G2RoundedCornerShape(10.dp))
                            .background(if (active) colors.primary else colors.cardSurface)
                            .orangeHoverFocus(
                                cornerRadius = 10.dp,
                                hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                                focusRingColor = colors.primary,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.perform(OrangeHapticType.SegmentTick)
                                onPageChange(token.number)
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        BasicText(
                            text = token.number.toString(),
                            style = typography.listSummary.copy(
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) colors.onPrimary else colors.textPrimary,
                            ),
                        )
                    }
                }
            }
        }

        PaginationArrowButton(
            glyph = "›",
            enabled = safeCurrent < safeTotal,
            onClick = {
                haptics.perform(OrangeHapticType.Tick)
                onPageChange(safeCurrent + 1)
            },
        )
    }
}

@Composable
private fun PaginationArrowButton(
    glyph: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    Box(
        modifier = Modifier
            .clip(G2RoundedCornerShape(10.dp))
            .background(colors.buttonGrayFill)
            .orangeHoverFocus(
                cornerRadius = 10.dp,
                hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                focusRingColor = colors.primary,
                enabled = enabled,
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        BasicText(
            text = glyph,
            style = typography.listTitle.copy(
                fontSize = 14.sp,
                color = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.4f),
            ),
        )
    }
}
