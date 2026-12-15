# Origix

参考 `compose-miuix-ui/miuix` 模块化架构与旗舰交互规范打造的 **OriginOS 7 风格 Jetpack Compose 组件库**（Apache-2.0），面向 Android 与折叠屏设备（已按 vivo X Fold6 `17.1.15.2.W10` 实机设计规范标尺校准）。

## 模块结构

| 模块 | 职责 |
|---|---|
| `origix-core` | 双态语义色板（浅色 + 纯黑 OLED）、字阶与栅格常量、G2 连续曲率平滑圆角、原子动效弹簧、越界回弹（`origixOverScroll`）、折叠顶栏联动控制器（`OrigixTopAppBarScrollBehavior`）、全局触感反馈（`OrigixHaptics`）、折叠屏窗口断点 |
| `origix-glass` | 实时液态玻璃（API 33+ 缓存式 AGSL 折射 + 模糊 + 三层融合 + 双光内描边 + `OrigixGlassSourceBox` 组合树防递归隔离，`< API 33` 与独立窗口优雅降级）、渐进式顶栏玻璃（`origixProgressiveGlass`）、点触光感 |
| `origix-ui` | 全套控件与同窗玻璃浮层宿主：`OrigixScaffold`、`OrigixOverlayHost`、`OrigixTopAppBar`、卡片、按钮、悬浮工具栏（`OrigixFloatingToolbar`）、环形拇指开关、齿轮滑块、复选/单选、搜索框/输入框、分段页签、下拉选择器（`OrigixDropdown`）、惯性滚轮选择器（`OrigixWheelPicker` / `OrigixTimePicker`）、调色板（`OrigixColorPicker`）、线性/环形进度条、下拉刷新（`OrigixPullToRefreshBox`）、侧滑操作行（`OrigixSwipeActionRow`）、提示条/Toast（`OrigixSnackbarHost` / `OrigixToast`）、横幅与空态（`OrigixBannerTip` / `OrigixEmptyState`）、弹窗与底部面板 |
| `origix-preference` | 分组设置容器与设置项（文本、跳转、开关、复选、单选、滑块、下拉），默认 `14dp` 外边距与 `0.33dp` 细分割线 |
| `origix-navigation` | 悬浮液态胶囊底栏（`< 600dp`）、左侧玻璃导航栏与 `4:6` 主从双栏分屏骨架（`>= 600dp` 折叠屏展开态），内置 `OrigixOverlayHost` 与 `OrigixSnackbarHost` |
| `catalog` | 独立演示 App：三档质感（真实 / 自然 / 柔和 / 关闭）实时切换、暗黑 OLED、全量组件交互、折叠屏展开双栏与实机 10 场景验收基准 |

## 对标 MIUIX 能力矩阵

| 能力领域 | MIUIX 对标对象 | Origix 实现 |
|---|---|---|
| 物理滚弹 | `overScrollVertical` | `Modifier.origixOverScroll` + `OrigixNoSystemOverscroll` |
| 触感体系 | 全控件 Haptic Feedback | `rememberOrigixHaptics` + `LocalOrigixHapticsEnabled` |
| 顶栏滚动联动 | `TopAppBar` + `MiuixScrollBehavior` | `OrigixTopAppBar` + `rememberOrigixTopAppBarScrollBehavior` + `origixProgressiveGlass` |
| 同窗真模糊浮层 | `Scaffold` + `SuperDialog` / `SuperBottomSheet` | `OrigixScaffold` / `OrigixAdaptiveScaffold` + `OrigixOverlayHost` |
| 下拉刷新 | `PullToRefresh` | `OrigixPullToRefreshBox`（阻尼 + 阈值震动） |
| 选择器家族 | `SuperDropdown` / `NumberPicker` / `ColorPicker` | `OrigixDropdown` / `OrigixDropdownPreference` / `OrigixWheelPicker` / `OrigixTimePicker` / `OrigixColorPicker` |
| 反馈与列表扩展 | `Snackbar` / `FloatingToolbar` / `SwipeAction` / `ProgressIndicator` | `OrigixSnackbarHost` / `OrigixToast` / `OrigixBannerTip` / `OrigixEmptyState` / `OrigixFloatingToolbar` / `OrigixSwipeActionRow` / `OrigixLinearProgressIndicator` / `OrigixCircularProgressIndicator` |

## 依赖引入

```kotlin
dependencies {
    implementation("io.github.origix:origix-core:0.2.0-alpha01")
    implementation("io.github.origix:origix-glass:0.2.0-alpha01")
    implementation("io.github.origix:origix-ui:0.2.0-alpha01")
    implementation("io.github.origix:origix-preference:0.2.0-alpha01")
    implementation("io.github.origix:origix-navigation:0.2.0-alpha01")
}
```

## 单页脚手架示例

```kotlin
OrigixScaffold(
    topBar = {
        OrigixTopAppBar(
            title = "设置",
            largeTitle = true,
            scrollBehavior = scrollBehavior,
        )
    },
) { padding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .origixOverScroll()
            .verticalScroll(rememberScrollState())
            .padding(padding),
    ) {
        // 页面内容在 OrigixGlassSourceBox 内渲染；弹窗/面板自动在同窗宿主折射背景
    }
}
```

## 本地构建与测试

```sh
./gradlew :origix-core:testDebugUnitTest :origix-glass:testDebugUnitTest
./gradlew :origix-core:assembleDebug :origix-glass:assembleDebug :origix-ui:assembleDebug :origix-preference:assembleDebug :origix-navigation:assembleDebug :catalog:assembleDebug
```
