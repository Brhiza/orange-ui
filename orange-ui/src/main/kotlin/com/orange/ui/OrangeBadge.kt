package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.theme.OrangeTheme
import com.orange.core.theme.withTabularNums

/**
 * OriginOS 7 徽标（小红点或数字胶囊，色值 `#F41222`）：
 * - `count == null`：绘制圆点徽标；
 * - `count < 0` 或 `count == 0 && !showZero`：自动隐藏；
 * - 其他正整数（及开启 `showZero` 时的 0）：绘制数字胶囊，超出 `maxCount` 显示 `"$maxCount+"`。
 */
@Composable
fun OrangeBadge(
    count: Int? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = OrangeTheme.colors.badge,
    contentColor: Color = OrangeTheme.colors.onPrimary,
    maxCount: Int = 99,
    showZero: Boolean = false,
    contentDescription: String? = null,
) {
    if (count == null) {
        Box(
            modifier = modifier
                .size(8.dp)
                .then(
                    if (!contentDescription.isNullOrEmpty()) {
                        Modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(containerColor),
        )
    } else if (count < 0 || (count == 0 && !showZero)) {
        return
    } else {
        val safeMax = maxCount.coerceAtLeast(1)
        val text = if (count > safeMax) "$safeMax+" else count.toString()
        val currentDensity = LocalDensity.current
        val cappedDensity = remember(currentDensity) {
            if (currentDensity.fontScale > 1.3f) {
                Density(density = currentDensity.density, fontScale = 1.3f)
            } else {
                currentDensity
            }
        }
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                .then(
                    if (!contentDescription.isNullOrEmpty()) {
                        Modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(containerColor)
                .padding(horizontal = 5.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalDensity provides cappedDensity) {
                BasicText(
                    text = text,
                    maxLines = 1,
                    style = OrangeTheme.typography.caption.copy(
                        color = contentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    ).withTabularNums(),
                )
            }
        }
    }
}
