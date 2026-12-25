package com.orange.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme

/**
 * 统一表单项外壳（标题、必填星标、右侧辅助插槽、说明与错误实时播报）。
 * 对齐 `orange-ui-web` `OrangeField` 规范，方便在任意输入框/选择器/开关外层保持统一排版与校验提示。
 */
@Composable
fun OrangeField(
    label: String? = null,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    labelExtra: (@Composable () -> Unit)? = null,
    helperText: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val typography = OrangeTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else ORANGE_DISABLED_ALPHA),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!label.isNullOrEmpty() || labelExtra != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (!label.isNullOrEmpty()) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                            style = typography.caption.merge(
                                TextStyle(
                                    color = colors.textSecondary,
                                    fontWeight = FontWeight.Medium,
                                ),
                            ),
                        )
                        if (required) {
                            Spacer(Modifier.width(3.dp))
                            BasicText(
                                text = "*",
                                style = typography.caption.merge(
                                    TextStyle(
                                        color = colors.destructive,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                                modifier = Modifier.semantics {
                                    // Keep mark lightweight while announcing requirement clearly.
                                    this.liveRegion = LiveRegionMode.Polite
                                },
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (labelExtra != null) {
                    Spacer(Modifier.width(8.dp))
                    labelExtra()
                }
            }
        }

        content()

        when {
            !error.isNullOrEmpty() -> {
                BasicText(
                    text = error,
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = typography.caption.merge(
                        TextStyle(color = colors.destructive),
                    ),
                )
            }
            !helperText.isNullOrEmpty() -> {
                BasicText(
                    text = helperText,
                    modifier = Modifier.padding(horizontal = 2.dp),
                    style = typography.caption.merge(
                        TextStyle(color = colors.textTertiary),
                    ),
                )
            }
        }
    }
}
