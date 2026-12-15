package com.orange.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 计算指定年份与月份（`1..12`）的公历天数，正确处理平年与闰年二月。
 */
internal fun orangeDaysInMonth(year: Int, month: Int): Int {
    val isLeap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    return when (month.coerceIn(1, 12)) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeap) 29 else 28
        else -> 30
    }
}

/**
 * OriginOS 7 三列惯性滚轮日期选择器（年 / 月 / 日自动闰年夹紧）。
 */
@Composable
fun OrangeDatePicker(
    year: Int,
    month: Int,
    day: Int,
    onDateChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier,
    yearRange: IntRange = 1970..2050,
) {
    val safeMinYear = yearRange.first
    val safeMaxYear = yearRange.last.coerceAtLeast(safeMinYear)
    val safeYear = year.coerceIn(safeMinYear, safeMaxYear)
    val safeMonth = month.coerceIn(1, 12)
    val maxDay = orangeDaysInMonth(safeYear, safeMonth)
    val safeDay = day.coerceIn(1, maxDay)

    val years = remember(safeMinYear, safeMaxYear) { (safeMinYear..safeMaxYear).toList() }
    val yearLabels = remember(years) { years.map { "${it}年" } }
    val monthLabels = remember { (1..12).map { "%02d月".format(it) } }
    val dayLabels = remember(maxDay) { (1..maxDay).map { "%02d日".format(it) } }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OrangeWheelPicker(
            items = yearLabels,
            selectedIndex = (safeYear - safeMinYear).coerceIn(0, years.lastIndex),
            onSelectedIndexChange = { idx ->
                val nextYear = years[idx]
                val nextMax = orangeDaysInMonth(nextYear, safeMonth)
                onDateChange(nextYear, safeMonth, safeDay.coerceAtMost(nextMax))
            },
            modifier = Modifier.weight(1.25f),
        )
        OrangeWheelPicker(
            items = monthLabels,
            selectedIndex = safeMonth - 1,
            onSelectedIndexChange = { idx ->
                val nextMonth = idx + 1
                val nextMax = orangeDaysInMonth(safeYear, nextMonth)
                onDateChange(safeYear, nextMonth, safeDay.coerceAtMost(nextMax))
            },
            modifier = Modifier.weight(1f),
        )
        OrangeWheelPicker(
            items = dayLabels,
            selectedIndex = (safeDay - 1).coerceIn(0, dayLabels.lastIndex),
            onSelectedIndexChange = { idx ->
                onDateChange(safeYear, safeMonth, idx + 1)
            },
            modifier = Modifier.weight(1f),
        )
    }
}
