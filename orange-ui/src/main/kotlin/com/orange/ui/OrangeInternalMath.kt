package com.orange.ui

/**
 * 将浮点数安全钳制到 `[min, max]`；遇到 `NaN` / `±Infinity` 时回退到 [fallback]，避免崩溃。
 */
internal fun Float.coerceFiniteIn(min: Float, max: Float, fallback: Float = min): Float =
    if (isFinite()) coerceIn(min, max) else fallback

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
