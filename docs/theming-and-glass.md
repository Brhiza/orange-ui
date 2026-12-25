# 主题系统与液态玻璃材质指南

## 1. 双态语义色板与自定义品牌色

`OrangeColorScheme` 同时覆盖浅色模式（中性浅灰底 `#F2F2F5` + 纯白分组卡 `#FFFFFF`）与深色 OLED 模式，深色层严格按亮度单调递增：`pageBackground #000000` < `cardSurface #1C1C1E` < `sheetSurface #242426` < `bottomNavSurface #262629` < `dialogSurface #2C2C2E` < `toastSurface #2E2E32` < `floatingSurface #333333`。

- **深色选中胶囊与链接对比度**：深色 `navSelectionPill` 采用蓝调半透明 `Color(0x381C6FE6)`，`actionLink` 与 `focusRing` 提亮至 `#7AA2FF`；`OrangeLiquidNavPill` 在深色模式下避免叠加冗余主色底纹，保证选中导航项保持高对比度。
- **等宽数字（`tnum`）排版**：`OrangeTypography` 的数值/正文/标题样式默认启用 `fontFeatureSettings = "tnum"`，并提供扩展函数 `TextStyle.withTabularNums()`，避免仪表盘、滑块读数、表格、步进器与计时器在数值变化时左右抖动。

### 三种配色模式

1. **默认 OriginOS 7 蓝**：不传额外参数即可获得标准校准色板。
2. **任意品牌种子色**：传入 `seedColor` 自动在 HSL 空间规范主色明暗对比度，并按 WCAG 亮度自动计算 `onPrimary`（亮黄等高亮度主色会自动配深黑文字）。
3. **Android 12+ 动态取色**：设置 `dynamicColor = true`，自动读取壁纸 `system_accent1` 色系；低于 Android 12 时回退至基于 `fallbackSeed` 的种子色板。

> `OrangeColorScheme` 同时提供 `info`、`onDestructive`、`onSuccess`、`onWarning`、`onInfo`、`textDisabled`、`surfaceDisabled`、`focusRing`、`hoverOverlay`、`outline` 语义色，并配合 `LocalOrangeContentColor`（`OrangeTheme.contentColor`）自动向下传递内容前景色。

```kotlin
// 方式 1：使用自带橘子橙主题
OrangeTheme(seedColor = OrangeColorSeedPreset.Tangerine.seedColor) { ... }

// 方式 2：自定义品牌色 + 底面轻微染色（默认 false 保持中性灰/纯黑）
OrangeTheme(seedColor = Color(0xFF6750A4), tintSurfaces = true) { ... }

// 方式 3：壁纸动态取色
OrangeTheme(dynamicColor = true) { ... }
```

### 内置 6 组强调色预设（`OrangeColorSeedPreset`）

| 预设 | 名称 | 说明 |
|---|---|---|
| `OriginBlue` | OriginOS 蓝 | 标准 `#0066EE` / `#1C6FE6` 双态基准 |
| `Tangerine` | 橘子橙 | `#FF6A1A` 品牌活力橙 |
| `Crimson` | 绯红 | `#E53955` |
| `Emerald` | 翠绿 | `#10A86B` |
| `Amber` | 琥珀 | `#E68A00` |
| `Dynamic` | 动态取色 | Android 12+ 系统壁纸强调色 |

---

## 2. 液态玻璃 6 级场景预设（`OrangeGlassLevel`）

| 级别 | 典型场景 | 特点 |
|---|---|---|
| `L0` | 极薄高透卡片、图标角标 | 轻模糊、高透射底色 |
| `L1` | 工具栏、搜索栏、Duo 悬浮胶囊、热区钮 | 高平衡透明度、边缘光学折射与清晰高光描边 |
| `L2` | 浮动内容面板、玻璃卡 `OrangeGlassCard` | 较深模糊 + 高折射范围 |
| `L3` | 深色媒体覆盖层、深色 HUD 控制条 | 低饱和保护、高文字可读性 |
| `L4` | 对话框、底部面板、操作表、弹出菜单、侧滑抽屉 | 最强隔离遮罩 + 充分阴影穿透保护 |
| `L5` | 紧凑型浮层、悬浮工具栏 | 高亮内描边 + 轻巧轮廓 |

---

## 3. 质感档位与高刷性能调优

### 界面质感（`OrangeTexturedTier`）

- **`REAL`（真实）**：轻模糊 + 高边缘折射与色散微偏，玻璃立体感最强。
- **`NATURAL`（自然，默认）**：平衡背景折射与内容可读性。
- **`SOFT`（柔和）**：关闭折射着色计算，仅保留实时模糊与遮罩，适合中低端设备或文字密集页面。
- **`OFF`（关闭）**：退回半透明纯色底 + 高光细边框，零离屏渲染开销。

> **系统分级**：API 33+ 走完整 AGSL 实时折射着色器；API 31–32 自动走 `RenderEffect.createBlurEffect` 实时背景模糊路径；API 26–30 平滑降级为带内描边的高透遮罩面。

### 各层级实测参数总表（`OrangeGlassSpecs.kt`）

以下为浅色模式下 `OrangeGlassSpecs.resolve(level, tier, isDark = false)` 的核心参数（非 `OFF` / `SOFT` 档位满足 `blurRadiusDp = (blurNorm * 48 + 6).coerceIn(6, 44)`，`SOFT` 档位满足 `(blurNorm * 48).coerceIn(8, 44)`，模糊半径严格呈 `REAL < NATURAL < SOFT` 单调递增）：

| 级别 | `REAL`（模糊 / 折射强度 / 范围） | `NATURAL`（模糊 / 折射强度 / 范围） | `SOFT`（纯模糊，零折射） | `OFF` |
|---|---|---|---|---|
| `L0` | `6dp` / `50` / `32dp` | `8dp` / `50` / `48dp` | `12dp` | `0dp` |
| `L1` | `9dp` / `96` / `28dp` | `10dp` / `96` / `28dp` | `18dp` | `0dp` |
| `L2` | `11dp` / `160` / `56dp` | `16dp` / `170` / `48dp` | `22dp` | `0dp` |
| `L3` | `13dp` / `100` / `52dp` | `18dp` / `142` / `47dp` | `26dp` | `0dp` |
| `L4` | `28dp` / `24` / `18dp` | `33dp` / `28` / `22dp` | `36dp` | `0dp` |
| `L5` | `11dp` / `160` / `30dp` | `13dp` / `170` / `48dp` | `19dp` | `0dp` |

> 注：深色模式下 `L0` `NATURAL` 折射范围为 `32dp`，`L3` `REAL` 折射强度/范围为 `120 / 60dp`，其余模糊半径与浅色一致；详细通道与 `mask1`–`mask3` 以 `OrangeGlassSpecs.kt` 为准。

### 性能分辨率档位（`OrangeGlassQuality`）

针对多张玻璃同屏滚动的 120Hz 高刷设备，可通过 `LocalOrangeGlassQuality` 全局降采样：

```kotlin
CompositionLocalProvider(LocalOrangeGlassQuality provides OrangeGlassQuality.Balanced) {
    // 子树内所有 orangeGlass 自动启用 0.75x 离屏采样
}
```

| 档位 | `captureScale` | 策略 |
|---|---|---|
| `High`（默认） | `1.0f` | 全分辨率采集 + 完整 AGSL 折射与跟手镜面高光 |
| `Balanced` | `0.75f` | 75% 分辨率采集，渲染像素减少 ~44%，肉眼几无差异 |
| `LowPower` | `0.50f` | 50% 分辨率采集并自动将折射降至 `SOFT` 纯模糊模式 |

---

## 4. 实时采样原理与同窗隔离规范

`orangeGlass` 想要折射底层页面，需要把被遮挡的内容录制到同级 `OrangeGlassBackdropState` 中，并确保**被玻璃修饰的节点位于 `OrangeGlassSourceBox` 之外的同级上层**：

```kotlin
val backdrop = rememberOrangeGlassBackdrop()

Box(Modifier.fillMaxSize()) {
    // 1. 底层背景源（库内部已自动追踪活跃背景源，杜绝递归绘制死循环）
    OrangeGlassSourceBox(state = backdrop, modifier = Modifier.fillMaxSize()) {
        MainScrollableContent()
    }

    // 2. 同级上层浮层（如顶栏、底栏或悬浮面板）
    MyFloatingBar(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .orangeGlass(
                level = OrangeGlassLevel.L1,
                shape = G2RoundedCornerShape(27.dp),
                backdropState = backdrop,
                interactiveSpecular = true, // 开启手指按压边缘镜面高光
            ),
    )
}
```

> **提示**：当页面内使用 `OrangeAdaptiveScaffold` 或 `OrangeScaffold` 时，浮层宿主（`OrangeOverlayHost`）与背景源容器已自动接线，所有 `OrangeDialog`、`OrangeBottomSheet`、`OrangeActionSheet`、`OrangeModalDrawer` 和 `OrangePopupMenu` 会自动享受同窗实时折射。

### 着色器安全与离屏渲染守卫

- **`NaN` 与非有限值防护（`OrangeGlassShader.kt`）**：所有 uniform 在送入 `RuntimeShader` 前经 `sanitizeFiniteFloat` / `sanitizePositiveSizePx` / `sanitizeNonNegativeFinite` / `sanitizeClampedUnit` 与 `clampCornerRadiusPx` 统一净化，避免 `NaN` 或非法圆角引发黑屏与闪烁。
- **共享着色器池（`OrangeGlassShaderPool`）**：按线程隔离复用已编译的 `RuntimeShader` 实例，避免滚动与动画切换时逐节点重复编译 AGSL。
- **4096px 超大尺寸等比降采样（`MAX_GLASS_CAPTURE_DIM_PX = 4096`）**：当离屏采集目标宽高超出 `4096px` 时，自动通过 `resolveGlassCaptureSize` 等比缩放倍率至上限内，避免直接退回纯色。
- **脏标记缓存与同窗隔离（`OrangeGlassBackdrop.kt` / `OrangeGlassModifier.kt`）**：通过非 Snapshot `recordVersion` 与 `GlassCaptureKey`（`backdropIdentity / recordVersion / windowToken / 尺寸 / 位移 / 缩放`）跳过无变化的重复离屏回放，并以 `isCompatibleWindowToken` 拦截跨窗口误采样。

---

## 5. 点触光感（`orangeTouchLight`）

基于 8 套场景参数（`OrangeTouchLightScene`：`BUTTON`、`PANEL`、`MENU`、`DIALOG`、`BOTTOM_NAV`、`SEARCH_VIEW`、`TITLE`、`LONG_TITLE`），按下时从手指落点向四周扩散瞬时光波：

```kotlin
Modifier.orangeTouchLight(
    scene = OrangeTouchLightScene.BUTTON,
    shape = G2RoundedCornerShape(14.dp),
)
```

---

## 6. 国际化文案（`OrangeStrings`）与稳定不可变集合

### 多语言文案注入（`OrangeStrings` / `LocalOrangeStrings`）

`orange-core` 提供 `@Immutable data class OrangeStrings`，覆盖 **87 项**跨组件通用操作、浮层关闭、输入/校验、选择/排序、日历/日期时间/分页、色板/评分、下拉刷新与折叠屏导航/抽屉/分栏无障碍文案（含 `weekdaysShort: OrangeImmutableList<String>`），内置 `OrangeStrings.Chinese`（默认，与既有组件中文标签 1:1 对齐）与 `OrangeStrings.English` 两套预设：

```kotlin
// 方式 1：直接切换为内置英文预设
OrangeTheme(strings = OrangeStrings.English) {
    MyAppContent()
}

// 方式 2：基于预设按需覆写个别文案（%d 占位符需使用 Locale.ROOT 格式化）
val customStrings = OrangeStrings.Chinese.copy(
    focusDetail = "展开阅读",
    restoreSplit = "退出全屏",
)
OrangeTheme(strings = customStrings) {
    val label = OrangeTheme.strings.confirm // 或 LocalOrangeStrings.current.confirm
}
```

> **兼容性说明**：部分浮层 API（如 `OrangeDialog`、`OrangeActionSheet`）仍保留 `null` 代表「隐藏按钮」的语义契约；传入自定义文案时沿用显式参数覆盖即可。

### 稳定集合包装与 `Saver` 稳定性（`OrangeImmutableList`）

为避免标准 `List<T>` 在跨模块 Compose 参数中触发不稳定判定，`orange-core` 提供 `@Immutable` 只读列表包装器，并在 `compose_compiler_config.conf` 中补充 `androidx.compose.runtime.saveable.Saver` 稳定性规则：

```kotlin
val tabs = orangeImmutableListOf("概览", "控件", "列表", "设置")
val items = dynamicList.toOrangeImmutableList() // 已是 OrangeImmutableList 时直接复用
```

- 构造时执行防御性复制并以只读视图托管，外部修改源集合不会污染已包装实例。
- 空集合复用统一空实例，且保持标准 `List` 结构化 `equals` / `hashCode` / `toString` 语义。
