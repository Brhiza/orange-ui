package com.orange.preference

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeAdaptiveSheet
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeDialog
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeStepper
import com.orange.ui.OrangeText
import com.orange.ui.OrangeTextField

private val IdentityPreferenceTextFormatter: (String) -> String = { it }
private val ChoiceListMaxHeight = 360.dp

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
    confirmText: String = OrangeTheme.strings.confirm,
    dismissText: String = OrangeTheme.strings.cancel,
    maxLength: Int? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leading: (@Composable () -> Unit)? = null,
    valueFormatter: (String) -> String = IdentityPreferenceTextFormatter,
    singleLine: Boolean = true,
    isPassword: Boolean = false,
    confirmEnabled: (String) -> Boolean = { true },
    imeAction: ImeAction = ImeAction.Done,
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf(value) }
    val canConfirm = canSubmitPreferenceTextInput(draft = draft, confirmEnabled = confirmEnabled)
    val displayValue = if (valueFormatter === IdentityPreferenceTextFormatter) {
        formatPreferenceTextInputDisplayValue(
            value = value,
            isPassword = isPassword,
            useDefaultMask = true,
        )
    } else {
        valueFormatter(value)
    }
    val effectiveKeyboardOptions = remember(keyboardOptions, imeAction, singleLine) {
        resolvePreferenceTextInputKeyboardOptions(
            base = keyboardOptions,
            imeAction = imeAction,
            singleLine = singleLine,
        )
    }
    val submit: () -> Unit = {
        if (canConfirm) {
            onValueChange(draft)
            dialogOpen = false
        }
    }

    OrangeNavigationPreference(
        title = title,
        summary = summary,
        value = displayValue,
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
        confirmEnabled = canConfirm,
        onConfirm = submit,
        dismissText = dismissText,
        onDismiss = { dialogOpen = false },
        scrollable = shouldScrollPreferenceTextInputDialog(singleLine),
    ) {
        OrangeTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = placeholder,
            singleLine = singleLine,
            isPassword = isPassword,
            maxLength = maxLength,
            keyboardOptions = effectiveKeyboardOptions,
            keyboardActions = KeyboardActions(
                onDone = { submit() },
                onSend = { submit() },
                onGo = { submit() },
                onSearch = { submit() },
            ),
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
 * 弹窗单选设置项（采用限高 `LazyColumn` 回收长列表，支持 [useAdaptiveSheet] 在手机底弹、大屏侧滑）。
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
    dismissText: String = OrangeTheme.strings.cancel,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    useAdaptiveSheet: Boolean = false,
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }
    val hasOptions = options.isNotEmpty()
    val clamped = clampPreferenceOptionIndex(options.size, selectedIndex)
    val valueText = resolvePreferenceOptionLabel(options, selectedIndex)
    val maxListHeight = resolvePreferenceChoiceListMaxHeight(OrangeTheme.windowInfo.heightDp)

    OrangeNavigationPreference(
        title = title,
        summary = summary,
        value = valueText,
        enabled = enabled && hasOptions,
        onClick = { dialogOpen = true },
        leading = leading,
        modifier = modifier,
    )

    val onSelect: (Int) -> Unit = { index ->
        onSelectedIndexChange(index)
        dialogOpen = false
    }

    if (useAdaptiveSheet) {
        OrangeAdaptiveSheet(
            visible = dialogOpen,
            onDismissRequest = { dialogOpen = false },
            title = dialogTitle,
        ) {
            OrangeSingleChoiceLazyList(
                options = options,
                selectedIndex = clamped,
                onSelect = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            )
            if (dismissText.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                OrangeButton(
                    text = dismissText,
                    onClick = { dialogOpen = false },
                    style = OrangeButtonStyle.Secondary,
                    minHeight = OrangeSpacing.DialogButtonMinHeight,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        OrangeDialog(
            visible = dialogOpen,
            onDismissRequest = { dialogOpen = false },
            title = dialogTitle,
            dismissText = dismissText,
            onDismiss = { dialogOpen = false },
            scrollable = false,
        ) {
            OrangeSingleChoiceLazyList(
                options = options,
                selectedIndex = clamped,
                onSelect = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxListHeight),
            )
        }
    }
}

@Composable
private fun OrangeSingleChoiceLazyList(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0),
    )
    LazyColumn(
        state = listState,
        modifier = modifier.selectableGroup(),
    ) {
        itemsIndexed(
            items = options,
            key = { index, _ -> index },
        ) { index, label ->
            Column(modifier = Modifier.fillMaxWidth()) {
                OrangeRadioPreference(
                    title = label,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                )
                if (index < options.lastIndex) {
                    OrangeDivider()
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

/** 多行文本输入弹窗开启内置滚动，避免输入法弹出时内容裁切。 */
internal fun shouldScrollPreferenceTextInputDialog(singleLine: Boolean): Boolean = !singleLine

/** 校验文本输入弹窗当前草稿是否允许确认提交。 */
internal fun canSubmitPreferenceTextInput(
    draft: String,
    confirmEnabled: (String) -> Boolean,
): Boolean = confirmEnabled(draft)

/** 解析文本输入弹窗的键盘动作配置，保留调用方显式指定值并兼容多行回车。 */
internal fun resolvePreferenceTextInputKeyboardOptions(
    base: KeyboardOptions,
    imeAction: ImeAction,
    singleLine: Boolean,
): KeyboardOptions = when {
    base.imeAction != ImeAction.Unspecified -> base
    !singleLine && imeAction == ImeAction.Done -> base.copy(imeAction = ImeAction.Default)
    else -> base.copy(imeAction = imeAction)
}

/** 默认展示格式化器在密码模式下自动掩码，避免明文密码直接出现在设置行右侧。 */
internal fun formatPreferenceTextInputDisplayValue(
    value: String,
    isPassword: Boolean,
    useDefaultMask: Boolean,
): String = if (isPassword && useDefaultMask && value.isNotEmpty()) {
    "•".repeat(value.codePointCount(0, value.length).coerceAtMost(12))
} else {
    value
}

/** 计算单选弹窗内 `LazyColumn` 最大高度（常规屏封顶 `360.dp`，矮屏横屏自适应收缩）。 */
internal fun resolvePreferenceChoiceListMaxHeight(windowHeightDp: Dp): Dp =
    (windowHeightDp - 180.dp).coerceIn(120.dp, ChoiceListMaxHeight)
