# 自适应布局与双风格导航指南

Orange UI 针对直板手机、大屏折叠屏与平板电脑提供自适应布局骨架，并支持 **Duo 液态胶囊** 与 **OS7 原版贴边** 两套导航视觉风格。

---

## 1. 窗口断点与真实铰链感知

`OrangeTheme.windowInfo` 自动监听配置变化与 `androidx.window.layout.WindowInfoTracker` 硬件折痕状态：

| 宽度断点 | 典型形态 | 主导航策略 | 双栏分屏 |
|---|---|---|---|
| `COMPACT` (`< 600dp`) | 直板机、折叠屏外屏 | Duo：底部 `54dp` 悬浮胶囊 / 原版：通栏贴底栏 | 单栏（遇硬件半折转双栏） |
| `MEDIUM` (`600–839dp`) / `840–899dp` | 折叠屏展开内屏（含 Fold6 `841dp`） | Duo：右侧中下竖向胶囊 / 原版：左侧 `80dp` 贴边栏 | `4:6` 主从双栏 + 铰链避让 |
| `EXPANDED` (`>= 900dp`) | 平板横屏、桌面分屏窗 | 左侧 `224dp` 常驻宽侧栏（`OrangePermanentSidebar`） | 左栏封顶 `360dp`，右侧铺满详情 |

当设备处于半折状态时，`windowInfo.posture` 会自动识别为：
- `OrangeFoldPosture.BOOK`（竖向铰链书本态）：`OrangeTwoPaneLayout` 左右分栏自动避开中间铰链宽度；
- `OrangeFoldPosture.TABLETOP`（横向铰链悬停态）：上下分栏自动将内容与控制区分隔在折痕上下两侧。

---

## 2. iPhone Duo 拇指热区导航

展开大屏时，顶部或左上角汉堡菜单距离右手拇指过远。`OrangeAdaptiveScaffold` 默认采用 **Duo 右侧中下拇指区方案**：

- **展开内屏（`>= 600dp`）**：右侧偏下停靠竖向 `L1` 液态玻璃胶囊（`OrangeNavigationRail`）+ 正下方 `10dp` 独立圆形热区钮（`OrangeHotCornerButton`），彻底解放左侧与上方视野。
- **外屏 / 直板机（`< 600dp`）**：底部悬浮 `54dp` 玻璃胶囊（`OrangeFloatingBottomBar`）+ 右侧同款 `54dp` 圆形热区钮，维持单手右下角操作肌肉记忆一致。

### 关键交互能力

1. **滚动自动收纳 / 展开**：传给脚手架 `navScrollBehavior = rememberOrangeNavScrollBehavior()`，页面向下浏览超过阈值后，导航胶囊平滑形变为一颗 `54dp` 单圆钮（内容区预留宽度锁稳不跳变），点击或上滑、切页时弹性展开。
2. **手指拖拽扫选（Scrubbing）**：在底部胶囊、竖向侧栏或分段页签上按住直接横向/竖向滑动，指示胶囊会按滑动方向产生液态拉伸（`Scale + Rim Highlight`），经过每个页签瞬时切页并带 `SegmentTick` 触感反馈。
3. **纯图标模式长按标签**：设置 `compactRail = true` 将侧栏收窄至 `58dp` 纯图标胶囊，长按任意图标会在内侧浮出玻璃提示气泡。
4. **左手镜像与原版贴边风格**：支持 `railSide = OrangeRailSide.Start` 切至左侧，或传 `navStyle = OrangeNavStyle.Classic` 切回 OS7 原版通栏贴底栏（`OrangeClassicBottomBar`）/ 折叠屏左侧全高贴边栏（`OrangeClassicNavigationRail`）。

---

## 3. 多栏分屏与响应式表单/网格

### 主从双栏（`OrangeTwoPaneLayout`）

```kotlin
OrangeTwoPaneLayout(
    showDetailOnCompact = showDetail, // 窄屏下切换显示 master 或 detail
    masterPane = { ListScreen(onSelect = { showDetail = true }) },
    detailPane = { DetailScreen(onBack = { showDetail = false }) },
)
```

### 大屏表单居中限宽（`OrangeCenteredContent`）

避免单栏表单、登录页、关于页在大屏横跨全屏难以阅读：

```kotlin
OrangeCenteredContent(maxWidth = 600.dp) {
    LoginFormColumn()
}
```

### 自适应 1 / 2 / 3 列网格（`OrangeAdaptiveColumns`）

可直接放进 `Column(Modifier.verticalScroll(...))` 或 `LazyColumn` 单个 `item` 中，零嵌套滑动冲突：

```kotlin
OrangeAdaptiveColumns(
    itemCount = stats.size,
    compactColumns = 1,
    mediumColumns = 2,
    expandedColumns = 3,
) { index ->
    OrangeStatCard(title = stats[index].title, value = stats[index].value)
}
```

---

## 4. 预测性返回栈、模态侧滑抽屉与平板键鼠交互

- **`OrangeNavHost` + `rememberOrangeNavStack(initialRoute)`**：推入/退栈采用 OriginOS 7 视差弹簧（底层退让 `26%` + 压暗遮罩），并自动接入 Android 14+ 系统边缘侧滑跟手预览（`PredictiveBackHandler`）。
- **`OrangeModalDrawer`**：大屏限宽 `320dp` 的同窗 `L4` 玻璃抽屉，支持 `Start` / `End` 停靠与跟手横滑关闭，非常适合放 AI 对话历史或文件目录。
- **外接键鼠体验（平板 / 桌面窗）**：
  - `Modifier.orangeHoverFocus(...)`：零重组 `Modifier.Node` 实现，已内建于 `OrangeButton`、`OrangeIconButton`、`OrangeCard`、`OrangeGlassCard`、`OrangeListItem`、`OrangePermanentSidebar` 与设置项行，支持指针悬停微亮与键盘 `2dp` 焦点描边。
  - `Esc` 键关闭浮层：`OrangeOverlayHost` 自动为顶层浮层承接焦点的同时监听 `Key.Escape`，一键退掉 `OrangeDialog`、`OrangeActionSheet`、`OrangeBottomSheet`、`OrangeModalDrawer` 与 `OrangeImageViewer`。
