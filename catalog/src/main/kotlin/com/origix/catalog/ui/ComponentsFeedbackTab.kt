package com.origix.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixButton
import com.origix.ui.OrigixButtonStyle
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixEmptyState

@Composable
internal fun ComponentsFeedbackTab(
    onOpenDialog: () -> Unit,
    onOpenSheet: () -> Unit,
    onShowSnackbar: () -> Unit,
    onShowToast: () -> Unit,
) {
    val colors = OrigixTheme.colors

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "同窗实时液态玻璃浮层",
            style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OrigixButton(
                text = "玻璃弹窗",
                onClick = onOpenDialog,
                style = OrigixButtonStyle.Primary,
                modifier = Modifier.weight(1f),
            )
            OrigixButton(
                text = "底部面板",
                onClick = onOpenSheet,
                style = OrigixButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OrigixButton(
                text = "提示条",
                onClick = onShowSnackbar,
                style = OrigixButtonStyle.Glass,
                modifier = Modifier.weight(1f),
            )
            OrigixButton(
                text = "轻提示",
                onClick = onShowToast,
                style = OrigixButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            )
        }
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        OrigixEmptyState(
            title = "暂无待办数据",
            description = "下拉可刷新列表或点击下方按钮立即新建条目。",
            actionText = "新建条目",
            onAction = onOpenSheet,
        )
    }
}
