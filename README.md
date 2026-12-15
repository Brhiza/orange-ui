# 🍊 Orange UI（橘子）

[![CI](https://github.com/Brhiza/orange-ui/actions/workflows/ci.yml/badge.svg)](https://github.com/Brhiza/orange-ui/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/Brhiza/orange-ui?include_prereleases&label=release&color=FF6A1A)](https://github.com/Brhiza/orange-ui/releases)
[![JitPack](https://jitpack.io/v/Brhiza/orange-ui.svg)](https://jitpack.io/#Brhiza/orange-ui)
[![License](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
[![API](https://img.shields.io/badge/API-26%2B%20(AGSL%2033%2B)-green.svg)](https://developer.android.com/about/versions/13)

面向 Android 手机与大屏折叠屏的 **OriginOS 7 + iPhone Duo Liquid Glass 风格 Jetpack Compose UI 组件库**。  
参考 `compose-miuix-ui/miuix` 模块化工程架构，按 **vivo X Fold6** 实机设计标尺进行数值与交互校准，**零 Material 3 依赖**，全组件通过 Compose 编译器稳定性审计（**100% Skippable**）。

---

## 核心特性

- **原汁原味系统美学**：G2 连续曲率平滑圆角、`1500 / 0.50` 原子动效物理弹簧、`Modifier.Node` 橡皮筋过界回弹与触控流体形变，浅色（`#F2F2F5`）与纯黑 OLED 深色（`#000000`）双态色板。
- **实时 AGSL 液态玻璃引擎**：API 33+ 同窗实时折射、三层遮罩混合、双光源内描边与**跟手边缘镜面高光**；提供 `高画质 (1.0x)` / `均衡 (0.75x)` / `省电 (0.50x)` 三档性能策略，低版本或独立窗口平滑降级。
- **iPhone Duo 大屏交互**：折叠屏展开态（`>= 600dp`）自动在**右侧中下拇指区**停靠竖向玻璃胶囊 + **右下角独立热区钮**；支持列表下滑自动收纳为 `54dp` 圆钮、按住拖拽扫选（Scrubbing）与纯图标长按提示。
- **真折叠屏与铰链感知**：接入 `Jetpack WindowManager`，识别 `FLAT` / `BOOK` / `TABLETOP` 姿态，`4:6` 双栏分屏自动避让实体铰链；内置 `OrangeCenteredContent` 表单限宽与 `OrangeAdaptiveColumns` 自适应 1/2/3 列网格。
- **动态品牌色系统**：`orangeColorSchemeFromSeed` 支持任意种子色自动推导浅底/OLED 深底语义色板（内置包含「橘子橙 `#FF6A1A`」在内的 6 套预设），并支持 Android 12+ 壁纸动态取色。
- **50+ 全场景组件**：涵盖数据仪表盘指标卡、通用列表、头像/头像组、步进器、OTP 验证码格、多行文本域、AI 对话输入底栏、同窗操作表、全屏双指缩放预览、模态玻璃侧滑抽屉与预测性返回导航栈。

---

## 视觉预览

### 折叠屏展开态（2208×2480）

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
</table>

### 手机外屏与全屏预览（1080×2400）

<table>
  <tr>
    <td align="center" width="50%"><img src="docs/images/phone-compact-duo.png" width="280"/><br/><sub><b>外屏底部悬浮玻璃胶囊 + 右下角热区钮</b></sub></td>
    <td align="center" width="50%"><img src="docs/images/phone-image-viewer.png" width="280"/><br/><sub><b>全屏双指缩放 / 下拉关闭媒体预览</b></sub></td>
  </tr>
</table>

---

## 模块架构

```mermaid
flowchart TD
    APP["你的 Android / Jetpack Compose 应用"] --> NAV["orange-navigation\n自适应脚手架 / Duo 侧栏 / 双栏 / 抽屉 / 预测性返回"]
    APP --> PREF["orange-preference\n分组设置卡片 / 7 类设置行"]
    APP --> UI["orange-ui\n50+ 控件 / 同窗浮层宿主 / 表单 / 列表 / 预览"]
    NAV --> UI
    NAV --> GLASS
    PREF --> UI
    UI --> GLASS["orange-glass\nAGSL 折射着色器 / 点触光感 / 性能档位"]
    UI --> CORE
    GLASS --> CORE["orange-core\n主题色板 / 动态取色 / G2 圆角 / 原子动效 / 铰链断点 / 触感"]
```

| 模块 | 职责 | 源码目录 |
|---|---|---|
| `orange-core` | 双态与动态种子色板、字阶栅格、G2 平滑圆角、原子弹簧、`Modifier.Node` 过界回弹/按压、`WindowManager` 铰链姿态、触感封装 | [orange-core](orange-core) |
| `orange-glass` | 基于 `Modifier.Node` 的实时 AGSL 液态玻璃、跟手镜面高光、`OrangeTouchLight` 点触光感、`High / Balanced / LowPower` 降采样档位、组合树防循环隔离 | [orange-glass](orange-glass) |
| `orange-ui` | 同窗浮层宿主（`OrangeOverlayHost` / `OrangeOverlayPortal`）、卡片、按钮、列表、头像、指标卡、步进器、OTP、文本域、AI 输入底栏、滚轮选择器、弹窗/面板/操作表/大图预览 | [orange-ui](orange-ui) |
| `orange-preference` | 分组设置容器与 7 类开箱即用设置项（文本、跳转、开关、复选、单选、滑块、下拉） | [orange-preference](orange-preference) |
| `orange-navigation` | `OrangeAdaptiveScaffold`、Duo 右侧竖向胶囊与右下角热区钮、滚动自动收纳与拖拽扫选、`OrangeModalDrawer`、双栏与响应式网格、`OrangeNavHost` | [orange-navigation](orange-navigation) |
| `catalog` | 交互式组件展厅演示 App 与 Compose UI 自动化测试 | [catalog](catalog) |

---

## 快速开始

### 1. 添加仓库

推荐使用 **JitPack**（或克隆本仓库执行 `./gradlew publishToMavenLocal` 后从 `mavenLocal()` 引入）：

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### 2. 引入依赖

按需引入完整套件或单独模块（通过 JitPack 引入时 Group 为 `com.github.Brhiza.orange-ui`；本地 Maven 发布坐标为 `io.github.brhiza:orange-*:0.5.0-alpha01`）：

```kotlin
// build.gradle.kts (JitPack)
dependencies {
    implementation("com.github.Brhiza.orange-ui:orange-core:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-glass:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-ui:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-preference:0.5.0-alpha01")
    implementation("com.github.Brhiza.orange-ui:orange-navigation:0.5.0-alpha01")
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
- [折叠屏适配与 iPhone Duo 导航规范（断点、铰链分屏、滚动收纳、拖拽扫选）](docs/foldable-and-duo.md)
- [50+ 全量组件速查手册](docs/components.md)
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
- 架构组织与交互完备度致敬 [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix)；所有源码、AGSL 着色器与视觉 Token 均为 **Clean-Room 独立原创实现**，不包含任何厂商专有代码或二进制资源。
