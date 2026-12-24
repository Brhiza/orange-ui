package com.orange.catalog.ui

import android.os.Build
import androidx.compose.foundation.Image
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
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.motion.orangeOverScroll
import com.orange.core.theme.OrangeColorSeedPreset
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassQuality
import com.orange.navigation.OrangeCenteredContent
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
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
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
) {
    val windowInfo = OrangeTheme.windowInfo
    val layoutDir = LocalLayoutDirection.current
    val tiers = OrangeTexturedTier.entries
    val seedPresets = OrangeColorSeedPreset.entries
    val glassQualities = OrangeGlassQuality.entries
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
                        if ((windowInfo.canFitTwoPane() && !windowInfo.isCompactHeight) || twoPaneState.isDetailExpanded) {
                            OrangeButton(
                                text = if (twoPaneState.isDetailExpanded) "恢复双栏" else "专注全屏",
                                onClick = { twoPaneState.toggleDetailExpanded() },
                                style = OrangeButtonStyle.Ghost,
                                minHeight = 36.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    },
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .orangeOverScroll()
                        .verticalScroll(rememberScrollState()),
                ) {
                    OrangeCenteredContent(policy = OrangeContentWidthPolicy.Form) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            when (selectedCategory) {
                                0 -> {
                                    OrangePreferenceCategory(
                                        title = "质感档位",
                                        footer = "真实档具备高光学折射，自然档均衡可读性，柔和档仅保留纯模糊。",
                                    ) {
                                        tiers.forEachIndexed { idx, tier ->
                                            OrangeRadioPreference(
                                                title = tier.displayName,
                                                selected = texturedTier == tier,
                                                onClick = { onTexturedTierChange(tier) },
                                            )
                                            if (idx < tiers.lastIndex) {
                                                OrangePreferenceDivider()
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    OrangePreferenceCategory(title = "物理参数") {
                                        OrangeTextPreference(title = "默认刚度", value = "1500.0")
                                        OrangePreferenceDivider()
                                        OrangeTextPreference(title = "默认阻尼比", value = "0.50")
                                        OrangePreferenceDivider()
                                        OrangeTextPreference(title = "贝塞尔曲线", value = "(0.26, 1.02, 0.35, 0.97)")
                                        OrangePreferenceDivider()
                                        OrangeTextPreference(title = "G2 切入角 / 圆弧角", value = "25° / 40°")
                                    }
                                }
                                else -> {
                                    OrangePreferenceCategory(title = "当前运行态") {
                                        OrangeTextPreference(title = "可用宽度", value = "${windowInfo.widthDp.value.roundToInt()} dp")
                                        OrangePreferenceDivider()
                                        OrangeTextPreference(
                                            title = "当前形态",
                                            value = when {
                                                windowInfo.usePermanentSidebar -> "宽屏平板 (常驻侧栏)"
                                                windowInfo.useTwoPaneLayout -> "展开大屏 (4:6 双栏)"
                                                else -> "单手窄屏 (单栏)"
                                            },
                                        )
                                        OrangePreferenceDivider()
                                        OrangeTextPreference(title = "Android API", value = "API ${Build.VERSION.SDK_INT}")
                                        OrangePreferenceDivider()
                                        OrangeTextPreference(
                                            title = "AGSL 实时着色",
                                            value = if (Build.VERSION.SDK_INT >= 33) "已启用" else "降级纯模糊",
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(bottomPad + 40.dp))
                        }
                    }
                }
            }
        },
    )
}
