package com.orange.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import java.util.Locale

@Immutable
data class OrangeCalendarDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<OrangeCalendarDate> {
    override fun compareTo(other: OrangeCalendarDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
}

/** 星期日 = 0 .. 星期六 = 6（Tomohiko Sakamoto 算法，零平台 API 依赖）。 */
internal fun dayOfWeekSundayZero(year: Int, month: Int, day: Int): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val y = if (month < 3) year - 1 else year
    return ((y + y / 4 - y / 100 + y / 400 + t[(month - 1).coerceIn(0, 11)] + day) % 7 + 7) % 7
}

internal fun buildCalendarMonthCells(
    year: Int,
    month: Int,
    firstDayOfWeekMonday: Boolean = false,
    fixedSixRows: Boolean = false,
): List<OrangeCalendarDate?> {
    val safeMonth = month.coerceIn(1, 12)
    val sundayZero = dayOfWeekSundayZero(year, safeMonth, 1)
    val offset = if (firstDayOfWeekMonday) (sundayZero + 6) % 7 else sundayZero
    val totalDays = orangeDaysInMonth(year, safeMonth)
    val cells = ArrayList<OrangeCalendarDate?>(42)
    repeat(offset) { cells.add(null) }
    for (d in 1..totalDays) {
        cells.add(OrangeCalendarDate(year, safeMonth, d))
    }
    val targetSize = if (fixedSixRows) 42 else ((cells.size + 6) / 7) * 7
    while (cells.size < targetSize) {
        cells.add(null)
    }
    return cells
}

internal fun normalizeCalendarRange(
    rangeStart: OrangeCalendarDate?,
    rangeEnd: OrangeCalendarDate?,
): Pair<OrangeCalendarDate?, OrangeCalendarDate?> =
    if (rangeStart != null && rangeEnd != null && rangeStart > rangeEnd) {
        rangeEnd to rangeStart
    } else {
        rangeStart to rangeEnd
    }

private fun resolveCalendarWeekLabels(
    weekdaysShort: List<String>,
    firstDayOfWeekMonday: Boolean,
): List<String> {
    val base = if (weekdaysShort.size == 7) {
        weekdaysShort
    } else {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }
    return if (firstDayOfWeekMonday) base.drop(1) + base.first() else base
}

/**
 * Orange UI 阳历月历选择器（支持单选、正/反序起止区间、今日高亮、起止限制、周一首列、固定六行与日程标记）。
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
    today: OrangeCalendarDate? = null,
    minDate: OrangeCalendarDate? = null,
    maxDate: OrangeCalendarDate? = null,
    firstDayOfWeekMonday: Boolean = false,
    markedDates: Set<OrangeCalendarDate> = emptySet(),
    fixedSixRows: Boolean = false,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val safeMonth = month.coerceIn(1, 12)
    val cells = remember(year, safeMonth, firstDayOfWeekMonday, fixedSixRows) {
        buildCalendarMonthCells(year, safeMonth, firstDayOfWeekMonday, fixedSixRows)
    }
    val (normStart, normEnd) = remember(rangeStart, rangeEnd) {
        normalizeCalendarRange(rangeStart, rangeEnd)
    }
    val weekLabels = remember(strings.weekdaysShort, firstDayOfWeekMonday) {
        resolveCalendarWeekLabels(strings.weekdaysShort, firstDayOfWeekMonday)
    }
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
            CalendarArrowButton(
                pointingRight = false,
                contentDescription = strings.previousMonth,
                onClick = {
                    val prevMonth = if (safeMonth <= 1) 12 else safeMonth - 1
                    val prevYear = if (safeMonth <= 1) year - 1 else year
                    onMonthChange(prevYear, prevMonth)
                },
            )
            BasicText(
                text = String.format(Locale.ROOT, strings.monthHeaderTemplate, year, safeMonth),
                style = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            CalendarArrowButton(
                pointingRight = true,
                contentDescription = strings.nextMonth,
                onClick = {
                    val nextMonth = if (safeMonth >= 12) 1 else safeMonth + 1
                    val nextYear = if (safeMonth >= 12) year + 1 else year
                    onMonthChange(nextYear, nextMonth)
                },
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            weekLabels.forEach { label ->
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

        val rows = remember(cells) { cells.chunked(7) }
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
                            val isEnabled = (minDate == null || cell >= minDate) && (maxDate == null || cell <= maxDate)
                            val isToday = today == cell
                            val isSingleSelected = selectedDate == cell
                            val isStartOrEnd = normStart == cell || normEnd == cell
                            val inRange = normStart != null && normEnd != null &&
                                cell > normStart && cell < normEnd
                            val isActive = isSingleSelected || isStartOrEnd
                            val isMarked = cell.day in markedDays || cell in markedDates
                            val bg = when {
                                isActive -> colors.primary
                                inRange -> colors.primary.copy(alpha = 0.14f)
                                else -> Color.Transparent
                            }
                            val fg = when {
                                isActive -> colors.onPrimary
                                !isEnabled -> colors.textDisabled
                                inRange -> colors.primary
                                isToday -> colors.primary
                                else -> colors.textPrimary
                            }
                            val dayDescription = buildString {
                                append(String.format(Locale.ROOT, strings.dayAccessibilityTemplate, cell.year, cell.month, cell.day))
                                if (isToday) append(", ${strings.today}")
                                if (isSingleSelected) append(", ${strings.selected}")
                                if (normStart == cell && normEnd != null) append(", ${strings.rangeStart}")
                                if (normEnd == cell && normStart != null) append(", ${strings.rangeEnd}")
                                if (inRange) append(", ${strings.selectedRange}")
                                if (isMarked) append(", ${strings.marked}")
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .orangeLiquidPress(enabled = isEnabled)
                                    .clip(dayShape)
                                    .background(bg)
                                    .then(
                                        if (isToday && !isActive) {
                                            Modifier.border(1.dp, colors.primary.copy(alpha = 0.55f), dayShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .orangeHoverFocus(
                                        cornerRadius = 12.dp,
                                        hoverColor = colors.hoverOverlay,
                                        focusRingColor = colors.focusRing,
                                        enabled = isEnabled,
                                    )
                                    .semantics {
                                        role = Role.Button
                                        selected = isActive
                                        contentDescription = dayDescription
                                        if (!isEnabled) disabled()
                                    }
                                    .clickable(
                                        enabled = isEnabled,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            haptics.perform(OrangeHapticType.Tick)
                                            onDateClick(cell)
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    BasicText(
                                        text = cell.day.toString(),
                                        style = TextStyle(
                                            color = fg,
                                            fontSize = 13.sp,
                                            fontWeight = if (isActive || isToday) FontWeight.SemiBold else FontWeight.Medium,
                                        ),
                                    )
                                    if (isMarked) {
                                        Spacer(Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isActive -> colors.onPrimary
                                                        !isEnabled -> colors.textDisabled
                                                        else -> colors.primary
                                                    },
                                                ),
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

@Composable
private fun CalendarArrowButton(
    pointingRight: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val visualPointingRight = if (isRtl) !pointingRight else pointingRight
    val path = remember { Path() }
    val btnShape = remember { G2RoundedCornerShape(12.dp) }
    Box(
        modifier = Modifier
            .size(48.dp)
            .orangeLiquidPress()
            .clip(btnShape)
            .background(colors.buttonGrayFill)
            .orangeHoverFocus(
                cornerRadius = 12.dp,
                hoverColor = colors.hoverOverlay,
                focusRingColor = colors.focusRing,
            )
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Tick)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            path.reset()
            if (visualPointingRight) {
                path.moveTo(size.width * 0.34f, size.height * 0.18f)
                path.lineTo(size.width * 0.68f, size.height * 0.50f)
                path.lineTo(size.width * 0.34f, size.height * 0.82f)
            } else {
                path.moveTo(size.width * 0.66f, size.height * 0.18f)
                path.lineTo(size.width * 0.32f, size.height * 0.50f)
                path.lineTo(size.width * 0.66f, size.height * 0.82f)
            }
            drawPath(
                path = path,
                color = colors.textPrimary,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}
