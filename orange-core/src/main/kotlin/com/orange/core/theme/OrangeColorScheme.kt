package com.orange.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance

/**
 * OriginOS 7 (Fold6) 双态语义色彩系统，统一管理浅色与深色 OLED 色板。
 */
@Immutable
data class OrangeColorScheme(
    val pageBackground: Color,
    val cardSurface: Color,
    val cardPressed: Color,
    val sheetSurface: Color,
    val dialogSurface: Color,
    val floatingSurface: Color,
    val bottomNavSurface: Color,
    val inputSurface: Color,
    val divider: Color,
    val primary: Color,
    val onPrimary: Color,
    val actionLink: Color,
    val destructive: Color,
    val badge: Color,
    val textPrimary: Color,
    val textToolbar: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textHint: Color,
    val buttonGrayFill: Color,
    val buttonGrayText: Color,
    val switchTrackOff: Color,
    val switchTrackOn: Color,
    val switchRingOff: Color,
    val switchRingOn: Color,
    val switchThumb: Color,
    val sliderTrack: Color,
    val sliderActive: Color,
    val sliderThumb: Color,
    val checkboxFrame: Color,
    val navSelectionPill: Color,
    val navNormalText: Color,
    val scrim: Color,
    val bannerSurface: Color = floatingSurface,
    val toastSurface: Color = dialogSurface,
    val success: Color = Color(0xFF12B85A),
    val warning: Color = Color(0xFFFF9500),
    val info: Color = primary,
    val onDestructive: Color = Color(0xFFFFFFFF),
    val onSuccess: Color = Color(0xFFFFFFFF),
    val onWarning: Color = Color(0xFF1A1200),
    val onInfo: Color = Color(0xFFFFFFFF),
    val textDisabled: Color = textHint,
    val surfaceDisabled: Color = buttonGrayFill,
    val focusRing: Color = primary,
    val hoverOverlay: Color = textPrimary.copy(alpha = 0.05f),
    val outline: Color = divider,
    val segmentedTrack: Color = inputSurface,
    val segmentedPill: Color = cardSurface,
    val segmentedPillBorder: Color = Color.Transparent,
    val hairline: Color = divider.copy(alpha = (divider.alpha * 0.45f).coerceAtMost(0.12f)),
    val primarySoft: Color = primary.copy(alpha = 0.12f),
    val successSoft: Color = success.copy(alpha = 0.12f),
    val warningSoft: Color = warning.copy(alpha = 0.14f),
    val destructiveSoft: Color = destructive.copy(alpha = 0.12f),
)

/**
 * 按 WCAG 相对对比度自适应挑选前景文字色（自动在亮/暗字间选择对比度更高的一方）。
 */
fun orangeAccessibleOnColor(
    background: Color,
    lightInk: Color = Color.White,
    darkInk: Color = Color(0xFF141218),
    darkInkLuminanceThreshold: Float? = null,
): Color {
    val bgLum = background.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    if (darkInkLuminanceThreshold != null) {
        return if (bgLum > darkInkLuminanceThreshold) darkInk else lightInk
    }
    val lightLum = lightInk.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    val darkLum = darkInk.convert(ColorSpaces.Srgb).luminance().coerceIn(0f, 1f)
    val contrastLight = (maxOf(bgLum, lightLum) + 0.05f) / (minOf(bgLum, lightLum) + 0.05f)
    val contrastDark = (maxOf(bgLum, darkLum) + 0.05f) / (minOf(bgLum, darkLum) + 0.05f)
    return if (contrastDark > contrastLight) darkInk else lightInk
}

/**
 * OriginOS 7 浅色语义色板（对标 vivo X Fold6 `rom17_0` 资源规范）。
 */
fun lightOrangeColorScheme(): OrangeColorScheme = OrangeColorScheme(
    pageBackground = Color(0xFFF2F2F5),
    cardSurface = Color(0xFFFFFFFF),
    cardPressed = Color(0xFFE6E6E9),
    sheetSurface = Color(0xFFF6F4F5),
    dialogSurface = Color(0xFFFFFFFF),
    floatingSurface = Color(0xFFFFFFFF),
    bottomNavSurface = Color(0xFFFFFFFF),
    inputSurface = Color(0x0D000000),
    divider = Color(0x26000000),
    primary = Color(0xFF0066EE),
    onPrimary = Color(0xFFFFFFFF),
    actionLink = Color(0xFF2855E8),
    destructive = Color(0xFFCC2222),
    badge = Color(0xFFD91424),
    textPrimary = Color(0xE6000000),
    textToolbar = Color(0xFF000000),
    textSecondary = Color(0xA3000000),
    textTertiary = Color(0x8F000000),
    textHint = Color(0x33000000),
    buttonGrayFill = Color(0x0D000000),
    buttonGrayText = Color(0xCC000000),
    switchTrackOff = Color(0x5CCCCCCC),
    switchTrackOn = Color(0x330066EE),
    switchRingOff = Color(0xFFCCCCCC),
    switchRingOn = Color(0xFF0066EE),
    switchThumb = Color(0xFFFFFFFF),
    sliderTrack = Color(0x14000000),
    sliderActive = Color(0xFF0066EE),
    sliderThumb = Color(0xFFFFFFFF),
    checkboxFrame = Color(0x1F000000),
    navSelectionPill = Color(0xCCEDEDED),
    navNormalText = Color(0xA6000000),
    scrim = Color(0x4D000000),
    bannerSurface = Color(0xFFE6E6EB),
    toastSurface = Color(0xFFFFFFFF),
    success = Color(0xFF087F3B),
    warning = Color(0xFFFF9500),
    info = Color(0xFF0066EE),
    onDestructive = Color(0xFFFFFFFF),
    onSuccess = Color(0xFFFFFFFF),
    onWarning = Color(0xFF1A1200),
    onInfo = Color(0xFFFFFFFF),
    textDisabled = Color(0x4D000000),
    surfaceDisabled = Color(0x0D000000),
    focusRing = Color(0xFF0066EE),
    hoverOverlay = Color(0x0D000000),
    outline = Color(0x26000000),
    segmentedTrack = Color(0x0E000000),
    segmentedPill = Color(0xFFFFFFFF),
    segmentedPillBorder = Color(0x0F000000),
    hairline = Color(0x1C000000),
)

/**
 * OriginOS 7 深色 OLED 语义色板（对标 vivo X Fold6 `values-night` 规范）。
 */
fun darkOrangeColorScheme(): OrangeColorScheme = OrangeColorScheme(
    pageBackground = Color(0xFF000000),
    cardSurface = Color(0xFF1C1C1E),
    cardPressed = Color(0xFF2E2E30),
    sheetSurface = Color(0xFF242426),
    dialogSurface = Color(0xFF2C2C2E),
    floatingSurface = Color(0xFF333333),
    bottomNavSurface = Color(0xFF262629),
    inputSurface = Color(0x26FFFFFF),
    divider = Color(0x26FFFFFF),
    primary = Color(0xFF1C6FE6),
    onPrimary = Color(0xFFFFFFFF),
    actionLink = Color(0xFF7AA2FF),
    destructive = Color(0xFFDC2D2D),
    badge = Color(0xFFD91424),
    textPrimary = Color(0xE6FFFFFF),
    textToolbar = Color(0xD9FFFFFF),
    textSecondary = Color(0xA6FFFFFF),
    textTertiary = Color(0x80FFFFFF),
    textHint = Color(0x59FFFFFF),
    buttonGrayFill = Color(0x1FFFFFFF),
    buttonGrayText = Color(0xF2FFFFFF),
    switchTrackOff = Color(0xB8737373),
    switchTrackOn = Color(0x525A8BFF),
    switchRingOff = Color(0xFF737373),
    switchRingOn = Color(0xFF5A8BFF),
    switchThumb = Color(0xFFFFFFFF),
    sliderTrack = Color(0x26FFFFFF),
    sliderActive = Color(0xFF5A8BFF),
    sliderThumb = Color(0xFFFFFFFF),
    checkboxFrame = Color(0x80FFFFFF),
    navSelectionPill = Color(0x381C6FE6),
    navNormalText = Color(0xA6FFFFFF),
    scrim = Color(0x73000000),
    bannerSurface = Color(0xFF282828),
    toastSurface = Color(0xFF2E2E32),
    success = Color(0xFF22C96B),
    warning = Color(0xFFFFA41C),
    info = Color(0xFF4797FF),
    onDestructive = Color(0xFFFFFFFF),
    onSuccess = Color(0xFF06210F),
    onWarning = Color(0xFF1A1200),
    onInfo = Color(0xFF041A33),
    textDisabled = Color(0x59FFFFFF),
    surfaceDisabled = Color(0x14FFFFFF),
    focusRing = Color(0xFF7AA2FF),
    hoverOverlay = Color(0x12FFFFFF),
    outline = Color(0x26FFFFFF),
    segmentedTrack = Color(0x0FFFFFFF),
    segmentedPill = Color(0xFF63636E),
    segmentedPillBorder = Color(0x3DFFFFFF),
    hairline = Color(0x21FFFFFF),
)
