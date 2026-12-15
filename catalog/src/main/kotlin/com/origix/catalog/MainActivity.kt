package com.origix.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.origix.catalog.ui.ComponentsScreen
import com.origix.catalog.ui.GlassLabScreen
import com.origix.catalog.ui.SettingsDemoScreen
import com.origix.core.motion.OrigixNoSystemOverscroll
import com.origix.core.theme.OrigixColorSeedPreset
import com.origix.core.theme.OrigixTexturedTier
import com.origix.core.theme.OrigixTheme
import com.origix.core.theme.readSystemTexturedTier
import com.origix.core.theme.readSystemTouchLightEnabled
import com.origix.glass.LocalOrigixGlassQuality
import com.origix.glass.OrigixGlassQuality
import com.origix.navigation.OrigixAdaptiveScaffold
import com.origix.navigation.OrigixHotCornerButton
import com.origix.navigation.OrigixNavItem
import com.origix.navigation.OrigixNavLayoutMode
import com.origix.navigation.OrigixRailSide
import com.origix.navigation.rememberOrigixNavScrollBehavior
import com.origix.ui.rememberOrigixSnackbarHostState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialTier = readSystemTexturedTier(this)
        val initialTouchLight = readSystemTouchLightEnabled(this)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }
            var texturedTier by rememberSaveable { mutableStateOf(initialTier) }
            var touchLightEnabled by rememberSaveable { mutableStateOf(initialTouchLight) }
            var hapticsEnabled by rememberSaveable { mutableStateOf(true) }
            var seedPresetIndex by rememberSaveable { mutableIntStateOf(0) }
            var glassQualityIndex by rememberSaveable { mutableIntStateOf(0) }
            var autoMinimizeNav by rememberSaveable { mutableStateOf(true) }

            val seedPresets = OrigixColorSeedPreset.entries
            val seedPreset = seedPresets[seedPresetIndex.coerceIn(0, seedPresets.lastIndex)]
            val qualityPresets = OrigixGlassQuality.entries
            val glassQuality = qualityPresets[glassQualityIndex.coerceIn(0, qualityPresets.lastIndex)]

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

            OrigixTheme(
                darkTheme = darkTheme,
                texturedTier = texturedTier,
                touchLightEnabled = touchLightEnabled,
                hapticsEnabled = hapticsEnabled,
                seedColor = seedPreset.seedColor,
                dynamicColor = seedPreset == OrigixColorSeedPreset.Dynamic,
            ) {
                CompositionLocalProvider(LocalOrigixGlassQuality provides glassQuality) {
                    OrigixNoSystemOverscroll {
                        OrigixCatalogRoot(
                            darkTheme = darkTheme,
                            onDarkThemeChange = { darkTheme = it },
                            texturedTier = texturedTier,
                            onTexturedTierChange = { texturedTier = it },
                            touchLightEnabled = touchLightEnabled,
                            onTouchLightChange = { touchLightEnabled = it },
                            hapticsEnabled = hapticsEnabled,
                            onHapticsChange = { hapticsEnabled = it },
                            seedPresetIndex = seedPresetIndex,
                            onSeedPresetChange = { seedPresetIndex = it },
                            glassQualityIndex = glassQualityIndex,
                            onGlassQualityChange = { glassQualityIndex = it },
                            autoMinimizeNav = autoMinimizeNav,
                            onAutoMinimizeNavChange = { autoMinimizeNav = it },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrigixCatalogRoot(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    texturedTier: OrigixTexturedTier,
    onTexturedTierChange: (OrigixTexturedTier) -> Unit,
    touchLightEnabled: Boolean,
    onTouchLightChange: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsChange: (Boolean) -> Unit,
    seedPresetIndex: Int,
    onSeedPresetChange: (Int) -> Unit,
    glassQualityIndex: Int,
    onGlassQualityChange: (Int) -> Unit,
    autoMinimizeNav: Boolean,
    onAutoMinimizeNavChange: (Boolean) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var navModeIndex by rememberSaveable { mutableIntStateOf(0) }
    var compactRail by rememberSaveable { mutableStateOf(false) }
    val colors = OrigixTheme.colors
    val snackbarHostState = rememberOrigixSnackbarHostState()
    val navScrollBehavior = rememberOrigixNavScrollBehavior()

    val navLayoutMode = when (navModeIndex) {
        2 -> OrigixNavLayoutMode.FloatingBottomBar
        else -> OrigixNavLayoutMode.Auto
    }
    val railSide = if (navModeIndex == 1) OrigixRailSide.Start else OrigixRailSide.End

    val navItems = remember(colors) {
        listOf(
            OrigixNavItem(
                id = "glass",
                label = "玻璃",
                icon = { selected ->
                    Image(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(if (selected) colors.primary else colors.navNormalText),
                        modifier = Modifier.size(22.dp),
                    )
                },
            ),
            OrigixNavItem(
                id = "components",
                label = "组件",
                icon = { selected ->
                    Image(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(if (selected) colors.primary else colors.navNormalText),
                        modifier = Modifier.size(22.dp),
                    )
                },
            ),
            OrigixNavItem(
                id = "settings",
                label = "设置",
                icon = { selected ->
                    Image(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(if (selected) colors.primary else colors.navNormalText),
                        modifier = Modifier.size(22.dp),
                    )
                },
            ),
        )
    }

    OrigixAdaptiveScaffold(
        navItems = navItems,
        selectedIndex = selectedTab,
        onSelect = { selectedTab = it },
        navLayoutMode = navLayoutMode,
        railSide = railSide,
        compactRail = compactRail,
        navScrollBehavior = if (autoMinimizeNav) navScrollBehavior else null,
        snackbarHostState = snackbarHostState,
        hotCornerAction = {
            when (selectedTab) {
                0 -> OrigixHotCornerButton(
                    onClick = { onDarkThemeChange(!darkTheme) },
                    contentDescription = "切换深浅主题",
                ) {
                    Image(
                        imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                        modifier = Modifier.size(22.dp),
                    )
                }
                1 -> OrigixHotCornerButton(
                    onClick = {
                        snackbarHostState.show(
                            message = "已触发右下角快捷操作",
                            accentColor = colors.primary,
                        )
                    },
                    emphasized = true,
                    contentDescription = "快捷操作",
                ) {
                    Image(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier.size(24.dp),
                    )
                }
                else -> OrigixHotCornerButton(
                    onClick = { navModeIndex = if (navModeIndex == 0) 1 else 0 },
                    contentDescription = "切换左右手侧栏",
                ) {
                    Image(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.primary),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        },
    ) { contentPadding ->
        when (selectedTab) {
            0 -> GlassLabScreen(
                contentPadding = contentPadding,
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,
                texturedTier = texturedTier,
                onTexturedTierChange = onTexturedTierChange,
                touchLightEnabled = touchLightEnabled,
                onTouchLightChange = onTouchLightChange,
            )
            1 -> ComponentsScreen(
                contentPadding = contentPadding,
                snackbarHostState = snackbarHostState,
            )
            else -> SettingsDemoScreen(
                contentPadding = contentPadding,
                darkTheme = darkTheme,
                onDarkThemeChange = onDarkThemeChange,
                texturedTier = texturedTier,
                onTexturedTierChange = onTexturedTierChange,
                touchLightEnabled = touchLightEnabled,
                onTouchLightChange = onTouchLightChange,
                hapticsEnabled = hapticsEnabled,
                onHapticsChange = onHapticsChange,
                seedPresetIndex = seedPresetIndex,
                onSeedPresetChange = onSeedPresetChange,
                glassQualityIndex = glassQualityIndex,
                onGlassQualityChange = onGlassQualityChange,
                navModeIndex = navModeIndex,
                onNavModeChange = { navModeIndex = it },
                compactRail = compactRail,
                onCompactRailChange = { compactRail = it },
                autoMinimizeNav = autoMinimizeNav,
                onAutoMinimizeNavChange = onAutoMinimizeNavChange,
            )
        }
    }
}
