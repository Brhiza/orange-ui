package com.origix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme

/**
 * OriginOS 7 细分割线（默认 `0.33.dp`）。
 */
@Composable
fun OrigixDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 0.dp,
    endIndent: Dp = 0.dp,
    color: Color = OrigixTheme.colors.divider,
    thickness: Dp = OrigixSpacing.HairlineDivider,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(thickness)
            .background(color),
    )
}
