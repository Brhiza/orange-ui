# Origix

参考 `compose-miuix-ui/miuix` 模块化架构与旗舰交互规范打造的 **OriginOS 7 + iPhone Duo Liquid Glass 风格 Jetpack Compose 组件库**（Apache-2.0，零 Material3 依赖，已按 vivo X Fold6 `17.1.15.2.W10` 实机设计标尺校准）。

## 模块结构

| 模块 | 职责 |
|---|---|
| `origix-core` | 双态语义色板（浅色 + 纯黑 OLED）、动态主题色/任意种子色生成器（`origixColorSchemeFromSeed` / `dynamicOrigixColorScheme`）、字阶与栅格常量、G2 连续曲率平滑圆角、原子动效弹簧、`Modifier.Node` 物理回弹与按压形变、折叠屏断点及铰链/悬停姿态感知（`BOOK`/`TABLETOP`/`FLAT`）、触感反馈 |
| `origix-glass` | 基于 `Modifier.Node` 的实时液态玻璃与点触光感（API 33+ 缓存式 AGSL 折射 + 跟手边缘镜面高光 + 模糊 + 三层融合 + 双光内描边 + `OrigixGlassQuality` 高画质/均衡/省电降采样档位 + `OrigixGlassSourceBox` 组合树防递归隔离，`< API 33` 与独立窗口优雅降级） |
| `origix-ui` | 生产级全套控件、无障碍语义与同窗玻璃浮层宿主：`OrigixScaffold`、`OrigixOverlayHost`、`OrigixTopAppBar`、卡片（`OrigixCard`/`OrigixGlassCard`/`OrigixExpandableCard`）、按钮与标签胶囊、完整表单输入框、搜索框、悬浮工具栏、开关、单/区间滑块、复选/单选、可滑动扫选分段页签、从触发按钮象限原地弹开的同窗玻璃菜单/下拉选择、滚轮时间与日期选择、调色板、进度条、下拉刷新、侧滑操作行、骨架屏、提示条/Toast、横幅与空态 |
| `origix-preference` | 分组设置容器与设置项（文本、跳转、开关、复选、单选、滑块、下拉），默认 `14dp` 外边距与 `0.33dp` 细分割线 |
| `origix-navigation` | 深度对标 iPhone Duo（iOS 27 Liquid Glass）：滚动自动收纳/展开（`OrigixNavScrollBehavior`）、胶囊条水平/垂直拖拽扫选（Scrubbing）与液态透镜形变、纯图标侧栏长按浮出玻璃标签、外屏底部胶囊 + 右下角热区钮、Fold6 展开内屏右侧拇指区竖向胶囊 + 右下角热区、铰链感知双栏分屏与原生预测性返回导航栈（`OrigixNavHost`） |
| `catalog` | 独立演示 App 与 Compose UI 自动化测试集 |

## 依赖引入

```kotlin
dependencies {
    implementation("io.github.origix:origix-core:0.4.0-alpha01")
    implementation("io.github.origix:origix-glass:0.4.0-alpha01")
    implementation("io.github.origix:origix-ui:0.4.0-alpha01")
    implementation("io.github.origix:origix-preference:0.4.0-alpha01")
    implementation("io.github.origix:origix-navigation:0.4.0-alpha01")
}
```

## 快速用法示例

```kotlin
OrigixTheme(
    seedColor = OrigixColorSeedPreset.Emerald.seedColor, // 或 dynamicColor = true 开启系统动态取色
) {
    val scrollBehavior = rememberOrigixNavScrollBehavior()
    CompositionLocalProvider(LocalOrigixGlassQuality provides OrigixGlassQuality.Balanced) {
        OrigixAdaptiveScaffold(
            navItems = navItems,
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            navScrollBehavior = scrollBehavior,
            hotCornerAction = { OrigixHotCornerButton(onClick = { ... }) { ... } },
        ) { padding -> ... }
    }
}
```

## 本地构建、稳定性审计与 Maven 发布

```sh
# 全部 JVM 单元测试 + Release AAR + 本地 Maven 打包 + Compose 稳定性报告
./gradlew testDebugUnitTest assembleRelease publishToMavenLocal -Porigix.composeReports=true

# 真机 / 模拟器 Compose UI 自动化测试
./gradlew :catalog:connectedDebugAndroidTest
```
