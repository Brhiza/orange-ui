package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

private val AvatarPalette = listOf(
    Color(0xFF0F77FF),
    Color(0xFF10A86B),
    Color(0xFF7B61FF),
    Color(0xFFE68A00),
    Color(0xFFE53955),
    Color(0xFF0097A7),
    Color(0xFF3F51B5),
)

private fun firstCodePoint(text: String): Int =
    if (text.isEmpty()) 0 else text.codePointAt(0)

private fun codePointString(cp: Int): String =
    String(Character.toChars(cp))

private fun extractCodePoints(text: String): List<Int> {
    val result = ArrayList<Int>(text.length)
    var i = 0
    while (i < text.length) {
        val cp = text.codePointAt(i)
        result.add(cp)
        i += Character.charCount(cp)
    }
    return result
}

internal fun resolveAvatarMonogram(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    val codePoints = extractCodePoints(trimmed)

    // Match orange-ui-web v0.4.0: Han names prefer the trailing 2 Han characters ("张小明" -> "小明", "Dr. 张三" -> "张三").
    val hanChars = codePoints.filter { Character.UnicodeScript.of(it) == Character.UnicodeScript.HAN }
    if (hanChars.isNotEmpty()) {
        val chosen = if (hanChars.size <= 2) hanChars else hanChars.takeLast(2)
        return buildString {
            chosen.forEach { append(codePointString(it)) }
        }
    }

    // Unicode letter/digit words ("Alice Bob" -> "AB", "Élodie Martin" -> "ÉM", "Alice" -> "AL").
    val words = mutableListOf<List<Int>>()
    var current = mutableListOf<Int>()
    for (cp in codePoints) {
        if (Character.isLetterOrDigit(cp)) {
            current.add(cp)
        } else if (current.isNotEmpty()) {
            words.add(current)
            current = mutableListOf()
        }
    }
    if (current.isNotEmpty()) words.add(current)

    if (words.size >= 2) {
        return "${codePointString(words[0][0]).uppercase()}${codePointString(words[1][0]).uppercase()}"
    }
    if (words.size == 1) {
        return buildString {
            words[0].take(2).forEach { append(codePointString(it).uppercase()) }
        }
    }
    return codePointString(codePoints[0]).uppercase()
}

internal fun resolveAvatarColor(seed: String): Color {
    if (seed.isEmpty()) return AvatarPalette.first()
    val idx = (seed.hashCode() and 0x7FFFFFFF) % AvatarPalette.size
    return AvatarPalette[idx]
}

/**
 * OriginOS 7 头像组件（零外部图片依赖）：
 * - 默认圆形，传 `cornerRadius` 可切换为 G2 平滑圆角方形；
 * - 未传自定义 [content] 时根据 [name] 自动生成高可读单/双字（兼容 Emoji 代理对）与和谐背景色；
 * - 支持右下角在线/运行态状态点 [statusColor]。
 */
@Composable
fun OrangeAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    cornerRadius: Dp? = null,
    backgroundColor: Color? = null,
    contentColor: Color = Color.White,
    statusColor: Color? = null,
    contentDescription: String? = name,
    content: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val shape: Shape = remember(cornerRadius) {
        if (cornerRadius == null) CircleShape else G2RoundedCornerShape(cornerRadius)
    }
    val resolvedBg = backgroundColor ?: remember(name) { resolveAvatarColor(name) }
    val needsMonogram = content == null
    val monogram = remember(name, needsMonogram) {
        if (needsMonogram) resolveAvatarMonogram(name) else ""
    }
    val dotSize = (size * 0.26f).coerceIn(8.dp, 13.dp)

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (!contentDescription.isNullOrEmpty()) {
                    Modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
    ) {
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
                    style = OrangeTheme.typography.button.merge(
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
fun OrangeAvatarGroup(
    names: List<String>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 4,
    size: Dp = 30.dp,
    ringColor: Color = OrangeTheme.colors.cardSurface,
) {
    if (names.isEmpty()) return
    val colors = OrangeTheme.colors
    val visibleCount = maxVisible.coerceAtLeast(1)
    val visibleNames = names.take(visibleCount)
    val overflow = names.size - visibleNames.size
    val overlap = (-size * 0.25f)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(overlap),
    ) {
        visibleNames.forEachIndexed { idx, name ->
            OrangeAvatar(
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
                    .size(size)
                    .clip(CircleShape)
                    .background(colors.buttonGrayFill)
                    .border(1.5.dp, ringColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = if (overflow > 99) "99+" else "+$overflow",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(
                            color = colors.textPrimary,
                            fontSize = (size.value * 0.32f).coerceIn(9f, 13f).sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            }
        }
    }
}
