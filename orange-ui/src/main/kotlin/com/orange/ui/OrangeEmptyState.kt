package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme

/**
 * OriginOS 7 空状态缺省页组件（对标 `VBlankView`）。
 */
@Composable
fun OrangeEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    actionStyle: OrangeButtonStyle = OrangeButtonStyle.Secondary,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                CompositionLocalProvider(LocalOrangeContentColor provides colors.textTertiary) {
                    icon()
                }
            } else {
                Canvas(modifier = Modifier.size(56.dp)) {
                    val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawRoundRect(
                        color = colors.textTertiary,
                        topLeft = Offset(size.width * 0.16f, size.height * 0.22f),
                        size = Size(size.width * 0.68f, size.height * 0.56f),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        style = stroke,
                    )
                    drawLine(
                        color = colors.primary.copy(alpha = 0.75f),
                        start = Offset(size.width * 0.32f, size.height * 0.45f),
                        end = Offset(size.width * 0.68f, size.height * 0.45f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = colors.textTertiary,
                        start = Offset(size.width * 0.32f, size.height * 0.58f),
                        end = Offset(size.width * 0.54f, size.height * 0.58f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            BasicText(
                text = title,
                style = OrangeTheme.typography.toolbarTitleCompact.merge(
                    TextStyle(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    ),
                ),
            )

            if (!description.isNullOrEmpty()) {
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = description,
                    style = OrangeTheme.typography.listSummary.merge(
                        TextStyle(
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                        ),
                    ),
                )
            }

            if (!actionText.isNullOrEmpty() && onAction != null) {
                Spacer(Modifier.height(16.dp))
                OrangeButton(
                    text = actionText,
                    onClick = onAction,
                    style = actionStyle,
                )
            }
            if (!secondaryActionText.isNullOrEmpty() && onSecondaryAction != null) {
                Spacer(Modifier.height(8.dp))
                OrangeButton(
                    text = secondaryActionText,
                    onClick = onSecondaryAction,
                    style = OrangeButtonStyle.Outlined,
                )
            }
        }
    }
}
