package com.origix.catalog.ui

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.origix.core.motion.origixOverScroll
import com.origix.core.theme.OrigixColorSeedPreset
import com.origix.core.theme.OrigixTexturedTier
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassQuality
import com.origix.navigation.OrigixTwoPaneLayout
import com.origix.preference.OrigixCheckboxPreference
import com.origix.preference.OrigixDropdownPreference
import com.origix.preference.OrigixNavigationPreference
import com.origix.preference.OrigixPreferenceCategory
import com.origix.preference.OrigixPreferenceDivider
import com.origix.preference.OrigixRadioPreference
import com.origix.preference.OrigixSwitchPreference
import com.origix.preference.OrigixTextPreference
import com.origix.ui.OrigixIconButton
import com.origix.ui.OrigixTopAppBar
import kotlin.math.roundToInt

@Composable
fun SettingsDemoScreen(
    contentPadding: PaddingValues,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    texturedTier: OrigixTexturedTier,
    onTexturedTierChange: (OrigixTexturedTier) -> Unit,
    touchLightEnabled: Boolean,
    onTouchLightChange: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsChange: (Boolean) -> Unit,
    seedPresetIndex: Int = 0,
    onSeedPresetChange: (Int) -> Unit = {},
    glassQualityIndex: Int = 0,
    onGlassQualityChange: (Int) -> Unit = {},
    navModeIndex: Int = 0,
    onNavModeChange: (Int) -> Unit = {},
    compactRail: Boolean = false,
    onCompactRailChange: (Boolean) -> Unit = {},
    autoMinimizeNav: Boolean = true,
    onAutoMinimizeNavChange: (Boolean) -> Unit = {},
) {
    val windowInfo = OrigixTheme.windowInfo
    val layoutDir = LocalLayoutDirection.current
    val tiers = OrigixTexturedTier.entries
    val seedPresets = OrigixColorSeedPreset.entries
    val glassQualities = OrigixGlassQuality.entries
    val navModes = listOf("右侧热区", "左侧左手", "底部居中")
    var selectedCategory by rememberSaveable { mutableIntStateOf(0) }
    var showDetailOnCompact by rememberSaveable { mutableStateOf(false) }

    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()

    OrigixTwoPaneLayout(
        showDetailOnCompact = showDetailOnCompact,
        modifier = Modifier
            .fillMaxSize()
            .padding(start = startPad, end = endPad),
        masterPane = {
            Column(modifier = Modifier.fillMaxSize()) {
                OrigixTopAppBar(title = "设置", largeTitle = true, collapseFraction = 0f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .origixOverScroll()
                        .verticalScroll(rememberScrollState()),
                ) {
                    OrigixPreferenceCategory(title = "视觉与触感") {
                        OrigixDropdownPreference(
                            title = "界面质感",
                            summary = "实时调节光学折射与模糊层级",
                            options = tiers.map { it.displayName },
                            selectedIndex = tiers.indexOf(texturedTier),
                            onSelectedIndexChange = { onTexturedTierChange(tiers[it]) },
                        )
                        OrigixPreferenceDivider()
                        OrigixDropdownPreference(
                            title = "主题强调色",
                            summary = "内置多套品牌种子色与系统动态取色",
                            options = seedPresets.map { it.displayName },
                            selectedIndex = seedPresetIndex,
                            onSelectedIndexChange = onSeedPresetChange,
                        )
                        OrigixPreferenceDivider()
                        OrigixDropdownPreference(
                            title = "玻璃性能档位",
                            summary = "控制离屏采样分辨率与高刷稳帧策略",
                            options = glassQualities.map { it.displayName },
                            selectedIndex = glassQualityIndex,
                            onSelectedIndexChange = onGlassQualityChange,
                        )
                        OrigixPreferenceDivider()
                        OrigixSwitchPreference(
                            title = "深色模式",
                            summary = "纯黑 OLED 页面底色",
                            checked = darkTheme,
                            onCheckedChange = onDarkThemeChange,
                        )
                        OrigixPreferenceDivider()
                        OrigixSwitchPreference(
                            title = "点触光感",
                            summary = "按压控件时扩散瞬时光波",
                            checked = touchLightEnabled,
                            onCheckedChange = onTouchLightChange,
                        )
                        OrigixPreferenceDivider()
                        OrigixCheckboxPreference(
                            title = "全局触感反馈",
                            summary = "开关、滚轮与滑块刻度震动",
                            checked = hapticsEnabled,
                            onCheckedChange = onHapticsChange,
                        )
                    }

                    OrigixPreferenceCategory(title = "大屏导航与握持") {
                        OrigixDropdownPreference(
                            title = "导航位置",
                            summary = "切换侧栏与热区停靠",
                            options = navModes,
                            selectedIndex = navModeIndex,
                            onSelectedIndexChange = onNavModeChange,
                        )
                        OrigixPreferenceDivider()
                        OrigixSwitchPreference(
                            title = "纯图标精简侧栏",
                            summary = "隐藏文字并支持长按浮出标签",
                            checked = compactRail,
                            onCheckedChange = onCompactRailChange,
                        )
                        OrigixPreferenceDivider()
                        OrigixSwitchPreference(
                            title = "滚动自动收纳导航",
                            summary = "向下浏览自动缩为圆形入口",
                            checked = autoMinimizeNav,
                            onCheckedChange = onAutoMinimizeNavChange,
                        )
                    }

                    OrigixPreferenceCategory(title = "规范与折叠屏") {
                        OrigixNavigationPreference(
                            title = "质感档位详解",
                            value = texturedTier.displayName,
                            onClick = {
                                selectedCategory = 0
                                showDetailOnCompact = true
                            },
                        )
                        OrigixPreferenceDivider()
                        OrigixNavigationPreference(
                            title = "原子动效 7.0",
                            value = "1500 / 0.50",
                            onClick = {
                                selectedCategory = 1
                                showDetailOnCompact = true
                            },
                        )
                        OrigixPreferenceDivider()
                        OrigixNavigationPreference(
                            title = "设备与窗口断点",
                            value = "${windowInfo.widthDp.value.roundToInt()}dp",
                            onClick = {
                                selectedCategory = 2
                                showDetailOnCompact = true
                            },
                        )
                    }
                    Spacer(Modifier.height(bottomPad + 16.dp))
                }
            }
        },
        detailPane = {
            val colors = OrigixTheme.colors
            val detailTitle = when (selectedCategory) {
                0 -> "质感档位详解"
                1 -> "原子动效 7.0"
                else -> "设备与窗口断点"
            }
            Column(modifier = Modifier.fillMaxSize()) {
                OrigixTopAppBar(
                    title = detailTitle,
                    navigationIcon = if (!windowInfo.useTwoPaneLayout) {
                        {
                            OrigixIconButton(onClick = { showDetailOnCompact = false }) {
                                Image(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.textPrimary),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .origixOverScroll()
                        .verticalScroll(rememberScrollState()),
                ) {
                    when (selectedCategory) {
                        0 -> {
                            OrigixPreferenceCategory(
                                title = "质感档位",
                                footer = "真实档具备高光学折射，自然档均衡可读性，柔和档仅保留纯模糊。",
                            ) {
                                tiers.forEachIndexed { idx, tier ->
                                    OrigixRadioPreference(
                                        title = tier.displayName,
                                        selected = texturedTier == tier,
                                        onClick = { onTexturedTierChange(tier) },
                                    )
                                    if (idx < tiers.lastIndex) {
                                        OrigixPreferenceDivider()
                                    }
                                }
                            }
                        }
                        1 -> {
                            OrigixPreferenceCategory(title = "物理参数") {
                                OrigixTextPreference(title = "默认刚度", value = "1500.0")
                                OrigixPreferenceDivider()
                                OrigixTextPreference(title = "默认阻尼比", value = "0.50")
                                OrigixPreferenceDivider()
                                OrigixTextPreference(title = "贝塞尔曲线", value = "(0.26, 1.02, 0.35, 0.97)")
                                OrigixPreferenceDivider()
                                OrigixTextPreference(title = "G2 切入角 / 圆弧角", value = "25° / 40°")
                            }
                        }
                        else -> {
                            OrigixPreferenceCategory(title = "当前运行态") {
                                OrigixTextPreference(title = "可用宽度", value = "${windowInfo.widthDp.value.roundToInt()} dp")
                                OrigixPreferenceDivider()
                                OrigixTextPreference(
                                    title = "当前形态",
                                    value = if (windowInfo.isFoldInner) "展开大屏 (4:6 双栏)" else "单手窄屏 (单栏)",
                                )
                                OrigixPreferenceDivider()
                                OrigixTextPreference(title = "Android API", value = "API ${Build.VERSION.SDK_INT}")
                                OrigixPreferenceDivider()
                                OrigixTextPreference(
                                    title = "AGSL 实时着色",
                                    value = if (Build.VERSION.SDK_INT >= 33) "已启用" else "降级纯模糊",
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(bottomPad + 16.dp))
                }
            }
        },
    )
}
