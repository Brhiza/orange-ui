# 自适应布局与双风格导航指南

Orange UI 针对直板手机、大屏折叠屏与平板电脑提供**内容驱动、反一刀切**的自适应布局套件，并支持 **Duo 液态胶囊** 与 **OS7 原版贴边** 两套导航视觉风格。

---

## 1. 折叠屏反一刀切选型矩阵

不要因为“屏幕变宽了”就把每个页面都硬拆成左右两半。近似正方形的折叠屏内屏（`windowInfo.isSquareLike`）强行对半分栏，往往同时压扁主内容与辅助区；微折状态下默认翻转上下屏，也会打断日常浏览。请按真实内容形态选型：

| 页面原型 | 推荐组件 / 策略 | 何时**不该**拆成左右两屏 | 典型参数与阈值 |
|---|---|---|---|
| **单栏表单 / 登录 / 阅读** | `OrangeCenteredContent(policy = ...)` | 单一阅读流、设置表单或登录页没有独立第二任务栏，拆两半只会浪费空间或把输入框拉成细条 | `OrangeContentWidthPolicy.Form`（`formMaxWidth = 560dp`）/ `Reading`（`readingMaxWidth = 640 / 680 / 720dp`）/ `Content`（`760 / 840 / 980dp`）/ `FullBleed` |
| **卡片 / 图标 / 设置网格** | `OrangeAdaptiveColumns(minItemWidth = ...)` | 网格项自带合理最小宽度，硬写死 2/3 列会导致中等屏挤压换行、超宽屏卡片过胖；更不该为凑双栏造空右侧栏 | 推荐 `minItemWidth = 260.dp`（配合 `minColumns` / `maxColumns` 按实际可用宽度动态算列数） |
| **主画布 / 预览 + 按需工具/参数面板** | `OrangeSupportingPaneLayout` | 工具/属性面板是低频按需呼出的，默认就该干净满屏展示主画布；只有总宽足够容纳两者时才并排停靠 | `minMainWidth = 420.dp` + `supportingWidth = 320.dp` + `1dp` 才并排；展开中等宽自动转右侧 `OrangeSideSheet`；外屏/矮屏转 `OrangeBottomSheet` |
| **主从列表详情** | `OrangeTwoPaneLayout` | 容器不足 `minMasterWidth + minDetailWidth + gap`，或用户进入专注查看详情态时，不要硬塞成两列挤文字；普通列表页也不要微折就翻上下屏 | `minMasterWidth = 280.dp`、`minDetailWidth = 360.dp`；配 `rememberOrangeTwoPaneState()` 支持全屏展开详情；`resizable = true` 可拖拽调宽；`tabletopMode` 默认 `OrangeTabletopMode.Ignore` |
| **视频 / 预览 / 演示悬停** | `OrangeTabletopLayout` | 未进入真实 `TABLETOP` 悬停态，或上下任一区域高度不足 `minPaneHeight` 时，不要按折痕硬切，保持平铺即可 | `minPaneHeight = 180.dp`、`enableTabletop = true`；不满足条件时平滑回退 `flatContent` 或纵向堆叠 |
| **临时筛选 / 详情浮层** | `OrangeAdaptiveSheet` | 临时动作或筛选条件不应长期占死一侧主栏；窄屏/矮屏更适合底部单手触达，大屏则默认侧边弹出避免遮挡中央视野 | 默认 `presentation = OrangeAdaptiveSheetPresentation.Auto`；若展开屏上仍希望保持底部习惯，传 `preferBottomSheetOnFoldable = true` |

> **一句话原则**：先让内容满足舒适阅读/操作宽度（`OrangeContentWidthPolicy` / `minItemWidth` / `minMasterWidth + minDetailWidth` / `minMainWidth + supportingWidth`），再决定是否分栏；默认干净、按需展开，只有真需要并排对比或悬停操作时才拆分。

---

## 2. 窗口断点、能力判定与真实铰链感知

`OrangeTheme.windowInfo` 自动监听配置变化与 `androidx.window.layout.WindowInfoTracker` 硬件折痕状态：

| 宽度断点 | 典型形态 | 主导航策略 | 默认布局思路 |
|---|---|---|---|
| `COMPACT` (`< 600dp`) | 直板机、折叠屏外屏 | Duo：底部 `54dp` 悬浮胶囊 / 原版：通栏贴底栏 | 单栏聚焦，浮层走底部 `OrangeBottomSheet` |
| `MEDIUM` (`600–839dp`) / `840–899dp` | 折叠屏展开内屏（含 Fold6 `841dp`） | Duo：右侧中下 `84dp`（纯图标 `58dp`）竖向胶囊 / 原版：左侧 `80dp` 贴边栏 | 按内容最小宽度决定单/双栏；辅助面板停靠时自动收起 Duo 侧栏避免三窄条挤压 |
| `EXPANDED` (`>= 900dp`) | 平板横屏、桌面分屏窗 | 左侧 `224dp` 常驻宽侧栏（`OrangePermanentSidebar`） | 左栏封顶 `360dp`，主画布可与工具面板并排停靠 |

### `OrangeWindowInfo` 常用内容驱动属性与辅助函数

- `windowInfo.isSquareLike`：宽/高均 `>= 600dp` 且宽高比落在 `0.78f..1.28f` 的近似正方大屏判定。
- `windowInfo.hasOccludingHinge`：仅在存在会分隔/遮挡内容的实体铰链时为 `true`（无缝平铺屏与无折痕直板/平板均为 `false`）。
- `windowInfo.preferSideSheet`：宽 `>= 600dp` 且非矮屏横屏（`heightClass != COMPACT`）时返回 `true`。
- `windowInfo.canFitTwoPane(minMasterWidth = 280.dp, minDetailWidth = 360.dp, gap = 1.dp)`：判断是否足够容纳主从双栏。
- `windowInfo.canFitSupportingPane(minMainWidth = 420.dp, supportingWidth = 300.dp, gap = 1.dp)`：判断是否足够主区与辅助面板并排。
- **`windowInfo` 密度口径统一**：`rememberOrangeWindowInfo()` 使用统一 `resolveWindowDensityScale(localDensity, config.densityDpi)` 换算窗口尺寸与硬件铰链坐标，并按 `activity` 键控铰链状态，避免缩放/多窗场景下坐标错位或残留旧铰链。
- **`OrangeCenteredContent` / `OrangeDataTable` 策略**：阅读列宽严格遵循 `readingMaxWidth`（横屏 `640dp` / 折叠屏 `680dp` / 平板 `720dp`），表单列宽封顶 `560dp`。

当设备处于半折状态时，`windowInfo.posture` 会识别为：
- `OrangeFoldPosture.BOOK`（竖向铰链书本态）：仅在两边都满足最小宽度时按物理铰链避让分栏；
- `OrangeFoldPosture.TABLETOP`（横向铰链悬停态）：配合 `OrangeTabletopLayout` 或显式开启 `OrangeTwoPaneLayout(tabletopMode = OrangeTabletopMode.DetailTop / MasterTop)` 将上下区分离至折痕两侧。

---

## 3. 实体遮挡铰链避让（浮层零副作用）

在双屏实体缝隙或遮挡铰链设备（`windowInfo.hasOccludingHinge == true` 且为竖向铰链）上，居中的弹窗与菜单若跨缝渲染会被物理切开：

- **通用计算原语**：`resolveOrangeVerticalHingeSafeRegion(containerWidthDp, containerLeftDp, hinge, preferEndSide = true, minRegionWidthDp = 280.dp)` 返回 `OrangeSafePaneRegion(startOffsetDp, widthDp, isConstrained)`；无有效遮挡铰链或两侧均不足最小宽度时直接返回不受约束的整容器区域。
- **`OrangeDialog` / `OrangeActionSheet`**：检测到竖向遮挡铰链时，自动将弹窗/操作表约束在安全半屏内居中，不骑跨中缝。
- **`OrangePopupMenu`**：存在锚点窗口坐标与竖向遮挡铰链时，自动将菜单水平位置夹紧在锚点所属半屏内，避免选项跨缝。
- **无缝折叠屏与直板/平板零影响**：当 `!windowInfo.hasOccludingHinge` 时，上述浮层的尺寸、位置与动效与此前完全一致。

---

## 4. 六类自适应容器用法示例

### 单栏表单与阅读限宽（`OrangeCenteredContent`）

```kotlin
// 登录 / 设置表单（560dp 封顶）
OrangeCenteredContent(policy = OrangeContentWidthPolicy.Form) {
    LoginFormColumn()
}

// 文档 / 长文阅读（横屏 640dp · 折叠屏 680dp · 平板 720dp）
OrangeCenteredContent(policy = OrangeContentWidthPolicy.Reading) {
    ArticleBody()
}
```

### 内容驱动自适应网格（`OrangeAdaptiveColumns`）

可直接放进 `Column(Modifier.verticalScroll(...))` 或 `LazyColumn` 单个 `item` 中，零嵌套滑动冲突：

```kotlin
OrangeAdaptiveColumns(
    itemCount = stats.size,
    minItemWidth = 260.dp,
    minColumns = 1,
    maxColumns = 6,
) { index ->
    OrangeStatCard(title = stats[index].title, value = stats[index].value)
}
```

未传 `minItemWidth` 时仍兼容按断点指定 `compactColumns / mediumColumns / expandedColumns`。

### 主画布 + 按需辅助面板（`OrangeSupportingPaneLayout`）

默认干净满屏展示主画布；宽屏足够容纳 `minMainWidth + supportingWidth + 1dp` 时平滑并排停靠，展开中等宽自动转右侧 `OrangeSideSheet`，外屏/矮屏转 `OrangeBottomSheet`。在 Fold6 等 `< 900dp` 折叠屏展开态停靠 `SideBySide` 面板时，脚手架通过 `LocalOrangeScaffoldRailMinimizeRequests` 自动将右侧 `84dp` Duo 竖向胶囊收起为 `54dp` 圆钮，避免“主栏 | 辅助面板 | 竖轨”三窄条挤压；并支持 `useGlass` 玻璃表面、`imePadding()` 与 `BackHandler` / `Esc` 关闭。

```kotlin
OrangeSupportingPaneLayout(
    showSupportingPane = inspectorOpen,
    onDismissSupportingPane = { inspectorOpen = false },
    supportingTitle = "参数面板",
    supportingWidth = 320.dp,
    minMainWidth = 420.dp,
    mainContent = { CanvasPreview() },
    supportingContent = { InspectorControls() },
)
```

### 可聚焦、可调宽主从双栏（`OrangeTwoPaneLayout`）

```kotlin
val twoPaneState = rememberOrangeTwoPaneState()

OrangeTwoPaneLayout(
    showDetailOnCompact = showDetail,
    state = twoPaneState,
    strategy = OrangeTwoPaneStrategy.Auto,
    tabletopMode = OrangeTabletopMode.Ignore, // 默认忽略悬停翻上下屏
    minMasterWidth = 280.dp,
    minDetailWidth = 360.dp,
    resizable = true, // 非竖向铰链下支持拖拽调宽，双击复位
    onCompactBack = { showDetail = false },
    masterPane = { ListScreen(onSelect = { showDetail = true }) },
    detailPane = {
        DetailScreen(
            onBack = { showDetail = false },
            headerActions = {
                OrangePaneFocusToggleButton(state = twoPaneState)
            },
        )
    },
)
```

内部通过 `movableContentOf` 与 `SaveableStateProvider` 协同保活，单栏 ↔ 双栏 ↔ 详情专注全屏切换时不丢失滚动与表单状态。

- **`OrangePaneFocusToggleButton(state, modifier, showWhenCompact = false)`**：开箱即用的切换按钮，读取 `OrangeTheme.strings.focusDetail`（「专注全屏」）/ `restoreSplit`（「恢复双栏」）；默认优先读取容器级 `LocalOrangeTwoPaneCanSplit` 判定是否可拆分（脱离容器时回退 `windowInfo.canFitTwoPane()`）。
- **缩窄自动复位与状态持久化**：从双栏宽度缩窄回 `COMPACT` 时自动清理 `isDetailExpanded`，`userResized` 随 `OrangeTwoPaneState.Saver` 持久保存。
- **硬件键盘快捷键与指针反馈**：在可拆分或已聚焦态下支持 `Alt+\` 或 `Ctrl+\` 快速切换详情全屏聚焦；可调分栏线支持水平缩放指针与左右方向键调宽。

### 大屏数据表与设置页细节

- **`OrangeDataTable` 等比扩列**：在折叠屏/平板等宽屏容器内，若可用宽度超出 `minTableWidth`（含水平内边距 `16.dp`），自动按比例等比扩展每列宽度以填满卡片消除右侧空隙；窄屏则严格保留各列 `col.width` 并启用横向滚动。
- **独立设置页限宽与回收**：`OrangePreferenceCategory`、`OrangePreferenceLazyCardItem` 与 `LazyListScope.orangePreferenceCategory` 均支持 `constrainWidthOnLargeScreen = true`，自动居中并收束至 `OrangeContentWidthPolicy.Form`（`560dp`），避免开关行在展开屏横拉过长。

### 悬停分屏（`OrangeTabletopLayout`）

仅在真实 `TABLETOP`（或水平分离铰链）且上下两区均满足 `minPaneHeight` 时按折痕拆分：

```kotlin
OrangeTabletopLayout(
    minPaneHeight = 180.dp,
    topContent = { VideoPlayerViewport() },
    bottomContent = { PlaybackControls() },
    flatContent = { FullScreenPlayerWithOverlay() },
)
```

### 自适应临时浮层（`OrangeAdaptiveSheet`）

```kotlin
OrangeAdaptiveSheet(
    visible = filterOpen,
    onDismissRequest = { filterOpen = false },
    title = "筛选条件",
    presentation = OrangeAdaptiveSheetPresentation.Auto,
    preferBottomSheetOnFoldable = false,
) {
    FilterSheetBody()
}
```

---

## 5. iPhone Duo 拇指热区导航

展开大屏时，顶部或左上角汉堡菜单距离右手拇指过远。`OrangeAdaptiveScaffold` 默认采用 **Duo 右侧中下拇指区方案**：

- **展开内屏（`>= 600dp`）**：右侧偏下停靠竖向 `L1` 液态玻璃胶囊（`OrangeNavigationRail`）+ 正下方 `10dp` 独立圆形热区钮（`OrangeHotCornerButton`），彻底解放左侧与上方视野。
- **外屏 / 直板机（`< 600dp`）**：底部悬浮 `54dp` 玻璃胶囊（`OrangeFloatingBottomBar`）+ 右侧同款 `54dp` 圆形热区钮，维持单手右下角操作肌肉记忆一致。

### 关键交互能力

1. **滚动自动收纳 / 展开**：传给脚手架 `navScrollBehavior = rememberOrangeNavScrollBehavior()`，页面向下浏览超过阈值后，导航胶囊平滑形变为一颗 `54dp` 单圆钮（内容区预留宽度锁稳不跳变），点击或上滑、切页时弹性展开。
2. **手指拖拽扫选（Scrubbing）**：在底部胶囊、竖向侧栏或分段页签上按住直接横向/竖向滑动，指示胶囊会按滑动方向产生液态拉伸（`Scale + Rim Highlight`），经过每个页签瞬时切页并带 `SegmentTick` 触感反馈。
3. **纯图标模式长按标签**：设置 `compactRail = true` 将侧栏收窄至 `58dp` 纯图标胶囊，长按任意图标会在内侧浮出玻璃提示气泡。
4. **左手镜像与原版贴边风格**：支持 `railSide = OrangeRailSide.Start` 切至左侧，或传 `navStyle = OrangeNavStyle.Classic` 切回 OS7 原版通栏贴底栏（`OrangeClassicBottomBar`）/ 折叠屏左侧全高贴边栏（`OrangeClassicNavigationRail`）。

---

## 6. 预测性返回栈、浮层层级、模态侧滑抽屉与平板键鼠交互

- **`OrangeNavHost` + `rememberOrangeNavStack(initialRoute)`**：推入/退栈采用 OriginOS 7 视差弹簧（底层退让 `26%` + 压暗遮罩），并自动接入 Android 14+ 系统边缘侧滑跟手预览（`PredictiveBackHandler`）。
- **`OrangeModalDrawer(scrollable = true)`**：大屏自适应限宽（手机 `320dp` / 折叠 `360dp` / 平板 `400dp`）的同窗 `L4` 玻璃抽屉，合并 `union` 安全区与 `imePadding()` 防止软键盘遮裁菜单项，支持 `Start` / `End` 停靠、跟手横滑关闭及 `OrangeTheme.strings.sideNavDrawer` 无障碍标签。
- **`OrangeOverlayPriority` 与浮层上层 `Snackbar`**：`OrangeOverlayHost` 按 `Sheet(10) < Drawer(15) < Dialog(20) < Popup(30) < Critical(40)` 稳定排序，确保弹窗始终盖过抽屉/面板、下拉菜单盖过弹窗；`OrangeScaffold` 与 `OrangeAdaptiveScaffold` 均将 `OrangeSnackbarHost` 渲染在 `OrangeOverlayHost` **之上**，使模态浮层内触发的提示条仍清晰可见并可被 TalkBack 朗读。
- **外接键鼠体验（平板 / 桌面窗）**：
  - `Modifier.orangeHoverFocus(...)`：零重组 `Modifier.Node` 实现，已内建于 `OrangeButton`、`OrangeIconButton`、`OrangeCard`、`OrangeGlassCard`、`OrangeListItem`、`OrangePermanentSidebar` 与设置项行，支持指针悬停微亮与键盘 `2dp` 焦点描边。
  - `Esc` 键关闭浮层：`OrangeOverlayHost` 自动为顶层浮层承接焦点的同时监听 `Key.Escape`，一键退掉 `OrangeDialog`、`OrangeActionSheet`、`OrangeBottomSheet`、`OrangeModalDrawer` 与 `OrangeImageViewer`。
