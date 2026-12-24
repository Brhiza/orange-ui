package com.orange.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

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

internal fun buildNavItemSemanticsDescription(item: OrangeNavItem): String {
    val base = item.contentDescription ?: item.label
    return when {
        item.badgeCount > 0 -> "$base，${item.badgeCount} 条未读"
        item.showBadgeDot -> "$base，有新消息"
        else -> base
    }
}
