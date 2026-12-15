# 更新日志（Changelog）

All notable changes to **Orange UI（橘子）** are documented in this file.

## [0.5.0-alpha01] - 2026-12-16

### 新增组件与能力
- **品牌更名**：由早期内部代号更名为 **Orange UI（橘子）**，新增 `Tangerine`（橘子橙 `#FF6A1A`）主题强调色预设；Maven 坐标对齐为 `io.github.brhiza:orange-*:0.5.0-alpha01`。
- **同窗浮层入口**：新增公开 `OrangeOverlayPortal`，并强化 `LocalOrangeActiveSources` 活跃背景源防递归环路机制，杜绝误传同源 `backdropState` 触发渲染死循环。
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
