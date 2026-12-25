# 全量组件速查手册

以下按模块与使用场景汇总 **Orange UI（橘子）** 全部可用组件。

---

## 一、布局与导航脚手架（`orange-ui` / `orange-navigation`）

| 组件 | 所在模块 | 说明 |
|---|---|---|
| `OrangeScaffold` | `orange-ui` | 单页脚手架，集成顶栏、主内容区、`OrangeOverlayHost` 与渲染在浮层**之上**的 `OrangeSnackbarHost`（带 FAB 避让） |
| `OrangeAdaptiveScaffold` | `orange-navigation` | 5 形态全自适应脚手架，支持横屏矮屏紧凑导航、Fold6 停靠辅助面板时自动收起 Duo 侧栏、Snackbar 置顶、`sidebarFooter` 插槽与滚动收纳 |
| `OrangeTopAppBar` | `orange-ui` | 支持大标题平滑折叠（`28sp → 18sp`）与滚动渐显 `L1` 液态玻璃 |
| `OrangeFloatingBottomBar` | `orange-navigation` | `54dp` 悬浮玻璃底栏，支持横向拖拽扫选、收纳态与右侧热区钮槽位 |
| `OrangeNavigationRail` | `orange-navigation` | `84dp` / `58dp`（纯图标）Duo 竖向胶囊，支持拖拽扫选与长按文字提示 |
| `OrangeHotCornerButton` | `orange-navigation` | `54dp` 右下角独立拇指热区动作圆钮（支持普通玻璃态与主色强调态） |
| `OrangeTwoPaneLayout` | `orange-navigation` | 内容驱动主从双栏（满足 `minMasterWidth + minDetailWidth + gap` 才拆分），支持 `OrangeTwoPaneState` 全屏聚焦详情、`resizable` 拖拽调宽、`Alt+\` / `Ctrl+\` 快捷键聚焦切换、`OrangeTwoPaneStrategy` 与默认 `OrangeTabletopMode.Ignore` |
| `OrangePaneFocusToggleButton` | `orange-navigation` | 开箱即用的详情聚焦切换钮（读取 `OrangeTheme.strings.focusDetail` / `restoreSplit`），在双栏可拆分或已聚焦时显示，支持 `showWhenCompact = false` |
| `OrangeSupportingPaneLayout` | `orange-navigation` | 主画布 + 按需辅助面板（宽屏并排停靠 / 展开中等宽转 `OrangeSideSheet` / 外屏与矮屏转 `OrangeBottomSheet`；Fold6 `< 900dp` 停靠时自动请求收起 Duo `84dp` 侧栏，支持 `useGlass`、`imePadding` 与 `Back`/`Esc`） |
| `OrangeTabletopLayout` | `orange-navigation` | 悬停分屏布局（仅真实 `TABLETOP` 且上下两区均满足 `minPaneHeight` 时按折痕拆分，`movableContentOf` 跨形态保活） |
| `OrangeCenteredContent` | `orange-navigation` | 大屏单栏居中限宽容器，支持 `policy = OrangeContentWidthPolicy`（`Form 560dp` / `Reading 640·680·720dp` / `Content 760·840·980dp` / `FullBleed`） |
| `OrangeAdaptiveColumns` | `orange-navigation` | 自适应卡片网格，支持 `minItemWidth` 内容驱动算列数、`equalRowHeight` 等高及 `masonry` 瀑布流分列（`distributeMasonryColumns`） |
| `OrangeModalDrawer` | `orange-navigation` | 自适应限宽（`320/360/400dp`）同窗实时玻璃模态侧滑抽屉，支持 `scrollable = true`、`union` 安全区、`imePadding` 与手势关闭 |
| `OrangeNavHost` | `orange-navigation` | 轻量栈式路由容器，带视差弹簧与 Android 14+ 预测性返回手势 |
| `OrangePermanentSidebar` | `orange-navigation` | 平板横屏（`>= 900dp`）左侧 `224dp` 常驻宽侧边栏，支持头部标题与徽标 |
| `OrangeClassicBottomBar` / `OrangeClassicNavigationRail` | `orange-navigation` | OriginOS 7 原版通栏贴底栏与折叠屏左侧 `80dp` 全高贴边侧栏 |
| `OrangeCanvasSideSplitLayout` | `orange-navigation` | 画布主区与侧边工具栏分栏容器（宽屏侧并排 / 窄屏可切换） |
| `OrangeBreadcrumb` | `orange-ui` | 可横向滚动路径面包屑导航，支持点击历史层级回跳 |

---

## 二、列表、头像与数据展示（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeListItem` | 通用 1–3 行列表项，支持 `overline`、`subtitle`、`metaText`、`badgeCount`、`selected` 高亮底纹、`showChevron` 与长按回调 |
| `OrangeSectionHeader` | 列表分组标题栏，支持总数展示与右侧操作链接 |
| `OrangeAvatar` | 圆形或 G2 圆角方形头像，无外部图片依赖，自动按 `name` 生成 Unicode 缩写（中文取末 2 汉字、拉丁多词取首字母、支持 Emoji 代理对）与柔和配色，支持 `statusColor` 状态圆点 |
| `OrangeAvatarGroup` | 叠放头像组，超出 `maxVisible` 自动渲染 `+N` 胶囊 |
| `OrangeCard` / `OrangeGlassCard` | G2 `12dp` 圆角基础卡与搭载 `AGSL` + 点触光感的悬浮玻璃卡 |
| `OrangeExpandableCard` | 标题栏点击展开/收起内容的折叠卡片（带旋转指示箭头与弹簧显隐） |
| `OrangeAtomTile` | 交互状态原子磁贴卡片，支持大字数值、微色激活底纹、开关槽位与趋势微图 |
| `OrangeSparkline` | 轻量零依赖平滑趋势折线与渐变面积微图 |
| `OrangeDataTable` | 可横向滚动数据表格，支持列头排序指示、行点击、大屏等比自动扩列与窄屏卡片条目切换（`mobileMode = Table / Auto / Cards`） |
| `OrangeTimeline` | 纵向流程时间线（已完成、进行中、待处理、告警四态节点） |
| `OrangeIndexBar` | 侧边 A–Z 字母快速定位条，支持拖拽滑动并左侧浮出气泡提示 |
| `OrangeStatCard` | 仪表盘指标卡，支持大字数值、单位、涨跌/状态 `OrangeTag`、内嵌进度条、`compact` 单行紧凑模式与 `emphasizeValue` 主色强调 |
| `OrangeTag` | 5 种语义色调（`Neutral / Primary / Success / Warning / Destructive`）胶囊标签，支持填充与描边两种样式 |
| `OrangeStatusDot` | 运行状态指示圆点，支持 `pulsing = true` 呼吸动画 |
| `OrangeKeyValueRow` | 规整键值对展示行，支持等宽数字/代码字形 `monospace = true` |
| `OrangeStepIndicator` | 水平多步骤进度条（已完成对勾、当前高亮环、连接线进度） |
| `OrangeBadge` | `#F41222` 小红点或数字胶囊（`>99` 显示 `99+`） |
| `OrangeDivider` / `OrangeVerticalDivider` | 系统级细分割线（最小 `1px` 防亚像素丢失，支持水平/垂直方向与缩进） |
| `OrangeSurface` / `OrangeText` / `OrangeIcon` | 遵循 `LocalOrangeContentColor` 的基础容器、文本与 Canvas 图标基元 |
| `OrangeSkeleton` / `OrangeSkeletonCard` | 流光脉冲加载骨架占位 |

---

## 三、按钮与表单输入（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeButton` | 6 种样式（`Primary / Secondary / Destructive / Glass / Outlined / Ghost`），默认高度 `44dp`，内置 `loading` 态、流体按压缩放与触感 |
| `OrangeSplitButton` | 左侧主操作 + 竖分割线 + 右侧下拉触发区的分裂胶囊按钮 |
| `OrangeFloatingActionButton` / `OrangeExtendedFloatingActionButton` | 圆形 FAB 与可展开/收起的图标+文案扩展悬浮动作按钮 |
| `OrangeIconButton` | `40dp` 圆形图标按钮 |
| `OrangeChip` / `OrangeFilterChip` | G2 胶囊标签与可勾选筛选胶囊 |
| `OrangeField` | 统一表单项外壳（标题、必填 `*` 标、右侧辅助槽、说明文字与无障碍错误实时播报） |
| `OrangeScrollStrip` | 无滚动条横向滑动条容器，绘制阶段自动渲染 RTL 感知首尾边缘渐隐（零滚动重组） |
| `OrangeTextField` / `OrangeSearchBar` | 单行表单输入框（焦点/错误动画描边、密码显隐切换、码点安全计数、错误无障碍语义）与胶囊玻璃搜索框 |
| `OrangeTextArea` | 多行文本编辑域，支持 `minLines / maxLines / maxLength`、字数统计与底部自定义操作槽 |
| `OrangeOtpField` | 4–8 位验证码 / PIN 分格输入框，兼容系统短信填充与整串粘贴，支持 `masked = true` 密文圆点 |
| `OrangeStepper` | `- 值 +` 数值微调胶囊，支持长按连发递增/递减与到达边界自动置灰拦截 |
| `OrangeSwitch` | `46×24dp` 圆环轨道弹性开关 |
| `OrangeCheckbox` / `OrangeTriStateCheckbox` / `OrangeRadioButton` | G2 圆角复选框（含半选三态）与单选框 |
| `OrangeSlider` | 连续滑块（传入 `steps > 0` 即为带档位刻度与震动的分档滑块） |
| `OrangeRangeSlider` | 双端区间范围滑块 |
| `OrangeComposerBar` | 悬浮 `L1` 玻璃底部输入栏（1–4 行自动增高 + 发送态/流式生成停止按钮），开箱适配 AI 对话与 IM 场景 |
| `OrangeCalendar` | 阳历月历选择器（单选 / 起止日期区间选 / 日程标记点） |
| `OrangeRatingBar` | 原生绘制星级评分条，支持点按与横向拖拽调节整星或半星 |
| `OrangeCountdownButton` | 验证码获取 / 防连点倒计时按钮（自动每秒读秒并归零回调） |
| `OrangeTagInput` | 多标签胶囊输入框（支持添加、自动去重与点击删除） |
| `OrangeNumberPad` | G2 圆角安全数字与记账键盘（0–9、小数点/清空与确认） |

---

## 四、页签与滚轮选择器（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeSegmentedTabRow` | 锁定 `40dp` 高度的 2–4 项分段胶囊页签，支持独立深浅色轨道/滑块高对比令牌、手指横向拖拽扫选与弹性微拉伸 |
| `OrangeScrollableTabRow` | 面向 5–12+ 分类的横向滚动胶囊页签，选中项自动平滑滚入视野中心 |
| `OrangePagerIndicator` | 当前页平滑拉长成 `20dp` 的液态胶囊分页点（支持 `pageOffsetFraction` 实时跟手） |
| `OrangeCarousel` | 整合 `HorizontalPager`、`OrangePagerIndicator` 与 G2 圆角裁剪的横向轮播容器（支持自动轮播） |
| `OrangeDropdown` | 在 `OrangeOverlayHost` 内自动防溢出翻转的同窗玻璃下拉选择框 |
| `OrangeWheelPicker` | 惯性滚轮底座，支持刻度吸附 `Tick` 震动与防反馈环回同步 |
| `OrangeTimePicker` / `OrangeDatePicker` | 时分双滚轮（支持 `minuteStep`）与年月日三列联动（闰年校验、`minDate / maxDate` 约束） |
| `OrangeDatePickerDialog` / `OrangeTimePickerDialog` | 封装同窗 L4 玻璃 `OrangeDialog` 的开箱即用日期/时间选择弹窗 |
| `OrangeColorPicker` | HSV 色相/饱和度/明度与可选透明度（`showAlpha` 棋盘格）调色板，支持换行预设色块 |

---

## 五、浮层、媒体预览与反馈（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeDialog` | `L4` 液态玻璃弹窗（G2 `30dp` 圆角、大屏限宽、`.imePadding()` 避让与竖向遮挡铰链避让） |
| `OrangeBottomSheet` | 顶部 G2 `28dp` 圆角底部面板，支持手势下拉阻尼关闭、甩动速度关闭与阈值震动 |
| `OrangeSideSheet` | 折叠屏/平板侧边弹出面板（接入 `OrangeAdaptiveSpec` 多端宽度、`scrollable` 矮屏滚动、`Start / End` 拖拽关闭、RTL 与挖孔屏避让） |
| `OrangeAdaptiveSheet` | 自适应临时浮层（外屏/矮屏走 `OrangeBottomSheet`，折叠屏/平板默认走 `OrangeSideSheet`，支持 `preferBottomSheetOnFoldable = true`） |
| `OrangeActionSheet` | 底部操作表，支持标题描述、选中对勾、红字危险操作、独立「取消」胶囊与竖向遮挡铰链避让 |
| `OrangePopupMenu` / `OrangePopover` / `OrangeContextMenuBox` | 自动防溢出翻转、动态 `TransformOrigin` 与竖向遮挡铰链半屏夹紧玻璃菜单、通用浮层卡片与长按/右键上下文菜单容器 |
| `OrangeTooltipBox` | 包裹任意锚点的长按解释气泡（1.8 秒自动消隐） |
| `OrangeImageViewer` | 全屏同窗预览浮层（零图片库依赖），支持双指缩放、双击放大、平移夹紧、下拉关闭及自动白色状态栏图标 |
| `OrangeFloatingToolbar` | `54dp` 最小高度悬浮玻璃多动作工具栏（窄屏自动横向滚动） |
| `OrangeHudPill` / `OrangeLoadingPill` / `OrangeHudSegmentedPill` | 轻量悬浮状态读数胶囊、带环形加载+取消动作的加载胶囊与分段 HUD 切换胶囊 |
| `OrangeSnackbarHost` / `OrangeToast` | 玻璃底部提示条（支持 Action 撤销按钮）与轻量中心悬浮提示 |
| `OrangeBannerTip` | 4 种语义顶部提示横幅（支持关闭与操作链接） |
| `OrangePullToRefreshBox` | 物理阻尼下拉刷新容器（支持刷新阈值震动确认） |
| `OrangeSwipeActionRow` | 左滑弹性展开操作胶囊的行容器 |
| `OrangeLinearProgressIndicator` / `OrangeCircularProgressIndicator` | 确定态与无限流动/旋转加载指示器 |
| `OrangeEmptyState` | 空数据占位引导（标题、描述与主操作按钮） |
| `OrangeLoadingOverlay` | 同窗 `L4` 液态玻璃加载遮罩（支持取消按钮与 `Esc` 退层） |

---

## 六、设置页组件（`orange-preference`）

- `OrangePreferenceCategory`：自动包裹 `OrangeCard` 与组标题/底部注解；支持 `constrainWidthOnLargeScreen = false`（开启后在折叠屏/平板居中限宽至 `OrangeContentWidthPolicy.Form`）。
- `OrangePreferenceCardPosition` / `resolvePreferenceCardPosition(index, count)` / `OrangePreferenceLazyCardItem`：面向 `LazyColumn` 的分组圆角卡片项（`Single` 四角圆、`First` 顶圆、`Middle` 方角、`Last` 底圆），可选缩进底分割线与 `constrainWidthOnLargeScreen`。
- `LazyListScope.orangePreferenceCategory(title, footer, count, key, constrainWidthOnLargeScreen, itemContent)`：`LazyColumn` 原生分组 DSL，兼具列表项完整回收复用与 OriginOS 7 G2 分组卡片外观。
- `OrangePreferenceDivider`：设置行之间的系统级细分割线（默认对齐卡片水平内边距）。
- `OrangePreferenceRow`：通用设置行骨架（统一触达高度、图标与文字槽位）。
- `OrangeTextPreference` / `OrangeNavigationPreference` / `OrangeActionPreference`：信息展示、跳转详情与可执行动作行。
- `OrangeTextInputPreference` / `OrangeStepperPreference` / `OrangeSingleChoiceDialogPreference`：弹窗输入（支持 `singleLine`、`isPassword`、`confirmEnabled` 校验回调与 `imeAction = ImeAction.Done` 回车提交）、行内步进与单选弹窗（限高 `360.dp` 的 `LazyColumn` 长列表 + 可选 `useAdaptiveSheet = true` 切换 `OrangeAdaptiveSheet`）。
- `OrangeSwitchPreference` / `OrangeCheckboxPreference` / `OrangeRadioPreference`：全行可点单层语义联动开关、复选与单选。
- `OrangeSliderPreference`：内嵌实时数值显示与双击归零的滑块设置项。
- `OrangeDropdownPreference`：全行可点且支持 `List<String>` 与 `List<OrangeDropdownOption>` 的下拉设置项。

---

## 七、图表可视化、AI 对话与进阶结构套件（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeBarChart` | OriginOS 7 胶囊圆角柱状图，支持柱体选中态高亮、弹簧过渡动画与悬停聚焦态 |
| `OrangeDonutChart` | 多段圆弧环图（支持间隙控制、中心大字摘要与百分比右侧图例） |
| `OrangeGauge` | 只读 240° 仪表盘弧形刻度器，适合容量、性能与健康度读数 |
| `OrangeCircularGauge` / `OrangeParameterDial` | 交互式圆形参数旋钮（支持单/双向弧与双击归零，`OrangeParameterDial` 为语义别名） |
| `OrangeHeatmapGrid` | GitHub 风格 G2 圆角活跃度热力图矩阵（5 档图例，`>14` 列自动横向滚动） |
| `OrangeComparisonBar` | 多项比例分段横向胶囊对比条（`FlowRow` 自动换行图例防挤压） |
| `OrangeMetricRing` | 三环同心圆目标进度对比器，附带左侧三环动画与右侧指标列 |
| `OrangeChatBubble` | 收发双向对话气泡，内置发送者角标、时间戳与圆角容器 |
| `OrangeTypingIndicator` | 三点呼吸律动流式生成中胶囊指示器 |
| `OrangeCodeBlock` | 等宽代码块容器，自带语言标签头、横向滚动与剪贴板一键复制回执 |
| `OrangeCallout` | 四语义色条引用提示卡（`Info / Success / Warning / Destructive`） |
| `OrangeReadMoreText` | 长文本截断折叠与「展开全文 / 收起」弹簧动画文本块 |
| `OrangeAudioPlayerBar` | 语音/播客播放条（几何播放/暂停图标、实时进度条与倍速切换胶囊） |
| `OrangeMediaGrid` | 多列正方形媒体/相册网格，末尾自动渲染 `+N` 剩余计数蒙层 |
| `OrangeFileTile` | 文件与安装包附件行（格式标牌、体积元信息、内嵌上传/下载进度条与操作钮） |
| `OrangeNoticeBar` | 顶部跑马灯公告条（支持 `marquee` 横向滚动与一键关闭） |
| `OrangeResultState` | 居中结果确认页（几何状态徽标、说明文案与主/次级双操作按钮） |
| `OrangeFilterBar` / `OrangeMultiFilterBar` | 横向可滚动单选与多选筛选胶囊条，支持数量角标与无障碍语义 |
| `OrangeAccordion` | 分组折叠手风琴列表（支持单展开或多展开及物理弹簧显隐） |
| `OrangeTreeView` | 多层级树形目录视图（缩进层级、折叠箭头、节点角标与选中底纹） |
| `OrangePagination` | 智能 `…` 省略号收拢的分页器胶囊条 |

---

## 八、核心宿主、主题与 `remember*` 状态工厂

| 导出符号 | 所在模块 | 说明 |
|---|---|---|
| `OrangeTheme` | `orange-core` | 根主题容器，提供双态/种子/动态色板、字阶、质感、触感、`windowInfo` 与 `strings`（`OrangeStrings`） |
| `OrangeStrings` / `LocalOrangeStrings` | `orange-core` | **87 项**共享文案与无障碍描述模型（内置 `Chinese` / `English` 预设，含 `weekdaysShort` 不可变列表），经 `OrangeTheme(strings = ...)` 注入并由 `OrangeTheme.strings` 读取 |
| `TextStyle.withTabularNums` | `orange-core` | 为文本样式启用等宽数字（`tnum`），`OrangeTypography` 默认数值/正文样式已内置防抖对齐 |
| `OrangeImmutableList` / `orangeImmutableListOf` / `toOrangeImmutableList` | `orange-core` | 面向 Compose 稳定性的 `@Immutable` 只读列表包装器（防御性复制、复用空/已包装实例、结构化相等） |
| `OrangeNoSystemOverscroll` | `orange-core` | 禁用系统默认过界波纹，配合 `orangeOverScroll()` 实现统一物理回弹 |
| `OrangeImmersiveSystemBarsEffect` | `orange-core` | 沉浸式状态栏/导航栏图标对比度与显隐副作用 |
| `rememberOrangeWindowInfo` | `orange-core` | 监听窗口断点、横屏矮屏、`isSquareLike` / `hasOccludingHinge` / `preferSideSheet` 与 `WindowManager` 硬件铰链姿态 |
| `OrangeContentWidthPolicy` / `OrangeAdaptiveSpec.readingMaxWidth` | `orange-core` | 单栏宽度语义策略（`Form / Reading / Content / FullBleed`）与阅读限宽（`640 / 680 / 720dp`），配合 `maxWidthFor(policy)` 读取 |
| `OrangeSafePaneRegion` / `resolveOrangeVerticalHingeSafeRegion` | `orange-core` | 竖向实体遮挡铰链安全半屏区域数据模型与计算原语（无遮挡铰链时无约束直返） |
| `rememberOrangeHaptics` | `orange-core` | 获取受 `LocalOrangeHapticsEnabled` 控制的触感反馈句柄 |
| `rememberOrangeTopAppBarScrollBehavior` | `orange-core` | 顶栏大标题折叠与滚动重叠状态控制器 |
| `OrangeGlassSourceBox` | `orange-glass` | 实时 AGSL 玻璃背景采集源容器 |
| `rememberOrangeGlassBackdrop` | `orange-glass` | 创建与背景采集源绑定的 `OrangeGlassBackdropState` |
| `OrangeOverlayPortal` / `OrangeOverlayPriority` | `orange-ui` | 同窗实时玻璃浮层挂载入口与层级枚举（`Sheet(10) < Drawer(15) < Dialog(20) < Popup(30) < Critical(40)`，稳定排序并防递归隔离） |
| `rememberOrangeOverlayHostState` | `orange-ui` | 创建同窗浮层宿主状态 |
| `rememberOrangeSnackbarHostState` | `orange-ui` | 创建玻璃底部提示条宿主状态 |
| `rememberOrangeSwipeActionState` | `orange-ui` | 控制 `OrangeSwipeActionRow` 展开/收起状态 |
| `rememberOrangeDrawerState` | `orange-navigation` | 控制 `OrangeModalDrawer` 开关与动画状态 |
| `OrangeTwoPaneState` / `rememberOrangeTwoPaneState` | `orange-navigation` | 主从双栏状态控制器（详情全屏展开聚焦、拖拽分栏比例调节与复位） |
| `OrangeTwoPaneStrategy` / `OrangeTabletopMode` | `orange-navigation` | 双栏策略枚举（`Auto / ForceSinglePane`）与悬停显式启用枚举（默认 `Ignore`） |
| `rememberOrangeNavScrollBehavior` | `orange-navigation` | 导航胶囊滚动自动收纳/展开控制器 |
| `rememberOrangeNavStack` | `orange-navigation` | 创建轻量栈式路由状态（配合 `OrangeNavHost`） |
