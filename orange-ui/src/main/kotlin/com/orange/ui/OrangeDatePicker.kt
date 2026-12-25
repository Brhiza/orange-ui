package com.orange.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import java.util.Locale

internal fun clampDateTuple(
    year: Int,
    month: Int,
    day: Int,
    yearRange: IntRange,
    minDate: Triple<Int, Int, Int>?,
    maxDate: Triple<Int, Int, Int>?,
): Triple<Int, Int, Int> {
    val safeMinYear = yearRange.first
    val safeMaxYear = yearRange.last.coerceAtLeast(safeMinYear)
    val y = year.coerceIn(safeMinYear, safeMaxYear)
    val m = month.coerceIn(1, 12)
    val d = day.coerceIn(1, orangeDaysInMonth(y, m))
    var result = Triple(y, m, d)
    if (minDate != null && compareDateTuple(result, minDate) < 0) {
        result = Triple(
            minDate.first.coerceIn(safeMinYear, safeMaxYear),
            minDate.second.coerceIn(1, 12),
            minDate.third.coerceIn(1, orangeDaysInMonth(minDate.first.coerceIn(safeMinYear, safeMaxYear), minDate.second.coerceIn(1, 12))),
        )
    }
    if (maxDate != null && compareDateTuple(result, maxDate) > 0) {
        result = Triple(
            maxDate.first.coerceIn(safeMinYear, safeMaxYear),
            maxDate.second.coerceIn(1, 12),
            maxDate.third.coerceIn(1, orangeDaysInMonth(maxDate.first.coerceIn(safeMinYear, safeMaxYear), maxDate.second.coerceIn(1, 12))),
        )
    }
    return result
}

private fun compareDateTuple(a: Triple<Int, Int, Int>, b: Triple<Int, Int, Int>): Int =
    when {
        a.first != b.first -> a.first.compareTo(b.first)
        a.second != b.second -> a.second.compareTo(b.second)
        else -> a.third.compareTo(b.third)
    }

/**
 * OriginOS 7 三列惯性滚轮日期选择器（年 / 月 / 日自动闰年夹紧，支持上下限约束）。
 */
@Composable
fun OrangeDatePicker(
    year: Int,
    month: Int,
    day: Int,
    onDateChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier,
    yearRange: IntRange = 1970..2050,
    minDate: Triple<Int, Int, Int>? = null,
    maxDate: Triple<Int, Int, Int>? = null,
) {
    val safeMinYear = yearRange.first
    val safeMaxYear = yearRange.last.coerceAtLeast(safeMinYear)
    val clamped = clampDateTuple(year, month, day, safeMinYear..safeMaxYear, minDate, maxDate)
    val safeYear = clamped.first
    val safeMonth = clamped.second
    val safeDay = clamped.third
    val maxDay = orangeDaysInMonth(safeYear, safeMonth)

    val latestYear by rememberUpdatedState(safeYear)
    val latestMonth by rememberUpdatedState(safeMonth)
    val latestDay by rememberUpdatedState(safeDay)

    val isZh = OrangeTheme.strings.isChineseLocale()
    val years = remember(safeMinYear, safeMaxYear) { (safeMinYear..safeMaxYear).toList() }
    val yearLabels = remember(years, isZh) { years.map { if (isZh) "${it}年" else it.toString() } }
    val monthLabels = remember(isZh) {
        (1..12).map { String.format(Locale.ROOT, if (isZh) "%02d月" else "%02d", it) }
    }
    val dayLabels = remember(maxDay, isZh) {
        (1..maxDay).map { String.format(Locale.ROOT, if (isZh) "%02d日" else "%02d", it) }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OrangeWheelPicker(
            items = yearLabels,
            selectedIndex = (safeYear - safeMinYear).coerceIn(0, years.lastIndex),
            onSelectedIndexChange = { idx ->
                val nextYear = years[idx.coerceIn(0, years.lastIndex)]
                val (cy, cm, cd) = clampDateTuple(nextYear, latestMonth, latestDay, safeMinYear..safeMaxYear, minDate, maxDate)
                onDateChange(cy, cm, cd)
            },
            modifier = Modifier.weight(1.25f),
        )
        OrangeWheelPicker(
            items = monthLabels,
            selectedIndex = safeMonth - 1,
            onSelectedIndexChange = { idx ->
                val nextMonth = (idx + 1).coerceIn(1, 12)
                val (cy, cm, cd) = clampDateTuple(latestYear, nextMonth, latestDay, safeMinYear..safeMaxYear, minDate, maxDate)
                onDateChange(cy, cm, cd)
            },
            modifier = Modifier.weight(1f),
        )
        OrangeWheelPicker(
            items = dayLabels,
            selectedIndex = (safeDay - 1).coerceIn(0, dayLabels.lastIndex),
            onSelectedIndexChange = { idx ->
                val nextDay = (idx + 1).coerceIn(1, maxDay)
                val (cy, cm, cd) = clampDateTuple(latestYear, latestMonth, nextDay, safeMinYear..safeMaxYear, minDate, maxDate)
                onDateChange(cy, cm, cd)
            },
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * 同窗 L4 液态玻璃日期选择弹窗。
 */
@Composable
fun OrangeDatePickerDialog(
    visible: Boolean,
    year: Int,
    month: Int,
    day: Int,
    onDismissRequest: () -> Unit,
    onConfirm: (year: Int, month: Int, day: Int) -> Unit,
    title: String? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    yearRange: IntRange = 1970..2050,
    minDate: Triple<Int, Int, Int>? = null,
    maxDate: Triple<Int, Int, Int>? = null,
    modifier: Modifier = Modifier,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
) {
    val strings = OrangeTheme.strings
    val latestYear by rememberUpdatedState(year)
    val latestMonth by rememberUpdatedState(month)
    val latestDay by rememberUpdatedState(day)
    var draftYear by remember { mutableIntStateOf(year) }
    var draftMonth by remember { mutableIntStateOf(month) }
    var draftDay by remember { mutableIntStateOf(day) }

    LaunchedEffect(visible) {
        if (visible) {
            draftYear = latestYear
            draftMonth = latestMonth
            draftDay = latestDay
        }
    }

    OrangeDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title ?: strings.selectDate,
        confirmText = confirmText ?: strings.confirm,
        dismissText = dismissText ?: strings.cancel,
        dismissOnClickOutside = dismissOnClickOutside,
        dismissOnBackPress = dismissOnBackPress,
        onConfirm = {
            val (cy, cm, cd) = clampDateTuple(draftYear, draftMonth, draftDay, yearRange, minDate, maxDate)
            onConfirm(cy, cm, cd)
            onDismissRequest()
        },
        content = {
            OrangeDatePicker(
                year = draftYear,
                month = draftMonth,
                day = draftDay,
                yearRange = yearRange,
                minDate = minDate,
                maxDate = maxDate,
                onDateChange = { y, m, d ->
                    draftYear = y
                    draftMonth = m
                    draftDay = d
                },
            )
        },
    )
}
