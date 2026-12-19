package com.orange.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.navigation.OrangeNavHost
import com.orange.navigation.rememberOrangeNavStack
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeEmptyState
import com.orange.ui.OrangeTooltipBox

@Composable
internal fun ComponentsFeedbackTab(
    onOpenDialog: () -> Unit,
    onOpenSheet: () -> Unit,
    onOpenSideSheet: () -> Unit = {},
    onOpenActionSheet: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenImageViewer: () -> Unit,
    onShowSnackbar: () -> Unit,
    onShowToast: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val navStack = rememberOrangeNavStack(0)

    OrangeNavHost(
        state = navStack,
        modifier = Modifier.fillMaxWidth(),
    ) { route ->
        when (route) {
            0 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OrangeCard(modifier = Modifier.fillMaxWidth()) {
                    BasicText(
                        text = "同窗实时液态玻璃浮层",
                        style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrangeButton(
                            text = "玻璃弹窗",
                            onClick = onOpenDialog,
                            style = OrangeButtonStyle.Primary,
                            modifier = Modifier.weight(1f),
                        )
                        OrangeButton(
                            text = "底部面板",
                            onClick = onOpenSheet,
                            style = OrangeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrangeButton(
                            text = "提示条",
                            onClick = onShowSnackbar,
                            style = OrangeButtonStyle.Glass,
                            modifier = Modifier.weight(1f),
                        )
                        OrangeButton(
                            text = "轻提示",
                            onClick = onShowToast,
                            style = OrangeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrangeButton(
                            text = "操作菜单",
                            onClick = onOpenActionSheet,
                            style = OrangeButtonStyle.Primary,
                            modifier = Modifier.weight(1f),
                        )
                        OrangeButton(
                            text = "侧滑抽屉",
                            onClick = onOpenDrawer,
                            style = OrangeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrangeButton(
                            text = "侧边面板",
                            onClick = onOpenSideSheet,
                            style = OrangeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                        OrangeButton(
                            text = "大图预览",
                            onClick = onOpenImageViewer,
                            style = OrangeButtonStyle.Glass,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OrangeTooltipBox(
                        tooltip = "L4 实时玻璃长按气泡说明",
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OrangeButton(
                            text = "长按气泡提示",
                            onClick = onShowToast,
                            style = OrangeButtonStyle.Secondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                OrangeCard(modifier = Modifier.fillMaxWidth()) {
                    BasicText(
                        text = "预测性返回与页面转场栈",
                        style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    Spacer(Modifier.height(6.dp))
                    BasicText(
                        text = "支持 OriginOS 7 视差滑入与系统边缘侧滑跟手预览返回。",
                        style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    Spacer(Modifier.height(12.dp))
                    OrangeButton(
                        text = "进入详情页栈",
                        onClick = { navStack.push(1) },
                        style = OrangeButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OrangeCard(modifier = Modifier.fillMaxWidth()) {
                    OrangeEmptyState(
                        title = "暂无待办数据",
                        description = "下拉可刷新列表或点击下方按钮立即新建条目。",
                        actionText = "新建条目",
                        onAction = onOpenSheet,
                    )
                }
            }

            1 -> OrangeCard(modifier = Modifier.fillMaxWidth()) {
                BasicText(
                    text = "第 1 级详情页",
                    style = OrangeTheme.typography.toolbarTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = "当前路由深度：${navStack.depth}，可系统侧滑或点击下方返回。",
                    style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OrangeButton(
                        text = "返回上页",
                        onClick = { navStack.pop() },
                        style = OrangeButtonStyle.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    OrangeButton(
                        text = "继续进入第 2 级",
                        onClick = { navStack.push(2) },
                        style = OrangeButtonStyle.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            else -> OrangeCard(modifier = Modifier.fillMaxWidth()) {
                BasicText(
                    text = "第 2 级详情页",
                    style = OrangeTheme.typography.toolbarTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = "已进入三级嵌套页面，可一键回到根页面或逐级退栈。",
                    style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OrangeButton(
                        text = "返回上一级",
                        onClick = { navStack.pop() },
                        style = OrangeButtonStyle.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    OrangeButton(
                        text = "回到根页面",
                        onClick = { navStack.popToRoot() },
                        style = OrangeButtonStyle.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
