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
    val accent = when (tone) {
        OrangeCalloutTone.Info -> colors.primary
        OrangeCalloutTone.Success -> colors.success
        OrangeCalloutTone.Warning -> colors.warning
        OrangeCalloutTone.Destructive -> colors.destructive
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(G2RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.09f))
            .padding(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .clip(G2RoundedCornerShape(2.dp))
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
    expandLabel: String = "展开全文",
    collapseLabel: String = "收起",
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography
    val haptics = rememberOrangeHaptics()
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = OrangeMotion.defaultSpring()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BasicText(
            text = text,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            style = typography.body.copy(
                lineHeight = 21.sp,
                color = colors.textPrimary,
            ),
        )
        BasicText(
            text = if (expanded) collapseLabel else expandLabel,
            modifier = Modifier
                .clip(G2RoundedCornerShape(8.dp))
                .orangeHoverFocus(
                    cornerRadius = 8.dp,
                    hoverColor = colors.cardPressed.copy(alpha = 0.45f),
                    focusRingColor = colors.primary,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    haptics.perform(OrangeHapticType.Tick)
                    expanded = !expanded
                }
                .padding(horizontal = 4.dp, vertical = 2.dp),
            style = typography.listSummary.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
            ),
        )
    }
}
