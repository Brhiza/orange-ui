# 🍊 Orange UI（橘子）

[![CI](https://github.com/Brhiza/orange-ui/actions/workflows/ci.yml/badge.svg)](https://github.com/Brhiza/orange-ui/actions/workflows/ci.yml)
[![Website](https://img.shields.io/badge/在线展示台-brhiza.github.io%2Forange--ui-FF6A1A)](https://brhiza.github.io/orange-ui/)
[![Release](https://img.shields.io/github/v/release/Brhiza/orange-ui?include_prereleases&label=release&color=FF6A1A)](https://github.com/Brhiza/orange-ui/releases)
[![Maven](https://img.shields.io/badge/Maven-brhiza.github.io%2Forange--ui%2Fmaven-FF6A1A)](https://brhiza.github.io/orange-ui/maven/)
[![License](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![API](https://img.shields.io/badge/API-26%2B%20(AGSL%2033%2B)-green.svg)](https://developer.android.com/about/versions/13)

面向 Android **手机、折叠屏与平板**的 Jetpack Compose UI 组件库，灵感来自 OriginOS 7 与 iPhone Duo。  
**零 Material 3 依赖**，支持 **Duo 液态胶囊 / OS7 原版贴边**双风格导航，179/179 命名可重启组件通过 Compose 编译器稳定性审计（Strong Skipping 模式下 **100% Skippable**；部分集合/范围参数仍建议调用方保持引用稳定）。

> 🌐 **在线交互展示台**：[brhiza.github.io/orange-ui](https://brhiza.github.io/orange-ui/)（网页实时切换 **直板手机 / 折叠屏 / 平板横屏**、Duo / OS7 原版导航、纯黑 OLED 与 85+ 组件速查）

---

## 核心特性

- **原汁原味系统美学**：G2 连续曲率平滑圆角、`1500 / 0.50` 原子动效物理弹簧、`Modifier.Node` 橡皮筋过界回弹与触控流体形变，浅色（`#F2F2F5`）与严格单调递增的纯黑 OLED 深色层阶（`#000000 < #1C1C1E < #242426 < #262629 < #2C2C2E < #2E2E32 < #333333`）及蓝调选中胶囊（`#381C6FE6` + `#7AA2FF`）；默认启用等宽数字 `tnum`（`TextStyle.withTabularNums()`）避免数值跳动。
- **双风格导航可选（`OrangeNavStyle`）**：默认提供 Duo 悬浮液态玻璃胶囊（展开侧栏 `84dp` / 纯图标 `58dp`）+ 右下角 `54dp` 热区钮；也可一行切回 **OS7 原版贴边风格**（直板机通栏贴底栏 `OrangeClassicBottomBar` / 折叠屏左侧 `80dp` 全高窄侧栏 `OrangeClassicNavigationRail`）。
- **折叠屏大屏与反一刀切适配（`600–899dp`）**：展开后主导航平滑切至**右侧中下拇指区 `84dp` 竖向玻璃胶囊**（`OrangeNavigationRail`）+ 右下角热区钮；内置**内容驱动**布局套件——`OrangeContentWidthPolicy`（`readingMaxWidth`：横屏 `640dp` / 折叠屏 `680dp` / 平板 `720dp`）、`OrangeAdaptiveColumns(minItemWidth = ...)`、`OrangeSupportingPaneLayout`（Fold6 `< 900dp` 停靠 `SideBySide` 时自动收起 Duo 侧栏避免三窄条挤压）、`OrangeTabletopLayout`、`OrangeAdaptiveSheet`、`OrangeModalDrawer(scrollable)`，以及可聚焦/可调宽 `OrangeTwoPaneLayout`（含 `OrangePaneFocusToggleButton`、`Alt+\` / `Ctrl+\` 快捷键、`OrangeTwoPaneStrategy` 与默认 `OrangeTabletopMode.Ignore`）、大屏等比扩列 `OrangeDataTable` 与 `OrangeSafePaneRegion` / `resolveOrangeVerticalHingeSafeRegion` 实体遮挡铰链避让。
- **横屏平板与键鼠就绪（`>= 900dp`）**：宽屏自动切换为左侧 `224dp` 常驻宽侧栏（`OrangePermanentSidebar`）、`OrangeTwoPaneLayout` 主栏 `360dp` 封顶、3 列仪表盘网格，并原生内置 `orangeHoverFocus` 鼠标悬停/键盘焦点边框与 `Esc` 键关闭浮层。
- **实时 AGSL 液态玻璃引擎**：API 33+ 同窗实时折射、三层遮罩混合、双光源内描边与**跟手边缘镜面高光**；提供 `高画质 (1.0x)` / `均衡 (0.75x)` / `省电 (0.50x)` 三档性能策略，内置 `NaN` uniform 净化、`MAX_GLASS_CAPTURE_DIM_PX = 4096` 等比降采样、共享 `OrangeGlassShaderPool` 与 `recordVersion`/`windowToken` 脏标记隔离守卫，低版本平滑降级。
- **动态品牌色、浮层优先级与多语言（`OrangeStrings`）**：`orangeColorSchemeFromSeed` 支持任意种子色自动推导浅底/OLED 深底语义色板（内置「橘子橙 `#FF6A1A`」等 6 套预设）与 Android 12+ 壁纸动态取色；内置 `OrangeOverlayPriority`（`Sheet/Drawer/Dialog/Popup/Critical`）且 `OrangeSnackbarHost` 渲染于浮层之上；内置 **87 项** `OrangeStrings` / `LocalOrangeStrings`（`Chinese` / `English` 预设）与 `@Immutable` 列表包装 `OrangeImmutableList`。
- **85+ 全场景组件**：涵盖胶囊柱图/圆环/仪表盘/热力图等可视化套件、AI 对话气泡/代码块、音频条/媒体网格/文件附件、公告横幅/结果页、筛选条/折叠面板/树形目录/分页器，以及月历区间选、时间线与预测性返回导航栈。

---

## 五形态统一多端适配（手机 · 横屏矮屏 · 折叠屏 · 平板）

| 维度 | 直板手机（`< 600dp`） | 横屏矮屏（高度 `< 480dp`） | 折叠屏展开（`600–899dp`） | 平板横屏 / 桌面窗（`>= 900dp`） |
|---|---|---|---|---|
| **主导航形态** | 底部 `54dp` 悬浮玻璃胶囊 | 右侧纯图标紧凑胶囊（不误触发常驻侧栏） | 右侧中下 Duo 竖向玻璃胶囊 | 左侧 `224dp` 常驻宽侧边栏（带标题与徽标） |
| **快捷动作区** | 底栏右侧 `54dp` 圆形热区钮 | 紧凑侧栏下方 `54dp` 圆形热区钮 | 侧栏下方 `54dp` 圆形热区钮 | 内容区右下角 `54dp` 悬浮热区钮（自动预留 `84dp`/`76dp` 避让槽；侧栏底部另设 `sidebarFooter`） |
| **顶栏与分栏** | 单列聚焦，大标题可折叠 | 自动切换紧凑单行顶栏（禁用大标题） | 内容满足最小宽度才分栏，辅助面板按需转 `SideSheet`；`tabletopMode` 默认 `Ignore`（真实悬停用 `OrangeTabletopLayout`） | 左栏封顶 `360dp` + 右侧详情铺满，表单/阅读按策略限宽居中，支持主画布+工具面板并排 |
| **网格与列数** | `1` 列（或按 `minItemWidth` 动态算列） | `2` 列自适应网格 | 按 `minItemWidth` 动态算列（不硬写死 2/3 列） | `3` 列自适应网格（玻璃卡双列限宽防长条） |
| **输入与浮层** | `400dp` 限宽弹窗 / 底部 `OrangeAdaptiveSheet` | 矮屏动态限高、可滚动面板 | `OrangeAdaptiveSpec` 统一限宽（弹窗 `440dp` / 侧栏 `360dp`），临时浮层默认侧边弹出并支持实体遮挡铰链避让 | 弹窗 `480dp` / 侧栏与抽屉 `400dp`，全端横向挖孔避让，支持键鼠悬停、`Focus` 框与 `Esc` 关浮层 |

---

## 视觉预览

### 直板手机实拍（1080×2400）

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/phone-compact-duo.png" width="100%"/><br/><sub><b>液态玻璃实验室与底部 Duo 胶囊</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/phone-components-basic.png" width="100%"/><br/><sub><b>基础控件、搜索框与开关滑块</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/phone-dashboard-list.png" width="100%"/><br/><sub><b>单列指标卡、滚动页签与列表</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/phone-action-sheet.png" width="100%"/><br/><sub><b>同窗 L4 实时玻璃操作表</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/phone-settings-tangerine-dark.png" width="100%"/><br/><sub><b>纯黑 OLED 与橘子橙强调色</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/phone-image-viewer.png" width="100%"/><br/><sub><b>全屏双指缩放与下拉关闭预览</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/phone-classic-nav.png" width="100%"/><br/><sub><b>OS7 原版通栏贴底导航（Classic）</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/phone-extended-kit.png" width="100%"/><br/><sub><b>原子磁贴、Sparkline 与月历扩展</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/phone-pro-kit.png" width="100%"/><br/><sub><b>图表看板、AI 对话与媒体进阶套件</b></sub></td>
  </tr>
</table>

### 折叠屏展开态实拍（2208×2480）

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/fold-glass-lab.png" width="100%"/><br/><sub><b>液态玻璃实验室与右侧 Duo 热区</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/fold-scroll-minimized.png" width="100%"/><br/><sub><b>下滑自动收纳为 54dp 单圆钮</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/fold-emerald-settings.png" width="100%"/><br/><sub><b>4:6 双栏设置与自定义主题强调色</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/fold-dashboard-list.png" width="100%"/><br/><sub><b>响应式 2×2 指标卡、滚动页签与列表</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/fold-action-sheet.png" width="100%"/><br/><sub><b>同窗 L4 实时玻璃操作表</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/fold-modal-drawer.png" width="100%"/><br/><sub><b>同窗模态玻璃侧滑抽屉</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/fold-classic-nav.png" width="100%"/><br/><sub><b>OS7 原版左侧全高窄侧栏（Classic）</b></sub></td>
    <td align="center" width="33%"></td>
    <td align="center" width="33%"></td>
  </tr>
</table>

### 平板横屏实拍（2560×1600）

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/images/tablet-glass-lab.png" width="100%"/><br/><sub><b>左侧常驻宽侧栏与双列液态玻璃</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/tablet-dashboard-list.png" width="100%"/><br/><sub><b>3 列仪表盘指标卡与通用列表</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/tablet-settings-dark.png" width="100%"/><br/><sub><b>三栏设置、纯黑 OLED 与橘子橙主题</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/images/tablet-extended-kit.png" width="100%"/><br/><sub><b>双列原子磁贴、月历与可排序数据表</b></sub></td>
    <td align="center" width="33%"><img src="docs/images/tablet-pro-kit.png" width="100%"/><br/><sub><b>平板双列图表、AI 与结构化目录</b></sub></td>
    <td align="center" width="33%"></td>
  </tr>
</table>

---

## 模块架构

```mermaid
flowchart TD
    APP["你的 Android / Jetpack Compose 应用"] --> NAV["orange-navigation\n自适应脚手架 / Duo 侧栏 / 双栏 / 抽屉 / 预测性返回"]
    APP --> PREF["orange-preference\n分组设置卡片 / 11+ 类设置行"]
    APP --> UI["orange-ui\n85+ 控件 / 同窗浮层宿主 / 表单 / 图表 / 轮播 / 预览"]
    NAV --> UI
    NAV --> GLASS
    PREF --> UI
    UI --> GLASS["orange-glass\nAGSL 折射着色器 / 点触光感 / 性能档位"]
    UI --> CORE
    GLASS --> CORE["orange-core\n主题色板 / 动态取色 / G2 圆角 / 原子动效 / 铰链断点 / 触感"]
```

| 模块 | 职责 | 源码目录 |
|---|---|---|
| `orange-core` | 双态与动态种子色板、`OrangeStrings` 多语言文案、`OrangeImmutableList` 稳定集合、字阶栅格、G2 平滑圆角、原子弹簧、`Modifier.Node` 过界回弹/按压、`WindowManager` 铰链姿态、触感封装 | [orange-core](orange-core) |
| `orange-glass` | 基于 `Modifier.Node` 的实时 AGSL 液态玻璃、跟手镜面高光、`OrangeTouchLight` 点触光感、`High / Balanced / LowPower` 降采样档位、组合树防循环隔离 | [orange-glass](orange-glass) |
| `orange-ui` | 同窗浮层宿主（`OrangeOverlayHost` / `OrangeOverlayPortal`）、卡片、按钮、列表、头像、指标卡、步进器、OTP、文本域、AI 输入底栏、滚轮选择器、弹窗/面板/操作表/大图预览 | [orange-ui](orange-ui) |
| `orange-preference` | 分组设置容器、`LazyListScope.orangePreferenceCategory` 回收分组 DSL、大屏 `Form` 限宽与 11+ 类设置项（含密码/校验文本输入与 `OrangeAdaptiveSheet` 单选） | [orange-preference](orange-preference) |
| `orange-navigation` | `OrangeAdaptiveScaffold`、Duo 右侧竖向胶囊与右下角热区钮、滚动自动收纳与拖拽扫选、`OrangeModalDrawer`、双栏与响应式网格、`OrangeNavHost` | [orange-navigation](orange-navigation) |
| `catalog` | 交互式组件展厅演示 App 与 Compose UI 自动化测试 | [catalog](catalog) |

---

## 快速开始

### 1. 添加仓库

使用官方自托管 **GitHub Pages Maven** 仓库（或克隆本仓库执行 `./gradlew publishToMavenLocal` 后从 `mavenLocal()` 引入）：

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://brhiza.github.io/orange-ui/maven") }
    }
}
```

### 2. 引入依赖

按需引入完整套件或单独模块（坐标统一为 `io.github.brhiza:orange-*:0.5.0-alpha03`）：

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.brhiza:orange-core:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-glass:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-ui:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-preference:0.5.0-alpha03")
    implementation("io.github.brhiza:orange-navigation:0.5.0-alpha03")
}
```

### 3. 最小接入示例

```kotlin
OrangeTheme(
    seedColor = OrangeColorSeedPreset.Tangerine.seedColor, // 或 dynamicColor = true 壁纸取色
) {
    val scrollBehavior = rememberOrangeNavScrollBehavior()
    CompositionLocalProvider(LocalOrangeGlassQuality provides OrangeGlassQuality.Balanced) {
        OrangeNoSystemOverscroll {
            OrangeAdaptiveScaffold(
                navItems = navItems,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                navScrollBehavior = scrollBehavior,
                hotCornerAction = {
                    OrangeHotCornerButton(onClick = { /* 快捷操作 */ }, emphasized = true) {
                        /* 图标 */
                    }
                },
            ) { contentPadding ->
                // 页面内容（折叠屏自动 4:6 分屏 / Duo 右侧拇指热区）
            }
        }
    }
}
```

---

## 详细文档

- [快速接入指南（环境、Manifest、Edge-to-Edge 与演示工程）](docs/getting-started.md)
- [主题色系统与液态玻璃材质深潜（Seed 取色、L0–L5 预设、性能调优）](docs/theming-and-glass.md)
- [折叠屏反一刀切选型矩阵与 iPhone Duo 导航规范（WidthPolicy、SupportingPane、Tabletop、AdaptiveSheet 与铰链避让）](docs/foldable-and-duo.md)
- [85+ 全量组件速查手册](docs/components.md)
- [版本变更记录（CHANGELOG）](CHANGELOG.md) · [贡献指南（CONTRIBUTING）](CONTRIBUTING.md)

---

## 本地构建与测试

```sh
# 1. 运行全部 JVM 单元测试、打包 Release AAR、发布至本地 Maven 并导出 Compose 稳定性报告
./gradlew testDebugUnitTest assembleRelease publishToMavenLocal -Porange.composeReports=true

# 2. 在已连接的真机或模拟器运行 Compose UI 自动化测试
./gradlew :catalog:connectedDebugAndroidTest

# 3. 仅安装演示 App 到测试设备
./gradlew :catalog:installDebug
```

---

## 开源协议与说明

- 本项目基于 [Apache License 2.0](LICENSE) 开源。
- 遵循 **Clean-Room 独立原创实现**，全部源码、AGSL 着色器与视觉 Token 均为自主编写，不包含任何厂商专有代码或二进制资源。
