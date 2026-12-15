package com.origix.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.navigation.OrigixAdaptiveColumns
import com.origix.ui.OrigixAvatar
import com.origix.ui.OrigixAvatarGroup
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixComposerBar
import com.origix.ui.OrigixDivider
import com.origix.ui.OrigixKeyValueRow
import com.origix.ui.OrigixListItem
import com.origix.ui.OrigixOtpField
import com.origix.ui.OrigixPagerIndicator
import com.origix.ui.OrigixScrollableTabRow
import com.origix.ui.OrigixSectionHeader
import com.origix.ui.OrigixStatCard
import com.origix.ui.OrigixStatusDot
import com.origix.ui.OrigixStepIndicator
import com.origix.ui.OrigixStepper
import com.origix.ui.OrigixTag
import com.origix.ui.OrigixTagTone
import com.origix.ui.OrigixTextArea

@Composable
internal fun ComponentsRichTab(
    channelIdx: Int,
    onChannelChange: (Int) -> Unit,
    stepperValue: Int,
    onStepperChange: (Int) -> Unit,
    otpValue: String,
    onOtpChange: (String) -> Unit,
    textAreaValue: String,
    onTextAreaChange: (String) -> Unit,
    composerText: String,
    onComposerTextChange: (String) -> Unit,
    isGenerating: Boolean,
    onSendComposer: () -> Unit,
    onStopComposer: () -> Unit,
    backdropState: OrigixGlassBackdropState? = null,
    onListItemClick: (String) -> Unit,
) {
    val colors = OrigixTheme.colors
    val channels = listOf("全部节点", "模型推理", "日志流", "镜像仓", "证书", "审计", "监控")

    OrigixScrollableTabRow(
        tabs = channels,
        selectedIndex = channelIdx,
        onTabSelected = onChannelChange,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        OrigixPagerIndicator(pageCount = channels.size, currentPage = channelIdx)
    }

    OrigixAdaptiveColumns(itemCount = 4) { idx ->
        when (idx) {
            0 -> OrigixStatCard(
                title = "在线节点",
                value = "12",
                unit = "台",
                deltaText = "100%",
                deltaTone = OrigixTagTone.Success,
                progress = 1f,
            )
            1 -> OrigixStatCard(
                title = "GPU 负载",
                value = "68",
                unit = "%",
                deltaText = "正常",
                deltaTone = OrigixTagTone.Primary,
                progress = 0.68f,
            )
            2 -> OrigixStatCard(
                title = "P99 延迟",
                value = "14",
                unit = "ms",
                deltaText = "-3ms",
                deltaTone = OrigixTagTone.Success,
            )
            else -> OrigixStatCard(
                title = "待处理告警",
                value = "1",
                unit = "条",
                deltaText = "低风险",
                deltaTone = OrigixTagTone.Warning,
            )
        }
    }

    OrigixSectionHeader(
        title = "会话与运维列表",
        count = 3,
        actionText = "全览",
        onActionClick = { onListItemClick("已展开全量列表") },
    )

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        OrigixListItem(
            overline = "核心节点 · LAN",
            title = "NAS 主力集群",
            subtitle = "Docker 18 容器运行稳定 · 负载 0.42",
            metaText = "刚刚",
            badgeCount = 2,
            showChevron = true,
            leading = {
                OrigixAvatar(name = "NAS 集群", statusColor = colors.success)
            },
            trailing = {
                OrigixStatusDot(tone = OrigixTagTone.Success, pulsing = true)
            },
            onClick = { onListItemClick("NAS 主力集群") },
        )
        OrigixDivider(startIndent = 54.dp)
        OrigixListItem(
            title = "vivo X Fold6 适配基线",
            subtitle = "OriginOS 7 折叠屏双栏、铰链避让与 120Hz",
            selected = true,
            leading = {
                OrigixAvatar(name = "Fold 6", cornerRadius = 12.dp)
            },
            trailing = {
                OrigixTag(text = "v0.5", tone = OrigixTagTone.Primary)
            },
            onClick = { onListItemClick("Fold6 基线") },
        )
        OrigixDivider(startIndent = 54.dp)
        OrigixListItem(
            title = "协作审批群组",
            subtitle = "共 6 位成员在线",
            leading = {
                OrigixAvatarGroup(names = listOf("Alice", "Bob", "Lin", "Qi", "Zhou", "Chen"))
            },
            trailing = {
                OrigixTag(text = "只读", tone = OrigixTagTone.Neutral, outlined = true)
            },
            onClick = { onListItemClick("协作群组") },
        )
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "发布流水线与参数明细",
            style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
        )
        Spacer(Modifier.height(12.dp))
        OrigixStepIndicator(
            steps = listOf("代码校验", "镜像打包", "灰度验证", "正式上线"),
            currentStep = 2,
        )
        Spacer(Modifier.height(10.dp))
        OrigixDivider()
        OrigixKeyValueRow(label = "制品坐标", value = "io.github.origix:0.5.0", monospace = true)
        OrigixDivider()
        OrigixKeyValueRow(label = "运行形态", value = "纯 Compose + AGSL", valueColor = colors.primary)
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "步进器微调（并发数）",
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            OrigixStepper(
                value = stepperValue,
                onValueChange = onStepperChange,
                range = 1..32,
            )
        }
        Spacer(Modifier.height(14.dp))
        BasicText(
            text = "动态安全校验码",
            style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(8.dp))
        OrigixOtpField(
            value = otpValue,
            onValueChange = onOtpChange,
            length = 6,
            onComplete = { onListItemClick("校验码输入完成：$it") },
        )
        Spacer(Modifier.height(14.dp))
        OrigixTextArea(
            value = textAreaValue,
            onValueChange = onTextAreaChange,
            label = "多行工单描述",
            placeholder = "输入异常现象或变更说明...",
            maxLength = 120,
        )
    }

    OrigixComposerBar(
        value = composerText,
        onValueChange = onComposerTextChange,
        onSend = onSendComposer,
        isGenerating = isGenerating,
        onStop = onStopComposer,
        placeholder = "向 AI 助手或团队发送消息...",
        backdropState = backdropState,
        modifier = Modifier.padding(top = 2.dp),
    )
}
