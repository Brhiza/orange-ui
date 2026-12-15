# Origix

参考 `compose-miuix-ui/miuix` 模块化架构与旗舰交互规范打造的 **OriginOS 7 风格 Jetpack Compose 组件库**（Apache-2.0），面向 Android 与折叠屏设备（已按 vivo X Fold6 `17.1.15.2.W10` 实机设计规范标尺校准）。

## 模块结构

| 模块 | 职责 |
|---|---|
| `origix-core` | 双态语义色板（浅色 + 纯黑 OLED）、字阶与栅格常量、G2 连续曲率平滑圆角、原子动效弹簧、`Modifier.Node` 物理回弹与按压形变、折叠屏断点及铰链/悬停姿态感知（`BOOK`/`TABLETOP`/`FLAT`）、全局触感反馈（`OrigixHaptics`） |
| `origix-glass` | 基于 `Modifier.Node` 的实时液态玻璃与点触光感（API 33+ 缓存式 AGSL 折射 + 模糊 + 三层融合 + 双光内描边 + `OrigixGlassSourceBox` 组合树防递归隔离，`< API 33` 与独立窗口优雅降级）、渐进式顶栏玻璃 |
| `origix-ui` | 生产级全套控件、无障碍语义与同窗玻璃浮层宿主：`OrigixScaffold`、`OrigixOverlayHost`、`OrigixTopAppBar`、卡片（含可折叠 `OrigixExpandableCard`）、按钮与标签胶囊（`OrigixChip`/`OrigixFilterChip`）、完整表单输入框（焦点描边/校验/密码/计数）、搜索框、悬浮工具栏、开关、单/区间滑块、复选/单选、分段页签、自适应防溢出同窗菜单/下拉选择（`OrigixPopupMenu`/`OrigixDropdown`）、滚轮时间与日期选择（`OrigixTimePicker`/`OrigixDatePicker`）、调色板、进度条、下拉刷新、侧滑操作行、骨架屏、提示条/Toast、横幅与空态 |
| `origix-preference` | 分组设置容器与设置项（文本、跳转、开关、复选、单选、滑块、下拉），默认 `14dp` 外边距与 `0.33dp` 细分割线 |
| `origix-navigation` | 深度对标 iPhone Duo（iOS 27 Liquid Glass）：外屏底部玻璃胶囊 + 右下角独立热区钮 `OrigixHotCornerButton`；Fold6 展开内屏（`>= 600dp`）自动切至**右侧中下拇指区竖向玻璃胶囊 + 右下角热区**（支持纯图标精简、左撇子镜像与底部居中）、铰链/悬停感知双栏分屏骨架（`OrigixTwoPaneLayout`）、原生预测性返回导航栈（`OrigixNavHost`） |
| `catalog` | 独立演示 App 与 Compose UI 自动化测试集 |

## 依赖引入

```kotlin
dependencies {
    implementation("io.github.origix:origix-core:0.3.0-alpha01")
    implementation("io.github.origix:origix-glass:0.3.0-alpha01")
    implementation("io.github.origix:origix-ui:0.3.0-alpha01")
    implementation("io.github.origix:origix-preference:0.3.0-alpha01")
    implementation("io.github.origix:origix-navigation:0.3.0-alpha01")
}
```

## 本地构建与测试

```sh
# 全部 JVM 单元测试与模块构建
./gradlew :origix-core:testDebugUnitTest :origix-glass:testDebugUnitTest :origix-ui:testDebugUnitTest
./gradlew :origix-core:assembleDebug :origix-glass:assembleDebug :origix-ui:assembleDebug :origix-preference:assembleDebug :origix-navigation:assembleDebug :catalog:assembleDebug

# 真机 / 模拟器 Compose UI 自动化测试
./gradlew :catalog:connectedDebugAndroidTest
```
