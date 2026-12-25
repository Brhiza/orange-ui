# 更新日志（Changelog）

All notable changes to **Orange UI（橘子）** are documented in this file.

## [Unreleased]

## [0.5.0-alpha04] - 2026-12-25

### 顶栏与卡片边界细节修复
- **紧凑顶栏内边距与卡片可选描边（`orange-ui`）**：对齐紧凑模式 `OrangeTopAppBar` 水平内边距，并为 `OrangeCard` 新增可选 `border` 参数（commit `662424f`）。

### 对齐 `orange-ui-web` v0.4.0–v0.5.0 视觉与实用能力
- **深色分段栏高对比与品牌色白字规则（`orange-core` / `orange-ui`）**：`OrangeColorScheme` 新增 `segmentedTrack`、`segmentedPill` 与 `segmentedPillBorder` 令牌并接入 `OrangeSegmentedTabRow`，消除暗黑模式下轨道比滑块更亮的反转问题；`orangeColorSchemeFromSeed` 对齐纯白文字优先策略，蓝/橘/绯红/翠绿/琥珀/紫等饱和品牌色在明暗双态均保持纯白文字且满足 `>= 4.5:1` 文本对比度与 `>= 3.0:1` 深色底面对比度，仅亮黄/浅青等高亮度色切换深黑字。
- **头像缩写、紧凑指标卡、窄屏表格卡片与瀑布流网格（`orange-ui` / `orange-navigation`）**：`OrangeAvatar` 升级 Unicode/中文末两字缩写提取；`OrangeStatCard` 新增 `compact` 单行紧凑模式与 `emphasizeValue` 主色数值；`OrangeDataTable` 新增 `mobileMode = Table / Auto / Cards` 窄屏堆叠卡片展示（保留排序胶囊条与行点击）；`OrangeAdaptiveColumns` 新增 `masonry` 瀑布流分列与公开 `distributeMasonryColumns(...)`；新增公开组件 `OrangeField` 与 `OrangeScrollStrip`。

### 深色 OLED 对比度、等宽数字、浮层层级、Fold6 三窄条修复与着色器守卫
- **深色 OLED 层阶与 `tnum` 等宽数字（`orange-core`）**：修正 `darkOrangeColorScheme()` 为严格单调亮度递增（`#000000 < #1C1C1E < #242426 < #262629 < #2C2C2E < #2E2E32 < #333333`），深色选中胶囊切换为蓝调 `Color(0x381C6FE6)` 并提亮 `actionLink` / `focusRing` 至 `#7AA2FF`；`OrangeTypography` 默认数值/正文样式启用 `tnum` 并新增 `TextStyle.withTabularNums()`；`rememberOrangeWindowInfo()` 统一窗体与硬件铰链密度口径（`resolveWindowDensityScale`）并按 `activity` 键控铰链状态。
- **全量国际化扩展（`orange-core`）**：`OrangeStrings` 扩充至 **87 项**字段（新增展开/收起状态、向下滑动关闭面板、表单校验、年月日/星期缩写 `weekdaysShort: OrangeImmutableList<String>`、色相/饱和度/明度/透明度、评分星级、抽屉与分栏重置文案）。
- **AGSL 液态玻璃着色器与离屏缓存守卫（`orange-glass`）**：`OrangeGlassShader` 新增 `NaN`/非有限值净化与圆角钳制；新增线程隔离共享 `OrangeGlassShaderPool`；`OrangeGlassModifier` 新增 `MAX_GLASS_CAPTURE_DIM_PX = 4096` 等比降采样保护；`OrangeGlassBackdropState` 新增非 Snapshot `recordVersion` 脏标记缓存与 `windowToken` 同窗采样隔离。
- **浮层 Z 轴优先级、Snackbar 置顶、Fold6 自动收起侧栏与抽屉滚动（`orange-ui` / `orange-navigation`）**：新增 `OrangeOverlayPriority`（`Sheet(10) < Drawer(15) < Dialog(20) < Popup(30) < Critical(40)`）；`OrangeScaffold` 与 `OrangeAdaptiveScaffold` 将 `OrangeSnackbarHost` 渲染于 `OrangeOverlayHost` 之上；Fold6（`< 900dp`）停靠 `OrangeSupportingPaneLayout` 时经 `LocalOrangeScaffoldRailMinimizeRequests` 自动收起右侧 `84dp` Duo 侧栏为 `54dp` 圆钮；`OrangeModalDrawer` 支持 `scrollable = true`、`union` 安全区与 `imePadding()`。
- **官网展示台与文档真值对齐**：`website/src/data/themeAndMedia.ts` 1:1 镜像 `OrangeGlassSpecs.kt` 与 `ORANGE_LAYOUT_SPECS`（Duo `84dp` / Classic `80dp` / 常驻侧栏 `224dp` / 阅读列宽 Fold6 `680dp` 与平板 `720dp`）；`SimulatorTabs.tsx` 支持点选 `L0–L5` 并去除重复遥测文案；优化 `LiveWorkbench.tsx`「强调色」间距与 `ScreenshotGallery.tsx`「开关」换行；同步更新 `docs/`、`README.md` 与 `CHANGELOG.md`。

### 国际化、稳定集合、惰性分组设置与折叠屏细节升级
- **多语言与稳定性原语（`orange-core`）**：新增 `@Immutable OrangeStrings`（87 项通用/浮层/输入/校验/日历/分页/色板/评分/导航抽屉与分栏无障碍文案，内置 `Chinese` 与 `English` 预设）、`LocalOrangeStrings` 与 `OrangeTheme(strings = ...)` / `OrangeTheme.strings`；新增 `@Immutable OrangeImmutableList`、`orangeImmutableListOf` 与 `toOrangeImmutableList`；`compose_compiler_config.conf` 新增 `androidx.compose.runtime.saveable.Saver` 稳定性规则。
- **惰性分组设置与输入/单选增强（`orange-preference`）**：新增 `OrangePreferenceCardPosition`、`resolvePreferenceCardPosition`、`OrangePreferenceLazyCardItem` 与 `LazyListScope.orangePreferenceCategory`（支持 `LazyColumn` 回收复用与 G2 分组圆角）；`OrangePreferenceCategory` 新增 `constrainWidthOnLargeScreen = false`（开启后收束至 `OrangeContentWidthPolicy.Form`）；`OrangeTextInputPreference` 新增 `singleLine`、`isPassword`、`confirmEnabled` 与 `imeAction`；`OrangeSingleChoiceDialogPreference` 升级为限高 `360.dp` 的 `LazyColumn` 并新增 `useAdaptiveSheet`。
- **双栏聚焦助手与多语言接入（`orange-navigation` / `orange-ui`）**：新增 `OrangePaneFocusToggleButton`，`OrangeTwoPaneLayout` 支持缩窄自动复位 `isDetailExpanded` 与 `Alt+\` / `Ctrl+\` 快捷键切换聚焦；`OrangeDataTable` 新增宽屏等比自动扩列消除右侧留白（窄屏保留 `col.width` 横向滚动）；全库共享默认 UI/无障碍文案接入 `OrangeTheme.strings`（保留 `OrangeDialog` / `OrangeActionSheet` 的 `null` 隐藏按钮契约）。
- **官网展示台与文档同步**：`DeviceSimulator` 升级 `Glass` 页签「参数面板 / 隐藏面板」（`OrangeSupportingPaneLayout` 桌面右侧嵌板 / 手机底部面板）、`Settings` 页签「专注全屏 / 恢复双栏」（`OrangePaneFocusToggleButton`）+ 可拖拽/滑块分栏比例调节，以及 `Controls / Overlays`「自适应面板」（`OrangeAdaptiveSheet` 手机底部 / 折叠与平板右侧）；同步更新 `docs/components.md`、`docs/theming-and-glass.md`、`docs/foldable-and-duo.md` 与 `README.md`。

### 折叠屏反一刀切自适应架构与浮层实体铰链避让
- **内容驱动核心原语（`orange-core`）**：新增 `OrangeContentWidthPolicy`（`Form / Reading / Content / FullBleed`）、`OrangeAdaptiveSpec.readingMaxWidth`（横屏 `640dp` / 折叠屏 `680dp` / 平板 `720dp`）与 `maxWidthFor(policy)`；新增 `OrangeWindowInfo.isSquareLike`、`hasOccludingHinge`、`preferSideSheet`、`canFitTwoPane(...)`、`canFitSupportingPane(...)`；新增 `OrangeSafePaneRegion` 与 `resolveOrangeVerticalHingeSafeRegion(...)`。
- **导航与分屏套件升级（`orange-navigation`）**：
  - `OrangeTwoPaneLayout` 新增 `OrangeTwoPaneState`（`rememberOrangeTwoPaneState()` 支持详情全屏聚焦与拖拽分栏比例复位）、`OrangeTwoPaneStrategy`（`Auto / ForceSinglePane`）、`OrangeTabletopMode`（默认 `Ignore` 避免微折误翻上下屏）、内容驱动阈值 `minMasterWidth / minDetailWidth` 与可选 `resizable = true` 拖拽调宽，配合 `movableContentOf` 保活状态。
  - 新增 `OrangeSupportingPaneLayout`（默认满屏主画布，宽屏足够时并排停靠，展开中等宽自动转 `OrangeSideSheet`，外屏/矮屏转 `OrangeBottomSheet`）。
  - 新增 `OrangeTabletopLayout`（仅真实 `TABLETOP` 且上下两区均满足 `minPaneHeight` 时按折痕拆分，否则维持平铺态）。
  - `OrangeCenteredContent` 新增 `policy: OrangeContentWidthPolicy?`；`OrangeAdaptiveColumns` 新增 `minItemWidth`、`minColumns`、`maxColumns` 内容驱动算列。
- **自适应浮层与实体铰链避让（`orange-ui`）**：新增 `OrangeAdaptiveSheet`（外屏/矮屏底部弹出，折叠屏/平板默认侧边弹出，支持 `preferBottomSheetOnFoldable = true`）；`OrangeDialog`、`OrangeActionSheet` 与 `OrangePopupMenu` 在 `hasOccludingHinge` 竖向实体铰链设备上自动约束至安全半屏内（无缝平铺屏零影响）。
- **文档与展示台**：更新 `docs/foldable-and-duo.md`（补充 6 类页面反一刀切选型矩阵与实体铰链避让说明）、`docs/components.md`、`README.md` 及官网组件目录。

## [0.5.0-alpha03] - 2026-12-21

### 液态玻璃四角独立圆角与组件增强
- **四角独立圆角折射（`orange-glass`）**：`OrangeGlassModifier` 与 `OrangeGlassShader` 支持 `float4 cornerRadii` 四角独立 SDF 计算，修复 `OrangeBottomSheet`（`G2TopRoundedCornerShape`）等非对称圆角容器在直角边角处出现假折射与内描边弧线的问题。
- **创作分栏与组件打磨（`orange-core` / `orange-ui` / `orange-navigation`）**：新增 `OrangeImmersiveSystemBarsEffect`、`Modifier.orangeInnerBorder` 与 `OrangeCanvasSideSplitLayout`；优化 `OrangeEdgeFade` 多段平滑渐隐，`OrangeSectionHeader` 新增 `trailingContent` 插槽，并增强 `OrangeHudPill`、`OrangeScrollableTabs` 与 `OrangeSlider`。

### 五形态多端体验统一对齐与实机复检
- **统一自适应规格源（`orange-core`）**：新增 `OrangeHeightClass`、`OrangeFormFactor`、`OrangeAdaptiveSpec`、`LocalOrangeSuppressStatusBarsPadding` 与 `resolveOrangeSidePanelWidth`，集中收敛直板竖屏、横屏矮屏、折叠屏展开、平板竖/横屏的页边距、阅读/表单限宽、浮层尺寸与推荐列数，并修正横屏矮屏误触发常驻 `224dp` 侧栏与 `isFoldInner` 的判定。
- **导航与浮层跨端一致（`orange-navigation` / `orange-ui`）**：横屏矮屏自动切换紧凑单行顶栏与紧凑纯图标侧栏；平板常驻宽侧栏下将 `hotCornerAction` 统一迁至内容区右下角并自动预留 `84dp`/`76dp` 避让槽（新增 `sidebarFooter` 插槽）；`TABLETOP` 下半屏自动抑制重复状态栏留白；全端顶栏、底栏与浮层补齐横向挖孔避让与动态高度上限，`OrangeSideSheet` 新增 `scrollable` 支持矮屏滚动，深色选中胶囊增强主题色对比度，`OrangeCodeBlock` 新增横滑边缘渐隐，`MainActivity` 关闭 API 29+ 导航栏强制对比度白条。
- **实机视觉与连接测试**：基于 Android 16 ARM64 硬件 GPU 模拟器完成直板浅/深、横屏矮屏、折叠屏展开、平板竖屏与平板横屏全形态截图复检，修复深色开关/滑块圆钮、玻璃 `L1`/`L4` 透明度与轮廓、`OrangeDonutChart` 双端圆帽角度与宽屏图例限宽、`OrangeNoticeBar` 右缘渐隐、`OrangeCircularGauge` 指示点等视觉缺陷；`connectedDebugAndroidTest` 6/6 全绿；非增量全量 Compose 报告下命名可重启组件 `179/179` 可跳过（`NON_SKIP=0`，基于 Strong Skipping 模式，部分集合/范围参数依赖引用相等性）。

### 深度 Review 修复与补齐
- **核心与液态玻璃（`orange-core` / `orange-glass`）**：修复 `G2RoundedCornerShape` 切线方向与零尺寸守卫、提取 `scaleG2Corners`；补充 `OrangeColorScheme` 完整语义前景色与状态色（含 WCAG 对比度校验 `onWarning`）、`LocalOrangeContentColor` 与 `OrangeSpacing.MinTouchTarget`；修复 `OrangeGlassSpecs` L3 极性与 L4 模糊单调性；新增 API 31–32 `RenderEffect` 实时模糊路径、修复双重 alpha 叠加与 `orangeTouchLight` 浅色/禁用逻辑。
- **组件全量健壮性与无障碍升级（`orange-ui`）**：统一提取 `OrangeInternalMath`（`coerceFiniteIn`、`orangeDaysInMonth`、`takeCodePoints`）；彻底修复 `OrangeColorPicker`（纯 Kotlin HSV 转换、保色相/保透明度、`showAlpha`）、`OrangeCharts` / `OrangeDonutChart` / `OrangeGauge` / `OrangeMetricRing` / `OrangeSparkline`（`NaN`/`Infinity`/`Float.MAX_VALUE` 防护、`<1` 总和百分比修复、弹簧过冲截断）、`OrangeWheelPicker` / `OrangeDatePicker` / `OrangeTimePicker`（防环回同步、`minuteStep`、`minDate`/`maxDate`）、`OrangeImageViewer`（统一手势仲裁兼容分页器与下拉关闭）、`OrangeDataTable`（横向滚动内分割线满宽）、`OrangeAvatar`（`Int.MIN_VALUE` 哈希与 Emoji 代理对安全）、`OrangeIndexBar`（悬浮气泡与横屏自适应）、`OrangeCalendar`（正反序区间、周一首列、固定六行、今日/限选/无障碍）、`OrangeNoticeBar`（WCAG 警告对比度）、`OrangeResultState`（独立次按钮与 `Info` 图标）及 `OrangeComposerBar` / `OrangeChatComponents` / `OrangeBadge` / `OrangeReadMoreText` / `OrangeMediaGrid` / `OrangeTimeline` 等。
- **新增缺失组件**：新增 `OrangeVerticalDivider`、`OrangeExtendedFloatingActionButton`、`OrangeTriStateCheckbox`、`OrangeContextMenuBox`、`OrangeSideSheet`、`OrangeCarousel`、`OrangeDatePickerDialog`、`OrangeTimePickerDialog`、`OrangeParameterDial`（`OrangeCircularGauge` 语义别名）、`OrangeMultiFilterBar`、`OrangePreferenceRow`、`OrangeActionPreference`、`OrangeTextInputPreference`、`OrangeStepperPreference`、`OrangeSingleChoiceDialogPreference`。
- **导航与设置（`orange-navigation` / `orange-preference`）**：修复 `OrangeNavHost` 重复路由 ID 与 `SaveableStateHolder` 保活、`OrangeTwoPaneLayout` 铰链坐标对齐与 `onCompactBack`、`OrangeAdaptiveScaffold` 挖孔屏/键盘/背景源隔离、`OrangeModalDrawer` 弹性手势与状态恢复；消除 `OrangePreferenceItems` 双层点击/双倍震动/双倍置灰。
- **工程、文档与测试**：移除 `orange-ui` 冗余 `tooling-preview` 依赖，对齐 `catalog` 版本号至 `orange.version`，`release-maven.yml` 补充 `-sources.jar` 校验；全面修复 `catalog` 演示并补充新组件入口；文档统一对齐自托管 GitHub Pages Maven 坐标；新增并扩充 5 模块 JVM 单元测试。

## [0.5.0-alpha02] - 2026-12-16

- 配置 GitHub Actions 自动发布 5 模块 Maven 产物至自托管 GitHub Pages 仓库（`https://brhiza.github.io/orange-ui/maven`）并同步触发网站部署。

## [0.5.0-alpha01] - 2026-12-16

### 新增组件与能力
- **品牌更名**：由早期内部代号更名为 **Orange UI（橘子）**，新增 `Tangerine`（橘子橙 `#FF6A1A`）主题强调色预设；Maven 坐标对齐为 `io.github.brhiza:orange-*:0.5.0-alpha01`。
- **同窗浮层入口**：新增公开 `OrangeOverlayPortal`，并强化内部活跃背景源防递归环路机制，杜绝误传同源 `backdropState` 触发渲染死循环。
- **信息列表、头像与仪表盘展示**：新增 `OrangeListItem`、`OrangeSectionHeader`、`OrangeAvatar`、`OrangeAvatarGroup`、`OrangeStatCard`、`OrangeTag`、`OrangeStatusDot`、`OrangeKeyValueRow`、`OrangeStepIndicator`。
- **进阶表单与 AI 输入**：新增 `OrangeStepper`（支持长按连发）、`OrangeTextArea`、`OrangeOtpField`（兼容短信自动填充与密文模式）、`OrangeScrollableTabRow`、`OrangePagerIndicator`、`OrangeComposerBar`。
- **大屏与浮层套件**：新增 `OrangeActionSheet`、`OrangeTooltipBox`、`OrangeImageViewer`（双指缩放/双击/下拉关闭及暗底白字 HUD 自适应）、`OrangeModalDrawer`、`OrangeCenteredContent` 与 `OrangeAdaptiveColumns`。
- **开源仓库与文档**：补齐完整中文文档（`README.md`、`docs/`）、实拍预览图集与 GitHub Actions CI / JitPack 支持。

## [0.4.0-alpha01] - 2026-12-16

- 新增任意种子色主题引擎（`orangeColorSchemeFromSeed` / `dynamicOrangeColorScheme`）。
- 为 `AGSL` 液态玻璃新增触控跟手边缘镜面高光与 `High / Balanced / LowPower` 三档采样性能策略。
- 深化 iPhone Duo 交互：滚动自动收纳/展开（`OrangeNavScrollBehavior`）、胶囊条水平/垂直拖拽扫选与液态拉伸、纯图标模式长按气泡提示、弹出菜单四象限动态缩放原点。
- 新增 GitHub Actions CI 工作流与按需 Compose Compiler 稳定性报告。

## [0.3.0-alpha01] - 2026-12-16

- 4 大热点修饰符（`orangeLiquidPress`、`orangeOverScroll`、`orangeTouchLight`、`orangeGlass`）全部迁移为现代 `Modifier.Node`。
- 集成 `androidx.window:window:1.3.0` 真硬件铰链姿态感知（`BOOK / TABLETOP`）与 Android 14+ 预测性返回导航栈（`OrangeNavHost`）。
- 升级 `OrangeTextField`、`.imePadding()` 软键盘避让、同窗自动翻转菜单与 `OrangeDatePicker` / `OrangeRangeSlider` / `OrangeChip` / `OrangeExpandableCard` / `OrangeSkeleton`。

## [0.2.0-alpha01] - 2026-12-16

- 全量补齐基础交互组件：`OrangeScaffold`、`OrangeOverlayHost`、`OrangePullToRefreshBox`、`OrangeSnackbar`、`OrangeToast`、`OrangeProgressIndicator`、`OrangeDropdown`、`OrangeBannerTip`、`OrangeEmptyState`、`OrangeWheelPicker`、`OrangeTimePicker`、`OrangeColorPicker`、`OrangeSwipeActionRow`、`OrangeFloatingToolbar`、`OrangePreferenceItems`。

## [0.1.0-alpha01] - 2026-12-16

- 首个内部原型版本，建立 `orange-core`、`orange-glass`、`orange-ui`、`orange-preference`、`orange-navigation` 5 模块基础体系与 G2 平滑圆角 / `AGSL` 液态玻璃规范。
