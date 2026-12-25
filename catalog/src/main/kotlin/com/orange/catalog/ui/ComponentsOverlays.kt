package com.orange.catalog.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFormFactor
import com.orange.core.theme.OrangeTheme
import com.orange.navigation.OrangeDrawerState
import com.orange.navigation.OrangeModalDrawer
import com.orange.navigation.OrangeRailSide
import com.orange.ui.OrangeActionSheet
import com.orange.ui.OrangeActionSheetItem
import com.orange.ui.OrangeAdaptiveSheet
import com.orange.ui.OrangeAdaptiveSheetPresentation
import com.orange.ui.OrangeAvatar
import com.orange.ui.OrangeBottomSheet
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeDatePickerDialog
import com.orange.ui.OrangeDialog
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeImageViewer
import com.orange.ui.OrangeListItem
import com.orange.ui.OrangeSideSheet
import com.orange.ui.OrangeSwitch
import com.orange.ui.OrangeTag
import com.orange.ui.OrangeTagTone
import com.orange.ui.OrangeTextField
import com.orange.ui.OrangeTimePickerDialog
import com.orange.ui.resolveAdaptiveSheetPresentation

@Composable
internal fun ComponentsOverlays(
    showDialog: Boolean,
    onDismissDialog: () -> Unit,
    dialogNote: String,
    onDialogNoteChange: (String) -> Unit,
    showSheet: Boolean,
    onDismissSheet: () -> Unit,
    showSideSheet: Boolean = false,
    onDismissSideSheet: () -> Unit = {},
    showAdaptiveSheet: Boolean = false,
    onDismissAdaptiveSheet: () -> Unit = {},
    showDateDialog: Boolean = false,
    onDismissDateDialog: () -> Unit = {},
    dateYear: Int = 2026,
    dateMonth: Int = 12,
    dateDay: Int = 16,
    onConfirmDate: (Int, Int, Int) -> Unit = { _, _, _ -> },
    showTimeDialog: Boolean = false,
    onDismissTimeDialog: () -> Unit = {},
    pickerHour: Int = 9,
    pickerMinute: Int = 30,
    onConfirmTime: (Int, Int) -> Unit = { _, _ -> },
    showActionSheet: Boolean,
    onDismissActionSheet: () -> Unit,
    selectedActionIndex: Int,
    onSelectActionIndex: (Int) -> Unit,
    drawerState: OrangeDrawerState,
    showImageViewer: Boolean,
    onDismissImageViewer: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val colors = OrangeTheme.colors
    var preferSideOnFoldable by rememberSaveable { mutableStateOf(true) }
    var adaptiveUseGlass by rememberSaveable { mutableStateOf(true) }
    var adaptiveDragEnabled by rememberSaveable { mutableStateOf(true) }

    OrangeDialog(
        visible = showDialog,
        onDismissRequest = onDismissDialog,
        title = "OriginOS 7 对话框",
        confirmText = "确认",
        onConfirm = onDismissDialog,
        dismissText = "取消",
        onDismiss = onDismissDialog,
    ) {
        val dialogMaxDp = OrangeTheme.windowInfo.adaptiveSpec.dialogMaxWidth.value.toInt()
        BasicText(
            text = "同窗 L4 实时液态玻璃与 30dp G2 平滑圆角，支持输入键盘自动避让与大屏 ${dialogMaxDp}dp 限宽。",
            style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(12.dp))
        OrangeTextField(
            value = dialogNote,
            onValueChange = onDialogNoteChange,
            placeholder = "输入弹窗备注",
            maxLength = 20,
        )
    }

    OrangeBottomSheet(
        visible = showSheet,
        onDismissRequest = onDismissSheet,
        title = "底部面板",
    ) {
        BasicText(
            text = "支持实时背景折射、手势下拉阻尼、软键盘避让与阈值震动关闭。",
            style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(16.dp))
        OrangeButton(
            text = "完成",
            onClick = onDismissSheet,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    OrangeSideSheet(
        visible = showSideSheet,
        onDismissRequest = onDismissSideSheet,
        title = "侧边面板",
        scrollable = true,
    ) {
        val windowInfo = OrangeTheme.windowInfo
        val formLabel = when (windowInfo.formFactor) {
            OrangeFormFactor.PHONE_PORTRAIT -> "手机竖屏"
            OrangeFormFactor.PHONE_LANDSCAPE -> "横屏矮屏"
            OrangeFormFactor.FOLDABLE -> "折叠屏展开"
            OrangeFormFactor.TABLET -> "平板大屏"
        }
        val navLabel = when {
            windowInfo.usePermanentSidebar -> "常驻宽侧栏 + 右下热区"
            windowInfo.useNavigationRail -> if (windowInfo.adaptiveSpec.useCompactNavRail) "紧凑图标侧栏" else "悬浮侧边胶囊"
            else -> "底部悬浮胶囊"
        }
        BasicText(
            text = "适用多端自适应的侧边抽屉面板，支持 L4 玻璃模糊与拖拽关闭。",
            style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(12.dp))
        OrangeListItem(
            title = "当前形态",
            subtitle = formLabel,
            metaText = "${windowInfo.widthDp.value.toInt()}dp",
        )
        OrangeDivider()
        OrangeListItem(
            title = "导航策略",
            subtitle = navLabel,
            metaText = "推荐 ${windowInfo.adaptiveSpec.recommendedColumns} 列",
        )
        Spacer(Modifier.height(16.dp))
        OrangeButton(
            text = "关闭侧边面板",
            style = OrangeButtonStyle.Secondary,
            onClick = onDismissSideSheet,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    OrangeAdaptiveSheet(
        visible = showAdaptiveSheet,
        onDismissRequest = onDismissAdaptiveSheet,
        title = "自适应面板",
        preferBottomSheetOnFoldable = !preferSideOnFoldable,
        useGlass = adaptiveUseGlass,
        dragEnabled = adaptiveDragEnabled,
    ) {
        val windowInfo = OrangeTheme.windowInfo
        val isSidePresentation = resolveAdaptiveSheetPresentation(
            windowInfo = windowInfo,
            presentation = OrangeAdaptiveSheetPresentation.Auto,
            preferBottomSheetOnFoldable = !preferSideOnFoldable,
        ) == OrangeAdaptiveSheetPresentation.SideSheet
        val modeText = if (isSidePresentation) "侧边面板 · 宽屏展开" else "底部面板 · 窄屏单手"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
        ) {
            BasicText(
                text = "当前已自动切换为：$modeText",
                style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
            )
            Spacer(Modifier.height(12.dp))
            OrangeListItem(
                title = "窗口宽度",
                subtitle = if (windowInfo.preferSideSheet) "已达到侧边面板阈值" else "窄屏优先底部弹出",
                metaText = "${windowInfo.widthDp.value.toInt()}dp",
            )
            OrangeDivider()
            OrangeListItem(
                title = "默认策略",
                subtitle = "按宽度与高度自动切换",
                metaText = if (isSidePresentation) "Side" else "Bottom",
            )
            OrangeDivider()
            OrangeListItem(
                title = "折叠屏优先侧边",
                subtitle = "展开态自动停靠右侧",
                trailing = {
                    OrangeSwitch(
                        checked = preferSideOnFoldable,
                        onCheckedChange = { preferSideOnFoldable = it },
                    )
                },
                onClick = { preferSideOnFoldable = !preferSideOnFoldable },
            )
            OrangeDivider()
            OrangeListItem(
                title = "保留实时玻璃",
                subtitle = "启用 L4 背景折射模糊",
                trailing = {
                    OrangeSwitch(
                        checked = adaptiveUseGlass,
                        onCheckedChange = { adaptiveUseGlass = it },
                    )
                },
                onClick = { adaptiveUseGlass = !adaptiveUseGlass },
            )
            OrangeDivider()
            OrangeListItem(
                title = "手势拖曳关闭",
                subtitle = "支持阻尼与震动反馈",
                trailing = {
                    OrangeSwitch(
                        checked = adaptiveDragEnabled,
                        onCheckedChange = { adaptiveDragEnabled = it },
                    )
                },
                onClick = { adaptiveDragEnabled = !adaptiveDragEnabled },
            )
        }
        Spacer(Modifier.height(12.dp))
        if (isSidePresentation) {
            Spacer(Modifier.weight(1f))
        } else {
            Spacer(Modifier.height(4.dp))
        }
        OrangeButton(
            text = "关闭自适应面板",
            style = OrangeButtonStyle.Secondary,
            onClick = onDismissAdaptiveSheet,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    OrangeDatePickerDialog(
        visible = showDateDialog,
        year = dateYear,
        month = dateMonth,
        day = dateDay,
        onDismissRequest = onDismissDateDialog,
        onConfirm = onConfirmDate,
    )

    OrangeTimePickerDialog(
        visible = showTimeDialog,
        hour = pickerHour,
        minute = pickerMinute,
        onDismissRequest = onDismissTimeDialog,
        onConfirm = onConfirmTime,
    )

    OrangeActionSheet(
        visible = showActionSheet,
        onDismissRequest = onDismissActionSheet,
        title = "导出与归档选项",
        subtitle = "选择当前任务包的处理方式",
        items = listOf(
            OrangeActionSheetItem(
                title = "导出诊断日志",
                subtitle = "包含桌面与节点运行日志",
                selected = selectedActionIndex == 0,
                onClick = {
                    onSelectActionIndex(0)
                    onNotify("已选择导出诊断日志")
                },
            ),
            OrangeActionSheetItem(
                title = "生成分享快照",
                selected = selectedActionIndex == 1,
                onClick = {
                    onSelectActionIndex(1)
                    onNotify("已生成分享快照")
                },
            ),
            OrangeActionSheetItem(
                title = "清空本地缓存",
                destructive = true,
                onClick = { onNotify("缓存已重置") },
            ),
        ),
    )

    OrangeModalDrawer(
        drawerState = drawerState,
        side = OrangeRailSide.Start,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BasicText(
                text = "会话历史",
                style = OrangeTheme.typography.toolbarTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            Spacer(Modifier.height(12.dp))
            OrangeListItem(
                title = "OriginOS 7 视觉对标",
                subtitle = "已封装 85+ 零依赖控件",
                selected = true,
                leading = { OrangeAvatar(name = "AI", size = 36.dp) },
                onClick = {
                    drawerState.close()
                    onNotify("已切换会话：OriginOS 7 视觉对标")
                },
            )
            OrangeDivider(startIndent = 48.dp)
            OrangeListItem(
                title = "Fold6 双栏适配方案",
                subtitle = "外屏底栏 + 展开态 Duo 右侧胶囊",
                trailing = { OrangeTag(text = "新", tone = OrangeTagTone.Primary) },
                onClick = {
                    drawerState.close()
                    onNotify("已切换会话：Fold6 双栏适配方案")
                },
            )
            Spacer(Modifier.weight(1f))
            OrangeButton(
                text = "关闭抽屉",
                style = OrangeButtonStyle.Secondary,
                onClick = { drawerState.close() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    OrangeImageViewer(
        visible = showImageViewer,
        onDismissRequest = onDismissImageViewer,
        title = "壁纸预览 · 1/1",
        bottomActions = {
            OrangeTag(text = "双击/双指缩放", tone = OrangeTagTone.Primary)
            OrangeTag(text = "下拉关闭", tone = OrangeTagTone.Neutral)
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
