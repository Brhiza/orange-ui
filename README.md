# Origix

参考 `compose-miuix-ui/miuix` 模块化架构打造的 **OriginOS 7 风格 Jetpack Compose 组件库**（Apache-2.0），面向 Android 与折叠屏设备（已按 vivo X Fold6 实机设计规范标尺校准）。

## 模块结构

| 模块 | 职责 |
|---|---|
| `origix-core` | 双态色彩系统、字阶与栅格常量、G2 连续曲率平滑圆角、弹簧与流体形变动效、折叠屏断点 |
| `origix-glass` | 实时液态玻璃（API 33+ AGSL 折射 + 模糊 + 3 层融合 + 双光内描边，`< API 33` 优雅降级）、点触光感 |
| `origix-ui` | 原生风格高频控件：大标题折叠顶栏、卡片、按钮、环形拇指开关、齿轮滑块、复选/单选、搜索框、分段页签、对话框、底部弹窗、弹出菜单 |
| `origix-preference` | 分组设置容器与设置项（文本、跳转、开关、单选、滑块），默认 `14dp` 外边距与 `0.33dp` 细分割线 |
| `origix-navigation` | 悬浮液态胶囊底栏（`< 600dp`）、左侧导航栏与 `4:6` 主从双栏分屏骨架（`>= 600dp` 折叠屏展开态） |
| `catalog` | 独立演示 App：三档质感（真实 / 自然 / 柔和）实时切换、暗黑 OLED、组件总览与折叠屏设置演示 |

## 依赖引入

```kotlin
dependencies {
    implementation("io.github.origix:origix-core:0.1.0-alpha01")
    implementation("io.github.origix:origix-glass:0.1.0-alpha01")
    implementation("io.github.origix:origix-ui:0.1.0-alpha01")
    implementation("io.github.origix:origix-preference:0.1.0-alpha01")
    implementation("io.github.origix:origix-navigation:0.1.0-alpha01")
}
```

## 本地构建与测试

```sh
./gradlew :origix-core:testDebugUnitTest :origix-glass:testDebugUnitTest
./gradlew :catalog:assembleDebug
```
