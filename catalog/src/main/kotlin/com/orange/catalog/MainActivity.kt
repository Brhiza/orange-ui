package com.orange.catalog

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.catalog.ui.CatalogIcons
import com.orange.catalog.ui.ComponentsScreen
import com.orange.catalog.ui.GlassLabScreen
import com.orange.catalog.ui.SettingsDemoScreen
import com.orange.core.motion.OrangeNoSystemOverscroll
import com.orange.core.theme.OrangeColorSeedPreset
import com.orange.core.theme.OrangeStrings
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.core.theme.readSystemTexturedTier
import com.orange.core.theme.readSystemTouchLightEnabled
import com.orange.glass.LocalOrangeGlassQuality
import com.orange.glass.OrangeGlassQuality
import com.orange.navigation.OrangeAdaptiveScaffold
import com.orange.navigation.OrangeHotCornerButton
import com.orange.navigation.OrangeNavItem
import com.orange.navigation.OrangeNavLayoutMode
import com.orange.navigation.OrangeNavStyle
import com.orange.navigation.OrangeRailSide
import com.orange.navigation.rememberOrangeNavScrollBehavior
import com.orange.ui.rememberOrangeSnackbarHostState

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
            var languageIndex by rememberSaveable { mutableIntStateOf(0) }

            val seedPresets = OrangeColorSeedPreset.entries
            val seedPreset = seedPresets[seedPresetIndex.coerceIn(0, seedPresets.lastIndex)]
            val qualityPresets = OrangeGlassQuality.entries
            val glassQuality = qualityPresets[glassQualityIndex.coerceIn(0, qualityPresets.lastIndex)]
            val strings = if (languageIndex == 1) OrangeStrings.English else OrangeStrings.Chinese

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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                onDispose {}
            }

            OrangeTheme(
                darkTheme = darkTheme,
                texturedTier = texturedTier,
                touchLightEnabled = touchLightEnabled,
                hapticsEnabled = hapticsEnabled,
                seedColor = seedPreset.seedColor,
                dynamicColor = seedPreset == OrangeColorSeedPreset.Dynamic,
                strings = strings,
            ) {
                CompositionLocalProvider(LocalOrangeGlassQuality provides glassQuality) {
                    OrangeNoSystemOverscroll {
                        OrangeCatalogRoot(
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
                            languageIndex = languageIndex,
                            onLanguageIndexChange = { languageIndex = it },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrangeCatalogRoot(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    texturedTier: OrangeTexturedTier,
    onTexturedTierChange: (OrangeTexturedTier) -> Unit,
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
    languageIndex: Int,
    onLanguageIndexChange: (Int) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var navStyleIndex by rememberSaveable { mutableIntStateOf(0) }
    var navModeIndex by rememberSaveable { mutableIntStateOf(0) }
    var compactRail by rememberSaveable { mutableStateOf(false) }
    val colors = OrangeTheme.colors
    val snackbarHostState = rememberOrangeSnackbarHostState()
    val navScrollBehavior = rememberOrangeNavScrollBehavior()

    val navStyle = if (navStyleIndex == 1) OrangeNavStyle.Classic else OrangeNavStyle.Duo
    val navLayoutMode = when (navModeIndex) {
        1, 2 -> OrangeNavLayoutMode.FloatingSideRail
        3 -> OrangeNavLayoutMode.FloatingBottomBar
        4 -> OrangeNavLayoutMode.PermanentSidebar
        else -> OrangeNavLayoutMode.Auto
    }
    val railSide = if (navModeIndex == 2) OrangeRailSide.Start else OrangeRailSide.End

    val navItems = remember(colors) {
        listOf(
            OrangeNavItem(
                id = "glass",
                label = "玻璃",
                icon = { selected ->
                    Image(
                        imageVector = CatalogIcons.AutoAwesome,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(if (selected) colors.actionLink else colors.navNormalText),
                        modifier = Modifier.size(22.dp),
                    )
                },
            ),
            OrangeNavItem(
                id = "components",
                label = "组件",
                icon = { selected ->
                    Image(
                        imageVector = CatalogIcons.Widgets,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(if (selected) colors.actionLink else colors.navNormalText),
                        modifier = Modifier.size(22.dp),
                    )
                },
            ),
            OrangeNavItem(
                id = "settings",
                label = "设置",
                icon = { selected ->
                    Image(
                        imageVector = CatalogIcons.Settings,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(if (selected) colors.actionLink else colors.navNormalText),
                        modifier = Modifier.size(22.dp),
                    )
                },
            ),
        )
    }

    OrangeAdaptiveScaffold(
        navItems = navItems,
        selectedIndex = selectedTab,
        onSelect = { selectedTab = it },
        navLayoutMode = navLayoutMode,
        navStyle = navStyle,
        railSide = railSide,
        compactRail = compactRail,
        navScrollBehavior = if (autoMinimizeNav) navScrollBehavior else null,
        snackbarHostState = snackbarHostState,
        sidebarHeader = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF6A1A)),
                    )
                    BasicText(
                        text = "Orange UI",
                        style = TextStyle(
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                BasicText(
                    text = "OriginOS 7 · 0.5.0-alpha03",
                    style = TextStyle(
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                    ),
                )
            }
        },
        hotCornerAction = {
            when (selectedTab) {
                0 -> OrangeHotCornerButton(
                    onClick = { onDarkThemeChange(!darkTheme) },
                    contentDescription = "切换深浅主题",
                ) {
                    Image(
                        imageVector = if (darkTheme) CatalogIcons.LightMode else CatalogIcons.DarkMode,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.textPrimary),
                        modifier = Modifier.size(22.dp),
                    )
                }
                1 -> OrangeHotCornerButton(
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
                        imageVector = CatalogIcons.Add,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.onPrimary),
                        modifier = Modifier.size(24.dp),
                    )
                }
                else -> OrangeHotCornerButton(
                    onClick = { navModeIndex = if (navModeIndex == 1) 2 else 1 },
                    contentDescription = "切换左右手侧栏",
                ) {
                    Image(
                        imageVector = CatalogIcons.SwapHoriz,
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.actionLink),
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
                navStyleIndex = navStyleIndex,
                onNavStyleChange = { navStyleIndex = it },
                navModeIndex = navModeIndex,
                onNavModeChange = { navModeIndex = it },
                compactRail = compactRail,
                onCompactRailChange = { compactRail = it },
                autoMinimizeNav = autoMinimizeNav,
                onAutoMinimizeNavChange = onAutoMinimizeNavChange,
                languageIndex = languageIndex,
                onLanguageIndexChange = onLanguageIndexChange,
            )
        }
    }
}
