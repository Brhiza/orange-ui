package com.orange.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.orange.core.theme.OrangeStrings
import java.util.Locale

/**
 * 导航项模型。
 */
@Immutable
data class OrangeNavItem(
    val id: String,
    val label: String,
    val badgeCount: Int = 0,
    val icon: @Composable (selected: Boolean) -> Unit,
    val showBadgeDot: Boolean = false,
    val enabled: Boolean = true,
    val contentDescription: String? = null,
)

internal fun buildNavItemBadgeStateDescription(
    item: OrangeNavItem,
    strings: OrangeStrings = OrangeStrings.Chinese,
): String? = when {
    item.badgeCount > 0 -> String.format(Locale.ROOT, strings.unreadCount, item.badgeCount)
    item.showBadgeDot -> strings.hasUnread
    else -> null
}

internal fun buildNavItemSemanticsDescription(
    item: OrangeNavItem,
    strings: OrangeStrings = OrangeStrings.Chinese,
): String {
    val base = item.contentDescription ?: item.label
    val suffix = buildNavItemBadgeStateDescription(item, strings) ?: return base
    val separator = if (suffix.any { it.code in 0x3000..0x303F || it.code in 0x3040..0x30FF || it.code in 0x4E00..0x9FFF }) {
        "，"
    } else {
        ", "
    }
    return "$base$separator$suffix"
}
