package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 水平细分割线（默认 `0.33.dp`，低密度屏保底 `1px`）。
 */
@Composable
fun OrangeDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 0.dp,
    endIndent: Dp = 0.dp,
    color: Color = OrangeTheme.colors.divider,
    thickness: Dp = OrangeSpacing.HairlineDivider,
) {
    val safeThickness = with(LocalDensity.current) {
        thickness.coerceAtLeast(1.toDp())
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(safeThickness)
            .background(color),
    )
}

/**
 * OriginOS 7 垂直细分割线（默认 `0.33.dp`，低密度屏保底 `1px`）。
 */
@Composable
fun OrangeVerticalDivider(
    modifier: Modifier = Modifier,
    topIndent: Dp = 0.dp,
    bottomIndent: Dp = 0.dp,
    color: Color = OrangeTheme.colors.divider,
    thickness: Dp = OrangeSpacing.HairlineDivider,
) {
    val safeThickness = with(LocalDensity.current) {
        thickness.coerceAtLeast(1.toDp())
    }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(top = topIndent, bottom = bottomIndent)
            .width(safeThickness)
            .background(color),
    )
}
