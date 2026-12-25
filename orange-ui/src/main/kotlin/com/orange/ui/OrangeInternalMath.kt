package com.orange.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeStrings
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

internal const val ORANGE_DISABLED_ALPHA = 0.45f
internal const val ORANGE_MAX_SLIDER_STEP_DOTS = 64

/**
 * 将浮点数安全钳制到 `[min, max]`；遇到 `NaN` / `±Infinity` 或反向边界时回退到 [fallback]，避免崩溃。
 */
internal fun Float.coerceFiniteIn(min: Float, max: Float, fallback: Float = min): Float =
    if (isFinite() && min <= max) coerceIn(min, max) else fallback

internal fun orangeNormalizeFraction(value: Float, minVal: Float, maxVal: Float): Float {
    if (!minVal.isFinite() || !maxVal.isFinite() || maxVal <= minVal) return 0f
    if (!value.isFinite()) return 0f
    val span = maxVal.toDouble() - minVal.toDouble()
    if (!span.isFinite() || span <= 1e-12) return 0f
    val frac = (value.toDouble() - minVal.toDouble()) / span
    return frac.toFloat().coerceFiniteIn(0f, 1f)
}

internal fun orangeInterpolateValue(fraction: Float, minVal: Float, maxVal: Float): Float {
    if (!minVal.isFinite() || !maxVal.isFinite() || maxVal <= minVal) return minVal
    val clamped = fraction.coerceFiniteIn(0f, 1f)
    val span = maxVal.toDouble() - minVal.toDouble()
    val mapped = minVal.toDouble() + span * clamped.toDouble()
    return mapped.toFloat().coerceFiniteIn(minVal, maxVal, fallback = minVal)
}

internal fun orangeVisibleStepSegments(
    steps: Int,
    trackWidthPx: Float,
    minSpacingPx: Float = 8f,
    maxDots: Int = ORANGE_MAX_SLIDER_STEP_DOTS,
): Int {
    val safeSteps = steps.coerceAtLeast(0)
    if (safeSteps == 0 || maxDots <= 1 || !trackWidthPx.isFinite() || trackWidthPx <= 0f) return 0
    val segments = safeSteps + 1
    if (segments > maxDots) return 0
    val spacing = trackWidthPx / segments
    return if (spacing >= minSpacingPx) segments else 0
}

internal fun orangeMirrorFractionIfRtl(fraction: Float, isRtl: Boolean): Float {
    val clamped = fraction.coerceFiniteIn(0f, 1f)
    return if (isRtl) (1f - clamped).coerceFiniteIn(0f, 1f) else clamped
}

internal fun orangeResolveInitialSwipeOffset(initialRevealed: Boolean, totalRevealPx: Float): Float =
    if (initialRevealed && totalRevealPx.isFinite() && totalRevealPx > 0f) -totalRevealPx else 0f

internal fun orangeCountdownRemainingSeconds(endTimeMillis: Long, nowMillis: Long): Int {
    val remainingMs = endTimeMillis - nowMillis
    if (remainingMs <= 0L) return 0
    return ((remainingMs + 999L) / 1000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
}

internal fun orangeResolvePasswordKeyboardOptions(
    isPassword: Boolean,
    passwordVisible: Boolean,
    provided: KeyboardOptions,
): KeyboardOptions {
    if (!isPassword || passwordVisible) return provided
    val needsPasswordType =
        provided.keyboardType == KeyboardType.Unspecified || provided.keyboardType == KeyboardType.Text
    return if (needsPasswordType) {
        provided.copy(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
    } else {
        provided
    }
}

internal fun orangeResolveOtpKeyboardType(digitsOnly: Boolean, masked: Boolean): KeyboardType = when {
    digitsOnly && masked -> KeyboardType.NumberPassword
    digitsOnly -> KeyboardType.Number
    else -> KeyboardType.Ascii
}

internal fun orangeSnapRatingProgress(
    target: Float,
    maxStars: Int,
    allowHalf: Boolean,
): Float {
    val safeMax = maxStars.coerceAtLeast(1).toFloat()
    val clamped = target.coerceFiniteIn(0f, safeMax)
    if (clamped <= 0f) return 0f
    return if (allowHalf) {
        (clamped * 2f).roundToInt().toFloat() / 2f
    } else {
        ceil(clamped).coerceIn(1f, safeMax)
    }
}

internal val ORANGE_UNIT_STAR_VERTICES: FloatArray = FloatArray(20).also { out ->
    val innerR = 0.43f
    for (i in 0 until 10) {
        val angleRad = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) 1f else innerR
        out[i * 2] = (r * cos(angleRad)).toFloat()
        out[i * 2 + 1] = (r * sin(angleRad)).toFloat()
    }
}

/**
 * 保持子控件视觉尺寸不变的同时，将布局与点击/无障碍热区扩展至至少 `[minWidth] x [minHeight]`。
 * 需置于 `clickable` / `toggleable` 之前，视觉背景与 `size(...)` 之后。
 */
internal fun Modifier.orangeMinTouchTarget(
    minWidth: Dp = OrangeSpacing.MinTouchTarget,
    minHeight: Dp = OrangeSpacing.MinTouchTarget,
): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val minWPx = minWidth.roundToPx().coerceAtLeast(0)
    val minHPx = minHeight.roundToPx().coerceAtLeast(0)
    val width = max(placeable.width, minWPx).coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = max(placeable.height, minHPx).coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(width, height) {
        val x = (width - placeable.width) / 2
        val y = (height - placeable.height) / 2
        placeable.placeRelative(x, y)
    }
}

internal fun orangeIsLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

internal fun orangeDaysInMonth(year: Int, month: Int): Int = when (month.coerceIn(1, 12)) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (orangeIsLeapYear(year)) 29 else 28
    else -> 30
}

/**
 * 按 Unicode 码点安全截断字符串，避免在 UTF-16 代理对中间切断 emoji。
 */
internal fun String.takeCodePoints(maxCodePoints: Int): String {
    if (maxCodePoints <= 0) return ""
    var codePoints = 0
    var index = 0
    while (index < length) {
        if (codePoints >= maxCodePoints) return substring(0, index)
        val cp = codePointAt(index)
        index += Character.charCount(cp)
        codePoints++
    }
    return this
}

internal fun orangeCodePointCount(text: String): Int =
    if (text.isEmpty()) 0 else text.codePointCount(0, text.length)

/**
 * 依据 `OrangeStrings` 模板判定当前是否处于中文预设，用于极少数尚未拆分独立键的无障碍/单位文案回退。
 */
internal fun OrangeStrings.isChineseLocale(): Boolean =
    dayAccessibilityTemplate.contains('年') || confirm == "确定"
