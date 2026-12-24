package com.orange.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.toolingGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 矢量图标控件（零 Material 3 依赖，默认继承 `LocalOrangeContentColor`）。
 */
@Composable
fun OrangeIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    OrangeIcon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

/**
 * OriginOS 7 位图图标控件。
 */
@Composable
fun OrangeIcon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val painter = remember(bitmap) { BitmapPainter(bitmap) }
    OrangeIcon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

/**
 * OriginOS 7 Painter 图标控件。
 */
@Composable
fun OrangeIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val resolvedTint = tint.takeOrElse { OrangeTheme.contentColor }
    val colorFilter = remember(resolvedTint) {
        if (resolvedTint == Color.Unspecified) null else ColorFilter.tint(resolvedTint)
    }
    val semanticsMod = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            this.role = Role.Image
        }
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .toolingGraphicsLayer()
            .defaultIconSizeFor(painter)
            .paint(
                painter = painter,
                colorFilter = colorFilter,
                contentScale = ContentScale.Fit,
            )
            .then(semanticsMod),
    )
}

private fun Modifier.defaultIconSizeFor(painter: Painter): Modifier {
    val intrinsic = painter.intrinsicSize
    return if (intrinsic == Size.Unspecified || intrinsic.width.isInfinite() || intrinsic.height.isInfinite()) {
        this.size(24.dp)
    } else {
        this
    }
}
