package com.origix.catalog.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.origix.core.motion.OrigixMotion
import com.origix.core.motion.origixOverScroll
import com.origix.core.motion.rememberOrigixTopAppBarScrollBehavior
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassSourceBox
import com.origix.glass.rememberOrigixGlassBackdrop
import com.origix.ui.OrigixBottomSheet
import com.origix.ui.OrigixButton
import com.origix.ui.OrigixDialog
import com.origix.ui.OrigixFloatingActionButton
import com.origix.ui.OrigixIconButton
import com.origix.ui.OrigixMenuItem
import com.origix.ui.OrigixPopupMenu
import com.origix.ui.OrigixPullToRefreshBox
import com.origix.ui.OrigixSegmentedTabRow
import com.origix.ui.OrigixSnackbarHostState
import com.origix.ui.OrigixTextField
import com.origix.ui.OrigixToast
import com.origix.ui.OrigixTopAppBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ComponentsScreen(
    contentPadding: PaddingValues,
    snackbarHostState: OrigixSnackbarHostState,
) {
    val colors = OrigixTheme.colors
    val layoutDir = LocalLayoutDirection.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollBehavior = rememberOrigixTopAppBarScrollBehavior(collapseDistance = 52.dp)
    val contentBackdrop = rememberOrigixGlassBackdrop()
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var menuAnchorBounds by remember { mutableStateOf<Rect?>(null) }

    var tabIndex by remember { mutableIntStateOf(0) }
    var isRefreshing by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var textValue by remember { mutableStateOf("") }
    var passwordValue by remember { mutableStateOf("") }
    var dialogNote by remember { mutableStateOf("") }
    var showBanner by remember { mutableStateOf(true) }
    var switchA by remember { mutableStateOf(true) }
    var switchB by remember { mutableStateOf(false) }
    var sliderVal by remember { mutableFloatStateOf(0.62f) }
    var gearVal by remember { mutableFloatStateOf(0.50f) }
    var rangeVal by remember { mutableStateOf(0.20f..0.75f) }
    var checkA by remember { mutableStateOf(true) }
    var radioIdx by remember { mutableIntStateOf(0) }
    var swipePinned by remember { mutableStateOf(false) }
    var selectedChipIdx by remember { mutableIntStateOf(0) }
    var cardExpanded by remember { mutableStateOf(false) }
    var showSkeleton by remember { mutableStateOf(false) }

    var dropdownIdx by remember { mutableIntStateOf(0) }
    var pickerHour by remember { mutableIntStateOf(9) }
    var pickerMinute by remember { mutableIntStateOf(30) }
    var dateYear by remember { mutableIntStateOf(2026) }
    var dateMonth by remember { mutableIntStateOf(12) }
    var dateDay by remember { mutableIntStateOf(16) }
    var pickedColor by remember { mutableStateOf(Color(0xFF0F77FF)) }

    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(false) }

    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = startPad, end = endPad)
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
        OrigixGlassSourceBox(
            state = contentBackdrop,
            modifier = Modifier
                .fillMaxSize()
                .background(colors.pageBackground),
        ) {
            OrigixPullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    if (!isRefreshing) {
                        isRefreshing = true
                        scope.launch {
                            delay(650)
                            isRefreshing = false
                            snackbarHostState.show(
                                message = "组件状态已刷新",
                                accentColor = colors.success,
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.pageBackground),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .origixOverScroll()
                        .verticalScroll(scrollState)
                        .padding(horizontal = OrigixSpacing.CardHorizontalMargin)
                        .padding(top = topBarHeightDp + 8.dp, bottom = bottomPad + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    OrigixSegmentedTabRow(
                        tabs = listOf("基础", "选择器", "浮层"),
                        selectedIndex = tabIndex,
                        onTabSelected = { tabIndex = it },
                    )

                    when (tabIndex) {
                        0 -> ComponentsBasicTab(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            showBanner = showBanner,
                            onDismissBanner = { showBanner = false },
                            onBannerAction = {
                                snackbarHostState.show(
                                    message = "已同步 OriginOS 7 组件参数",
                                    actionLabel = "查看",
                                    onAction = { showDialog = true },
                                )
                            },
                            selectedChipIdx = selectedChipIdx,
                            onSelectChip = { selectedChipIdx = it },
                            switchA = switchA,
                            onSwitchAChange = { switchA = it },
                            switchB = switchB,
                            onSwitchBChange = { switchB = it },
                            checkA = checkA,
                            onCheckAChange = { checkA = it },
                            radioIdx = radioIdx,
                            onRadioIdxChange = { radioIdx = it },
                            sliderVal = sliderVal,
                            onSliderValChange = { sliderVal = it },
                            gearVal = gearVal,
                            onGearValChange = { gearVal = it },
                            rangeVal = rangeVal,
                            onRangeValChange = { rangeVal = it },
                            textValue = textValue,
                            onTextValueChange = { textValue = it },
                            passwordValue = passwordValue,
                            onPasswordValueChange = { passwordValue = it },
                            cardExpanded = cardExpanded,
                            onCardExpandedChange = { cardExpanded = it },
                            showSkeleton = showSkeleton,
                            onShowSkeletonChange = { showSkeleton = it },
                            swipePinned = swipePinned,
                            onTogglePin = { swipePinned = !swipePinned },
                            onOpenDialog = { showDialog = true },
                            onOpenSheet = { showSheet = true },
                            onToolbarAction = { label ->
                                showToast = true
                                searchQuery = label
                            },
                        )
                        1 -> ComponentsPickersTab(
                            dropdownIdx = dropdownIdx,
                            onDropdownChange = { dropdownIdx = it },
                            pickerHour = pickerHour,
                            pickerMinute = pickerMinute,
                            onTimeChange = { h, m ->
                                pickerHour = h
                                pickerMinute = m
                            },
                            dateYear = dateYear,
                            dateMonth = dateMonth,
                            dateDay = dateDay,
                            onDateChange = { y, m, d ->
                                dateYear = y
                                dateMonth = m
                                dateDay = d
                            },
                            pickedColor = pickedColor,
                            onColorChange = { pickedColor = it },
                        )
                        else -> ComponentsFeedbackTab(
                            onOpenDialog = { showDialog = true },
                            onOpenSheet = { showSheet = true },
                            onShowSnackbar = {
                                snackbarHostState.show(
                                    message = "液态玻璃提示条（支持撤销）",
                                    actionLabel = "撤销",
                                    accentColor = colors.primary,
                                    onAction = { showToast = true },
                                )
                            },
                            onShowToast = { showToast = true },
                        )
                    }
                }
            }
        }

        OrigixTopAppBar(
            title = "组件库",
            largeTitle = true,
            scrollBehavior = scrollBehavior,
            glassOnScroll = true,
            backdropState = contentBackdrop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { topBarHeightPx = it.height },
            actions = {
                Box {
                    OrigixIconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.onGloballyPositioned { menuAnchorBounds = it.boundsInWindow() },
                    ) {
                        Image(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "更多选项",
                            colorFilter = ColorFilter.tint(colors.textPrimary),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    OrigixPopupMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        anchorBoundsInWindow = menuAnchorBounds,
                        offset = IntOffset(0, 120),
                        items = listOf(
                            OrigixMenuItem("打开底部面板") { showSheet = true },
                            OrigixMenuItem("打开玻璃弹窗") { showDialog = true },
                            OrigixMenuItem("重置参数", destructive = true) {
                                sliderVal = 0.5f
                                gearVal = 0.5f
                                rangeVal = 0.2f..0.75f
                                textValue = ""
                                passwordValue = ""
                                showBanner = true
                                snackbarHostState.show(message = "参数已重置")
                            },
                        ),
                    )
                }
            },
        )

        if (tabIndex == 2) {
            val fabDodge by animateDpAsState(
                targetValue = if (snackbarHostState.currentData != null) 70.dp else 0.dp,
                animationSpec = OrigixMotion.snappySpring(),
                label = "components_fab_dodge",
            )
            OrigixFloatingActionButton(
                onClick = { showSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = bottomPad + 20.dp + fabDodge),
            ) {
                Image(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "新建操作",
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        OrigixToast(
            visible = showToast,
            message = "操作已完成",
            onDismiss = { showToast = false },
            backdropState = contentBackdrop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomPad + 76.dp),
        )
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
            text = "同窗 L4 实时液态玻璃与 30dp G2 平滑圆角，支持输入键盘自动避让与大屏 420dp 限宽。",
            style = OrigixTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.height(12.dp))
        OrigixTextField(
            value = dialogNote,
            onValueChange = { dialogNote = it },
            placeholder = "输入弹窗备注",
            maxLength = 20,
        )
    }

    OrigixBottomSheet(
        visible = showSheet,
        onDismissRequest = { showSheet = false },
        title = "底部面板",
    ) {
        BasicText(
            text = "支持实时背景折射、手势下拉阻尼、软键盘避让与阈值震动关闭。",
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
