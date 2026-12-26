package com.orange.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 统一组件圆角令牌家族，让按钮、输入框、分段器与卡片在同一主题下保持协调圆角比例。
 */
@Immutable
data class OrangeShapes(
    val badge: Dp = 8.dp,
    val control: Dp = 12.dp,
    val input: Dp = 14.dp,
    val button: Dp = 22.dp,
    val segmented: Dp? = null,
    val card: Dp = 12.dp,
    val sheet: Dp = 20.dp,
) {
    companion object {
        /** OriginOS 7 默认胶囊按钮/分段器 + 12dp 卡片家族（100% 兼容既有外观）。 */
        val Default = OrangeShapes()

        /** 现代克制柔角家族（输入框/按钮/分段器统一 12dp，卡片 16dp）。 */
        val SoftRounded = OrangeShapes(
            badge = 8.dp,
            control = 12.dp,
            input = 12.dp,
            button = 12.dp,
            segmented = 12.dp,
            card = 16.dp,
            sheet = 20.dp,
        )
    }
}

val LocalOrangeShapes = staticCompositionLocalOf { OrangeShapes.Default }
