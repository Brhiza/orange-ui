package com.origix.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

data class OrigixMenuItem(
    val title: String,
    val subtitle: String? = null,
    val destructive: Boolean = false,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
)

/**
 * OriginOS 7 弹出菜单（G2 `17.dp` 圆角、单行最小高度 `48.dp`、`L4` 液态玻璃质感）。
 */
@Composable
fun OrigixPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OrigixMenuItem>,
    offset: IntOffset = IntOffset.Zero,
) {
    if (!expanded || items.isEmpty()) return
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val shape = remember { G2RoundedCornerShape(OrigixSpacing.PopupMenuCornerRadius) }

    Popup(
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = OrigixSpacing.PopupMenuMinWidth, max = OrigixSpacing.PopupMenuMaxWidth)
                .origixGlass(
                    level = OrigixGlassLevel.L4,
                    shape = shape,
                    cornerRadius = OrigixSpacing.PopupMenuCornerRadius,
                    useLiveBackdrop = false,
                )
                .padding(vertical = 6.dp),
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = OrigixSpacing.PopupMenuItemMinHeight)
                        .origixTouchLight(scene = OrigixTouchLightScene.MENU, shape = shape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                haptics.perform(OrigixHapticType.Click)
                                item.onClick()
                                onDismissRequest()
                            },
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.leadingIcon != null) {
                        item.leadingIcon.invoke()
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = item.title,
                            style = OrigixTheme.typography.listTitle.merge(
                                TextStyle(color = if (item.destructive) colors.destructive else colors.textPrimary),
                            ),
                        )
                        if (!item.subtitle.isNullOrEmpty()) {
                            BasicText(
                                text = item.subtitle,
                                style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                            )
                        }
                    }
                }
                if (index < items.lastIndex) {
                    OrigixDivider(startIndent = 16.dp, endIndent = 16.dp)
                }
            }
        }
    }
}
