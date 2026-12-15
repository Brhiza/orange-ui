package com.origix.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.origix.core.theme.OrigixTheme
import com.origix.ui.OrigixCard
import com.origix.ui.OrigixColorPicker
import com.origix.ui.OrigixDatePicker
import com.origix.ui.OrigixDropdown
import com.origix.ui.OrigixDropdownOption
import com.origix.ui.OrigixTimePicker

@Composable
internal fun ComponentsPickersTab(
    dropdownIdx: Int,
    onDropdownChange: (Int) -> Unit,
    pickerHour: Int,
    pickerMinute: Int,
    onTimeChange: (Int, Int) -> Unit,
    dateYear: Int,
    dateMonth: Int,
    dateDay: Int,
    onDateChange: (Int, Int, Int) -> Unit,
    pickedColor: Color,
    onColorChange: (Color) -> Unit,
) {
    val colors = OrigixTheme.colors
    val dropdownOptions = remember {
        listOf(
            OrigixDropdownOption("真实质感", "强边缘折射与双光描边"),
            OrigixDropdownOption("自然质感", "平衡光学畸变与可读性"),
            OrigixDropdownOption("柔和质感", "仅保留实时高斯模糊"),
        )
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "下拉选择器",
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            OrigixDropdown(
                options = dropdownOptions,
                selectedIndex = dropdownIdx,
                onSelectedIndexChange = onDropdownChange,
            )
        }
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "滚轮日期选择器",
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            BasicText(
                text = "%04d-%02d-%02d".format(dateYear, dateMonth, dateDay),
                style = OrigixTheme.typography.button.merge(TextStyle(color = colors.primary)),
            )
        }
        Spacer(Modifier.height(10.dp))
        OrigixDatePicker(
            year = dateYear,
            month = dateMonth,
            day = dateDay,
            onDateChange = onDateChange,
        )
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "惯性滚轮选时",
                style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            BasicText(
                text = "%02d:%02d".format(pickerHour, pickerMinute),
                style = OrigixTheme.typography.button.merge(TextStyle(color = colors.primary)),
            )
        }
        Spacer(Modifier.height(10.dp))
        OrigixTimePicker(
            hour = pickerHour,
            minute = pickerMinute,
            onTimeChange = onTimeChange,
        )
    }

    OrigixCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "主题调色板",
            style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
        )
        Spacer(Modifier.height(10.dp))
        OrigixColorPicker(
            color = pickedColor,
            onColorChange = onColorChange,
        )
    }
}
