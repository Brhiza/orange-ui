package com.orange.catalog.ui

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.motion.orangeOverScroll
import com.orange.core.theme.OrangeColorSeedPreset
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassQuality
import com.orange.navigation.OrangePaneFocusToggleButton
import com.orange.navigation.OrangeTabletopMode
import com.orange.navigation.OrangeTwoPaneLayout
import com.orange.navigation.rememberOrangeTwoPaneState
import com.orange.preference.OrangeActionPreference
import com.orange.preference.OrangeCheckboxPreference
import com.orange.preference.OrangeDropdownPreference
import com.orange.preference.OrangeNavigationPreference
import com.orange.preference.OrangePreferenceCategory
import com.orange.preference.OrangePreferenceDivider
import com.orange.preference.OrangeRadioPreference
import com.orange.preference.OrangeSingleChoiceDialogPreference
import com.orange.preference.OrangeSliderPreference
import com.orange.preference.OrangeStepperPreference
import com.orange.preference.OrangeSwitchPreference
import com.orange.preference.OrangeTextInputPreference
import com.orange.preference.OrangeTextPreference
import com.orange.preference.orangePreferenceCategory
import com.orange.ui.OrangeIconButton
import com.orange.ui.OrangeTopAppBar
import kotlin.math.roundToInt

@Composable
fun SettingsDemoScreen(
    contentPadding: PaddingValues,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    texturedTier: OrangeTexturedTier,
    onTexturedTierChange: (OrangeTexturedTier) -> Unit,
    touchLightEnabled: Boolean,
    onTouchLightChange: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsChange: (Boolean) -> Unit,
    seedPresetIndex: Int = 0,
    onSeedPresetChange: (Int) -> Unit = {},
    glassQualityIndex: Int = 0,
    onGlassQualityChange: (Int) -> Unit = {},
    navStyleIndex: Int = 0,
    onNavStyleChange: (Int) -> Unit = {},
    navModeIndex: Int = 0,
    onNavModeChange: (Int) -> Unit = {},
    compactRail: Boolean = false,
    onCompactRailChange: (Boolean) -> Unit = {},
    autoMinimizeNav: Boolean = true,
    onAutoMinimizeNavChange: (Boolean) -> Unit = {},
    languageIndex: Int = 0,
    onLanguageIndexChange: (Int) -> Unit = {},
) {
    val windowInfo = OrangeTheme.windowInfo
    val layoutDir = LocalLayoutDirection.current
    val tiers = OrangeTexturedTier.entries
    val seedPresets = OrangeColorSeedPreset.entries
    val glassQualities = OrangeGlassQuality.entries
    val languages = listOf("中文", "English")
    val navStyles = listOf("Duo 液态胶囊", "OS7 原版贴边")
    val navModes = listOf("自动适配", "右侧热区", "左侧左手", "底部居中", "常驻侧栏")
    var selectedCategory by rememberSaveable { mutableIntStateOf(0) }
    var showDetailOnCompact by rememberSaveable { mutableStateOf(false) }
    var demoScale by rememberSaveable { mutableFloatStateOf(1f) }
    var betaChannel by rememberSaveable { mutableStateOf(false) }
    var deviceAlias by rememberSaveable { mutableStateOf("Fold6 主力机") }
    var cacheLimitMb by rememberSaveable { mutableIntStateOf(512) }
    var syncModeIdx by rememberSaveable { mutableIntStateOf(1) }
    var actionCount by rememberSaveable { mutableIntStateOf(0) }
    val syncModes = listOf("仅 Wi-Fi", "智能同步", "始终后台")
    val twoPaneState = rememberOrangeTwoPaneState()

    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()

    OrangeTwoPaneLayout(
        showDetailOnCompact = showDetailOnCompact,
        onCompactBack = { showDetailOnCompact = false },
        state = twoPaneState,
        resizable = true,
        tabletopMode = OrangeTabletopMode.Ignore,
        modifier = Modifier
            .fillMaxSize()
            .padding(start = startPad, end = endPad),
        masterPane = {
            Column(modifier = Modifier.fillMaxSize()) {
                OrangeTopAppBar(title = "设置", largeTitle = true, collapseFraction = 0f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .orangeOverScroll()
                        .verticalScroll(rememberScrollState()),
                ) {
                    OrangePreferenceCategory(title = "视觉与触感") {
                        OrangeDropdownPreference(
                            title = "界面质感",
                            summary = "实时调节光学折射与模糊层级",
                            options = tiers.map { it.displayName },
                            selectedIndex = tiers.indexOf(texturedTier),
                            onSelectedIndexChange = { onTexturedTierChange(tiers[it]) },
                        )
                        OrangePreferenceDivider()
                        OrangeDropdownPreference(
                            title = "主题强调色",
                            summary = "品牌种子色与动态取色",
                            options = seedPresets.map { it.displayName },
                            selectedIndex = seedPresetIndex,
                            onSelectedIndexChange = onSeedPresetChange,
                        )
                        OrangePreferenceDivider()
                        OrangeDropdownPreference(
                            title = "玻璃性能档位",
                            summary = "控制采样分辨率与高刷稳帧",
                            options = glassQualities.map { it.displayName },
                            selectedIndex = glassQualityIndex,
                            onSelectedIndexChange = onGlassQualityChange,
                        )
                        OrangePreferenceDivider()
                        OrangeSwitchPreference(
                            title = "深色模式",
                            summary = "纯黑 OLED 页面底色",
                            checked = darkTheme,
                            onCheckedChange = onDarkThemeChange,
                        )
                        OrangePreferenceDivider()
                        OrangeSwitchPreference(
                            title = "点触光感",
                            summary = "按压控件时扩散瞬时光波",
                            checked = touchLightEnabled,
                            onCheckedChange = onTouchLightChange,
                        )
                        OrangePreferenceDivider()
                        OrangeSwitchPreference(
                            title = "全局触感反馈",
                            summary = "开关、滚轮与滑块刻度震动",
                            checked = hapticsEnabled,
                            onCheckedChange = onHapticsChange,
                        )
                        OrangePreferenceDivider()
                        OrangeSliderPreference(
                            title = "字号缩放预览",
                            summary = "双击滑块可快速还原默认比例",
                            value = demoScale,
                            valueRange = 0.8f..1.3f,
                            valueLabel = "${(demoScale * 100).roundToInt()}%",
                            onValueChange = { demoScale = it },
                            onDoubleTapReset = { demoScale = 1f },
                        )
                        OrangePreferenceDivider()
                        OrangeDropdownPreference(
                            title = "界面语言",
                            summary = "实时切换内置中文 / 英文默认文案",
                            options = languages,
                            selectedIndex = languageIndex.coerceIn(0, languages.lastIndex),
                            onSelectedIndexChange = onLanguageIndexChange,
                        )
                    }

                    OrangePreferenceCategory(title = "大屏导航与握持") {
                        OrangeDropdownPreference(
                            title = "导航风格",
                            summary = "切换 Duo 悬浮胶囊或 OS7 原版贴边栏",
                            options = navStyles,
                            selectedIndex = navStyleIndex,
                            onSelectedIndexChange = onNavStyleChange,
                        )
                        OrangePreferenceDivider()
                        OrangeDropdownPreference(
                            title = "导航位置",
                            summary = "切换侧栏与热区停靠",
                            options = navModes,
                            selectedIndex = navModeIndex,
                            onSelectedIndexChange = onNavModeChange,
                        )
                        OrangePreferenceDivider()
                        OrangeSwitchPreference(
                            title = "纯图标精简侧栏",
                            summary = "隐藏文字并支持长按浮出标签",
                            checked = compactRail,
                            onCheckedChange = onCompactRailChange,
                        )
                        OrangePreferenceDivider()
                        OrangeSwitchPreference(
                            title = "滚动自动收纳导航",
                            summary = "向下浏览自动缩为圆形入口",
                            checked = autoMinimizeNav,
                            onCheckedChange = onAutoMinimizeNavChange,
                        )
                    }

                    OrangePreferenceCategory(title = "规范与折叠屏") {
                        OrangeNavigationPreference(
                            title = "质感档位详解",
                            value = texturedTier.displayName,
                            onClick = {
                                selectedCategory = 0
                                showDetailOnCompact = true
                            },
                        )
                        OrangePreferenceDivider()
                        OrangeNavigationPreference(
                            title = "原子动效 7.0",
                            value = "1500 / 0.50",
                            onClick = {
                                selectedCategory = 1
                                showDetailOnCompact = true
                            },
                        )
                        OrangePreferenceDivider()
                        OrangeNavigationPreference(
                            title = "设备与窗口断点",
                            value = "${windowInfo.widthDp.value.roundToInt()}dp",
                            onClick = {
                                selectedCategory = 2
                                showDetailOnCompact = true
                            },
                        )
                    }

                    OrangePreferenceCategory(title = "扩展设置项") {
                        OrangeCheckboxPreference(
                            title = "预发布通道",
                            summary = "接收 alpha 新特性校验通知",
                            checked = betaChannel,
                            onCheckedChange = { betaChannel = it },
                        )
                        OrangePreferenceDivider()
                        OrangeTextInputPreference(
                            title = "设备备注名",
                            value = deviceAlias,
                            onValueChange = { deviceAlias = it },
                            placeholder = "输入设备备注",
                            maxLength = 20,
                        )
                        OrangePreferenceDivider()
                        OrangeStepperPreference(
                            title = "缓存上限",
                            summary = "单位：MB",
                            value = cacheLimitMb,
                            range = 128..2048,
                            step = 128,
                            formatter = { "${it}MB" },
                            onValueChange = { cacheLimitMb = it },
                        )
                        OrangePreferenceDivider()
                        OrangeSingleChoiceDialogPreference(
                            title = "同步策略",
                            options = syncModes,
                            selectedIndex = syncModeIdx,
                            onSelectedIndexChange = { syncModeIdx = it },
                        )
                        OrangePreferenceDivider()
                        OrangeActionPreference(
                            title = "执行配置自检",
                            summary = if (actionCount == 0) "点击验证动作设置行" else "已自检 $actionCount 次",
                            onClick = { actionCount++ },
                        )
                    }
                    Spacer(Modifier.height(bottomPad + 40.dp))
                }
            }
        },
        detailPane = {
            val colors = OrangeTheme.colors
            val detailTitle = when (selectedCategory) {
                0 -> "质感档位详解"
                1 -> "原子动效 7.0"
                else -> "设备与窗口断点"
            }
            Column(modifier = Modifier.fillMaxSize()) {
                OrangeTopAppBar(
                    title = detailTitle,
                    largeTitle = windowInfo.useTwoPaneLayout,
                    collapseFraction = 0f,
                    navigationIcon = if (!windowInfo.useTwoPaneLayout) {
                        {
                            OrangeIconButton(onClick = { showDetailOnCompact = false }) {
                                Image(
                                    imageVector = CatalogIcons.ArrowBack,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.textPrimary),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    actions = {
                        OrangePaneFocusToggleButton(state = twoPaneState)
                    },
                )
                val motionSpecs = listOf(
                    "默认刚度" to "1500.0",
                    "默认阻尼比" to "0.50",
                    "贝塞尔曲线" to "(0.26, 1.02, 0.35, 0.97)",
                    "G2 切入角 / 圆弧角" to "25° / 40°",
                )
                val runtimeSpecs = listOf(
                    "可用宽度" to "${windowInfo.widthDp.value.roundToInt()} dp",
                    "当前形态" to when {
                        windowInfo.usePermanentSidebar -> "宽屏平板 (常驻侧栏)"
                        windowInfo.useTwoPaneLayout -> "展开大屏 (4:6 双栏)"
                        else -> "单手窄屏 (单栏)"
                    },
                    "Android API" to "API ${Build.VERSION.SDK_INT}",
                    "AGSL 实时着色" to if (Build.VERSION.SDK_INT >= 33) "已启用" else "降级纯模糊",
                )
                val lazyDemoCount = 12
                val isDetailExpanded = twoPaneState.isDetailExpanded
                val constrainDetailForm = !isDetailExpanded
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    val readingMaxWidth = if (isDetailExpanded) {
                        windowInfo.adaptiveSpec.maxWidthFor(OrangeContentWidthPolicy.Reading)
                    } else {
                        Dp.Unspecified
                    }
                    val detailHorizontalPad = if (readingMaxWidth != Dp.Unspecified && maxWidth > readingMaxWidth) {
                        (maxWidth - readingMaxWidth) / 2
                    } else {
                        0.dp
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .orangeOverScroll(),
                        contentPadding = PaddingValues(
                            start = detailHorizontalPad,
                            end = detailHorizontalPad,
                            bottom = bottomPad + 40.dp,
                        ),
                    ) {
                        when (selectedCategory) {
                            0 -> {
                                orangePreferenceCategory(
                                    title = "质感档位",
                                    footer = "真实档具备高光学折射，自然档均衡可读性，柔和档仅保留纯模糊。",
                                    count = tiers.size,
                                    key = { "tier_${tiers[it].name}" },
                                    constrainWidthOnLargeScreen = constrainDetailForm,
                                ) { idx ->
                                    val tier = tiers[idx]
                                    OrangeRadioPreference(
                                        title = tier.displayName,
                                        selected = texturedTier == tier,
                                        onClick = { onTexturedTierChange(tier) },
                                    )
                                }
                            }
                            1 -> {
                                orangePreferenceCategory(
                                    title = "物理参数",
                                    count = motionSpecs.size,
                                    key = { "motion_$it" },
                                    constrainWidthOnLargeScreen = constrainDetailForm,
                                ) { idx ->
                                    val (label, value) = motionSpecs[idx]
                                    OrangeTextPreference(title = label, value = value)
                                }
                            }
                            else -> {
                                orangePreferenceCategory(
                                    title = "当前运行态",
                                    count = runtimeSpecs.size,
                                    key = { "runtime_$it" },
                                    constrainWidthOnLargeScreen = constrainDetailForm,
                                ) { idx ->
                                    val (label, value) = runtimeSpecs[idx]
                                    OrangeTextPreference(title = label, value = value)
                                }
                                orangePreferenceCategory(
                                    title = "懒加载分组演示",
                                    footer = "使用 LazyColumn + orangePreferenceCategory 渲染，支持视图回收与大屏表单限宽。",
                                    count = lazyDemoCount,
                                    key = { "lazy_demo_$it" },
                                    constrainWidthOnLargeScreen = constrainDetailForm,
                                ) { idx ->
                                    val positionLabel = when (idx) {
                                        0 -> "顶部圆角"
                                        lazyDemoCount - 1 -> "底部圆角"
                                        else -> "中间直角"
                                    }
                                    OrangeTextPreference(
                                        title = "分组条目 #${idx + 1}",
                                        value = positionLabel,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
