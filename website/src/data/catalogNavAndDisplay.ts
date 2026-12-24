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
    summary: '直板底部胶囊 · 折叠屏侧栏 · 平板常驻宽侧栏，支持 Duo / OS7 原版双风格',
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
    name: 'OrangeFloatingBottomBar',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '54dp 手机端悬浮玻璃底栏，支持横向拖选与下滑收纳态',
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
    summary: 'Duo 右侧中下竖向玻璃胶囊，支持纯图标与长按提示',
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
    summary: '内容驱动主从双栏（满足最小宽度才分栏），支持专注展开详情、拖拽调宽与默认 Ignore 悬停策略',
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
    summary: '主画布 + 按需辅助面板：宽屏并排停靠，展开中等宽自动转侧栏，外屏/矮屏转底部面板',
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
    summary: '悬停分屏布局：仅真实 TABLETOP 且上下两区满足最小高度时按折痕拆分，否则保持平铺',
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
    summary: '内容驱动自适应多列网格（推荐 minItemWidth），也兼容按断点 1 / 2 / 3 列配置',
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
    summary: '可横向滚动的路径面包屑导航条，支持点击历史层级回跳',
    snippet: `OrangeBreadcrumb(
    items = listOf("首页", "模块", "扩展套件"),
    onItemClick = { depth = it + 1 },
)`,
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
    summary: '视差弹簧导航栈，兼容 Android 14+ 预测性返回手势',
    snippet: `val navStack = rememberOrangeNavStack("home")
OrangeNavHost(navStack = navStack) { route -> Screen(route) }`,
  },
  {
    name: 'OrangeModalDrawer',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '320dp 限宽同窗实时玻璃抽屉，适合目录与会话列表',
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
