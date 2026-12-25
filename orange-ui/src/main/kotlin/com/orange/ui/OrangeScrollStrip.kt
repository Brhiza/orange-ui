package com.orange.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme

/**
 * 横向滚动条容器（胶囊标签、筛选条、缩略图条），在绘制阶段读取滚动偏移量动态渲染首尾边缘渐隐。
 * 对齐 `orange-ui-web` `OrangeScrollStrip` 规范，RTL 自动镜像渐隐方向，零滚动重组开销。
 */
@Composable
fun OrangeScrollStrip(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    fadeWidth: Dp = 18.dp,
    fadeColor: Color = OrangeTheme.colors.pageBackground,
    content: @Composable RowScope.() -> Unit,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawWithContent {
                drawContent()
                val maxScroll = scrollState.maxValue
                if (maxScroll <= 0 || fadeWidth <= 0.dp) return@drawWithContent
                val w = fadeWidth.toPx().coerceAtMost(size.width * 0.45f)
                if (w <= 0.5f) return@drawWithContent
                val scroll = scrollState.value.toFloat()
                val startAlpha = (scroll / w).coerceIn(0f, 1f)
                val endAlpha = ((maxScroll - scroll) / w).coerceIn(0f, 1f)
                val leftAlpha = if (isRtl) endAlpha else startAlpha
                val rightAlpha = if (isRtl) startAlpha else endAlpha

                if (leftAlpha > 0.01f) {
                    val leftColor = fadeColor.copy(alpha = fadeColor.alpha * leftAlpha)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(leftColor, Color.Transparent),
                            startX = 0f,
                            endX = w,
                        ),
                        topLeft = Offset.Zero,
                        size = Size(w, size.height),
                    )
                }
                if (rightAlpha > 0.01f) {
                    val rightColor = fadeColor.copy(alpha = fadeColor.alpha * rightAlpha)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, rightColor),
                            startX = size.width - w,
                            endX = size.width,
                        ),
                        topLeft = Offset(size.width - w, 0f),
                        size = Size(w, size.height),
                    )
                }
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(contentPadding),
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
