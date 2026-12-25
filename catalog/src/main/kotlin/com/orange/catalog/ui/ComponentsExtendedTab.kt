package com.orange.catalog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.navigation.OrangeAdaptiveColumns
import com.orange.ui.OrangeAtomTile
import com.orange.ui.OrangeBreadcrumb
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeCalendar
import com.orange.ui.OrangeCalendarDate
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeCarousel
import com.orange.ui.OrangeCountdownButton
import com.orange.ui.OrangeDataTable
import com.orange.ui.OrangeHudPill
import com.orange.ui.OrangeIndexBar
import com.orange.ui.OrangeLoadingPill
import com.orange.ui.OrangeNumberPad
import com.orange.ui.OrangeParameterDial
import com.orange.ui.OrangeRatingBar
import com.orange.ui.OrangeSectionHeader
import com.orange.ui.OrangeSparkline
import com.orange.ui.OrangeSwitch
import com.orange.ui.OrangeTableColumn
import com.orange.ui.OrangeTableSortDirection
import com.orange.ui.OrangeTag
import com.orange.ui.OrangeTagInput
import com.orange.ui.OrangeTagTone
import com.orange.ui.OrangeTimeline
import com.orange.ui.OrangeTimelineItem
import com.orange.ui.OrangeTimelineNodeStatus

@Composable
internal fun ComponentsExtendedTab(
    onOpenLoadingOverlay: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val colors = OrangeTheme.colors
    var focusModeActive by rememberSaveable { mutableStateOf(true) }
    var turboModeActive by rememberSaveable { mutableStateOf(false) }

    var breadcrumbDepth by rememberSaveable { mutableIntStateOf(4) }
    val breadcrumbAll = remember { listOf("Orange UI", "组件模块", "扩展套件", "数据与工具") }

    var calYear by rememberSaveable { mutableIntStateOf(2026) }
    var calMonth by rememberSaveable { mutableIntStateOf(12) }
    var calStart by remember { mutableStateOf(OrangeCalendarDate(2026, 12, 14)) }
    var calEnd by remember { mutableStateOf(OrangeCalendarDate(2026, 12, 18)) }
    var dialSelected by rememberSaveable { mutableStateOf(true) }
    var dialValue by rememberSaveable { mutableFloatStateOf(0.45f) }

    var rating by rememberSaveable { mutableFloatStateOf(4.5f) }
    var countdownRunning by rememberSaveable { mutableStateOf(false) }
    var tags by remember { mutableStateOf(listOf("Compose", "OriginOS 7", "AGSL")) }
    var padInput by rememberSaveable { mutableStateOf("2026") }
    var indexSelected by rememberSaveable { mutableIntStateOf(2) }
    var sortCol by rememberSaveable { mutableIntStateOf(1) }
    var sortDir by rememberSaveable { mutableStateOf(OrangeTableSortDirection.Descending) }

    val letters = remember { listOf("A", "B", "C", "F", "G", "L", "O", "T", "Z") }
    val sparkValues = remember { listOf(42f, 54f, 49f, 68f, 64f, 82f, 79f, 94f) }

    val timelineItems = remember {
        listOf(
            OrangeTimelineItem("词法与动态取色校验", "06:10", "orangeColorSchemeFromSeed 生成浅黑双版", OrangeTimelineNodeStatus.Completed),
            OrangeTimelineItem("AGSL 液态玻璃着色器预热", "06:14", "高画质 1.0x 采样稳定在 120Hz", OrangeTimelineNodeStatus.Active),
            OrangeTimelineItem("GitHub Pages 自动构建发布", "待执行", "合并至 main 后触发部署流水线", OrangeTimelineNodeStatus.Pending),
        )
    }

    val columns = remember {
        listOf(
            OrangeTableColumn("模块", width = 132.dp, sortable = true),
            OrangeTableColumn("组件数", width = 90.dp, sortable = true),
            OrangeTableColumn("稳定性", width = 104.dp),
            OrangeTableColumn("状态", width = 88.dp),
        )
    }
    val rawRows = remember {
        listOf(
            listOf("orange-ui", "55+", "100% Skip", "稳定"),
            listOf("orange-navigation", "12", "100% Skip", "稳定"),
            listOf("orange-core", "14", "100% Skip", "稳定"),
            listOf("orange-preference", "12", "100% Skip", "稳定"),
        )
    }
    val sortedRows = remember(rawRows, sortCol, sortDir) {
        if (sortDir == OrangeTableSortDirection.None || sortCol !in 0..1) {
            rawRows
        } else {
            rawRows.sortedWith { a, b ->
                val cmp = if (sortCol == 1) {
                    (a[1].toIntOrNull() ?: 0).compareTo(b[1].toIntOrNull() ?: 0)
                } else {
                    a[0].compareTo(b[0])
                }
                if (sortDir == OrangeTableSortDirection.Ascending) cmp else -cmp
            }
        }
    }

    OrangeAdaptiveColumns(
        itemCount = 2,
        compactColumns = 1,
        mediumColumns = 2,
        expandedColumns = 2,
        equalRowHeight = true,
    ) { idx ->
        if (idx == 0) {
            OrangeAtomTile(
                title = "原子组件 · 实时帧率",
                value = if (focusModeActive) "120 Hz" else "60 Hz",
                subtitle = "1500/0.50 弹簧 · 点击开关调节",
                active = focusModeActive,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                trailing = {
                    OrangeSwitch(
                        checked = focusModeActive,
                        onCheckedChange = { focusModeActive = it },
                    )
                },
                onClick = { focusModeActive = !focusModeActive },
            ) {
                OrangeSparkline(
                    values = if (focusModeActive) sparkValues else listOf(60f, 58f, 60f, 59f, 60f, 60f),
                    height = 48.dp,
                )
            }
        } else {
            OrangeAtomTile(
                title = "原子组件 · 加载遮罩",
                value = if (turboModeActive) "已预加载" else "待触发",
                subtitle = "支持同窗 L4 模糊与 Esc 退层",
                active = turboModeActive,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                trailing = {
                    Box(
                        modifier = Modifier.height(48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        OrangeTag(text = "L4 Glass", tone = OrangeTagTone.Primary)
                    }
                },
                onClick = {
                    turboModeActive = true
                    onOpenLoadingOverlay()
                },
            ) {
                OrangeButton(
                    text = "唤起全局加载遮罩",
                    style = OrangeButtonStyle.Glass,
                    onClick = onOpenLoadingOverlay,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "路径面包屑（OrangeBreadcrumb）",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(6.dp))
        OrangeBreadcrumb(
            items = breadcrumbAll.take(breadcrumbDepth),
            onItemClick = { clicked ->
                breadcrumbDepth = (clicked + 1).coerceAtLeast(1)
                if (breadcrumbDepth < breadcrumbAll.size) {
                    onNotify("已返回至 ${breadcrumbAll[clicked]}")
                }
            },
        )
        if (breadcrumbDepth < breadcrumbAll.size) {
            Spacer(Modifier.height(6.dp))
            OrangeButton(
                text = "恢复完整路径",
                style = OrangeButtonStyle.Secondary,
                onClick = { breadcrumbDepth = breadcrumbAll.size },
            )
        }
    }

    OrangeSectionHeader(title = "月历区间选与数据表", count = 2)

    OrangeAdaptiveColumns(
        itemCount = 2,
        compactColumns = 1,
        mediumColumns = 1,
        expandedColumns = 2,
        equalRowHeight = true,
    ) { col ->
        if (col == 0) {
            OrangeCalendar(
                year = calYear,
                month = calMonth,
                onMonthChange = { y, m ->
                    calYear = y
                    calMonth = m
                },
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                rangeStart = calStart,
                rangeEnd = calEnd,
                markedDays = setOf(10, 16, 24),
                onDateClick = { date ->
                    if (calStart != calEnd) {
                        calStart = date
                        calEnd = date
                    } else if (date < calStart) {
                        calEnd = calStart
                        calStart = date
                    } else {
                        calEnd = date
                    }
                    onNotify("已选择 ${date.year}-${date.month}-${date.day}")
                },
            )
        } else {
            OrangeDataTable(
                columns = columns,
                rows = sortedRows,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                sortColumnIndex = sortCol,
                sortDirection = sortDir,
                onColumnClick = { clickedCol ->
                    if (sortCol == clickedCol) {
                        sortDir = when (sortDir) {
                            OrangeTableSortDirection.Descending -> OrangeTableSortDirection.Ascending
                            OrangeTableSortDirection.Ascending -> OrangeTableSortDirection.None
                            OrangeTableSortDirection.None -> OrangeTableSortDirection.Descending
                        }
                    } else {
                        sortCol = clickedCol
                        sortDir = OrangeTableSortDirection.Descending
                    }
                },
                onRowClick = { rowIdx ->
                    onNotify("选中模块：${sortedRows[rowIdx][0]}")
                },
            )
        }
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "评分条 · ${rating} 分",
                    style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(8.dp))
                OrangeRatingBar(
                    rating = rating,
                    onRatingChange = { rating = it },
                )
            }
            Spacer(Modifier.width(12.dp))
            OrangeCountdownButton(
                counting = countdownRunning,
                totalSeconds = 15,
                onClick = { countdownRunning = true },
                onFinished = { countdownRunning = false },
            )
        }
    }

    OrangeTagInput(
        tags = tags,
        onTagsChange = { tags = it },
    )

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        OrangeTimeline(items = timelineItems)
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BasicText(
                    text = "字母快速定位条（OrangeIndexBar）",
                    style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                BasicText(
                    text = "当前定位分组：${letters.getOrElse(indexSelected) { "A" }}（点按或纵向滑动右侧字母）",
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
            }
            Spacer(Modifier.width(12.dp))
            OrangeIndexBar(
                letters = letters,
                selectedIndex = indexSelected,
                onSelect = { idx, letter ->
                    indexSelected = idx
                    onNotify("定位分组：$letter")
                },
            )
        }
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "安全数字键盘 · 当前输入：${padInput.ifEmpty { "空" }}",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(10.dp))
        OrangeNumberPad(
            onDigitClick = { d -> if (padInput.length < 8) padInput += d },
            onBackspaceClick = { if (padInput.isNotEmpty()) padInput = padInput.dropLast(1) },
            onClearClick = { padInput = "" },
            confirmText = "确认数字",
            onConfirmClick = { onNotify("确认输入：$padInput") },
        )
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "轮播容器、HUD 胶囊与参数旋钮",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(10.dp))
        OrangeCarousel(pageCount = 3, height = 104.dp) { page ->
            val bg = when (page) {
                0 -> colors.primary.copy(alpha = 0.14f)
                1 -> colors.success.copy(alpha = 0.14f)
                else -> colors.warning.copy(alpha = 0.16f)
            }
            Box(
                modifier = Modifier.fillMaxSize().background(bg),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = "卡片轮播页 #${page + 1}",
                    style = OrangeTheme.typography.toolbarTitleCompact.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeHudPill(text = "100% · 120Hz", onClick = { onNotify("重置视图比例") })
            OrangeLoadingPill(text = "同步中", onCancel = { onNotify("已取消同步") })
            Spacer(Modifier.weight(1f))
            OrangeParameterDial(
                label = "对比度",
                valueFraction = dialValue,
                valueText = "${(dialValue * 100).toInt()}%",
                selected = dialSelected,
                isModified = dialValue != 0f,
                onClick = { dialSelected = !dialSelected },
                onDoubleTapReset = { dialValue = 0f },
                icon = { tint ->
                    Box(modifier = Modifier.width(10.dp).height(10.dp).background(tint))
                },
            )
        }
    }
}
