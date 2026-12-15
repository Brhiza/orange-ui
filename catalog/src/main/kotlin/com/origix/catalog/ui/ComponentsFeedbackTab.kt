package com.origix.catalog.ui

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
import com.origix.core.theme.OrigixTheme
import com.origix.navigation.OrigixNavHost
import com.origix.navigation.rememberOrigixNavStack
import com.origix.ui.OrigixButton
import com.origix.ui.OrigixButtonStyle
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixEmptyState
import com.origix.ui.OrigixTooltipBox

@Composable
internal fun ComponentsFeedbackTab(
    onOpenDialog: () -> Unit,
    onOpenSheet: () -> Unit,
    onOpenActionSheet: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenImageViewer: () -> Unit,
    onShowSnackbar: () -> Unit,
    onShowToast: () -> Unit,
) {
    val colors = OrigixTheme.colors
    val navStack = rememberOrigixNavStack(0)

    OrigixNavHost(
        state = navStack,
        modifier = Modifier.fillMaxWidth(),
    ) { route ->
        when (route) {
            0 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrigixButton(
                            text = "操作菜单",
                            onClick = onOpenActionSheet,
                            style = OrigixButtonStyle.Primary,
                            modifier = Modifier.weight(1f),
                        )
                        OrigixButton(
                            text = "侧滑抽屉",
                            onClick = onOpenDrawer,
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
                            text = "大图预览",
                            onClick = onOpenImageViewer,
                            style = OrigixButtonStyle.Glass,
                            modifier = Modifier.weight(1f),
                        )
                        OrigixTooltipBox(
                            tooltip = "L4 实时玻璃长按气泡说明",
                            modifier = Modifier.weight(1f),
                        ) {
                            OrigixButton(
                                text = "长按气泡提示",
                                onClick = onShowToast,
                                style = OrigixButtonStyle.Secondary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                OrigixCard(modifier = Modifier.fillMaxWidth()) {
                    BasicText(
                        text = "预测性返回与页面转场栈",
                        style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    Spacer(Modifier.height(6.dp))
                    BasicText(
                        text = "支持 OriginOS 7 视差滑入与系统边缘侧滑跟手预览返回。",
                        style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    Spacer(Modifier.height(12.dp))
                    OrigixButton(
                        text = "进入详情页栈",
                        onClick = { navStack.push(1) },
                        style = OrigixButtonStyle.Primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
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

            1 -> OrigixCard(modifier = Modifier.fillMaxWidth()) {
                BasicText(
                    text = "第 1 级详情页",
                    style = OrigixTheme.typography.toolbarTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = "当前路由深度：${navStack.depth}，可系统侧滑或点击下方返回。",
                    style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OrigixButton(
                        text = "返回上页",
                        onClick = { navStack.pop() },
                        style = OrigixButtonStyle.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    OrigixButton(
                        text = "继续进入第 2 级",
                        onClick = { navStack.push(2) },
                        style = OrigixButtonStyle.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            else -> OrigixCard(modifier = Modifier.fillMaxWidth()) {
                BasicText(
                    text = "第 2 级详情页",
                    style = OrigixTheme.typography.toolbarTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = "已进入三级嵌套页面，可一键回到根页面或逐级退栈。",
                    style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OrigixButton(
                        text = "返回上一级",
                        onClick = { navStack.pop() },
                        style = OrigixButtonStyle.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    OrigixButton(
                        text = "回到根页面",
                        onClick = { navStack.popToRoot() },
                        style = OrigixButtonStyle.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
