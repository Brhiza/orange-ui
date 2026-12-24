package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import java.util.Locale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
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
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val chipShape = remember { G2RoundedCornerShape(14.dp) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.id == selectedId
            val labelText = if (option.count != null) "${option.label} (${option.count})" else option.label
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { selected = isSelected }
                    .clickable(
                        role = Role.RadioButton,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.SegmentTick)
                        onSelect(option.id)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(if (isSelected) colors.primary else colors.buttonGrayFill)
                        .orangeHoverFocus(
                            cornerRadius = 14.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                        )
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    BasicText(
                        text = labelText,
                        maxLines = 1,
                        softWrap = false,
                        style = typography.listSummary.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) colors.onPrimary else colors.buttonGrayText,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Multi-select horizontal filter pill strip with optional count badges.
 */
@Composable
fun OrangeMultiFilterBar(
    options: List<OrangeFilterOption>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val chipShape = remember { G2RoundedCornerShape(14.dp) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option.id in selectedIds
            val labelText = if (option.count != null) "${option.label} (${option.count})" else option.label
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { selected = isSelected }
                    .clickable(
                        role = Role.Checkbox,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.SegmentTick)
                        onToggle(option.id)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(if (isSelected) colors.primary else colors.buttonGrayFill)
                        .orangeHoverFocus(
                            cornerRadius = 14.dp,
                            hoverColor = colors.hoverOverlay,
                            focusRingColor = colors.focusRing,
                        )
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                ) {
                    BasicText(
                        text = labelText,
                        maxLines = 1,
                        softWrap = false,
                        style = typography.listSummary.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) colors.onPrimary else colors.buttonGrayText,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Compact numbered pagination pill strip with smart ellipsis collapsing and horizontal scroll fallback.
 */
@Composable
fun OrangePagination(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val safeTotal = totalPages.coerceAtLeast(1)
    val safeCurrent = currentPage.coerceIn(1, safeTotal)
    val tokens = remember(safeCurrent, safeTotal) { buildPaginationTokens(safeCurrent, safeTotal) }
    val pageShape = remember { G2RoundedCornerShape(10.dp) }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PaginationArrowButton(
            glyph = if (isRtl) "›" else "‹",
            label = strings.previousPage,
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
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 4.dp),
                        style = typography.listSummary.copy(color = colors.textSecondary),
                    )
                }
                is OrangePaginationToken.Page -> {
                    val active = token.number == safeCurrent
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics {
                                contentDescription = String.format(Locale.ROOT, strings.pageIndicator, token.number, safeTotal)
                                selected = active
                            }
                            .clickable(
                                role = Role.Button,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptics.perform(OrangeHapticType.SegmentTick)
                                onPageChange(token.number)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(pageShape)
                                .background(if (active) colors.primary else colors.cardSurface)
                                .orangeHoverFocus(
                                    cornerRadius = 10.dp,
                                    hoverColor = colors.hoverOverlay,
                                    focusRingColor = colors.focusRing,
                                )
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                        ) {
                            BasicText(
                                text = token.number.toString(),
                                maxLines = 1,
                                softWrap = false,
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
        }

        PaginationArrowButton(
            glyph = if (isRtl) "‹" else "›",
            label = strings.nextPage,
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
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val typography = OrangeTheme.typography
    val arrowShape = remember { G2RoundedCornerShape(10.dp) }
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = label }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(arrowShape)
                .background(colors.buttonGrayFill)
                .orangeHoverFocus(
                    cornerRadius = 10.dp,
                    hoverColor = colors.hoverOverlay,
                    focusRingColor = colors.focusRing,
                    enabled = enabled,
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            BasicText(
                text = glyph,
                maxLines = 1,
                softWrap = false,
                style = typography.listTitle.copy(
                    fontSize = 14.sp,
                    color = if (enabled) colors.textPrimary else colors.textDisabled,
                ),
            )
        }
    }
}
