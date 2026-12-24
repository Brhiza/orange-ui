import type { ComponentSpec } from './catalogNavAndDisplay'

export const INPUT_AND_OVERLAY_COMPONENTS: ComponentSpec[] = [
  {
    name: 'OrangeCalendar',
    module: 'orange-ui',
    category: '表单输入',
    summary: '纯 Kotlin 阳历月历选择器，支持单选、起止区间选与日程标记圆点',
    snippet: `OrangeCalendar(
    year = 2026,
    month = 12,
    onMonthChange = ::switchMonth,
    rangeStart = start,
    rangeEnd = end,
    markedDays = setOf(10, 16),
    onDateClick = ::selectDate,
)`,
  },
  {
    name: 'OrangeRatingBar',
    module: 'orange-ui',
    category: '表单输入',
    summary: '原生绘制星级评分条，支持点按与横向滑动调节整星或半星',
    snippet: `OrangeRatingBar(
    rating = rating,
    onRatingChange = { rating = it },
    allowHalf = true,
)`,
  },
  {
    name: 'OrangeCountdownButton',
    module: 'orange-ui',
    category: '表单输入',
    summary: '验证码获取与防连点倒计时按钮，自动每秒读秒并归零回调',
    snippet: `OrangeCountdownButton(
    counting = running,
    totalSeconds = 60,
    onClick = { running = true },
    onFinished = { running = false },
)`,
  },
  {
    name: 'OrangeTagInput',
    module: 'orange-ui',
    category: '表单输入',
    summary: '多标签胶囊输入框，支持回车/按钮添加、自动去重与一键删除',
    snippet: `OrangeTagInput(
    tags = tags,
    onTagsChange = { tags = it },
    placeholder = "输入标签并添加",
)`,
  },
  {
    name: 'OrangeNumberPad',
    module: 'orange-ui',
    category: '表单输入',
    summary: 'G2 圆角安全数字与记账键盘，自带小数点/清空键与触感震动',
    snippet: `OrangeNumberPad(
    onDigitClick = { code += it },
    onBackspaceClick = { code = code.dropLast(1) },
    confirmText = "确认",
    onConfirmClick = ::submit,
)`,
  },
  {
    name: 'OrangeButton / IconButton',
    module: 'orange-ui',
    category: '表单输入',
    summary: '44dp+ 6 样式按钮（Primary / Secondary / Destructive / Glass / Outlined / Ghost），含 loading 与悬停态',
    snippet: `OrangeButton(
    text = "立即应用",
    style = OrangeButtonStyle.Primary,
    onClick = onSubmit,
)`,
  },
  {
    name: 'OrangeTextField / Area',
    module: 'orange-ui',
    category: '表单输入',
    summary: '焦点动画描边单行/多行文本域，含密码切换与字数统计',
    snippet: `OrangeTextField(
    value = input,
    onValueChange = { input = it },
    label = "节点别名",
    maxLength = 32,
)`,
  },
  {
    name: 'OrangeSearchBar / OtpField',
    module: 'orange-ui',
    category: '表单输入',
    summary: 'G2 胶囊搜索栏与 4–8 位验证码分格框（兼容短信填充）',
    snippet: `OrangeSearchBar(query = q, onQueryChange = { q = it })
OrangeOtpField(value = code, onValueChange = { code = it }, length = 6)`,
  },
  {
    name: 'OrangeStepper / Switch',
    module: 'orange-ui',
    category: '表单输入',
    summary: '长按连发步进器、弹性开关与单选/复选框组件',
    snippet: `OrangeStepper(value = count, onValueChange = { count = it }, range = 1..20)
OrangeSwitch(checked = enabled, onCheckedChange = { enabled = it })`,
  },
  {
    name: 'OrangeSlider / RangeSlider',
    module: 'orange-ui',
    category: '表单输入',
    summary: '连续滑块、齿轮刻度滑块与双端区间范围滑块',
    snippet: `OrangeSlider(value = gear, onValueChange = { gear = it }, steps = 4)
OrangeRangeSlider(values = range, onValueChange = { range = it })`,
  },
  {
    name: 'OrangeDate / Time / ColorPicker',
    module: 'orange-ui',
    category: '表单输入',
    summary: '年月日三滚轮、时分双滚轮与 HSB 调色盘选择器',
    snippet: `OrangeDatePicker(year = y, month = m, day = d, onDateChange = ::setDate)
OrangeColorPicker(color = color, onColorChange = { color = it })`,
  },
  {
    name: 'OrangeComposerBar',
    module: 'orange-ui',
    category: '表单输入',
    summary: '自适应 1–4 行玻璃对话输入底栏，支持发送与流式停止态',
    snippet: `OrangeComposerBar(
    value = prompt,
    onValueChange = { prompt = it },
    isGenerating = streaming,
    onSend = onSend,
    onStop = onStop,
)`,
  },
  {
    name: 'OrangeActionSheet',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '同窗 L4 实时玻璃操作菜单，含危险项、取消胶囊、Esc 关闭与实体遮挡铰链避让',
    snippet: `OrangeActionSheet(
    visible = sheetOpen,
    onDismissRequest = { sheetOpen = false },
    title = "导出配置",
    items = listOf(
        OrangeActionSheetItem(title = "保存本地", onClick = onSave),
        OrangeActionSheetItem(title = "清除缓存", destructive = true, onClick = onClear),
    ),
)`,
  },
  {
    name: 'OrangeDialog / BottomSheet',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: 'G2 30dp 圆角玻璃弹窗（含竖向遮挡铰链避让）与下拉阻尼关闭底部面板，支持 Esc 关闭',
    snippet: `OrangeDialog(
    visible = dialogOpen,
    title = "确认更新",
    onDismissRequest = { dialogOpen = false },
) { DialogContent() }`,
  },
  {
    name: 'OrangeLoadingOverlay',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '同窗 L4 液态玻璃加载遮罩，支持取消按钮与 Esc / 外部退层',
    snippet: `OrangeLoadingOverlay(
    visible = loading,
    message = "正在校验扩展组件状态…",
    cancelText = "取消",
    onDismissRequest = { loading = false },
)`,
  },
  {
    name: 'OrangePopupMenu / Tooltip',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '四象限自适应翻转弹出菜单（含竖向遮挡铰链半屏夹紧）与长按解释气泡',
    snippet: `OrangePopupMenu(
    expanded = menuOpen,
    items = menuItems,
    onDismissRequest = { menuOpen = false },
)`,
  },
  {
    name: 'OrangeImageViewer',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '全屏双指缩放与下拉关闭预览浮层，自动适配白色状态栏图标',
    snippet: `OrangeImageViewer(
    visible = viewerOpen,
    onDismissRequest = { viewerOpen = false },
) { PreviewImage() }`,
  },
  {
    name: 'OrangeSwipeRow / PullToRefresh',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '左滑弹性展开操作胶囊行、下拉刷新容器与玻璃提示条',
    snippet: `OrangeSwipeActionRow(
    actions = listOf(OrangeSwipeAction(label = "删除", backgroundColor = colors.destructive, onClick = onDelete)),
) { RowBody() }
OrangePullToRefreshBox(isRefreshing = refreshing, onRefresh = ::reload) { List() }`,
  },
  {
    name: 'OrangePreferenceCategory',
    module: 'orange-preference',
    category: '设置项',
    summary: '分组圆角设置卡，自动搭配标题、注解与 0.33dp 分割线',
    snippet: `OrangePreferenceCategory(title = "显示与质感") {
    OrangeSwitchPreference(title = "深色模式", checked = dark, onCheckedChange = onDark)
    OrangePreferenceDivider()
    OrangeDropdownPreference(title = "主题强调色", options = presets, selectedIndex = idx, onSelectedIndexChange = onIdx)
}`,
  },
  {
    name: 'OrangeSliderPreference',
    module: 'orange-preference',
    category: '设置项',
    summary: '开关、跳转、复选、单选、滑块与同窗防溢出下拉全套设置行',
    snippet: `OrangeSliderPreference(
    title = "玻璃模糊半径",
    value = radius,
    valueRange = 8f..32f,
    onValueChange = { radius = it },
)`,
  },
  {
    name: 'OrangeMultiFilterBar',
    module: 'orange-ui',
    category: '表单输入',
    summary: '横向可滚动多选筛选胶囊条，支持计数角标与无障碍选中语义',
    snippet: `OrangeMultiFilterBar(
    options = filterOptions,
    selectedIds = selectedIds,
    onToggle = { id -> toggle(id) },
)`,
  },
  {
    name: 'OrangeAdaptiveSheet',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '自适应临时浮层：外屏/矮屏底部弹出，折叠屏/平板默认侧边弹出，支持 preferBottomSheetOnFoldable',
    snippet: `OrangeAdaptiveSheet(
    visible = filterOpen,
    onDismissRequest = { filterOpen = false },
    title = "筛选条件",
    presentation = OrangeAdaptiveSheetPresentation.Auto,
    preferBottomSheetOnFoldable = false,
) { FilterSheetBody() }`,
  },
  {
    name: 'OrangeSideSheet',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '折叠屏与平板侧边弹出面板，支持 Start/End 拖拽关闭与矮屏滚动',
    snippet: `OrangeSideSheet(
    visible = sideOpen,
    onDismissRequest = { sideOpen = false },
    title = "筛选参数",
    scrollable = true,
) { SheetBody() }`,
  },
  {
    name: 'OrangeDatePickerDialog / TimePickerDialog',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '封装 L4 玻璃 OrangeDialog 的开箱即用日期与时间选择弹窗',
    snippet: `OrangeDatePickerDialog(
    visible = dateOpen,
    year = year,
    month = month,
    day = day,
    onDismissRequest = { dateOpen = false },
    onConfirm = { y, m, d -> updateDate(y, m, d) },
)`,
  },
  {
    name: 'OrangeContextMenuBox / OrangePopover',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '长按/右键上下文菜单锚点容器与通用同窗 L4 浮层卡片',
    snippet: `OrangeContextMenuBox(
    expanded = menuOpen,
    onDismissRequest = { menuOpen = false },
    items = menuItems,
) { AnchorContent() }`,
  },
  {
    name: 'OrangeCarousel / OrangeCircularGauge',
    module: 'orange-ui',
    category: '表单输入',
    summary: '横向轮播容器与交互式圆形参数旋钮（别名 OrangeParameterDial）',
    snippet: `OrangeCarousel(pageCount = 3, height = 120.dp) { page -> Slide(page) }
OrangeParameterDial(
    label = "对比度",
    valueFraction = v,
    valueText = "45%",
    selected = true,
    isModified = v != 0f,
    onClick = onSelect,
    icon = { tint -> IconDot(tint) },
)`,
  },
  {
    name: 'OrangeSplitButton / ExtendedFAB / TriState',
    module: 'orange-ui',
    category: '表单输入',
    summary: '分裂胶囊按钮、可扩展悬浮动作钮与三态半选复选框',
    snippet: `OrangeSplitButton(text = "导出", onPrimaryClick = onExport, onSecondaryClick = onMore)
OrangeExtendedFloatingActionButton(text = "新建任务", icon = { Icon() }, onClick = onCreate)
OrangeTriStateCheckbox(state = triState, onClick = onToggle)`,
  },
  {
    name: 'OrangeAction / TextInput / StepperPreference',
    module: 'orange-preference',
    category: '设置项',
    summary: '动作行、弹窗输入行、行内步进、复选与单选弹窗设置项（基于 OrangePreferenceRow）',
    snippet: `OrangeCheckboxPreference(title = "预发布通道", checked = beta, onCheckedChange = onBeta)
OrangeTextInputPreference(title = "设备备注名", value = alias, onValueChange = onAlias)
OrangeStepperPreference(title = "缓存上限", value = mb, range = 128..2048, step = 128, onValueChange = onMb)
OrangeSingleChoiceDialogPreference(title = "同步策略", options = modes, selectedIndex = idx, onSelectedIndexChange = onIdx)
OrangeActionPreference(title = "执行配置自检", onClick = onCheck)`,
  },
]
