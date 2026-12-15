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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.origix.catalog.ui.ComponentsScreen
import com.origix.catalog.ui.GlassLabScreen
import com.origix.catalog.ui.SettingsDemoScreen
import com.origix.core.motion.OrigixNoSystemOverscroll
import com.origix.core.theme.OrigixTexturedTier
import com.origix.core.theme.OrigixTheme
import com.origix.core.theme.readSystemTexturedTier
import com.origix.core.theme.readSystemTouchLightEnabled
import com.origix.navigation.OrigixAdaptiveScaffold
import com.origix.navigation.OrigixNavItem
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
            ) {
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
                    )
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
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val colors = OrigixTheme.colors
    val snackbarHostState = rememberOrigixSnackbarHostState()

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
        snackbarHostState = snackbarHostState,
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
            )
        }
    }
}
