package com.origix.catalog.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.navigation.OrigixDrawerState
import com.origix.navigation.OrigixModalDrawer
import com.origix.navigation.OrigixRailSide
import com.origix.ui.OrigixActionSheet
import com.origix.ui.OrigixActionSheetItem
import com.origix.ui.OrigixAvatar
import com.origix.ui.OrigixBottomSheet
import com.origix.ui.OrigixButton
import com.origix.ui.OrigixButtonStyle
import com.origix.ui.OrigixDialog
import com.origix.ui.OrigixDivider
import com.origix.ui.OrigixImageViewer
import com.origix.ui.OrigixListItem
import com.origix.ui.OrigixTag
import com.origix.ui.OrigixTagTone
import com.origix.ui.OrigixTextField

@Composable
internal fun ComponentsOverlays(
    showDialog: Boolean,
    onDismissDialog: () -> Unit,
    dialogNote: String,
    onDialogNoteChange: (String) -> Unit,
    showSheet: Boolean,
    onDismissSheet: () -> Unit,
    showActionSheet: Boolean,
    onDismissActionSheet: () -> Unit,
    selectedActionIndex: Int,
    onSelectActionIndex: (Int) -> Unit,
    drawerState: OrigixDrawerState,
    showImageViewer: Boolean,
    onDismissImageViewer: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val colors = OrigixTheme.colors

    OrigixDialog(
        visible = showDialog,
        onDismissRequest = onDismissDialog,
        title = "OriginOS 7 对话框",
        confirmText = "确认",
        onConfirm = onDismissDialog,
        dismissText = "取消",
        onDismiss = onDismissDialog,
    ) {
        BasicText(
            text = "同窗 L4 实时液态玻璃与 30dp G2 平滑圆角，支持输入键盘自动避让与大屏 420dp 限宽。",
            style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(12.dp))
        OrigixTextField(
            value = dialogNote,
            onValueChange = onDialogNoteChange,
            placeholder = "输入弹窗备注",
            maxLength = 20,
        )
    }

    OrigixBottomSheet(
        visible = showSheet,
        onDismissRequest = onDismissSheet,
        title = "底部面板",
    ) {
        BasicText(
            text = "支持实时背景折射、手势下拉阻尼、软键盘避让与阈值震动关闭。",
            style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(16.dp))
        OrigixButton(
            text = "完成",
            onClick = onDismissSheet,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    OrigixActionSheet(
        visible = showActionSheet,
        onDismissRequest = onDismissActionSheet,
        title = "导出与归档选项",
        subtitle = "选择当前任务包的处理方式",
        items = listOf(
            OrigixActionSheetItem(
                title = "导出诊断日志",
                subtitle = "包含桌面与节点运行日志",
                selected = selectedActionIndex == 0,
                onClick = {
                    onSelectActionIndex(0)
                    onNotify("已选择导出诊断日志")
                },
            ),
            OrigixActionSheetItem(
                title = "生成分享快照",
                selected = selectedActionIndex == 1,
                onClick = {
                    onSelectActionIndex(1)
                    onNotify("已生成分享快照")
                },
            ),
            OrigixActionSheetItem(
                title = "清空本地缓存",
                destructive = true,
                onClick = { onNotify("缓存已重置") },
            ),
        ),
    )

    OrigixModalDrawer(
        drawerState = drawerState,
        side = OrigixRailSide.Start,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BasicText(
                text = "会话历史",
                style = OrigixTheme.typography.toolbarTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            Spacer(Modifier.height(12.dp))
            OrigixListItem(
                title = "OriginOS 7 视觉对标",
                subtitle = "已完成 46 个控件封装",
                selected = true,
                leading = { OrigixAvatar(name = "AI", size = 36.dp) },
                onClick = {
                    drawerState.close()
                    onNotify("已切换会话：OriginOS 7 视觉对标")
                },
            )
            OrigixDivider(startIndent = 48.dp)
            OrigixListItem(
                title = "Fold6 双栏适配方案",
                subtitle = "外屏底栏 + 展开态 Duo 右侧胶囊",
                trailing = { OrigixTag(text = "新", tone = OrigixTagTone.Primary) },
                onClick = {
                    drawerState.close()
                    onNotify("已切换会话：Fold6 双栏适配方案")
                },
            )
            Spacer(Modifier.weight(1f))
            OrigixButton(
                text = "关闭抽屉",
                style = OrigixButtonStyle.Secondary,
                onClick = { drawerState.close() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    OrigixImageViewer(
        visible = showImageViewer,
        onDismissRequest = onDismissImageViewer,
        title = "壁纸预览 · 1/1",
        bottomActions = {
            OrigixTag(text = "双击/双指缩放", tone = OrigixTagTone.Primary)
            OrigixTag(text = "下拉关闭", tone = OrigixTagTone.Neutral)
        },
    ) {
        Canvas(modifier = Modifier.size(300.dp, 420.dp)) {
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF0F77FF), Color(0xFF7B61FF), Color(0xFF10A86B)),
                ),
            )
            drawCircle(
                color = Color(0xFFFFB020).copy(alpha = 0.72f),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.68f, size.height * 0.34f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.24f),
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.32f, size.height * 0.68f),
            )
        }
    }
}
