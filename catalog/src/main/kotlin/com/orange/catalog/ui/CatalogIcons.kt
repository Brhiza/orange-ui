package com.orange.catalog.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 轻量矢量图标集合，替代 `material-icons-extended`，仅保留 `:catalog` 实际使用的 14 个图标。
 */
internal object CatalogIcons {

    private val Black = SolidColor(Color.Black)

    private fun strokeIcon(
        name: String,
        autoMirrored: Boolean = false,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirrored,
    ).path(
        fill = null,
        stroke = Black,
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    ).build()

    private fun fillIcon(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        fill = Black,
        pathBuilder = block,
    ).build()

    val Add: ImageVector by lazy {
        strokeIcon("Add") {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack", autoMirrored = true) {
            moveTo(19f, 12f); lineTo(5f, 12f)
            moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
        }
    }

    val AutoAwesome: ImageVector by lazy {
        strokeIcon("AutoAwesome") {
            moveTo(12f, 3.5f)
            lineTo(13.9f, 9.1f)
            lineTo(19.5f, 11f)
            lineTo(13.9f, 12.9f)
            lineTo(12f, 18.5f)
            lineTo(10.1f, 12.9f)
            lineTo(4.5f, 11f)
            lineTo(10.1f, 9.1f)
            close()
            moveTo(18.5f, 4.5f); lineTo(18.5f, 7.5f)
            moveTo(17f, 6f); lineTo(20f, 6f)
        }
    }

    val ContentCopy: ImageVector by lazy {
        strokeIcon("ContentCopy") {
            moveTo(9f, 9f); lineTo(18f, 9f); curveTo(19.1f, 9f, 20f, 9.9f, 20f, 11f)
            lineTo(20f, 19f); curveTo(20f, 20.1f, 19.1f, 21f, 18f, 21f)
            lineTo(11f, 21f); curveTo(9.9f, 21f, 9f, 20.1f, 9f, 19f); close()
            moveTo(6f, 15f); lineTo(5f, 15f); curveTo(3.9f, 15f, 3f, 14.1f, 3f, 13f)
            lineTo(3f, 5f); curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f)
            lineTo(13f, 3f); curveTo(14.1f, 3f, 15f, 3.9f, 15f, 5f); lineTo(15f, 6f)
        }
    }

    val DarkMode: ImageVector by lazy {
        strokeIcon("DarkMode") {
            moveTo(19.5f, 14.2f)
            curveTo(18.4f, 14.7f, 17.2f, 15f, 16f, 15f)
            curveTo(11.6f, 15f, 8f, 11.4f, 8f, 7f)
            curveTo(8f, 5.8f, 8.3f, 4.6f, 8.8f, 3.5f)
            curveTo(5.4f, 4.8f, 3f, 8.1f, 3f, 12f)
            curveTo(3f, 17f, 7f, 21f, 12f, 21f)
            curveTo(15.9f, 21f, 19.2f, 18.6f, 20.5f, 15.2f)
            curveTo(20.2f, 14.8f, 19.9f, 14.5f, 19.5f, 14.2f)
            close()
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("Edit") {
            moveTo(4f, 20f); lineTo(8.2f, 19.2f); lineTo(19.1f, 8.3f)
            curveTo(19.9f, 7.5f, 19.9f, 6.2f, 19.1f, 5.4f)
            lineTo(18.6f, 4.9f)
            curveTo(17.8f, 4.1f, 16.5f, 4.1f, 15.7f, 4.9f)
            lineTo(4.8f, 15.8f); close()
            moveTo(13.8f, 6.8f); lineTo(17.2f, 10.2f)
        }
    }

    val LightMode: ImageVector by lazy {
        strokeIcon("LightMode") {
            moveTo(16f, 12f)
            arcTo(4f, 4f, 0f, true, true, 8f, 12f)
            arcTo(4f, 4f, 0f, true, true, 16f, 12f)
            moveTo(12f, 3f); lineTo(12f, 5f)
            moveTo(12f, 19f); lineTo(12f, 21f)
            moveTo(3f, 12f); lineTo(5f, 12f)
            moveTo(19f, 12f); lineTo(21f, 12f)
            moveTo(5.6f, 5.6f); lineTo(7.1f, 7.1f)
            moveTo(16.9f, 16.9f); lineTo(18.4f, 18.4f)
            moveTo(18.4f, 5.6f); lineTo(16.9f, 7.1f)
            moveTo(7.1f, 16.9f); lineTo(5.6f, 18.4f)
        }
    }

    val MoreVert: ImageVector by lazy {
        fillIcon("MoreVert") {
            moveTo(13.6f, 6f); arcTo(1.6f, 1.6f, 0f, true, true, 10.4f, 6f); arcTo(1.6f, 1.6f, 0f, true, true, 13.6f, 6f)
            moveTo(13.6f, 12f); arcTo(1.6f, 1.6f, 0f, true, true, 10.4f, 12f); arcTo(1.6f, 1.6f, 0f, true, true, 13.6f, 12f)
            moveTo(13.6f, 18f); arcTo(1.6f, 1.6f, 0f, true, true, 10.4f, 18f); arcTo(1.6f, 1.6f, 0f, true, true, 13.6f, 18f)
        }
    }

    val Notifications: ImageVector by lazy {
        strokeIcon("Notifications") {
            moveTo(6f, 16f); lineTo(6f, 10f)
            curveTo(6f, 6.7f, 8.7f, 4f, 12f, 4f)
            curveTo(15.3f, 4f, 18f, 6.7f, 18f, 10f)
            lineTo(18f, 16f); lineTo(20f, 18f); lineTo(4f, 18f); close()
            moveTo(10f, 20.5f); curveTo(10.6f, 21.1f, 11.3f, 21.4f, 12f, 21.4f)
            curveTo(12.7f, 21.4f, 13.4f, 21.1f, 14f, 20.5f)
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            moveTo(16.5f, 10.5f)
            arcTo(6f, 6f, 0f, true, true, 4.5f, 10.5f)
            arcTo(6f, 6f, 0f, true, true, 16.5f, 10.5f)
            moveTo(15f, 15f); lineTo(20f, 20f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(15f, 12f)
            arcTo(3f, 3f, 0f, true, true, 9f, 12f)
            arcTo(3f, 3f, 0f, true, true, 15f, 12f)
            moveTo(12f, 3.2f); lineTo(12f, 5.2f)
            moveTo(12f, 18.8f); lineTo(12f, 20.8f)
            moveTo(3.2f, 12f); lineTo(5.2f, 12f)
            moveTo(18.8f, 12f); lineTo(20.8f, 12f)
            moveTo(5.8f, 5.8f); lineTo(7.2f, 7.2f)
            moveTo(16.8f, 16.8f); lineTo(18.2f, 18.2f)
            moveTo(18.2f, 5.8f); lineTo(16.8f, 7.2f)
            moveTo(7.2f, 16.8f); lineTo(5.8f, 18.2f)
            moveTo(19f, 12f)
            arcTo(7f, 7f, 0f, true, true, 5f, 12f)
            arcTo(7f, 7f, 0f, true, true, 19f, 12f)
        }
    }

    val Share: ImageVector by lazy {
        strokeIcon("Share") {
            moveTo(12f, 4f); lineTo(12f, 14f)
            moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
            moveTo(6f, 13f); lineTo(5f, 13f); lineTo(5f, 19f)
            curveTo(5f, 19.6f, 5.4f, 20f, 6f, 20f)
            lineTo(18f, 20f); curveTo(18.6f, 20f, 19f, 19.6f, 19f, 19f)
            lineTo(19f, 13f); lineTo(18f, 13f)
        }
    }

    val SwapHoriz: ImageVector by lazy {
        strokeIcon("SwapHoriz") {
            moveTo(4f, 9f); lineTo(19f, 9f)
            moveTo(15f, 5f); lineTo(19f, 9f); lineTo(15f, 13f)
            moveTo(20f, 15f); lineTo(5f, 15f)
            moveTo(9f, 11f); lineTo(5f, 15f); lineTo(9f, 19f)
        }
    }

    val Widgets: ImageVector by lazy {
        strokeIcon("Widgets") {
            moveTo(4f, 4f); lineTo(10.5f, 4f); lineTo(10.5f, 10.5f); lineTo(4f, 10.5f); close()
            moveTo(13.5f, 4f); lineTo(20f, 4f); lineTo(20f, 10.5f); lineTo(13.5f, 10.5f); close()
            moveTo(4f, 13.5f); lineTo(10.5f, 13.5f); lineTo(10.5f, 20f); lineTo(4f, 20f); close()
            moveTo(20f, 16.75f)
            arcTo(3.25f, 3.25f, 0f, true, true, 13.5f, 16.75f)
            arcTo(3.25f, 3.25f, 0f, true, true, 20f, 16.75f)
        }
    }
}
