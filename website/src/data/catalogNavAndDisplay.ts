export interface ComponentSpec {
  name: string
  module: string
  category: '导航脚手架' | '数据展示' | '表单输入' | '浮层反馈' | '设置项'
  summary: string
  snippet: string
}

export const NAV_AND_DISPLAY_COMPONENTS: ComponentSpec[] = [
  {
    name: 'OrangeAdaptiveScaffold',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '三形态自适应脚手架，支持 Duo 与 OS7 双风格',
    snippet: `OrangeAdaptiveScaffold(
    navItems = items,
    selectedIndex = tab,
    onSelect = { tab = it },
    navStyle = OrangeNavStyle.Duo,
    navScrollBehavior = rememberOrangeNavScrollBehavior(),
    hotCornerAction = { OrangeHotCornerButton(onClick = onCreate) { Icon(...) } },
) { contentPadding -> MainContent(contentPadding) }`,
  },
  {
    name: 'OrangePermanentSidebar',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '平板左侧 224dp 常驻宽侧栏，支持徽标与悬停',
    snippet: `OrangePermanentSidebar(
    items = navItems,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it },
    header = { AppLogoRow() },
    footer = { QuickActionButton() },
)`,
  },
  {
    name: 'OrangeClassicBottomBar / Rail',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: 'OS7 通栏贴底导航与折叠屏 80dp 全高窄侧栏',
    snippet: `OrangeAdaptiveScaffold(
    navItems = items,
    selectedIndex = tab,
    onSelect = { tab = it },
    navStyle = OrangeNavStyle.Classic,
) { padding -> Content(padding) }`,
  },
  {
    name: 'OrangeFloatingBottomBar',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '54dp 悬浮玻璃底栏，支持拖选与下滑收纳',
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
    summary: 'Duo 右侧 84dp 竖向玻璃胶囊（纯图标 58dp），支持提示气泡',
    snippet: `OrangeNavigationRail(
    items = navItems,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it },
    compactIconOnly = false,
)`,
  },
  {
    name: 'OrangeTwoPaneLayout',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '内容驱动主从双栏，支持拖拽调宽与专注全屏',
    snippet: `val paneState = rememberOrangeTwoPaneState()
OrangeTwoPaneLayout(
    showDetailOnCompact = showDetail,
    state = paneState,
    strategy = OrangeTwoPaneStrategy.Auto,
    tabletopMode = OrangeTabletopMode.Ignore,
    minMasterWidth = 280.dp,
    minDetailWidth = 360.dp,
    resizable = true,
    onCompactBack = { showDetail = false },
    masterPane = { ListPane(onOpen = { showDetail = true }) },
    detailPane = { DetailPane(onToggleExpand = paneState::toggleDetailExpanded) },
)`,
  },
  {
    name: 'OrangeSupportingPaneLayout',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '主画布与辅助面板，宽屏停靠、窄屏转底部',
    snippet: `OrangeSupportingPaneLayout(
    showSupportingPane = inspectorOpen,
    onDismissSupportingPane = { inspectorOpen = false },
    supportingTitle = "参数面板",
    supportingWidth = 320.dp,
    minMainWidth = 420.dp,
    mainContent = { CanvasPreview() },
    supportingContent = { InspectorControls() },
)`,
  },
  {
    name: 'OrangeTabletopLayout',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '悬停分屏布局，满足折痕与高度才上下拆分',
    snippet: `OrangeTabletopLayout(
    minPaneHeight = 180.dp,
    topContent = { VideoPlayerViewport() },
    bottomContent = { PlaybackControls() },
    flatContent = { FullScreenPlayerWithOverlay() },
)`,
  },
  {
    name: 'OrangeAdaptiveColumns',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '内容驱动多列网格，兼容 1 / 2 / 3 列布局',
    snippet: `OrangeAdaptiveColumns(
    itemCount = stats.size,
    minItemWidth = 260.dp,
    minColumns = 1,
    maxColumns = 6,
) { idx -> OrangeStatCard(title = stats[idx].title, value = stats[idx].value) }`,
  },
  {
    name: 'OrangeBreadcrumb',
    module: 'orange-ui',
    category: '导航脚手架',
    summary: '可横向滚动的路径面包屑，支持点击层级回跳',
    snippet: `OrangeBreadcrumb(
    items = listOf("首页", "模块", "扩展套件"),
    onItemClick = { depth = it + 1 },
)`,
  },
  {
    name: 'OrangeTopAppBar',
    module: 'orange-ui',
    category: '导航脚手架',
    summary: '大标题平滑折叠（28sp→18sp）与滚动玻璃',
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
    summary: '视差弹簧导航栈，兼容预测性返回手势',
    snippet: `val navStack = rememberOrangeNavStack("home")
OrangeNavHost(navStack = navStack) { route -> Screen(route) }`,
  },
  {
    name: 'OrangeModalDrawer',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '大屏限宽（320/360/400dp）同窗实时玻璃抽屉，支持滚动与手势关闭',
    snippet: `val drawerState = rememberOrangeDrawerState()
OrangeModalDrawer(
    drawerState = drawerState,
) { DrawerContent() }`,
  },
  {
    name: 'OrangeAtomTile',
    module: 'orange-ui',
    category: '数据展示',
    summary: '交互状态原子磁贴卡，支持大字数值、开关槽与底部微图扩展',
    snippet: `OrangeAtomTile(
    title = "实时帧率",
    value = "120 Hz",
    active = enabled,
    trailing = { OrangeSwitch(enabled, onToggle) },
) { OrangeSparkline(values = samples) }`,
  },
  {
    name: 'OrangeSparkline',
    module: 'orange-ui',
    category: '数据展示',
    summary: '轻量零依赖平滑趋势折线与渐变面积微图',
    snippet: `OrangeSparkline(
    values = listOf(42f, 54f, 68f, 82f, 94f),
    fillArea = true,
    showEndDot = true,
)`,
  },
  {
    name: 'OrangeDataTable',
    module: 'orange-ui',
    category: '数据展示',
    summary: '轻量可横向滚动数据表，支持表头点击排序指示与行点击回调',
    snippet: `OrangeDataTable(
    columns = listOf(OrangeTableColumn("模块", sortable = true)),
    rows = rows,
    sortColumnIndex = sortCol,
    sortDirection = sortDir,
    onColumnClick = ::toggleSort,
)`,
  },
  {
    name: 'OrangeTimeline',
    module: 'orange-ui',
    category: '数据展示',
    summary: '纵向流程时间线，支持已完成、进行中、待处理与告警四态节点',
    snippet: `OrangeTimeline(
    items = listOf(
        OrangeTimelineItem("校验通过", "06:10", "稳定", OrangeTimelineNodeStatus.Completed),
        OrangeTimelineItem("在线部署", "进行中", status = OrangeTimelineNodeStatus.Active),
    ),
)`,
  },
  {
    name: 'OrangeGlassCard / Expandable',
    module: 'orange-ui',
    category: '数据展示',
    summary: 'G2 平滑圆角玻璃卡片、可点击展开折叠卡与流光骨架占位',
    snippet: `OrangeGlassCard(
    level = OrangeGlassLevel.L1,
    cornerRadius = 20.dp,
    backdropState = backdropState,
) { CardBody() }`,
  },
  {
    name: 'OrangeListItem / IndexBar',
    module: 'orange-ui',
    category: '数据展示',
    summary: '1–3 行列表项、侧边 A–Z 拖拽定位索引条与分组标题栏',
    snippet: `OrangeListItem(title = "节点同步", subtitle = "12ms · 正常", badgeCount = 3, showChevron = true)
OrangeIndexBar(letters = letters, selectedIndex = idx, onSelect = { i, _ -> idx = i })`,
  },
  {
    name: 'OrangeStatCard / StepIndicator',
    module: 'orange-ui',
    category: '数据展示',
    summary: '仪表盘指标卡、多步骤水平进度条、键值行与 5 色语义标签',
    snippet: `OrangeStatCard(title = "帧率", value = "120", unit = "Hz", progress = 0.94f)
OrangeStepIndicator(steps = listOf("校验", "编译", "发布"), currentStep = 1)`,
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
    name: 'OrangeCenteredContent',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '大屏单栏居中限宽容器，支持 OrangeContentWidthPolicy（Form / Reading / Content / FullBleed）',
    snippet: `OrangeCenteredContent(policy = OrangeContentWidthPolicy.Reading) {
    ArticleBody()
}`,
  },
  {
    name: 'OrangeCanvasSideSplitLayout / ClassicRail',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '画布侧边工具分栏布局与 OS7 经典窄侧栏',
    snippet: `OrangeCanvasSideSplitLayout(
    sidePanelWidth = 320.dp,
    canvasContent = { CanvasArea() },
    panelContent = { InspectorPanel() },
)`,
  },
  {
    name: 'OrangeHudPill / OrangeHudSegmentedPill',
    module: 'orange-ui',
    category: '数据展示',
    summary: '轻量悬浮状态读数胶囊、加载取消胶囊与分段切换 HUD 胶囊',
    snippet: `OrangeHudPill(text = "100% · 120Hz", onClick = onReset)
OrangeLoadingPill(text = "同步中", onCancel = onCancel)`,
  },
  {
    name: 'OrangeVerticalDivider / OrangeTheme',
    module: 'orange-core',
    category: '导航脚手架',
    summary: '主题根容器（OrangeTheme）、沉浸式状态栏、无系统波纹与像素级细竖分割线',
    snippet: `OrangeTheme(seedColor = OrangeColorSeedPreset.Tangerine.seedColor) {
    OrangeNoSystemOverscroll { AppRoot() }
}`,
  },
  {
    name: 'OrangeOverlayPortal / OrangeGlassSourceBox',
    module: 'orange-glass',
    category: '导航脚手架',
    summary: '同窗实时玻璃背景采集源与防递归浮层宿主入口',
    snippet: `val backdrop = rememberOrangeGlassBackdrop()
OrangeGlassSourceBox(state = backdrop) { Content() }
OrangeOverlayPortal(visible = show, onDismissRequest = onDismiss) { _, _ -> Sheet() }`,
  },
]
