export interface SeedPreset {
  id: string
  name: string
  hex: string
  darkHex: string
  onAccent: string
  onDarkAccent: string
  tintLight: string
  tintDark: string
}

export const SEED_PRESETS: SeedPreset[] = [
  {
    id: 'tangerine',
    name: '橘子橙',
    hex: '#FF6A1A',
    darkHex: '#FF7D38',
    onAccent: '#FFFFFF',
    onDarkAccent: '#140800',
    tintLight: 'rgba(255, 106, 26, 0.11)',
    tintDark: 'rgba(255, 125, 56, 0.16)',
  },
  {
    id: 'origin-blue',
    name: 'OriginOS 蓝',
    hex: '#0A59F7',
    darkHex: '#3B7CFF',
    onAccent: '#FFFFFF',
    onDarkAccent: '#FFFFFF',
    tintLight: 'rgba(10, 89, 247, 0.1)',
    tintDark: 'rgba(59, 124, 255, 0.15)',
  },
  {
    id: 'crimson',
    name: '绯红',
    hex: '#E53955',
    darkHex: '#FF5A73',
    onAccent: '#FFFFFF',
    onDarkAccent: '#FFFFFF',
    tintLight: 'rgba(229, 57, 85, 0.1)',
    tintDark: 'rgba(255, 90, 115, 0.15)',
  },
  {
    id: 'emerald',
    name: '翠绿',
    hex: '#10A86B',
    darkHex: '#25C483',
    onAccent: '#FFFFFF',
    onDarkAccent: '#03170E',
    tintLight: 'rgba(16, 168, 107, 0.1)',
    tintDark: 'rgba(37, 196, 131, 0.15)',
  },
  {
    id: 'amber',
    name: '琥珀',
    hex: '#E68A00',
    darkHex: '#FFA11A',
    onAccent: '#FFFFFF',
    onDarkAccent: '#1F1100',
    tintLight: 'rgba(230, 138, 0, 0.1)',
    tintDark: 'rgba(255, 161, 26, 0.15)',
  },
  {
    id: 'titanium',
    name: '钛灰',
    hex: '#5E6878',
    darkHex: '#8C97A8',
    onAccent: '#FFFFFF',
    onDarkAccent: '#0D1014',
    tintLight: 'rgba(94, 104, 120, 0.1)',
    tintDark: 'rgba(140, 151, 168, 0.15)',
  },
]

export interface GlassTierSpec {
  id: 'REAL' | 'NATURAL' | 'SOFT' | 'OFF'
  name: string
  blurPx: number
  saturate: number
  lightAlpha: number
  darkAlpha: number
  rimLight: string
  rimDark: string
  refractionNote: string
}

export const GLASS_TIERS: GlassTierSpec[] = [
  {
    id: 'REAL',
    name: '真实',
    blurPx: 26,
    saturate: 1.45,
    lightAlpha: 0.62,
    darkAlpha: 0.54,
    rimLight: 'rgba(255, 255, 255, 0.78)',
    rimDark: 'rgba(255, 255, 255, 0.22)',
    refractionNote: '高折射 · 强镜面描边',
  },
  {
    id: 'NATURAL',
    name: '自然',
    blurPx: 20,
    saturate: 1.3,
    lightAlpha: 0.74,
    darkAlpha: 0.66,
    rimLight: 'rgba(255, 255, 255, 0.65)',
    rimDark: 'rgba(255, 255, 255, 0.16)',
    refractionNote: '平衡折射 · 日常推荐',
  },
  {
    id: 'SOFT',
    name: '柔和',
    blurPx: 14,
    saturate: 1.12,
    lightAlpha: 0.85,
    darkAlpha: 0.78,
    rimLight: 'rgba(255, 255, 255, 0.45)',
    rimDark: 'rgba(255, 255, 255, 0.11)',
    refractionNote: '纯雾化模糊 · 零色散',
  },
  {
    id: 'OFF',
    name: '关闭',
    blurPx: 0,
    saturate: 1,
    lightAlpha: 0.96,
    darkAlpha: 0.94,
    rimLight: 'rgba(15, 20, 35, 0.08)',
    rimDark: 'rgba(255, 255, 255, 0.1)',
    refractionNote: '纯色省电退化层',
  },
]

export interface ScreenshotItem {
  id: string
  formFactor: 'phone' | 'fold'
  file: string
  title: string
  caption: string
}

export const SCREENSHOTS: ScreenshotItem[] = [
  {
    id: 'phone-compact-duo',
    formFactor: 'phone',
    file: 'phone-compact-duo.png',
    title: '液态玻璃与底部 Duo 胶囊',
    caption: '1080×2400 · L0–L5 光学材质、54dp 底部胶囊与右下角热区钮',
  },
  {
    id: 'phone-components-basic',
    formFactor: 'phone',
    file: 'phone-components-basic.png',
    title: '基础控件与搜索框',
    caption: '1080×2400 · 大标题、胶囊搜索栏、Chips、开关与滑块',
  },
  {
    id: 'phone-dashboard-list',
    formFactor: 'phone',
    file: 'phone-dashboard-list.png',
    title: '单列指标卡与通用列表',
    caption: '1080×2400 · 滚动频道页签、OrangeStatCard 与头像列表行',
  },
  {
    id: 'phone-action-sheet',
    formFactor: 'phone',
    file: 'phone-action-sheet.png',
    title: '同窗 L4 玻璃操作表',
    caption: '1080×2400 · 原生同窗遮罩、危险操作标红与独立取消胶囊',
  },
  {
    id: 'phone-settings-tangerine-dark',
    formFactor: 'phone',
    file: 'phone-settings-tangerine-dark.png',
    title: '纯黑 OLED 与橘子橙主题',
    caption: '1080×2400 · #000000 OLED 纯黑底色与 #FF6A1A 品牌强调色',
  },
  {
    id: 'phone-image-viewer',
    formFactor: 'phone',
    file: 'phone-image-viewer.png',
    title: '全屏媒体预览',
    caption: '1080×2400 · 双指缩放、双击放大、下拉关闭与白色状态栏自适应',
  },
  {
    id: 'fold-glass-lab',
    formFactor: 'fold',
    file: 'fold-glass-lab.png',
    title: '展开态液态玻璃实验室',
    caption: '2208×2480 · 右侧中下 Duo 竖向胶囊与右下角独立圆钮',
  },
  {
    id: 'fold-scroll-minimized',
    formFactor: 'fold',
    file: 'fold-scroll-minimized.png',
    title: '下滑自动收纳态',
    caption: '2208×2480 · 向下浏览自动收纳为 54dp 单圆钮，内容区宽度零跳变',
  },
  {
    id: 'fold-emerald-settings',
    formFactor: 'fold',
    file: 'fold-emerald-settings.png',
    title: '4:6 双栏设置与主题色',
    caption: '2208×2480 · 避让铰链的主从双栏与翠绿品牌强调色',
  },
  {
    id: 'fold-dashboard-list',
    formFactor: 'fold',
    file: 'fold-dashboard-list.png',
    title: '2×2 响应式指标卡与列表',
    caption: '2208×2480 · 展开态自动扩展双列仪表盘、步骤条与头像组',
  },
  {
    id: 'fold-action-sheet',
    formFactor: 'fold',
    file: 'fold-action-sheet.png',
    title: '大屏居中限宽操作表',
    caption: '2208×2480 · 宽屏限宽 420dp 的同窗 L4 实时玻璃操作菜单',
  },
  {
    id: 'fold-modal-drawer',
    formFactor: 'fold',
    file: 'fold-modal-drawer.png',
    title: '模态玻璃侧滑抽屉',
    caption: '2208×2480 · 320dp 限宽玻璃抽屉，支持拖拽与边缘关闭',
  },
]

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
    summary: '手机底部胶囊与折叠屏 Duo 侧栏全自动脚手架',
    snippet: `OrangeAdaptiveScaffold(
    navItems = items,
    selectedIndex = tab,
    onSelect = { tab = it },
    navScrollBehavior = rememberOrangeNavScrollBehavior(),
    hotCornerAction = { OrangeHotCornerButton(onClick = onCreate) { Icon(...) } },
) { contentPadding -> MainContent(contentPadding) }`,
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
    summary: '大屏右侧中下 Duo 竖向胶囊，支持纯图标长按提示',
    snippet: `OrangeNavigationRail(
    items = navItems,
    selectedIndex = selectedTab,
    onSelect = { selectedTab = it },
    compact = false,
)`,
  },
  {
    name: 'OrangeTwoPaneLayout',
    module: 'orange-navigation',
    category: '导航脚手架',
    summary: '4:6 主从双栏容器，感知 BOOK / TABLETOP 物理铰链',
    snippet: `OrangeTwoPaneLayout(
    showDetailOnCompact = showDetail,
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
    summary: 'G2 平滑圆角悬浮卡片，挂载 AGSL 折射与点触光感',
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
    summary: '通用 1–3 行列表项，含徽标、选中高亮与长按回调',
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
    summary: '48dp 固定高度 4 样式按钮（Primary / Secondary / Glass / Danger）',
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
    summary: '同窗 L4 实时玻璃操作菜单，含危险项与独立取消胶囊',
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
    summary: 'G2 30dp 圆角玻璃弹窗与下拉阻尼关闭底部面板',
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
