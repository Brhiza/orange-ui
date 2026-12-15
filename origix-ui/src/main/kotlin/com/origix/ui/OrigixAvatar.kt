package com.origix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import kotlin.math.abs

private val AvatarPalette = listOf(
    Color(0xFF0F77FF),
    Color(0xFF10A86B),
    Color(0xFF7B61FF),
    Color(0xFFE68A00),
    Color(0xFFE53955),
    Color(0xFF0097A7),
    Color(0xFF3F51B5),
)

internal fun resolveAvatarMonogram(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    val words = trimmed.split(' ').filter { it.isNotEmpty() }
    val firstChar = words[0].first()
    return if (words.size >= 2 && firstChar.code in 0x20..0x7E && words[1].first().code in 0x20..0x7E) {
        "${firstChar.uppercaseChar()}${words[1].first().uppercaseChar()}"
    } else {
        firstChar.uppercaseChar().toString()
    }
}

internal fun resolveAvatarColor(seed: String): Color {
    if (seed.isEmpty()) return AvatarPalette.first()
    val idx = abs(seed.hashCode()) % AvatarPalette.size
    return AvatarPalette[idx]
}

/**
 * OriginOS 7 头像组件（零外部图片依赖）：
 * - 默认圆形，传 `cornerRadius` 可切换为 G2 平滑圆角方形；
 * - 未传自定义 [content] 时根据 [name] 自动生成高可读单/双字与和谐背景色；
 * - 支持右下角在线/运行态状态点 [statusColor]。
 */
@Composable
fun OrigixAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    cornerRadius: Dp? = null,
    backgroundColor: Color? = null,
    contentColor: Color = Color.White,
    statusColor: Color? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val shape: Shape = remember(cornerRadius) {
        if (cornerRadius == null) CircleShape else G2RoundedCornerShape(cornerRadius)
    }
    val resolvedBg = backgroundColor ?: remember(name) { resolveAvatarColor(name) }
    val monogram = remember(name) { resolveAvatarMonogram(name) }
    val dotSize = (size * 0.26f).coerceIn(8.dp, 13.dp)

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(resolvedBg),
            contentAlignment = Alignment.Center,
        ) {
            if (content != null) {
                content()
            } else {
                BasicText(
                    text = monogram,
                    style = OrigixTheme.typography.button.merge(
                        TextStyle(
                            color = contentColor,
                            fontSize = (size.value * 0.36f).coerceIn(11f, 22f).sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }
        }

        if (statusColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(colors.cardSurface)
                    .border(width = 1.5.dp, color = colors.cardSurface, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size((dotSize - 3.dp).coerceAtLeast(5.dp))
                        .clip(CircleShape)
                        .background(statusColor),
                )
            }
        }
    }
}

/**
 * 叠放头像组，超出 [maxVisible] 自动展示 `+N` 汇总胶囊。
 */
@Composable
fun OrigixAvatarGroup(
    names: List<String>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    size: Dp = 30.dp,
    ringColor: Color = OrigixTheme.colors.cardSurface,
) {
    if (names.isEmpty()) return
    val colors = OrigixTheme.colors
    val visibleCount = maxVisible.coerceAtLeast(1)
    val visibleNames = names.take(visibleCount)
    val overflow = names.size - visibleNames.size

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((-8).dp),
    ) {
        visibleNames.forEachIndexed { idx, name ->
            OrigixAvatar(
                name = name,
                size = size,
                modifier = Modifier
                    .zIndex((visibleNames.size - idx).toFloat())
                    .border(1.5.dp, ringColor, CircleShape),
            )
        }
        if (overflow > 0) {
            Box(
                modifier = Modifier
                    .offset(x = 0.dp)
                    .size(size)
                    .clip(CircleShape)
                    .background(colors.buttonGrayFill)
                    .border(1.5.dp, ringColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = "+$overflow",
                    style = OrigixTheme.typography.caption.merge(
                        TextStyle(
                            color = colors.textPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }
        }
    }
}
