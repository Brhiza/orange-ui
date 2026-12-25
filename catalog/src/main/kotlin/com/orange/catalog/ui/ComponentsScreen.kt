package com.orange.catalog.ui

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.motion.orangeOverScroll
import com.orange.core.motion.rememberOrangeTopAppBarScrollBehavior
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassSourceBox
import com.orange.glass.rememberOrangeGlassBackdrop
import com.orange.navigation.OrangeCenteredContent
import com.orange.navigation.rememberOrangeDrawerState
import com.orange.ui.OrangeIconButton
import com.orange.ui.OrangeLoadingOverlay
import com.orange.ui.OrangeMenuItem
import com.orange.ui.OrangePopupMenu
import com.orange.ui.OrangePullToRefreshBox
import com.orange.ui.OrangeScrollableTabRow
import com.orange.ui.OrangeSnackbarHostState
import com.orange.ui.OrangeToast
import com.orange.ui.OrangeTopAppBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ComponentsScreen(
    contentPadding: PaddingValues,
    snackbarHostState: OrangeSnackbarHostState,
) {
    val colors = OrangeTheme.colors
    val layoutDir = LocalLayoutDirection.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollBehavior = rememberOrangeTopAppBarScrollBehavior(collapseDistance = 52.dp)
    val contentBackdrop = rememberOrangeGlassBackdrop()
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var menuAnchorBounds by remember { mutableStateOf<Rect?>(null) }

    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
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
    var pickedColor by remember { mutableStateOf(colors.primary) }

    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var showSideSheet by remember { mutableStateOf(false) }
    var showAdaptiveSheet by remember { mutableStateOf(false) }
    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var showActionSheet by remember { mutableStateOf(false) }
    var selectedActionIndex by remember { mutableIntStateOf(0) }
    var showImageViewer by remember { mutableStateOf(false) }
    var showLoadingOverlay by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showToast by remember { mutableStateOf(false) }
    val drawerState = rememberOrangeDrawerState()

    var channelIdx by remember { mutableIntStateOf(0) }
    var stepperValue by remember { mutableIntStateOf(4) }
    var otpValue by remember { mutableStateOf("2026") }
    var textAreaValue by remember { mutableStateOf("") }
    var composerText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    val windowInfo = OrangeTheme.windowInfo
    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val useWideTabletTabs = windowInfo.usePermanentSidebar && (tabIndex == 1 || tabIndex == 4)
    val tabletFabEndClearance = if (windowInfo.usePermanentSidebar) 64.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
        OrangeGlassSourceBox(
            state = contentBackdrop,
            modifier = Modifier
                .fillMaxSize()
                .background(colors.pageBackground),
        ) {
            OrangePullToRefreshBox(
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
                        .orangeOverScroll()
                        .verticalScroll(scrollState)
                        .padding(
                            start = startPad + windowInfo.adaptiveSpec.horizontalMargin,
                            end = endPad + windowInfo.adaptiveSpec.horizontalMargin + tabletFabEndClearance,
                        )
                        .padding(top = topBarHeightDp + 8.dp, bottom = bottomPad + 44.dp),
                ) {
                    OrangeCenteredContent(
                        maxWidth = 1040.dp,
                        policy = if (useWideTabletTabs) null else OrangeContentWidthPolicy.Content,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            OrangeScrollableTabRow(
                                tabs = listOf("基础", "列表", "选择器", "扩展", "进阶", "浮层"),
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
                                1 -> ComponentsRichTab(
                                    channelIdx = channelIdx,
                                    onChannelChange = { channelIdx = it },
                                    stepperValue = stepperValue,
                                    onStepperChange = { stepperValue = it },
                                    otpValue = otpValue,
                                    onOtpChange = { otpValue = it },
                                    textAreaValue = textAreaValue,
                                    onTextAreaChange = { textAreaValue = it },
                                    composerText = composerText,
                                    onComposerTextChange = { composerText = it },
                                    isGenerating = isGenerating,
                                    onSendComposer = {
                                        val sent = composerText.trim()
                                        if (sent.isNotEmpty()) {
                                            composerText = ""
                                            isGenerating = true
                                            snackbarHostState.show(message = "已发送：$sent")
                                            scope.launch {
                                                delay(900)
                                                isGenerating = false
                                            }
                                        }
                                    },
                                    onStopComposer = { isGenerating = false },
                                    backdropState = null,
                                    onListItemClick = { msg ->
                                        snackbarHostState.show(message = msg)
                                    },
                                )
                                2 -> ComponentsPickersTab(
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
                                    onOpenDateDialog = { showDateDialog = true },
                                    onOpenTimeDialog = { showTimeDialog = true },
                                )
                                3 -> ComponentsExtendedTab(
                                    onOpenLoadingOverlay = { showLoadingOverlay = true },
                                    onNotify = { msg -> snackbarHostState.show(message = msg) },
                                )
                                4 -> ComponentsProTab(
                                    onNotify = { msg -> snackbarHostState.show(message = msg) },
                                )
                                else -> ComponentsFeedbackTab(
                                    onOpenDialog = { showDialog = true },
                                    onOpenSheet = { showSheet = true },
                                    onOpenSideSheet = { showSideSheet = true },
                                    onOpenAdaptiveSheet = { showAdaptiveSheet = true },
                                    onOpenActionSheet = { showActionSheet = true },
                                    onOpenDrawer = { drawerState.open() },
                                    onOpenImageViewer = { showImageViewer = true },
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
            }
        }

        OrangeTopAppBar(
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
                    OrangeIconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.onGloballyPositioned { menuAnchorBounds = it.boundsInWindow() },
                    ) {
                        Image(
                            imageVector = CatalogIcons.MoreVert,
                            contentDescription = "更多选项",
                            colorFilter = ColorFilter.tint(colors.textPrimary),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    OrangePopupMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        anchorBoundsInWindow = menuAnchorBounds,
                        offset = IntOffset(0, 120),
                        items = listOf(
                            OrangeMenuItem("打开底部面板") { showSheet = true },
                            OrangeMenuItem("打开玻璃弹窗") { showDialog = true },
                            OrangeMenuItem("重置参数", destructive = true) {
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

        OrangeToast(
            visible = showToast,
            message = "操作已完成",
            onDismiss = { showToast = false },
            backdropState = contentBackdrop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomPad + 76.dp),
        )
    }

    ComponentsOverlays(
        showDialog = showDialog,
        onDismissDialog = { showDialog = false },
        dialogNote = dialogNote,
        onDialogNoteChange = { dialogNote = it },
        showSheet = showSheet,
        onDismissSheet = { showSheet = false },
        showSideSheet = showSideSheet,
        onDismissSideSheet = { showSideSheet = false },
        showAdaptiveSheet = showAdaptiveSheet,
        onDismissAdaptiveSheet = { showAdaptiveSheet = false },
        showDateDialog = showDateDialog,
        onDismissDateDialog = { showDateDialog = false },
        dateYear = dateYear,
        dateMonth = dateMonth,
        dateDay = dateDay,
        onConfirmDate = { y, m, d ->
            dateYear = y
            dateMonth = m
            dateDay = d
            snackbarHostState.show(message = "已选日期：%04d-%02d-%02d".format(y, m, d))
        },
        showTimeDialog = showTimeDialog,
        onDismissTimeDialog = { showTimeDialog = false },
        pickerHour = pickerHour,
        pickerMinute = pickerMinute,
        onConfirmTime = { h, m ->
            pickerHour = h
            pickerMinute = m
            snackbarHostState.show(message = "已选时间：%02d:%02d".format(h, m))
        },
        showActionSheet = showActionSheet,
        onDismissActionSheet = { showActionSheet = false },
        selectedActionIndex = selectedActionIndex,
        onSelectActionIndex = { selectedActionIndex = it },
        drawerState = drawerState,
        showImageViewer = showImageViewer,
        onDismissImageViewer = { showImageViewer = false },
        onNotify = { msg -> snackbarHostState.show(message = msg) },
    )

    OrangeLoadingOverlay(
        visible = showLoadingOverlay,
        message = "正在校验扩展组件状态…",
        cancelText = "取消",
        onDismissRequest = { showLoadingOverlay = false },
    )
}
