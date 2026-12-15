package com.origix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/**
 * 导航项模型。
 */
@Immutable
data class OrigixNavItem(
    val id: String,
    val label: String,
    val badgeCount: Int = 0,
    val icon: @Composable (selected: Boolean) -> Unit,
)
