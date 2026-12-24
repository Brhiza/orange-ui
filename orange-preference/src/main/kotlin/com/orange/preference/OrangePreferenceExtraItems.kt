package com.orange.preference

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeDialog
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeStepper
import com.orange.ui.OrangeText
import com.orange.ui.OrangeTextField

/**
 * 动作设置项（适用于退出登录、清除缓存、删除账号等单行命令操作，支持 [destructive] 警示色与居中排版）。
 */
@Composable
fun OrangeActionPreference(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    centered: Boolean = false,
    enabled: Boolean = true,
    summary: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val fg = if (destructive) colors.destructive else colors.primary

    if (centered && summary.isNullOrEmpty() && leading == null) {
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val bgState = animateColorAsState(
            targetValue = if (pressed && enabled) colors.cardPressed else Color.Transparent,
            animationSpec = OrangeMotion.snappySpring(),
            label = "pref_action_bg",
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = OrangeSpacing.MinTouchTarget)
                .drawBehind { drawRect(bgState.value) }
                .alpha(if (enabled) 1f else 0.45f)
                .orangeHoverFocus(cornerRadius = 8.dp, enabled = enabled)
                .semantics { role = Role.Button }
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.perform(OrangeHapticType.Click)
                        onClick()
                    },
                )
                .padding(horizontal = OrangeSpacing.CardPaddingHorizontal, vertical = OrangeSpacing.CardPaddingVertical),
            contentAlignment = Alignment.Center,
        ) {
            OrangeText(
                text = title,
                color = fg,
                style = OrangeTheme.typography.listTitle.copy(fontWeight = FontWeight.Medium),
            )
        }
    } else {
        OrangePreferenceRow(
            title = title,
            modifier = modifier,
            summary = summary,
            enabled = enabled,
            titleColor = fg,
            onClick = onClick,
            leading = leading,
        )
    }
}

/**
 * 文本输入设置项（点击行弹出 [OrangeDialog] + [OrangeTextField] 编辑并保存，跨旋转/折叠保留弹窗与草稿）。
 */
@Composable
fun OrangeTextInputPreference(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    placeholder: String = "",
    dialogTitle: String = title,
    confirmText: String = "确定",
    dismissText: String = "取消",
    maxLength: Int? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leading: (@Composable () -> Unit)? = null,
    valueFormatter: (String) -> String = { it },
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf(value) }

    OrangeNavigationPreference(
        title = title,
        summary = summary,
        value = valueFormatter(value),
        enabled = enabled,
        onClick = {
            draft = value
            dialogOpen = true
        },
        leading = leading,
        modifier = modifier,
    )

    OrangeDialog(
        visible = dialogOpen,
        onDismissRequest = { dialogOpen = false },
        title = dialogTitle,
        confirmText = confirmText,
        onConfirm = {
            onValueChange(draft)
            dialogOpen = false
        },
        dismissText = dismissText,
        onDismiss = { dialogOpen = false },
    ) {
        OrangeTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = placeholder,
            maxLength = maxLength,
            keyboardOptions = keyboardOptions,
        )
    }
}

/**
 * 内联步进器设置项（封装 [OrangeStepper]）。
 */
@Composable
fun OrangeStepperPreference(
    title: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    range: IntRange = 0..100,
    step: Int = 1,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    formatter: (Int) -> String = Int::toString,
) {
    OrangePreferenceRow(
        title = title,
        modifier = modifier,
        summary = summary,
        enabled = enabled,
        dimTrailingWhenDisabled = false,
        leading = leading,
        trailing = {
            OrangeStepper(
                value = value,
                onValueChange = onValueChange,
                range = range,
                step = step,
                enabled = enabled,
                formatter = formatter,
            )
        },
    )
}

/**
 * 弹窗单选设置项（适合选项超过 5 项、不适合下拉小菜单的场景，跨旋转/折叠保留打开状态）。
 */
@Composable
fun OrangeSingleChoiceDialogPreference(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dialogTitle: String = title,
    dismissText: String = "取消",
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }
    val hasOptions = options.isNotEmpty()
    val clamped = if (hasOptions) selectedIndex.coerceIn(0, options.lastIndex) else -1
    val valueText = resolvePreferenceOptionLabel(options, selectedIndex)

    OrangeNavigationPreference(
        title = title,
        summary = summary,
        value = valueText,
        enabled = enabled && hasOptions,
        onClick = { dialogOpen = true },
        leading = leading,
        modifier = modifier,
    )

    OrangeDialog(
        visible = dialogOpen,
        onDismissRequest = { dialogOpen = false },
        title = dialogTitle,
        dismissText = dismissText,
        onDismiss = { dialogOpen = false },
        scrollable = true,
    ) {
        Column(modifier = Modifier.fillMaxWidth().selectableGroup()) {
            options.forEachIndexed { index, label ->
                key(index) {
                    OrangeRadioPreference(
                        title = label,
                        selected = index == clamped,
                        onClick = {
                            onSelectedIndexChange(index)
                            dialogOpen = false
                        },
                    )
                    if (index < options.lastIndex) {
                        OrangeDivider()
                    }
                }
            }
        }
    }
}

/** 格式化单选索引对应的展示标签，供视图层与单测复用。 */
internal fun resolvePreferenceOptionLabel(options: List<String>, selectedIndex: Int): String =
    if (options.isEmpty()) "" else options[selectedIndex.coerceIn(0, options.lastIndex)]

/** 钳制下拉或单选设置项索引，空列表返回 `-1`。 */
internal fun clampPreferenceOptionIndex(optionCount: Int, selectedIndex: Int): Int =
    if (optionCount <= 0) -1 else selectedIndex.coerceIn(0, optionCount - 1)
