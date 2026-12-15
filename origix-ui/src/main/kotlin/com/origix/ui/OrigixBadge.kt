package com.origix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme

/**
 * OriginOS 7 徽标（小红点或数字胶囊，色值 `#F41222`）。
 */
@Composable
fun OrigixBadge(
    count: Int? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = OrigixTheme.colors.badge,
) {
    if (count == null || count <= 0) {
        Box(
            modifier = modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(containerColor),
        )
    } else {
        val text = if (count > 99) "99+" else count.toString()
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                .clip(G2RoundedCornerShape(9.dp))
                .background(containerColor)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = text,
                style = OrigixTheme.typography.caption.copy(
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}
