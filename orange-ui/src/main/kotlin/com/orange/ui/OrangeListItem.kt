package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeTouchLight

/**
 * OriginOS 7 通用多行列表条目（支持 1–3 行文案、前导头像/图标槽、右侧辅助信息/徽标/箭头、选中底纹与长按）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OrangeListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    overline: String? = null,
    metaText: String? = null,
    badgeCount: Int = 0,
    selected: Boolean = false,
    enabled: Boolean = true,
    showChevron: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val rowShape = remember { G2RoundedCornerShape(OrangeSpacing.CardCornerRadius) }
    val bgColor = if (selected) colors.primary.copy(alpha = 0.09f) else Color.Transparent

    val clickModifier = when {
        !enabled -> Modifier
        onLongClick != null -> Modifier.combinedClickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                haptics.perform(OrangeHapticType.Click)
                onClick?.invoke()
            },
            onLongClick = {
                haptics.perform(OrangeHapticType.LongPress)
                onLongClick()
            },
        )
        onClick != null -> Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                haptics.perform(OrangeHapticType.Click)
                onClick()
            },
        )
        else -> Modifier
    }

    val touchLightModifier = if (enabled && (onClick != null || onLongClick != null)) {
        Modifier.orangeTouchLight(scene = OrangeTouchLightScene.MENU, shape = rowShape)
    } else {
        Modifier
    }

    val hoverFocusModifier = if (enabled && (onClick != null || onLongClick != null)) {
        Modifier.orangeHoverFocus(
            cornerRadius = OrangeSpacing.CardCornerRadius,
            hoverColor = colors.textPrimary.copy(alpha = 0.04f),
            focusRingColor = colors.primary.copy(alpha = 0.72f),
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(rowShape)
            .background(bgColor)
            .then(touchLightModifier)
            .then(hoverFocusModifier)
            .then(clickModifier)
            .alpha(if (enabled) 1f else 0.45f)
            .semantics {
                if (onClick != null || onLongClick != null) role = Role.Button
                this.selected = selected
            }
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (!overline.isNullOrEmpty()) {
                BasicText(
                    text = overline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(color = if (selected) colors.primary else colors.textTertiary),
                    ),
                )
            }
            BasicText(
                text = title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.listTitle.merge(
                    TextStyle(
                        color = if (selected) colors.primary else colors.textPrimary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                ),
            )
            if (!subtitle.isNullOrEmpty()) {
                BasicText(
                    text = subtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary.merge(
                        TextStyle(color = colors.textSecondary),
                    ),
                )
            }
        }

        if (!metaText.isNullOrEmpty() || badgeCount > 0 || trailing != null || showChevron) {
            Spacer(Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!metaText.isNullOrEmpty()) {
                    BasicText(
                        text = metaText,
                        maxLines = 1,
                        style = OrangeTheme.typography.caption.merge(
                            TextStyle(color = colors.textTertiary, fontSize = 11.sp),
                        ),
                    )
                }
                if (badgeCount > 0) {
                    OrangeBadge(count = badgeCount)
                }
                if (trailing != null) {
                    trailing()
                }
                if (showChevron) {
                    OrangeListChevron(tint = colors.textTertiary)
                }
            }
        }
    }
}

/**
 * 列表分组标题栏（支持条目数量徽标与右侧操作链接）。
 */
@Composable
fun OrangeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.caption.merge(
                    TextStyle(
                        color = colors.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                ),
            )
            if (count != null) {
                BasicText(
                    text = count.toString(),
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(color = colors.textTertiary),
                    ),
                )
            }
        }
        if (!actionText.isNullOrEmpty() && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(G2RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onActionClick()
                        },
                    )
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            ) {
                BasicText(
                    text = actionText,
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(color = colors.actionLink, fontWeight = FontWeight.Medium),
                    ),
                )
            }
        }
    }
}

@Composable
private fun OrangeListChevron(tint: Color) {
    Canvas(modifier = Modifier.size(14.dp)) {
        val stroke = 1.6.dp.toPx()
        val xLeft = size.width * 0.34f
        val xRight = size.width * 0.68f
        val yTop = size.height * 0.22f
        val yMid = size.height * 0.5f
        val yBot = size.height * 0.78f
        drawLine(tint, Offset(xLeft, yTop), Offset(xRight, yMid), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(xRight, yMid), Offset(xLeft, yBot), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}
