package com.orange.catalog.ui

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
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeCard
import com.orange.ui.OrangeColorPicker
import com.orange.ui.OrangeDatePicker
import com.orange.ui.OrangeDropdown
import com.orange.ui.OrangeDropdownOption
import com.orange.ui.OrangeTimePicker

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
    onOpenDateDialog: () -> Unit = {},
    onOpenTimeDialog: () -> Unit = {},
) {
    val colors = OrangeTheme.colors
    val dropdownOptions = remember {
        listOf(
            OrangeDropdownOption("真实质感", "强边缘折射与双光描边"),
            OrangeDropdownOption("自然质感", "平衡光学畸变与可读性"),
            OrangeDropdownOption("柔和质感", "仅保留实时高斯模糊"),
        )
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "下拉选择器",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            OrangeDropdown(
                options = dropdownOptions,
                selectedIndex = dropdownIdx,
                onSelectedIndexChange = onDropdownChange,
            )
        }
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "滚轮日期选择器",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            BasicText(
                text = "%04d-%02d-%02d".format(dateYear, dateMonth, dateDay),
                style = OrangeTheme.typography.button.merge(TextStyle(color = colors.primary)),
            )
        }
        Spacer(Modifier.height(10.dp))
        OrangeDatePicker(
            year = dateYear,
            month = dateMonth,
            day = dateDay,
            onDateChange = onDateChange,
        )
        Spacer(Modifier.height(10.dp))
        OrangeButton(
            text = "弹窗选择日期",
            style = OrangeButtonStyle.Secondary,
            onClick = onOpenDateDialog,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = "惯性滚轮选时",
                style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
            )
            BasicText(
                text = "%02d:%02d".format(pickerHour, pickerMinute),
                style = OrangeTheme.typography.button.merge(TextStyle(color = colors.primary)),
            )
        }
        Spacer(Modifier.height(10.dp))
        OrangeTimePicker(
            hour = pickerHour,
            minute = pickerMinute,
            onTimeChange = onTimeChange,
        )
        Spacer(Modifier.height(10.dp))
        OrangeButton(
            text = "弹窗选择时间",
            style = OrangeButtonStyle.Secondary,
            onClick = onOpenTimeDialog,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    OrangeCard(modifier = Modifier.fillMaxWidth()) {
        BasicText(
            text = "主题调色板",
            style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
        )
        Spacer(Modifier.height(10.dp))
        OrangeColorPicker(
            color = pickedColor,
            onColorChange = onColorChange,
        )
    }
}
