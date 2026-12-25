# 快速接入指南

本文介绍如何在新建或已有 Jetpack Compose 项目中快速集成 **Orange UI（橘子）**。

---

## 1. 环境要求

| 项目 | 最低版本 | 推荐版本 |
|---|---|---|
| Android `minSdk` | `26`（Android 8.0） | `26` |
| `compileSdk` | `35` | `36` |
| AGSL 实时光学玻璃生效系统 | `33`（Android 13） | `33+`（API 31–32 启用 `RenderEffect` 实时模糊，`<31` 自动柔和磨砂降级） |
| Kotlin | `2.0.20` | `2.1.21` |
| Android Gradle Plugin | `8.5.0` | `8.13.0` |
| Jetpack Compose BOM | `2024.10.00` | `2025.02.00` |

> 库模块**不依赖** `material` / `material3`、图标扩展库或第三方图片加载库，所有内置控件的图标占位（返回箭头、勾选、关闭、加减、密码眼等）均使用轻量 Canvas 矢量绘制。应用侧可自由搭配任意矢量图标库。

---

## 2. 配置依赖

### 方式 A：通过 GitHub Pages Maven 引入（推荐）

在 `settings.gradle.kts` 中加入自托管公开 Maven 仓库：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://brhiza.github.io/orange-ui/maven") }
    }
}
```

在 App 模块 `build.gradle.kts` 添加所需模块：

```kotlin
dependencies {
    implementation("io.github.brhiza:orange-core:0.5.0-alpha04")
    implementation("io.github.brhiza:orange-glass:0.5.0-alpha04")
    implementation("io.github.brhiza:orange-ui:0.5.0-alpha04")
    implementation("io.github.brhiza:orange-preference:0.5.0-alpha04")
    implementation("io.github.brhiza:orange-navigation:0.5.0-alpha04")
}
```

### 方式 B：本地源码开发 / Maven Local

克隆本仓库后发布到本地 Maven，可实时调试源码改动：

```sh
git clone https://github.com/Brhiza/orange-ui.git
cd orange-ui
./gradlew publishToMavenLocal
```

然后在消费项目的 `settings.gradle.kts` 中加入 `mavenLocal()`，依赖坐标为 `io.github.brhiza:orange-{core,glass,ui,preference,navigation}:0.5.0-alpha04`。

---

## 3. 配置折叠屏与沉浸式 Edge-to-Edge

### `AndroidManifest.xml`

为了让大屏与折叠屏在展开/合拢、半折及旋转时平滑重排而不重建 Activity 丢失状态，建议在主 `Activity` 声明：

```xml
<activity
    android:name=".MainActivity"
    android:exported="true"
    android:resizeableActivity="true"
    android:configChanges="orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden">
    ...
</activity>
```

### `MainActivity.kt`（Edge-to-Edge + 系统质感读取）

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialTier = readSystemTexturedTier(this)
        val initialTouchLight = readSystemTouchLightEnabled(this)

        setContent {
            val darkTheme = isSystemInDarkTheme()
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    ) { darkTheme },
                )
                onDispose {}
            }

            OrangeTheme(
                darkTheme = darkTheme,
                texturedTier = initialTier,
                touchLightEnabled = initialTouchLight,
            ) {
                OrangeNoSystemOverscroll {
                    MyAppScreen()
                }
            }
        }
    }
}
```

- `OrangeNoSystemOverscroll` 会禁用系统默认蓝色波纹拉伸，配合可滚动容器的 `Modifier.orangeOverScroll()` 实现统一弹性物理回弹。
- `readSystemTexturedTier` 与 `readSystemTouchLightEnabled` 会在 OriginOS 7 设备上只读匹配系统质感设定，非 OriginOS 设备自动安全回退为 `OrangeTexturedTier.NATURAL` 与开启点触光感。

---

## 4. 运行 `:catalog` 演示应用

`:catalog` 模块包含了完整交互式展厅（液态玻璃实验室、85+ 全组件分类、设置双栏体验）：

```sh
./gradlew :catalog:installDebug
```

或直接在真机/模拟器运行全量 UI 自动化测试套件：

```sh
./gradlew :catalog:connectedDebugAndroidTest
```
