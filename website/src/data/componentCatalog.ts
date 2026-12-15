export interface ComponentSpec {
  name: string
  module: string
  category: '导航脚手架' | '数据展示' | '表单输入' | '浮层反馈' | '设置项'
  summary: string
  snippet: string
}

export const COMPONENT_LIST: ComponentSpec[] = [
  {
    name: 'OrangeAdaptiveScaffold',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '直板底部胶囊 · 折叠屏 Duo 侧栏 · 平板常驻宽侧栏三形态脚手架',
    snippet: `OrangeAdaptiveScaffold(
    navItems = items,
    selectedIndex = tab,
    onSelect = { tab = it },
    navScrollBehavior = rememberOrangeNavScrollBehavior(),
    sidebarHeader = { BrandHeader() },
    hotCornerAction = { OrangeHotCornerButton(onClick = onCreate) { Icon(...) } },
) { contentPadding -> MainContent(contentPadding) }`,
  },
  {
    name: 'OrangePermanentSidebar',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '平板横屏 (>=900dp) 左侧 224dp 常驻宽侧栏，支持徽标与键鼠悬停',
    snippet: `OrangePermanentSidebar(
    items = navItems,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it },
    header = { AppLogoRow() },
    footer = { QuickActionButton() },
)`,
  },
  {
    name: 'OrangeFloatingBottomBar',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '54dp 手机端悬浮玻璃底栏，支持横向拖选与收纳态',
    snippet: `OrangeFloatingBottomBar(
    items = navItems,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it },
    minimized = scrollBehavior.isMinimized,
)`,
  },
  {
    name: 'OrangeNavigationRail',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: 'Duo 右侧中下竖向胶囊，支持纯图标长按提示',
    snippet: `OrangeNavigationRail(
    items = navItems,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it },
    compactIconOnly = false,
)`,
  },
  {
    name: 'OrangeClassicBottomBar / Rail',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: 'OS7 原版通栏贴底栏与折叠屏左侧全高 80dp 窄侧栏',
    snippet: `OrangeAdaptiveScaffold(
    navItems = items,
    selectedIndex = tab,
    onSelect = { tab = it },
    navStyle = OrangeNavStyle.Classic,
) { padding -> Content(padding) }`,
  },
  {
    name: 'OrangeTwoPaneLayout',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '折叠屏 4:6 分屏 + 平板左栏 360dp 封顶，感知 BOOK / TABLETOP 铰链',
    snippet: `OrangeTwoPaneLayout(
    showDetailOnCompact = showDetail,
    maxMasterWidth = 360.dp,
    masterPane = { ListPane() },
    detailPane = { DetailPane() },
)`,
  },
  {
    name: 'OrangeAdaptiveColumns',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '随屏宽自动切换 1 / 2 / 3 列卡片网格，无嵌套滚动冲突',
    snippet: `OrangeAdaptiveColumns(
    itemCount = stats.size,
    compactColumns = 1,
    mediumColumns = 2,
    expandedColumns = 3,
) { idx -> OrangeStatCard(...) }`,
  },
  {
    name: 'OrangeTopAppBar',
    module: 'orange-ui',
    category: '导航脚手架',
    summary: '支持大标题平滑折叠（28sp 到 18sp）与滚动渐显玻璃',
    snippet: `OrangeTopAppBar(
    title = "组件库",
    largeTitle = true,
    scrollBehavior = scrollBehavior,
    glassOnScroll = true,
)`,
  },
  {
    name: 'OrangeNavHost',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '视差弹簧导航栈，原生兼容 Android 14+ 预测性返回手势',
    snippet: `val navStack = rememberOrangeNavStack("home")
OrangeNavHost(navStack = navStack) { route -> Screen(route) }`,
  },
  {
    name: 'OrangeModalDrawer',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '320dp 限宽同窗实时玻璃抽屉，适合目录与会话列表',
    snippet: `OrangeModalDrawer(
    visible = drawerOpen,
    onDismissRequest = { drawerOpen = false },
) { DrawerContent() }`,
  },
  {
    name: 'OrangeGlassCard',
    module: 'orange-ui',
    category: '数据展示',
    summary: 'G2 平滑圆角悬浮卡片，挂载 AGSL 折射、点触光感与悬停高亮',
    snippet: `OrangeGlassCard(
    level = OrangeGlassLevel.L1,
    cornerRadius = 20.dp,
    backdropState = backdropState,
) { CardBody() }`,
  },
  {
    name: 'OrangeListItem',
    module: 'orange-ui',
    category: '数据展示',
    summary: '通用 1–3 行列表项，含徽标、选中高亮、键鼠悬停与长按回调',
    snippet: `OrangeListItem(
    title = "网关节点同步",
    subtitle = "延迟 12ms · 负载正常",
    leading = { OrangeAvatar(name = "节点") },
    badgeCount = 3,
    showChevron = true,
    onClick = {},
)`,
  },
  {
    name: 'OrangeStatCard',
    module: 'orange-ui',
    category: '数据展示',
    summary: '仪表盘指标卡，支持数值、涨跌 Tag 与进度条',
    snippet: `OrangeStatCard(
    title = "实时帧率",
    value = "120",
    unit = "Hz",
    tagText = "+0.4%",
    progress = 0.94f,
)`,
  },
  {
    name: 'OrangeAvatar / Group',
    module: 'orange-ui',
    category: '数据展示',
    summary: '零外部图库依赖自动首字头像与 +N 叠放头像组',
    snippet: `OrangeAvatarGroup(
    names = listOf("张一", "李二", "王三", "赵四"),
    maxVisible = 3,
)`,
  },
  {
    name: 'OrangeStepIndicator',
    module: 'orange-ui',
    category: '数据展示',
    summary: '水平多步骤流程进度指示器，含已完成勾选状态',
    snippet: `OrangeStepIndicator(
    steps = listOf("校验", "编译", "打包", "发布"),
    currentStep = 2,
)`,
  },
  {
    name: 'OrangeKeyValueRow',
    module: 'orange-ui',
    category: '数据展示',
    summary: '详情键值对齐行，支持等宽数值与状态圆点',
    snippet: `OrangeKeyValueRow(
    label = "渲染精度",
    value = "1.0x AGSL",
    monospace = true,
)`,
  },
  {
    name: 'OrangeTag / StatusDot',
    module: 'orange-ui',
    category: '数据展示',
    summary: '5 种语义色胶囊标签与呼吸脉冲状态圆点',
    snippet: `OrangeTag(text = "在线", tone = OrangeTagTone.Success)
OrangeStatusDot(color = colors.success, pulsing = true)`,
  },
  {
    name: 'OrangeButton / IconButton',
    module: 'orange-ui',
    category: '表单输入',
    summary: '48dp 固定高度 4 样式按钮，集成鼠标悬停高亮与键盘焦点边框',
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
    name: 'OrangeSearchBar',
    module: 'orange-ui',
    category: '表单输入',
    summary: 'G2 胶囊搜索栏，集成清除按钮与即时过滤状态',
    snippet: `OrangeSearchBar(
    query = query,
    onQueryChange = { query = it },
    placeholder = "搜索组件或配置项",
)`,
  },
  {
    name: 'OrangeOtpField',
    module: 'orange-ui',
    category: '表单输入',
    summary: '4–8 位验证码分格框，支持短信自动填充与密文圆点',
    snippet: `OrangeOtpField(
    value = code,
    onValueChange = { code = it },
    length = 6,
    masked = false,
)`,
  },
  {
    name: 'OrangeStepper',
    module: 'orange-ui',
    category: '表单输入',
    summary: '长按连发递增递减数值微调胶囊，自动处理上下界置灰',
    snippet: `OrangeStepper(
    value = count,
    onValueChange = { count = it },
    range = 1..20,
)`,
  },
  {
    name: 'OrangeSwitch / Slider',
    module: 'orange-ui',
    category: '表单输入',
    summary: '弹性圆环开关、齿轮刻度滑块与双端区间滑块',
    snippet: `OrangeSwitch(checked = enabled, onCheckedChange = { enabled = it })
OrangeGearSlider(value = gear, onValueChange = { gear = it }, steps = 4)`,
  },
  {
    name: 'OrangeComposerBar',
    module: 'orange-ui',
    category: '表单输入',
    summary: '自适应 1–4 行玻璃底部对话输入栏，支持发送与停止态',
    snippet: `OrangeComposerBar(
    value = prompt,
    onValueChange = { prompt = it },
    isGenerating = streaming,
    onSend = onSend,
    onStop = onStop,
)`,
  },
  {
    name: 'OrangeScrollableTabRow',
    module: 'orange-ui',
    category: '表单输入',
    summary: '分段及可滚动胶囊页签，支持拖拽扫选与自动居中滚动',
    snippet: `OrangeScrollableTabRow(
    tabs = categories,
    selectedIndex = current,
    onTabSelected = { current = it },
)`,
  },
  {
    name: 'OrangeActionSheet',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '同窗 L4 实时玻璃操作菜单，含危险项、独立取消胶囊与 Esc 关闭',
    snippet: `OrangeActionSheet(
    visible = sheetOpen,
    title = "导出配置",
    actions = listOf(OrangeSheetAction("保存本地"), OrangeSheetAction("清除缓存", destructive = true)),
    onDismissRequest = { sheetOpen = false },
)`,
  },
  {
    name: 'OrangeDialog / BottomSheet',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: 'G2 30dp 圆角玻璃弹窗与下拉阻尼关闭底部面板，支持 Esc 关闭',
    snippet: `OrangeDialog(
    visible = dialogOpen,
    title = "确认更新",
    onDismissRequest = { dialogOpen = false },
) { DialogContent() }`,
  },
  {
    name: 'OrangePopupMenu / Tooltip',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '四象限自适应翻转弹出菜单与长按解释气泡',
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
    name: 'OrangeSnackbar / PullToRefresh',
    module: 'orange-ui',
    category: '浮层反馈',
    summary: '底部玻璃提示条（带 FAB 避让）与阻尼下拉刷新容器',
    snippet: `OrangePullToRefreshBox(isRefreshing = refreshing, onRefresh = ::reload) {
    ContentList()
}`,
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
    name: 'OrangeSwitch / DropdownPreference',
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
]

export const GRADLE_SNIPPET = `// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.Brhiza.orange-ui:orange-core:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-glass:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-ui:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-preference:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-navigation:0.5.0-alpha01")
}`
