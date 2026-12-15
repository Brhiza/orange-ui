package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

@Immutable
data class OrangeCalendarDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<OrangeCalendarDate> {
    override fun compareTo(other: OrangeCalendarDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
}

internal fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

internal fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isLeapYear(year)) 29 else 28
    else -> 30
}

/** 星期日 = 0 .. 星期六 = 6（Tomohiko Sakamoto 算法，零平台 API 依赖）。 */
internal fun dayOfWeekSundayZero(year: Int, month: Int, day: Int): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val y = if (month < 3) year - 1 else year
    return ((y + y / 4 - y / 100 + y / 400 + t[(month - 1).coerceIn(0, 11)] + day) % 7 + 7) % 7
}

internal fun buildCalendarMonthCells(year: Int, month: Int): List<OrangeCalendarDate?> {
    val safeMonth = month.coerceIn(1, 12)
    val offset = dayOfWeekSundayZero(year, safeMonth, 1)
    val totalDays = daysInMonth(year, safeMonth)
    val cells = ArrayList<OrangeCalendarDate?>(42)
    repeat(offset) { cells.add(null) }
    for (d in 1..totalDays) {
        cells.add(OrangeCalendarDate(year, safeMonth, d))
    }
    while (cells.size % 7 != 0) {
        cells.add(null)
    }
    return cells
}

private val WEEK_LABELS = listOf("日", "一", "二", "三", "四", "五", "六")

/**
 * Orange UI 阳历月历选择器（支持单选、起止日期区间、日程标记圆点与月份切换）。
 */
@Composable
fun OrangeCalendar(
    year: Int,
    month: Int,
    onMonthChange: (year: Int, month: Int) -> Unit,
    onDateClick: (OrangeCalendarDate) -> Unit,
    modifier: Modifier = Modifier,
    selectedDate: OrangeCalendarDate? = null,
    rangeStart: OrangeCalendarDate? = null,
    rangeEnd: OrangeCalendarDate? = null,
    markedDays: Set<Int> = emptySet(),
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val cells = remember(year, month) { buildCalendarMonthCells(year, month) }
    val cardShape = remember { G2RoundedCornerShape(18.dp) }
    val dayShape = remember { G2RoundedCornerShape(12.dp) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OrangeButton(
                text = "‹",
                style = OrangeButtonStyle.Secondary,
                cornerRadius = 14.dp,
                onClick = {
                    val prevMonth = if (month <= 1) 12 else month - 1
                    val prevYear = if (month <= 1) year - 1 else year
                    onMonthChange(prevYear, prevMonth)
                },
            )
            BasicText(
                text = "${year} 年 ${month} 月",
                style = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            OrangeButton(
                text = "›",
                style = OrangeButtonStyle.Secondary,
                cornerRadius = 14.dp,
                onClick = {
                    val nextMonth = if (month >= 12) 1 else month + 1
                    val nextYear = if (month >= 12) year + 1 else year
                    onMonthChange(nextYear, nextMonth)
                },
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            WEEK_LABELS.forEach { label ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = label,
                        style = TextStyle(
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        val rows = cells.chunked(7)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    week.forEach { cell ->
                        if (cell == null) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val isSingleSelected = selectedDate == cell
                            val isStartOrEnd = rangeStart == cell || rangeEnd == cell
                            val inRange = rangeStart != null && rangeEnd != null &&
                                cell > rangeStart && cell < rangeEnd
                            val isActive = isSingleSelected || isStartOrEnd
                            val bg = when {
                                isActive -> colors.primary
                                inRange -> colors.primary.copy(alpha = 0.14f)
                                else -> Color.Transparent
                            }
                            val fg = when {
                                isActive -> colors.onPrimary
                                inRange -> colors.primary
                                else -> colors.textPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(dayShape)
                                    .background(bg)
                                    .then(
                                        if (isSingleSelected && !isStartOrEnd) {
                                            Modifier.border(1.dp, colors.primary.copy(alpha = 0.4f), dayShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .orangeLiquidPress()
                                    .orangeHoverFocus(
                                        cornerRadius = 12.dp,
                                        hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                                        focusRingColor = colors.primary.copy(alpha = 0.72f),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            haptics.perform(OrangeHapticType.Tick)
                                            onDateClick(cell)
                                        },
                                    )
                                    .semantics {
                                        role = Role.Button
                                        selected = isActive
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    BasicText(
                                        text = cell.day.toString(),
                                        style = TextStyle(
                                            color = fg,
                                            fontSize = 13.sp,
                                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                        ),
                                    )
                                    if (cell.day in markedDays) {
                                        Spacer(Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(if (isActive) colors.onPrimary else colors.primary),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
