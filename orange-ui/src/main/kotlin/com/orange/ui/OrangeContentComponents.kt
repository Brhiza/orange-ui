package com.orange.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/** Semantic tone presets for [OrangeCallout]. */
enum class OrangeCalloutTone {
    Info,
    Success,
    Warning,
    Destructive,
}

/**
 * Accent-striped callout card for AI summaries, documentation tips, and inline alerts.
 */
@Composable
fun OrangeCallout(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    tone: OrangeCalloutTone = OrangeCalloutTone.Info,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val cardShape = remember { G2RoundedCornerShape(16.dp) }
    val barShape = remember { G2RoundedCornerShape(2.dp) }
    val accent = when (tone) {
        OrangeCalloutTone.Info -> colors.info
        OrangeCalloutTone.Success -> colors.success
        OrangeCalloutTone.Warning -> colors.warning
        OrangeCalloutTone.Destructive -> colors.destructive
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(cardShape)
            .background(accent.copy(alpha = 0.09f))
            .padding(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .clip(barShape)
                .background(accent),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BasicText(
                text = title,
                style = typography.listTitle.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                ),
            )
            BasicText(
                text = body,
                style = typography.listSummary.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary,
                ),
            )
        }
    }
}

/**
 * Expandable multiline text block with smooth spring sizing and expand/collapse toggle.
 */
@Composable
fun OrangeReadMoreText(
    text: String,
    modifier: Modifier = Modifier,
    collapsedMaxLines: Int = 3,
    expandLabel: String = OrangeTheme.strings.expandFullText,
    collapseLabel: String? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val resolvedCollapseLabel = collapseLabel ?: strings.collapse
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    val safeMaxLines = collapsedMaxLines.coerceAtLeast(1)
    val toggleShape = remember { G2RoundedCornerShape(8.dp) }
    var expanded by rememberSaveable(text, safeMaxLines) { mutableStateOf(false) }
    var canExpand by remember(text, safeMaxLines) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = OrangeMotion.defaultSpring()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(
            text = text,
            maxLines = if (expanded) Int.MAX_VALUE else safeMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                if (!expanded) {
                    canExpand = result.hasVisualOverflow
                }
            },
            style = typography.body.copy(
                lineHeight = 21.sp,
                color = colors.textPrimary,
            ),
        )
        if (expanded || canExpand) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(toggleShape)
                    .orangeHoverFocus(
                        cornerRadius = 8.dp,
                        hoverColor = colors.hoverOverlay,
                        focusRingColor = colors.focusRing,
                    )
                    .clickable(
                        role = androidx.compose.ui.semantics.Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.perform(OrangeHapticType.Tick)
                        expanded = !expanded
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicText(
                    text = if (expanded) resolvedCollapseLabel else expandLabel,
                    style = typography.listSummary.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    ),
                )
            }
        }
    }
}
