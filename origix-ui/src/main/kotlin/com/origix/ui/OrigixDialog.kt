package com.origix.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.origixGlass

/**
 * OriginOS 7 对话框（G2 `30.dp` 圆角、`L4` 液态玻璃质感、折叠屏 `_4_fold` 限宽与间距自适应）。
 */
@Composable
fun OrigixDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = onDismissRequest,
    destructiveConfirm: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val colors = OrigixTheme.colors
    val windowInfo = OrigixTheme.windowInfo
    val shape = remember { G2RoundedCornerShape(OrigixSpacing.DialogCornerRadius) }
    val outerMargin = if (windowInfo.isFoldInner) OrigixSpacing.DialogMarginFold else OrigixSpacing.DialogMarginPhone

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = outerMargin)
                .widthIn(max = OrigixSpacing.DialogMaxWidthFold)
                .fillMaxWidth()
                .origixGlass(
                    level = OrigixGlassLevel.L4,
                    shape = shape,
                    cornerRadius = OrigixSpacing.DialogCornerRadius,
                )
                .padding(24.dp),
        ) {
            if (!title.isNullOrEmpty()) {
                BasicText(
                    text = title,
                    style = OrigixTheme.typography.dialogTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(12.dp))
            }

            content()

            if (confirmText != null || dismissText != null) {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (dismissText != null && onDismiss != null) {
                        OrigixButton(
                            text = dismissText,
                            onClick = onDismiss,
                            style = OrigixButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (confirmText != null && onConfirm != null) {
                        OrigixButton(
                            text = confirmText,
                            onClick = onConfirm,
                            style = if (destructiveConfirm) OrigixButtonStyle.Destructive else OrigixButtonStyle.Primary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
