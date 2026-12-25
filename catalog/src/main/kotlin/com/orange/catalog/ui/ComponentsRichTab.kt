package com.orange.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.navigation.OrangeAdaptiveColumns
import com.orange.ui.OrangeAvatar
import com.orange.ui.OrangeAvatarGroup
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeComposerBar
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeKeyValueRow
import com.orange.ui.OrangeListItem
import com.orange.ui.OrangeOtpField
import com.orange.ui.OrangePagerIndicator
import com.orange.ui.OrangeScrollableTabRow
import com.orange.ui.OrangeSectionHeader
import com.orange.ui.OrangeStatCard
import com.orange.ui.OrangeStatusDot
import com.orange.ui.OrangeStepIndicator
import com.orange.ui.OrangeStepper
import com.orange.ui.OrangeTag
import com.orange.ui.OrangeTagTone
import com.orange.ui.OrangeTextArea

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
    backdropState: OrangeGlassBackdropState? = null,
    onListItemClick: (String) -> Unit,
) {
    val colors = OrangeTheme.colors
    val channels = listOf("全部节点", "模型推理", "日志流", "镜像仓", "证书", "审计", "监控")

    OrangeScrollableTabRow(
        tabs = channels,
        selectedIndex = channelIdx,
        onTabSelected = onChannelChange,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        OrangePagerIndicator(pageCount = channels.size, currentPage = channelIdx)
    }

    OrangeAdaptiveColumns(
        itemCount = 4,
        compactColumns = 2,
        mediumColumns = 2,
        expandedColumns = 4,
        equalRowHeight = true,
    ) { idx ->
        when (idx) {
            0 -> OrangeStatCard(
                title = "在线节点",
                value = "12",
                unit = "台",
                deltaText = "100%",
                deltaTone = OrangeTagTone.Success,
                progress = 1f,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
            1 -> OrangeStatCard(
                title = "GPU 负载",
                value = "68",
                unit = "%",
                deltaText = "正常",
                deltaTone = OrangeTagTone.Primary,
                progress = 0.68f,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
            2 -> OrangeStatCard(
                title = "P99 延迟",
                value = "14",
                unit = "ms",
                deltaText = "-3ms",
                deltaTone = OrangeTagTone.Success,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
            else -> OrangeStatCard(
                title = "待处理告警",
                value = "1",
                unit = "条",
                deltaText = "低风险",
                deltaTone = OrangeTagTone.Warning,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
        }
    }

    OrangeSectionHeader(
        title = "会话与运维列表",
        count = 3,
        actionText = "全览",
        onActionClick = { onListItemClick("已展开全量列表") },
    )

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        OrangeListItem(
            overline = "核心节点 · LAN",
            title = "NAS 主力集群",
            subtitle = "Docker 18 容器运行稳定 · 负载 0.42",
            metaText = "刚刚",
            badgeCount = 2,
            showChevron = true,
            leading = {
                OrangeAvatar(name = "NAS 集群", statusColor = colors.success)
            },
            trailing = {
                OrangeStatusDot(tone = OrangeTagTone.Success, pulsing = true)
            },
            onClick = { onListItemClick("NAS 主力集群") },
        )
        OrangeDivider(startIndent = 54.dp)
        OrangeListItem(
            title = "vivo X Fold6 适配基线",
            subtitle = "OriginOS 7 折叠屏双栏、铰链避让与 120Hz",
            selected = true,
            leading = {
                OrangeAvatar(name = "Fold 6", cornerRadius = 12.dp)
            },
            trailing = {
                OrangeTag(text = "v0.5", tone = OrangeTagTone.Primary)
            },
            onClick = { onListItemClick("Fold6 基线") },
        )
        OrangeDivider(startIndent = 54.dp)
        OrangeListItem(
            title = "协作审批群组",
            subtitle = "共 6 位成员在线",
            leading = {
                OrangeAvatarGroup(names = listOf("Alice", "Bob", "Lin", "Qi", "Zhou", "Chen"))
            },
            trailing = {
                OrangeTag(text = "只读", tone = OrangeTagTone.Neutral, outlined = true)
            },
            onClick = { onListItemClick("协作群组") },
        )
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "发布流水线与参数明细",
            style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
        )
        Spacer(Modifier.height(12.dp))
        OrangeStepIndicator(
            steps = listOf("代码校验", "镜像打包", "灰度验证", "正式上线"),
            currentStep = 2,
        )
        Spacer(Modifier.height(10.dp))
        OrangeDivider()
        OrangeKeyValueRow(label = "制品坐标", value = "io.github.brhiza:0.5.0", monospace = true)
        OrangeDivider()
        OrangeKeyValueRow(label = "运行形态", value = "纯 Compose + AGSL", valueColor = colors.primary)
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "步进器微调（并发数）",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            OrangeStepper(
                value = stepperValue,
                onValueChange = onStepperChange,
                range = 1..32,
            )
        }
        Spacer(Modifier.height(14.dp))
        BasicText(
            text = "动态安全校验码",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(8.dp))
        OrangeOtpField(
            value = otpValue,
            onValueChange = onOtpChange,
            length = 6,
            onComplete = { onListItemClick("校验码输入完成：$it") },
        )
        Spacer(Modifier.height(14.dp))
        OrangeTextArea(
            value = textAreaValue,
            onValueChange = onTextAreaChange,
            label = "多行工单描述",
            placeholder = "输入异常现象或变更说明...",
            maxLength = 120,
        )
    }

    OrangeComposerBar(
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
