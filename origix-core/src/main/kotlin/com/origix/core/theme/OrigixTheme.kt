package com.origix.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.origix.core.adaptive.OrigixWindowInfo
import com.origix.core.adaptive.classifyOrigixWindow
import com.origix.core.adaptive.rememberOrigixWindowInfo
import com.origix.core.haptics.LocalOrigixHapticsEnabled

val LocalOrigixColors = staticCompositionLocalOf { lightOrigixColorScheme() }
val LocalOrigixTypography = staticCompositionLocalOf { OrigixTypography() }
val LocalOrigixTexturedTier = staticCompositionLocalOf { OrigixTexturedTier.NATURAL }
val LocalOrigixTouchLightEnabled = staticCompositionLocalOf { true }
val LocalOrigixHapticsEnabled = LocalOrigixHapticsEnabled
val LocalOrigixIsDark = staticCompositionLocalOf { false }
val LocalOrigixWindowInfo = staticCompositionLocalOf { classifyOrigixWindow(392.dp, 844.dp) }

/**
 * Origix 主题入口，统一提供双态色板、字阶、三档界面质感、点触光感、触感反馈与折叠屏窗口断点。
 */
@Composable
fun OrigixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    texturedTier: OrigixTexturedTier = OrigixTexturedTier.NATURAL,
    touchLightEnabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    seedColor: Color? = null,
    dynamicColor: Boolean = false,
    tintSurfaces: Boolean = false,
    colorScheme: OrigixColorScheme? = null,
    typography: OrigixTypography = OrigixTypography(),
    windowInfo: OrigixWindowInfo = rememberOrigixWindowInfo(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val resolvedColorScheme = colorScheme ?: when {
        dynamicColor -> remember(context, darkTheme, tintSurfaces) {
            dynamicOrigixColorScheme(context, darkTheme, tintSurfaces)
        }
        seedColor != null -> remember(seedColor, darkTheme, tintSurfaces) {
            origixColorSchemeFromSeed(seedColor, darkTheme, tintSurfaces)
        }
        else -> remember(darkTheme) {
            if (darkTheme) darkOrigixColorScheme() else lightOrigixColorScheme()
        }
    }

    CompositionLocalProvider(
        LocalOrigixColors provides resolvedColorScheme,
        LocalOrigixTypography provides typography,
        LocalOrigixTexturedTier provides texturedTier,
        LocalOrigixTouchLightEnabled provides touchLightEnabled,
        LocalOrigixHapticsEnabled provides hapticsEnabled,
        LocalOrigixIsDark provides darkTheme,
        LocalOrigixWindowInfo provides windowInfo,
        content = content,
    )
}

object OrigixTheme {
    val colors: OrigixColorScheme
        @Composable @ReadOnlyComposable get() = LocalOrigixColors.current

    val typography: OrigixTypography
        @Composable @ReadOnlyComposable get() = LocalOrigixTypography.current

    val texturedTier: OrigixTexturedTier
        @Composable @ReadOnlyComposable get() = LocalOrigixTexturedTier.current

    val touchLightEnabled: Boolean
        @Composable @ReadOnlyComposable get() = LocalOrigixTouchLightEnabled.current

    val hapticsEnabled: Boolean
        @Composable @ReadOnlyComposable get() = LocalOrigixHapticsEnabled.current

    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalOrigixIsDark.current

    val windowInfo: OrigixWindowInfo
        @Composable @ReadOnlyComposable get() = LocalOrigixWindowInfo.current
}
