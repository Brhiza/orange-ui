package com.origix.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixBadge
import com.origix.ui.OrigixBottomSheet
import com.origix.ui.OrigixButton
import com.origix.ui.OrigixButtonStyle
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixCheckbox
import com.origix.ui.OrigixDialog
import com.origix.ui.OrigixDivider
import com.origix.ui.OrigixFloatingActionButton
import com.origix.ui.OrigixIconButton
import com.origix.ui.OrigixMenuItem
import com.origix.ui.OrigixPopupMenu
import com.origix.ui.OrigixRadioButton
import com.origix.ui.OrigixSearchBar
import com.origix.ui.OrigixSegmentedTabRow
import com.origix.ui.OrigixSlider
import com.origix.ui.OrigixSwitch
import com.origix.ui.OrigixTextField
import com.origix.ui.OrigixTopAppBar
import kotlin.math.roundToInt

@Composable
fun ComponentsScreen(contentPadding: PaddingValues) {
    val colors = OrigixTheme.colors
    val scrollState = rememberScrollState()
    val collapseFraction = (scrollState.value / 160f).coerceIn(0f, 1f)

    var searchQuery by remember { mutableStateOf("") }
    var textValue by remember { mutableStateOf("") }
    var tabIndex by remember { mutableIntStateOf(0) }
    var switchA by remember { mutableStateOf(true) }
    var switchB by remember { mutableStateOf(false) }
    var sliderVal by remember { mutableFloatStateOf(0.62f) }
    var gearVal by remember { mutableFloatStateOf(0.50f) }
    var checkA by remember { mutableStateOf(true) }
    var radioIdx by remember { mutableIntStateOf(0) }

    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            OrigixTopAppBar(
                title = "组件库",
                largeTitle = true,
                collapseFraction = collapseFraction,
                actions = {
                    Box {
                        OrigixIconButton(onClick = { showMenu = true }) {
                            androidx.compose.foundation.Image(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.textPrimary),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        OrigixPopupMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            offset = IntOffset(0, 120),
                            items = listOf(
                                OrigixMenuItem("新建样式") { showSheet = true },
                                OrigixMenuItem("校验规范") { showDialog = true },
                                OrigixMenuItem("重置参数", destructive = true) {
                                    sliderVal = 0.5f
                                    gearVal = 0.5f
                                },
                            ),
                        )
                    }
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = OrigixSpacing.CardHorizontalMargin),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OrigixSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "搜索控件",
                    leadingIcon = {
                        androidx.compose.foundation.Image(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(colors.textTertiary),
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )

                OrigixSegmentedTabRow(
                    tabs = listOf("全部", "基础", "浮层"),
                    selectedIndex = tabIndex,
                    onTabSelected = { tabIndex = it },
                )

                OrigixCard(modifier = Modifier.fillMaxWidth()) {
                    BasicText(
                        text = "按钮与徽标",
                        style = OrigixTheme.typography.sectionHeader.merge(TextStyle(color = colors.textSecondary)),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OrigixButton(
                            text = "主按钮",
                            onClick = { showDialog = true },
                            style = OrigixButtonStyle.Primary,
                            modifier = Modifier.weight(1f),
                        )
                        OrigixButton(
                            text = "次按钮",
                            onClick = { showSheet = true },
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
                        OrigixBadge(count = 12)
                        OrigixBadge()
                    }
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
                        OrigixSwitch(checked = switchA, onCheckedChange = { switchA = it })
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
                            OrigixCheckbox(checked = checkA, onCheckedChange = { checkA = it })
                            OrigixRadioButton(selected = radioIdx == 0, onClick = { radioIdx = 0 })
                            OrigixRadioButton(selected = radioIdx == 1, onClick = { radioIdx = 1 })
                            OrigixSwitch(checked = switchB, onCheckedChange = { switchB = it })
                        }
                    }
                }

                OrigixCard(modifier = Modifier.fillMaxWidth()) {
                    BasicText(
                        text = "连续滑块：${(sliderVal * 100).roundToInt()}%",
                        style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    OrigixSlider(value = sliderVal, onValueChange = { sliderVal = it })
                    Spacer(Modifier.height(8.dp))
                    BasicText(
                        text = "档位齿轮滑块：${(gearVal * 4).roundToInt() + 1} 档",
                        style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                    OrigixSlider(value = gearVal, onValueChange = { gearVal = it }, steps = 3)
                    Spacer(Modifier.height(10.dp))
                    OrigixTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        placeholder = "输入内容",
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }

        OrigixFloatingActionButton(
            onClick = { showSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(contentPadding)
                .padding(20.dp),
        ) {
            androidx.compose.foundation.Image(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(24.dp),
            )
        }
    }

    OrigixDialog(
        visible = showDialog,
        onDismissRequest = { showDialog = false },
        title = "OriginOS 7 对话框",
        confirmText = "确认",
        onConfirm = { showDialog = false },
        dismissText = "取消",
        onDismiss = { showDialog = false },
    ) {
        BasicText(
            text = "30dp G2 平滑圆角与 L4 液态玻璃材质，折叠屏展开态自动居中限宽 420dp。",
            style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
    }

    OrigixBottomSheet(
        visible = showSheet,
        onDismissRequest = { showSheet = false },
        title = "底部面板",
    ) {
        BasicText(
            text = "支持下拉手势阻尼回弹与超过阈值自动关闭。",
            style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(16.dp))
        OrigixButton(
            text = "完成",
            onClick = { showSheet = false },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
