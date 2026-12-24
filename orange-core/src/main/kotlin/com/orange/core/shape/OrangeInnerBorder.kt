package com.orange.core.shape

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 无锯齿照片/卡片内描边修饰符：
 * 在 `clip(shape)` 之后以双倍线宽绘制轮廓，外侧一半被 GPU 裁剪，内侧一半像素级贴合 G2/圆角边缘，
 * 通过 `drawWithCache` 缓存轮廓与笔刷，避免深色卡片亮灰毛边与逐帧对象分配。
 */
fun Modifier.orangeInnerBorder(
    color: Color,
    shape: Shape,
    width: Dp = 0.75.dp,
): Modifier = this
    .clip(shape)
    .drawWithCache {
        val strokePx = width.toPx() * 2f
        val outline = if (strokePx > 0f && size.width > 0f && size.height > 0f) {
            shape.createOutline(size, layoutDirection, this)
        } else {
            null
        }
        val stroke = if (outline != null) Stroke(width = strokePx) else null
        onDrawWithContent {
            drawContent()
            if (outline != null && stroke != null) {
                drawOutline(
                    outline = outline,
                    color = color,
                    style = stroke,
                )
            }
        }
    }
