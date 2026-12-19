package com.orange.catalog.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeBadge
import com.orange.ui.OrangeBannerTip
import com.orange.ui.OrangeBannerTone
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeCheckbox
import com.orange.ui.OrangeCircularProgressIndicator
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeExpandableCard
import com.orange.ui.OrangeExtendedFloatingActionButton
import com.orange.ui.OrangeFilterChip
import com.orange.ui.OrangeFloatingActionButton
import com.orange.ui.OrangeFloatingToolbar
import com.orange.ui.OrangeIconButton
import com.orange.ui.OrangeLinearProgressIndicator
import com.orange.ui.OrangeRadioButton
import com.orange.ui.OrangeRangeSlider
import com.orange.ui.OrangeSearchBar
import com.orange.ui.OrangeSkeletonCard
import com.orange.ui.OrangeSlider
import com.orange.ui.OrangeSplitButton
import com.orange.ui.OrangeSwipeAction
import com.orange.ui.OrangeSwipeActionRow
import com.orange.ui.OrangeSwitch
import com.orange.ui.OrangeTextField
import com.orange.ui.OrangeToolbarAction
import com.orange.ui.OrangeTriStateCheckbox
import kotlin.math.roundToInt

@Composable
internal fun ComponentsBasicTab(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showBanner: Boolean,
    onDismissBanner: () -> Unit,
    onBannerAction: () -> Unit,
    selectedChipIdx: Int,
    onSelectChip: (Int) -> Unit,
    switchA: Boolean,
    onSwitchAChange: (Boolean) -> Unit,
    switchB: Boolean,
    onSwitchBChange: (Boolean) -> Unit,
    checkA: Boolean,
    onCheckAChange: (Boolean) -> Unit,
    radioIdx: Int,
    onRadioIdxChange: (Int) -> Unit,
    sliderVal: Float,
    onSliderValChange: (Float) -> Unit,
    gearVal: Float,
    onGearValChange: (Float) -> Unit,
    rangeVal: ClosedFloatingPointRange<Float>,
    onRangeValChange: (ClosedFloatingPointRange<Float>) -> Unit,
    textValue: String,
    onTextValueChange: (String) -> Unit,
    passwordValue: String,
    onPasswordValueChange: (String) -> Unit,
    cardExpanded: Boolean,
    onCardExpandedChange: (Boolean) -> Unit,
    showSkeleton: Boolean,
    onShowSkeletonChange: (Boolean) -> Unit,
    swipePinned: Boolean,
    onTogglePin: () -> Unit,
    onOpenDialog: () -> Unit,
    onOpenSheet: () -> Unit,
    onToolbarAction: (String) -> Unit,
) {
    val colors = OrangeTheme.colors
    var triState by remember { mutableStateOf(ToggleableState.Indeterminate) }
    var buttonLoading by remember { mutableStateOf(false) }

    OrangeSearchBar(
        query = searchQuery,
        onQueryChange = onSearchQueryChange,
        placeholder = "搜索控件",
        leadingIcon = {
            Image(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.textTertiary),
                modifier = Modifier.size(18.dp),
            )
        },
    )

    if (showBanner) {
        OrangeBannerTip(
            title = "下拉列表体验",
            message = "支持阻尼下拉刷新、越界回弹与实时进度联动。",
            tone = OrangeBannerTone.Info,
            actionText = "弹窗",
            onAction = onBannerAction,
            onDismiss = onDismissBanner,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("玻璃材质", "弹簧动效", "折叠适配").forEachIndexed { idx, label ->
            OrangeFilterChip(
                label = label,
                selected = selectedChipIdx == idx,
                onSelectedChange = { onSelectChip(idx) },
            )
        }
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "按钮与悬浮工具栏",
            style = OrangeTheme.typography.sectionHeader.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OrangeButton(
                text = "主按钮",
                onClick = onOpenDialog,
                style = OrangeButtonStyle.Primary,
                modifier = Modifier.weight(1f),
            )
            OrangeButton(
                text = "次按钮",
                onClick = onOpenSheet,
                style = OrangeButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeButton(
                text = "危险",
                onClick = { onToolbarAction("已触发危险操作演示") },
                style = OrangeButtonStyle.Destructive,
                modifier = Modifier.weight(1f),
            )
            OrangeButton(
                text = "玻璃",
                onClick = { onToolbarAction("已点击玻璃按钮") },
                style = OrangeButtonStyle.Glass,
                modifier = Modifier.weight(1f),
            )
            Box {
                OrangeIconButton(onClick = { onToolbarAction("打开消息通知") }, useGlass = false) {
                    Image(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "消息通知",
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                        modifier = Modifier.size(18.dp),
                    )
                }
                OrangeBadge(
                    count = 12,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp),
                )
            }
            Box {
                OrangeIconButton(onClick = { onToolbarAction("打开分享") }, useGlass = false) {
                    Image(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "分享",
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                        modifier = Modifier.size(18.dp),
                    )
                }
                OrangeBadge(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = (-1).dp, y = 1.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeButton(
                text = "描边",
                onClick = { buttonLoading = !buttonLoading },
                style = OrangeButtonStyle.Outlined,
                loading = buttonLoading,
                modifier = Modifier.weight(1f),
            )
            OrangeButton(
                text = "幽灵",
                onClick = { onToolbarAction("已点击幽灵按钮") },
                style = OrangeButtonStyle.Ghost,
                modifier = Modifier.weight(1f),
            )
            OrangeSplitButton(
                text = "导出",
                onPrimaryClick = { onToolbarAction("立即导出") },
                onSecondaryClick = { onToolbarAction("展开更多导出项") },
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeFloatingActionButton(
                onClick = { onToolbarAction("点击 FAB") },
                size = 44.dp,
            ) {
                Image(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "新建",
                    colorFilter = ColorFilter.tint(colors.onPrimary),
                    modifier = Modifier.size(20.dp),
                )
            }
            OrangeExtendedFloatingActionButton(
                text = "新建任务",
                icon = {
                    Image(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.onPrimary),
                        modifier = Modifier.size(18.dp),
                    )
                },
                onClick = { onToolbarAction("点击扩展 FAB") },
            )
        }
        Spacer(Modifier.height(14.dp))
        OrangeFloatingToolbar(
            actions = listOf(
                OrangeToolbarAction(
                    label = "编辑",
                    icon = {
                        Image(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.textPrimary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = { onToolbarAction("编辑") },
                ),
                OrangeToolbarAction(
                    label = "复制",
                    icon = {
                        Image(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.textPrimary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = { onToolbarAction("复制") },
                ),
                OrangeToolbarAction(
                    label = "分享",
                    icon = {
                        Image(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.primary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = { onToolbarAction("分享") },
                ),
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "环形拇指开关",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            OrangeSwitch(checked = switchA, onCheckedChange = onSwitchAChange)
        }
        Spacer(Modifier.height(10.dp))
        OrangeDivider()
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "复选与单选",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OrangeCheckbox(checked = checkA, onCheckedChange = onCheckAChange)
                OrangeTriStateCheckbox(
                    state = triState,
                    onClick = {
                        triState = when (triState) {
                            ToggleableState.Off -> ToggleableState.Indeterminate
                            ToggleableState.Indeterminate -> ToggleableState.On
                            ToggleableState.On -> ToggleableState.Off
                        }
                    },
                )
                OrangeRadioButton(selected = radioIdx == 0, onClick = { onRadioIdxChange(0) })
                OrangeRadioButton(selected = radioIdx == 1, onClick = { onRadioIdxChange(1) })
                OrangeSwitch(checked = switchB, onCheckedChange = onSwitchBChange)
            }
        }
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "进度与滑块：${(sliderVal * 100).roundToInt()}%",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(6.dp))
        OrangeLinearProgressIndicator(progress = sliderVal)
        Spacer(Modifier.height(10.dp))
        OrangeSlider(value = sliderVal, onValueChange = onSliderValChange)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeCircularProgressIndicator(progress = sliderVal, size = 26.dp)
            Spacer(Modifier.width(12.dp))
            OrangeCircularProgressIndicator(size = 26.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "档位齿轮滑块：${(gearVal * 4).roundToInt() + 1} 档",
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
                OrangeSlider(value = gearVal, onValueChange = onGearValChange, steps = 3)
            }
        }
        Spacer(Modifier.height(10.dp))
        BasicText(
            text = "区间选择：${(rangeVal.start * 100).roundToInt()}% - ${(rangeVal.endInclusive * 100).roundToInt()}%",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        OrangeRangeSlider(values = rangeVal, onValueChange = onRangeValChange, steps = 4)
    }

    OrangeExpandableCard(
        title = "展开查看高级表单与骨架",
        subtitle = "含聚焦描边、字数限流、密码显隐与骨架屏",
        expanded = cardExpanded,
        onExpandedChange = onCardExpandedChange,
    ) {
        OrangeTextField(
            value = textValue,
            onValueChange = onTextValueChange,
            label = "备注名称",
            placeholder = "输入备注",
            supportingText = "推荐不超过 12 字",
            isError = textValue.length > 12,
            errorText = "超过推荐长度 12 字",
            maxLength = 16,
        )
        Spacer(Modifier.height(12.dp))
        OrangeTextField(
            value = passwordValue,
            onValueChange = onPasswordValueChange,
            label = "访问密码",
            placeholder = "输入密码",
            isPassword = true,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "显示加载骨架屏",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            OrangeSwitch(checked = showSkeleton, onCheckedChange = onShowSkeletonChange)
        }
        if (showSkeleton) {
            Spacer(Modifier.height(10.dp))
            OrangeSkeletonCard(lines = 2)
        }
    }

    OrangeSwipeActionRow(
        actions = listOf(
            OrangeSwipeAction(
                label = if (swipePinned) "取消" else "置顶",
                backgroundColor = colors.primary,
                onClick = onTogglePin,
            ),
            OrangeSwipeAction(
                label = "删除",
                backgroundColor = colors.destructive,
                onClick = { onToolbarAction("已删除") },
            ),
        ),
    ) {
        OrangeCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = if (swipePinned) "已置顶 · 左滑展开操作按钮" else "侧滑操作卡片（左滑试试）",
                    style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    modifier = Modifier.weight(1f),
                )
                if (swipePinned) {
                    OrangeBadge()
                }
            }
        }
    }
}
