package com.orange.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.navigation.OrangeAdaptiveColumns
import com.orange.ui.OrangeAccordion
import com.orange.ui.OrangeAccordionSection
import com.orange.ui.OrangeAudioPlayerBar
import com.orange.ui.OrangeBarChart
import com.orange.ui.OrangeBarDatum
import com.orange.ui.OrangeCallout
import com.orange.ui.OrangeCalloutTone
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeChatBubble
import com.orange.ui.OrangeCodeBlock
import com.orange.ui.OrangeComparisonBar
import com.orange.ui.OrangeDonutChart
import com.orange.ui.OrangeDonutSlice
import com.orange.ui.OrangeFileTile
import com.orange.ui.OrangeFilterBar
import com.orange.ui.OrangeFilterOption
import com.orange.ui.OrangeGauge
import com.orange.ui.OrangeHeatmapGrid
import com.orange.ui.OrangeMediaGrid
import com.orange.ui.OrangeMediaGridItem
import com.orange.ui.OrangeMetricRing
import com.orange.ui.OrangeMultiFilterBar
import com.orange.ui.OrangeNoticeBar
import com.orange.ui.OrangePagination
import com.orange.ui.OrangeReadMoreText
import com.orange.ui.OrangeResultState
import com.orange.ui.OrangeResultTone
import com.orange.ui.OrangeRingMetric
import com.orange.ui.OrangeSectionHeader
import com.orange.ui.OrangeSegmentItem
import com.orange.ui.OrangeTreeNode
import com.orange.ui.OrangeTreeView
import com.orange.ui.OrangeTypingIndicator

@Composable
internal fun ComponentsProTab(
    onNotify: (String) -> Unit,
) {
    val colors = OrangeTheme.colors
    var showNotice by rememberSaveable { mutableStateOf(true) }
    var filterId by rememberSaveable { mutableStateOf("all") }
    var multiFilterIds by remember { mutableStateOf(setOf("charts", "ai")) }
    var selectedBar by rememberSaveable { mutableIntStateOf(4) }
    var isPlaying by rememberSaveable { mutableStateOf(true) }
    var speedIdx by rememberSaveable { mutableIntStateOf(1) }
    var fileProgress by rememberSaveable { mutableFloatStateOf(0.68f) }
    var expandedAccordion by remember { mutableStateOf(setOf("arch")) }
    var expandedTree by remember { mutableStateOf(setOf("orange-ui", "charts")) }
    var selectedTree by rememberSaveable { mutableStateOf("bar") }
    var currentPage by rememberSaveable { mutableIntStateOf(5) }

    val speeds = remember { listOf("1.0x", "1.25x", "1.5x", "2.0x") }
    val filterOptions = remember {
        listOf(
            OrangeFilterOption("all", "全部套件", 20),
            OrangeFilterOption("charts", "图表数据", 6),
            OrangeFilterOption("ai", "AI 对话", 5),
            OrangeFilterOption("media", "媒体文件", 3),
            OrangeFilterOption("nav", "目录导航", 6),
        )
    }
    val barItems = remember(colors) {
        listOf(
            OrangeBarDatum("一", 46f),
            OrangeBarDatum("二", 68f),
            OrangeBarDatum("三", 52f),
            OrangeBarDatum("四", 84f),
            OrangeBarDatum("五", 96f, "96", colors.primary),
            OrangeBarDatum("六", 74f),
            OrangeBarDatum("日", 62f),
        )
    }
    val fourthSeriesColor = if (colors.pageBackground.luminance() < 0.5f) {
        Color(0xFF9B84FF)
    } else {
        Color(0xFF7B61FF)
    }
    val donutSlices = remember(colors, fourthSeriesColor) {
        listOf(
            OrangeDonutSlice("orange-ui", 42f, colors.primary),
            OrangeDonutSlice("navigation", 16f, colors.success),
            OrangeDonutSlice("core/glass", 18f, colors.warning),
            OrangeDonutSlice("preference", 9f, fourthSeriesColor),
        )
    }
    val comparisonSegments = remember(colors, fourthSeriesColor) {
        listOf(
            OrangeSegmentItem("UI 控件", 52f, colors.primary),
            OrangeSegmentItem("可视化", 20f, colors.success),
            OrangeSegmentItem("导航", 18f, colors.warning),
            OrangeSegmentItem("配置", 10f, fourthSeriesColor),
        )
    }
    val ringMetrics = remember(colors) {
        listOf(
            OrangeRingMetric("覆盖率", 0.92f, "85+", colors.primary),
            OrangeRingMetric("可跳过", 1.0f, "100%", colors.success),
            OrangeRingMetric("帧稳态", 0.88f, "120Hz", colors.warning),
        )
    }
    val heatmapLevels = remember {
        listOf(1, 2, 0, 3, 4, 2, 1, 2, 4, 3, 4, 4, 1, 2, 0, 3, 4, 4, 3, 2, 4)
    }
    val accordionSections = remember {
        listOf(
            OrangeAccordionSection(
                id = "arch",
                title = "零 Material 3 依赖纯自研架构",
                summary = "Core · Glass · UI · Navigation · Preference",
                body = "全部 85+ 控件直接基于 Compose Foundation 与 Canvas 实现，G2 连续曲率圆角、触控光影与 Strong Skipping 默认就绪。",
            ),
            OrangeAccordionSection(
                id = "adaptive",
                title = "手机 · 折叠屏 · 平板一次适配",
                summary = "Compact / Medium / Expanded 三态断点",
                body = "同一套组件参数自动响应外屏单栏、折叠屏双栏及平板常驻侧栏与双列图表。",
            ),
        )
    }
    val treeNodes = remember {
        listOf(
            OrangeTreeNode(
                id = "orange-ui",
                label = "orange-ui",
                badge = "85+",
                children = listOf(
                    OrangeTreeNode(
                        id = "charts",
                        label = "OrangeCharts.kt",
                        badge = "3",
                        children = listOf(
                            OrangeTreeNode("bar", "OrangeBarChart"),
                            OrangeTreeNode("donut", "OrangeDonutChart"),
                            OrangeTreeNode("gauge", "OrangeGauge"),
                        ),
                    ),
                    OrangeTreeNode(
                        id = "chat",
                        label = "OrangeChatComponents.kt",
                        badge = "3",
                        children = listOf(
                            OrangeTreeNode("bubble", "OrangeChatBubble"),
                            OrangeTreeNode("typing", "OrangeTypingIndicator"),
                            OrangeTreeNode("code", "OrangeCodeBlock"),
                        ),
                    ),
                    OrangeTreeNode(
                        id = "media",
                        label = "OrangeMediaComponents.kt",
                        badge = "2",
                        children = listOf(
                            OrangeTreeNode("audio", "OrangeAudioPlayerBar"),
                            OrangeTreeNode("file", "OrangeFileTile"),
                        ),
                    ),
                ),
            ),
        )
    }
    val mediaItems = remember(colors) {
        listOf(
            OrangeMediaGridItem("1", "直板主页", "PNG", colors.primary.copy(alpha = 0.14f)),
            OrangeMediaGridItem("2", "折叠分栏", "FOLD", colors.success.copy(alpha = 0.14f)),
            OrangeMediaGridItem("3", "平板侧栏", "PAD", colors.warning.copy(alpha = 0.14f)),
            OrangeMediaGridItem("4", "图表看板", "VIZ", colors.primary.copy(alpha = 0.10f)),
            OrangeMediaGridItem("5", "AI 流式", "CHAT", colors.success.copy(alpha = 0.10f)),
            OrangeMediaGridItem("6", "扩展画廊", "RAW", colors.buttonGrayFill),
        )
    }

    if (showNotice) {
        OrangeNoticeBar(
            text = "Orange UI Pro 套件已新增 20 个零依赖图表、AI 与结构化控件（总计 85+ 组件）",
            onDismiss = { showNotice = false },
        )
    }

    OrangeFilterBar(
        options = filterOptions,
        selectedId = filterId,
        onSelect = {
            filterId = it
            onNotify("已切换筛选：$it")
        },
    )

    if (filterId == "all" || filterId == "charts") {
        OrangeSectionHeader(title = "数据可视化与指标图表", count = 6)
        OrangeAdaptiveColumns(
            itemCount = 2,
            compactColumns = 1,
            mediumColumns = 1,
            expandedColumns = 2,
            equalRowHeight = true,
        ) { idx ->
            if (idx == 0) {
                OrangeCard(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    BasicText(
                        text = "胶囊柱状图（OrangeBarChart）",
                        style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    Spacer(Modifier.height(10.dp))
                    OrangeBarChart(
                        items = barItems,
                        selectedIndex = selectedBar,
                        onBarClick = { selectedBar = it },
                        chartHeight = 128.dp,
                    )
                }
            } else {
                OrangeCard(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    BasicText(
                        text = "多段环形占比（OrangeDonutChart）",
                        style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 178.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        OrangeDonutChart(
                            slices = donutSlices,
                            centerValue = "85+",
                            centerLabel = "已封装控件",
                            ringSize = 148.dp,
                        )
                    }
                }
            }
        }

        OrangeAdaptiveColumns(
            itemCount = 2,
            compactColumns = 1,
            mediumColumns = 1,
            expandedColumns = 2,
            equalRowHeight = true,
        ) { idx ->
            if (idx == 0) {
                OrangeCard(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OrangeGauge(progress = 0.88f, valueText = "88%", label = "硬件加速", gaugeSize = 140.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                BasicText(
                                    text = "构成占比（ComparisonBar）",
                                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                                )
                                OrangeComparisonBar(segments = comparisonSegments)
                            }
                        }
                    }
                }
            } else {
                OrangeCard(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    OrangeMetricRing(metrics = ringMetrics, centerValue = "100%", centerLabel = "可跳过")
                    Spacer(Modifier.height(12.dp))
                    OrangeHeatmapGrid(levels = heatmapLevels, columns = 7)
                }
            }
        }
    }

    if (filterId == "all" || filterId == "ai") {
        OrangeSectionHeader(title = "AI 对话、代码块与富文本", count = 5)
        OrangeCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OrangeChatBubble(text = "帮我为折叠屏与平板生成统一仪表盘。", isOutgoing = true, timestamp = "06:30")
                OrangeChatBubble(
                    text = "已使用 OrangeAdaptiveColumns + OrangeBarChart 组合出零 Material 依赖看板。",
                    isOutgoing = false,
                    senderLabel = "Orange AI",
                    timestamp = "06:31",
                )
                OrangeTypingIndicator()
                OrangeCodeBlock(
                    language = "Kotlin · Compose",
                    code = "OrangeBarChart(items = weeklyStats, selectedIndex = 4)",
                    onCopy = { onNotify("已复制代码片段") },
                )
                OrangeCallout(
                    title = "工程最佳实践提示",
                    body = "自定义数据结构全部标注 @Immutable，确保 Strong Skipping 零不可跳过警告。",
                    tone = OrangeCalloutTone.Info,
                )
                OrangeReadMoreText(
                    text = "Orange UI 将 OriginOS 7 G2 连续曲率、实时玻璃折射、微粒触控震动与 iPhone Duo 双手悬浮导航整合成一套零第三方 UI 依赖的跨尺寸 Compose 组件工程。",
                    collapsedMaxLines = 2,
                )
            }
        }
    }

    if (filterId == "all" || filterId == "media") {
        OrangeSectionHeader(title = "媒体、语音与文件附件", count = 3)
        OrangeAudioPlayerBar(
            title = "OriginOS 7 触控交互设计录播.m4a",
            durationLabel = "02:14 / 03:30",
            progress = 0.64f,
            isPlaying = isPlaying,
            onTogglePlay = { isPlaying = !isPlaying },
            playbackSpeed = speeds[speedIdx],
            onCycleSpeed = { speedIdx = (speedIdx + 1) % speeds.size },
        )
        OrangeFileTile(
            fileName = "orange-ui-0.5.0-alpha03.aar",
            metaLabel = "3.8 MB · Compose Strong Skipping",
            badgeText = "AAR",
            progress = fileProgress,
            actionLabel = if (fileProgress < 1f) "加速" else "完成",
            onActionClick = { fileProgress = if (fileProgress < 1f) 1f else 0.68f },
        )
        OrangeCard(modifier = Modifier.fillMaxWidth()) {
            OrangeMediaGrid(
                items = mediaItems,
                columns = 3,
                totalCount = 12,
                onItemClick = { onNotify("查看图集项 #${it + 1}") },
            )
        }
    }

    if (filterId == "all" || filterId == "nav") {
        OrangeSectionHeader(title = "折叠面板、树形目录、分页与结果页", count = 4)
        OrangeAccordion(
            sections = accordionSections,
            expandedIds = expandedAccordion,
            onToggleSection = { id ->
                expandedAccordion = if (expandedAccordion.contains(id)) expandedAccordion - id else expandedAccordion + id
            },
        )
        OrangeTreeView(
            nodes = treeNodes,
            expandedIds = expandedTree,
            selectedId = selectedTree,
            onToggleExpand = { id ->
                expandedTree = if (expandedTree.contains(id)) expandedTree - id else expandedTree + id
            },
            onSelectNode = { selectedTree = it },
        )
        OrangePagination(
            currentPage = currentPage,
            totalPages = 12,
            onPageChange = { currentPage = it },
        )
        OrangeResultState(
            title = "全部 85+ 组件已就绪",
            description = "已覆盖手机单栏、折叠屏展开双栏及平板侧栏适配。",
            tone = OrangeResultTone.Success,
            primaryActionLabel = "重置页码",
            onPrimaryAction = { currentPage = 1 },
            secondaryActionLabel = "恢复公告",
            onSecondaryAction = { showNotice = true },
        )
        OrangeCard(modifier = Modifier.fillMaxWidth()) {
            BasicText(
                text = "多选筛选胶囊（OrangeMultiFilterBar）",
                style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
            )
            Spacer(Modifier.height(8.dp))
            OrangeMultiFilterBar(
                options = filterOptions.drop(1),
                selectedIds = multiFilterIds,
                onToggle = { id ->
                    multiFilterIds = if (multiFilterIds.contains(id)) multiFilterIds - id else multiFilterIds + id
                },
            )
        }
    }
}
