package com.origix.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

/**
 * OriginOS 7 输入框（圆角填充底色 `#0D000000` / `#26FFFFFF`）。
 */
@Composable
fun OrigixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val shape = remember { G2RoundedCornerShape(14.dp) }
    val textStyle = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .background(colors.inputSurface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(Modifier.width(8.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                BasicText(
                    text = placeholder,
                    style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textHint)),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = textStyle,
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (trailingContent != null) {
            Spacer(Modifier.width(8.dp))
            trailingContent()
        }
    }
}

/**
 * OriginOS 7 液态玻璃胶囊搜索栏（`L1` 材质 + 清除/取消交互）。
 */
@Composable
fun OrigixSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索",
    useGlass: Boolean = true,
    showCancel: Boolean = query.isNotEmpty(),
    onCancel: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = OrigixTheme.colors
    val shape = remember { G2RoundedCornerShape(22.dp) }
    val bgMod = if (useGlass) {
        Modifier.origixGlass(level = OrigixGlassLevel.L1, shape = shape, cornerRadius = 22.dp)
    } else {
        Modifier.background(colors.inputSurface)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(shape)
                .then(bgMod)
                .origixTouchLight(scene = OrigixTouchLightScene.SEARCH_VIEW, shape = shape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    BasicText(
                        text = placeholder,
                        style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textHint)),
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = OrigixTheme.typography.body.merge(TextStyle(color = colors.textPrimary)),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(colors.textTertiary)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onQueryChange("") },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "×",
                        style = OrigixTheme.typography.caption.copy(color = Color.White),
                    )
                }
            }
        }
        AnimatedVisibility(visible = showCancel) {
            BasicText(
                text = "取消",
                style = OrigixTheme.typography.button.merge(TextStyle(color = colors.primary)),
                modifier = Modifier
                    .padding(start = 12.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            onQueryChange("")
                            onCancel?.invoke()
                        },
                    ),
            )
        }
    }
}
