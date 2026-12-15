# Orange UI（橘子）

参考 `compose-miuix-ui/miuix` 模块化架构与旗舰交互规范打造的 **OriginOS 7 + iPhone Duo Liquid Glass 风格 Jetpack Compose 组件库**（Apache-2.0，零 Material3 依赖，已按 vivo X Fold6 `17.1.15.2.W10` 实机设计标尺校准）。

## 模块结构

| 模块 | 职责 |
|---|---|
| `orange-core` | 双态语义色板（浅色 + 纯黑 OLED）、动态主题色/任意种子色生成器（`orangeColorSchemeFromSeed` / `dynamicOrangeColorScheme`）、字阶与栅格常量、G2 连续曲率平滑圆角、原子动效弹簧、`Modifier.Node` 物理回弹与按压形变、折叠屏断点及铰链/悬停姿态感知（`BOOK`/`TABLETOP`/`FLAT`）、触感反馈 |
| `orange-glass` | 基于 `Modifier.Node` 的实时液态玻璃与点触光感（API 33+ 缓存式 AGSL 折射 + 跟手边缘镜面高光 + 模糊 + 三层融合 + 双光内描边 + `OrangeGlassQuality` 高画质/均衡/省电降采样档位 + `OrangeGlassSourceBox` 组合树防递归隔离，`< API 33` 与独立窗口优雅降级） |
| `orange-ui` | 生产级全套控件、无障碍语义与同窗玻璃浮层宿主：`OrangeScaffold`、`OrangeOverlayHost`/`OrangeOverlayPortal`、`OrangeTopAppBar`、卡片（`OrangeCard`/`OrangeGlassCard`/`OrangeExpandableCard`）、通用多行列表（`OrangeListItem`/`OrangeSectionHeader`）、头像与头像组（`OrangeAvatar`/`OrangeAvatarGroup`）、仪表盘统计与数据展示（`OrangeStatCard`/`OrangeTag`/`OrangeStatusDot`/`OrangeKeyValueRow`/`OrangeStepIndicator`）、表单输入框/多行文本域/验证码框（`OrangeTextField`/`OrangeTextArea`/`OrangeOtpField`）、数值步进器（`OrangeStepper`）、AI/消息输入底栏（`OrangeComposerBar`）、可滚动多分类页签与分页指示器（`OrangeScrollableTabRow`/`OrangePagerIndicator`）、悬浮工具栏、开关、单/区间滑块、复选/单选、分段页签、自适应同窗菜单/下拉/底部操作表（`OrangePopupMenu`/`OrangeDropdown`/`OrangeActionSheet`）、长按提示气泡（`OrangeTooltipBox`）、全屏双指缩放预览（`OrangeImageViewer`）、滚轮时间与日期选择、调色板、进度条、下拉刷新、侧滑操作行、骨架屏、提示条/Toast、横幅与空态 |
| `orange-preference` | 分组设置容器与设置项（文本、跳转、开关、复选、单选、滑块、下拉），默认 `14dp` 外边距与 `0.33dp` 细分割线 |
| `orange-navigation` | 深度对标 iPhone Duo（iOS 27 Liquid Glass）：滚动自动收纳/展开（`OrangeNavScrollBehavior`）、胶囊条水平/垂直拖拽扫选与液态透镜形变、纯图标侧栏长按浮出玻璃标签、外屏底部胶囊 + 右下角热区钮、Fold6 展开内屏右侧拇指区竖向胶囊 + 右下角热区、模态玻璃侧滑抽屉（`OrangeModalDrawer`）、铰链感知双栏分屏（`OrangeTwoPaneLayout`）、大屏限宽与响应式多列网格（`OrangeCenteredContent`/`OrangeAdaptiveColumns`）与原生预测性返回导航栈（`OrangeNavHost`） |
| `catalog` | 独立演示 App 与 Compose UI 自动化测试集 |

## 依赖引入

```kotlin
dependencies {
    implementation("io.github.orange:orange-core:0.5.0-alpha01")
    implementation("io.github.orange:orange-glass:0.5.0-alpha01")
    implementation("io.github.orange:orange-ui:0.5.0-alpha01")
    implementation("io.github.orange:orange-preference:0.5.0-alpha01")
    implementation("io.github.orange:orange-navigation:0.5.0-alpha01")
}
```

## 快速用法示例

```kotlin
OrangeTheme(
    seedColor = OrangeColorSeedPreset.Emerald.seedColor, // 或 dynamicColor = true 开启系统动态取色
) {
    val scrollBehavior = rememberOrangeNavScrollBehavior()
    CompositionLocalProvider(LocalOrangeGlassQuality provides OrangeGlassQuality.Balanced) {
        OrangeAdaptiveScaffold(
            navItems = navItems,
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            navScrollBehavior = scrollBehavior,
            hotCornerAction = { OrangeHotCornerButton(onClick = { ... }) { ... } },
        ) { padding -> ... }
    }
}
```

## 本地构建、稳定性审计与 Maven 发布

```sh
# 全部 JVM 单元测试 + Release AAR + 本地 Maven 打包 + Compose 稳定性报告
./gradlew testDebugUnitTest assembleRelease publishToMavenLocal -Porange.composeReports=true

# 真机 / 模拟器 Compose UI 自动化测试
./gradlew :catalog:connectedDebugAndroidTest
```
