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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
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
        onLongClick != null -> Modifier.combinedClickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                if (onClick != null) {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                }
            },
            onLongClick = {
                haptics.perform(OrangeHapticType.LongPress)
                onLongClick()
            },
        )
        onClick != null -> Modifier.clickable(
            enabled = enabled,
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
        Modifier.orangeHoverFocus(cornerRadius = OrangeSpacing.CardCornerRadius, enabled = true)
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
                if (selected) this.selected = true
            }
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            CompositionLocalProvider(LocalOrangeContentColor provides if (selected) colors.primary else colors.textSecondary) {
                leading()
            }
            Spacer(Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (!overline.isNullOrEmpty()) {
                OrangeText(
                    text = overline,
                    color = if (selected) colors.primary else colors.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.caption,
                )
            }
            OrangeText(
                text = title,
                color = if (selected) colors.primary else colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.listTitle.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            )
            if (!subtitle.isNullOrEmpty()) {
                OrangeText(
                    text = subtitle,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary,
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
                    OrangeText(
                        text = metaText,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 120.dp),
                        style = OrangeTheme.typography.caption.copy(fontSize = 11.sp),
                    )
                }
                if (badgeCount > 0) {
                    OrangeBadge(count = badgeCount)
                }
                if (trailing != null) {
                    CompositionLocalProvider(LocalOrangeContentColor provides colors.textSecondary) {
                        trailing()
                    }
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
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val actionShape = remember { G2RoundedCornerShape(10.dp) }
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
            OrangeText(
                text = title,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.semantics { heading() },
            )
            if (count != null) {
                OrangeText(
                    text = count.toString(),
                    color = colors.textTertiary,
                    style = OrangeTheme.typography.caption,
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        } else if (!actionText.isNullOrEmpty() && onActionClick != null) {
            Box(
                modifier = Modifier
                    .orangeMinTouchTarget(minHeight = OrangeSpacing.MinTouchTarget)
                    .clip(actionShape)
                    .orangeHoverFocus(cornerRadius = 10.dp, enabled = true)
                    .semantics { role = Role.Button }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            onActionClick()
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                OrangeText(
                    text = actionText,
                    color = colors.actionLink,
                    style = OrangeTheme.typography.caption.copy(fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
private fun OrangeListChevron(tint: Color) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = Modifier.size(14.dp)) {
        val stroke = 1.6.dp.toPx()
        val xStart = if (isRtl) size.width * 0.66f else size.width * 0.34f
        val xTip = if (isRtl) size.width * 0.32f else size.width * 0.68f
        val yTop = size.height * 0.22f
        val yMid = size.height * 0.5f
        val yBot = size.height * 0.78f
        drawLine(tint, Offset(xStart, yTop), Offset(xTip, yMid), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(tint, Offset(xTip, yMid), Offset(xStart, yBot), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

/**
 * 单张分组列表卡片容器（零内边距 + `0.5.dp hairline`），配合 [OrangeGroupedRow] / [OrangeSwitchRow] 使用避免卡片嵌套。
 */
@Composable
fun OrangeGroupedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = OrangeTheme.shapes.card,
    containerColor: Color = OrangeTheme.colors.cardSurface,
    content: @Composable ColumnScope.() -> Unit,
) {
    OrangeCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        contentPadding = PaddingValues(0.dp),
        hairlineBorder = true,
        content = content,
    )
}

/**
 * 统一圆角方框图标底块（默认 `30.dp` / `8.dp` 圆角），方便列表行与磁贴保持一致视觉量级。
 */
@Composable
fun OrangeIconBox(
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    size: Dp = 30.dp,
    cornerRadius: Dp = OrangeTheme.shapes.badge,
    containerColor: Color? = null,
    contentColor: Color? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val shape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val bg = containerColor ?: if (accent) colors.primarySoft else colors.inputSurface
    val fg = contentColor ?: if (accent) colors.primary else colors.textSecondary
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides fg) {
            content()
        }
    }
}

/**
 * 分组卡片内紧凑单/双行条目（`52.dp` 最小高 + 可选缩进 `0.5.dp hairline` 分割线 + 自动右箭头）。
 */
@Composable
fun OrangeGroupedRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    dividerStartIndent: Dp = if (leading != null) 58.dp else 16.dp,
    showDivider: Boolean = true,
    showChevron: Boolean = (trailing == null),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                haptics.perform(OrangeHapticType.Click)
                                onClick()
                            },
                        )
                    } else {
                        Modifier
                    },
                )
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                OrangeText(
                    text = title,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                )
                if (!subtitle.isNullOrEmpty()) {
                    OrangeText(
                        text = subtitle,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.caption,
                    )
                }
            }
            if (!value.isNullOrEmpty()) {
                Spacer(Modifier.width(8.dp))
                OrangeText(
                    text = value,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            } else if (onClick != null && showChevron) {
                Spacer(Modifier.width(6.dp))
                OrangeListChevron(tint = colors.textTertiary)
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dividerStartIndent)
                    .height(0.5.dp)
                    .background(colors.hairline),
            )
        }
    }
}

/**
 * 独立全宽开关行（`52.dp` 最小高 + [OrangeSwitch] + 可选缩进分割线），杜绝表单中双开关挤在一行。
 */
@Composable
fun OrangeSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    dividerStartIndent: Dp = if (leading != null) 58.dp else 16.dp,
    showDivider: Boolean = true,
    enabled: Boolean = true,
) {
    val colors = OrangeTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
                .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA)
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                OrangeText(
                    text = title,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                )
                if (!subtitle.isNullOrEmpty()) {
                    OrangeText(
                        text = subtitle,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = OrangeTheme.typography.caption,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            OrangeSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dividerStartIndent)
                    .height(0.5.dp)
                    .background(colors.hairline),
            )
        }
    }
}
