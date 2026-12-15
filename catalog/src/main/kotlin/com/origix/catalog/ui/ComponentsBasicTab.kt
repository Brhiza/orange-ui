package com.origix.catalog.ui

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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixBadge
import com.origix.ui.OrigixBannerTip
import com.origix.ui.OrigixBannerTone
import com.origix.ui.OrigixButton
import com.origix.ui.OrigixButtonStyle
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixCheckbox
import com.origix.ui.OrigixCircularProgressIndicator
import com.origix.ui.OrigixDivider
import com.origix.ui.OrigixExpandableCard
import com.origix.ui.OrigixFilterChip
import com.origix.ui.OrigixFloatingToolbar
import com.origix.ui.OrigixIconButton
import com.origix.ui.OrigixLinearProgressIndicator
import com.origix.ui.OrigixRadioButton
import com.origix.ui.OrigixRangeSlider
import com.origix.ui.OrigixSearchBar
import com.origix.ui.OrigixSkeletonCard
import com.origix.ui.OrigixSlider
import com.origix.ui.OrigixSwipeAction
import com.origix.ui.OrigixSwipeActionRow
import com.origix.ui.OrigixSwitch
import com.origix.ui.OrigixTextField
import com.origix.ui.OrigixToolbarAction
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
    val colors = OrigixTheme.colors

    OrigixSearchBar(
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
        OrigixBannerTip(
            title = "下拉列表体验",
            message = "支持阻尼下拉刷新、越界回弹与实时进度联动。",
            tone = OrigixBannerTone.Info,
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
            OrigixFilterChip(
                label = label,
                selected = selectedChipIdx == idx,
                onSelectedChange = { onSelectChip(idx) },
            )
        }
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "按钮与悬浮工具栏",
            style = OrigixTheme.typography.sectionHeader.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OrigixButton(
                text = "主按钮",
                onClick = onOpenDialog,
                style = OrigixButtonStyle.Primary,
                modifier = Modifier.weight(1f),
            )
            OrigixButton(
                text = "次按钮",
                onClick = onOpenSheet,
                style = OrigixButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrigixButton(
                text = "危险",
                onClick = {},
                style = OrigixButtonStyle.Destructive,
                modifier = Modifier.weight(1f),
            )
            OrigixButton(
                text = "玻璃",
                onClick = {},
                style = OrigixButtonStyle.Glass,
                modifier = Modifier.weight(1f),
            )
            Box {
                OrigixIconButton(onClick = {}, useGlass = false) {
                    Image(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "消息通知",
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                        modifier = Modifier.size(18.dp),
                    )
                }
                OrigixBadge(
                    count = 12,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp),
                )
            }
            Box {
                OrigixIconButton(onClick = {}, useGlass = false) {
                    Image(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "分享",
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                        modifier = Modifier.size(18.dp),
                    )
                }
                OrigixBadge(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        OrigixFloatingToolbar(
            actions = listOf(
                OrigixToolbarAction(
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
                OrigixToolbarAction(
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
                OrigixToolbarAction(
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

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "环形拇指开关",
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            OrigixSwitch(checked = switchA, onCheckedChange = onSwitchAChange)
        }
        Spacer(Modifier.height(10.dp))
        OrigixDivider()
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "复选与单选",
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OrigixCheckbox(checked = checkA, onCheckedChange = onCheckAChange)
                OrigixRadioButton(selected = radioIdx == 0, onClick = { onRadioIdxChange(0) })
                OrigixRadioButton(selected = radioIdx == 1, onClick = { onRadioIdxChange(1) })
                OrigixSwitch(checked = switchB, onCheckedChange = onSwitchBChange)
            }
        }
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "进度与滑块：${(sliderVal * 100).roundToInt()}%",
            style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(6.dp))
        OrigixLinearProgressIndicator(progress = sliderVal)
        Spacer(Modifier.height(10.dp))
        OrigixSlider(value = sliderVal, onValueChange = onSliderValChange)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrigixCircularProgressIndicator(progress = sliderVal, size = 26.dp)
            Spacer(Modifier.width(12.dp))
            OrigixCircularProgressIndicator(size = 26.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "档位齿轮滑块：${(gearVal * 4).roundToInt() + 1} 档",
                    style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
                OrigixSlider(value = gearVal, onValueChange = onGearValChange, steps = 3)
            }
        }
        Spacer(Modifier.height(10.dp))
        BasicText(
            text = "区间选择：${(rangeVal.start * 100).roundToInt()}% - ${(rangeVal.endInclusive * 100).roundToInt()}%",
            style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        OrigixRangeSlider(values = rangeVal, onValueChange = onRangeValChange, steps = 4)
    }

    OrigixExpandableCard(
        title = "展开查看高级表单与骨架",
        subtitle = "含聚焦描边、字数限流、密码显隐与骨架屏",
        expanded = cardExpanded,
        onExpandedChange = onCardExpandedChange,
    ) {
        OrigixTextField(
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
        OrigixTextField(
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
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                modifier = Modifier.weight(1f),
            )
            OrigixSwitch(checked = showSkeleton, onCheckedChange = onShowSkeletonChange)
        }
        if (showSkeleton) {
            Spacer(Modifier.height(10.dp))
            OrigixSkeletonCard(lines = 2)
        }
    }

    OrigixSwipeActionRow(
        actions = listOf(
            OrigixSwipeAction(
                label = if (swipePinned) "取消" else "置顶",
                backgroundColor = colors.primary,
                onClick = onTogglePin,
            ),
            OrigixSwipeAction(
                label = "删除",
                backgroundColor = colors.destructive,
                onClick = { onToolbarAction("已删除") },
            ),
        ),
    ) {
        OrigixCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = if (swipePinned) "已置顶 · 左滑展开操作按钮" else "侧滑操作卡片（左滑试试）",
                    style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    modifier = Modifier.weight(1f),
                )
                if (swipePinned) {
                    OrigixBadge()
                }
            }
        }
    }
}
