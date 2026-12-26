package com.orange.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeWindowInfo
import com.orange.core.adaptive.classifyOrangeWindow
import com.orange.core.adaptive.rememberOrangeWindowInfo
import com.orange.core.haptics.LocalOrangeHapticsEnabled as HapticsEnabledLocal

val LocalOrangeColors = staticCompositionLocalOf { lightOrangeColorScheme() }
val LocalOrangeContentColor = compositionLocalOf { Color.Unspecified }
val LocalOrangeTypography = staticCompositionLocalOf { OrangeTypography() }
val LocalOrangeTexturedTier = staticCompositionLocalOf { OrangeTexturedTier.NATURAL }
val LocalOrangeTouchLightEnabled = staticCompositionLocalOf { true }
@Deprecated(
    "Use com.orange.core.haptics.LocalOrangeHapticsEnabled",
    ReplaceWith("LocalOrangeHapticsEnabled", "com.orange.core.haptics.LocalOrangeHapticsEnabled"),
    level = DeprecationLevel.HIDDEN,
)
val LocalOrangeHapticsEnabled = HapticsEnabledLocal
val LocalOrangeIsDark = staticCompositionLocalOf { false }
val LocalOrangeWindowInfo = compositionLocalOf { classifyOrangeWindow(392.dp, 844.dp) }
val LocalOrangePaneWidthDp = compositionLocalOf<Dp?> { null }

private val DefaultOrangeTypography = OrangeTypography()

/**
 * Orange 主题入口，统一提供双态色板、字阶、三档界面质感、点触光感、触感反馈与折叠屏窗口断点。
 */
@Composable
fun OrangeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    texturedTier: OrangeTexturedTier = OrangeTexturedTier.NATURAL,
    touchLightEnabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    seedColor: Color? = null,
    dynamicColor: Boolean = false,
    tintSurfaces: Boolean = false,
    colorScheme: OrangeColorScheme? = null,
    typography: OrangeTypography = DefaultOrangeTypography,
    windowInfo: OrangeWindowInfo = rememberOrangeWindowInfo(),
    strings: OrangeStrings = OrangeStrings.Chinese,
    shapes: OrangeShapes = OrangeShapes.Default,
    content: @Composable () -> Unit,
) {
    val resolvedColorScheme = colorScheme ?: when {
        dynamicColor -> {
            val context = LocalContext.current
            // 读取当前配置仅用于在动态壁纸/深浅模式变更时重算系统强调色值
            val accentArgb = LocalConfiguration.current.let {
                resolveSystemAccentColorInt(context, darkTheme)
            }
            remember(accentArgb, darkTheme, tintSurfaces) {
                val seed = accentArgb?.let(::Color)
                    ?: if (darkTheme) Color(0xFF1C6FE6) else Color(0xFF0066EE)
                orangeColorSchemeFromSeed(seed, darkTheme, tintSurfaces)
            }
        }
        seedColor != null -> remember(seedColor, darkTheme, tintSurfaces) {
            orangeColorSchemeFromSeed(seedColor, darkTheme, tintSurfaces)
        }
        else -> remember(darkTheme) {
            if (darkTheme) darkOrangeColorScheme() else lightOrangeColorScheme()
        }
    }

    CompositionLocalProvider(
        LocalOrangeColors provides resolvedColorScheme,
        LocalOrangeContentColor provides resolvedColorScheme.textPrimary,
        LocalOrangeTypography provides typography,
        LocalOrangeTexturedTier provides texturedTier,
        LocalOrangeTouchLightEnabled provides touchLightEnabled,
        HapticsEnabledLocal provides hapticsEnabled,
        LocalOrangeIsDark provides darkTheme,
        LocalOrangeWindowInfo provides windowInfo,
        LocalOrangeStrings provides strings,
        LocalOrangeShapes provides shapes,
        content = content,
    )
}

object OrangeTheme {
    val colors: OrangeColorScheme
        @Composable @ReadOnlyComposable get() = LocalOrangeColors.current

    val contentColor: Color
        @Composable @ReadOnlyComposable get() = LocalOrangeContentColor.current.takeOrElse {
            LocalOrangeColors.current.textPrimary
        }

    val typography: OrangeTypography
        @Composable @ReadOnlyComposable get() = LocalOrangeTypography.current

    val texturedTier: OrangeTexturedTier
        @Composable @ReadOnlyComposable get() = LocalOrangeTexturedTier.current

    val touchLightEnabled: Boolean
        @Composable @ReadOnlyComposable get() = LocalOrangeTouchLightEnabled.current

    val hapticsEnabled: Boolean
        @Composable @ReadOnlyComposable get() = HapticsEnabledLocal.current

    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalOrangeIsDark.current

    val windowInfo: OrangeWindowInfo
        @Composable @ReadOnlyComposable get() = LocalOrangeWindowInfo.current

    val paneWidthDp: Dp
        @Composable @ReadOnlyComposable get() = LocalOrangePaneWidthDp.current ?: LocalOrangeWindowInfo.current.widthDp

    val shapes: OrangeShapes
        @Composable @ReadOnlyComposable get() = LocalOrangeShapes.current

    val strings: OrangeStrings
        @Composable @ReadOnlyComposable get() = LocalOrangeStrings.current
}
