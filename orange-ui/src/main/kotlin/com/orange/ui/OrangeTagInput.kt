package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme

/**
 * 多标签芯片输入组件：展示已添加标签（点击芯片或 `×` 移除），并支持输入新增且自动去重。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrangeTagInput(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = OrangeTheme.strings.addTagPlaceholder,
    maxTags: Int = 10,
    enabled: Boolean = true,
    onRejected: ((String) -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val haptics = rememberOrangeHaptics()
    var draft by remember { mutableStateOf("") }
    val cardShape = remember { G2RoundedCornerShape(16.dp) }
    val chipShape = remember { G2RoundedCornerShape(14.dp) }

    fun tryAddTag() {
        if (!enabled) return
        val clean = draft.trim()
        if (clean.isEmpty()) {
            draft = ""
            return
        }
        if (tags.size >= maxTags || clean in tags) {
            onRejected?.invoke(clean)
            return
        }
        haptics.perform(OrangeHapticType.Click)
        onTagsChange(tags + clean)
        draft = ""
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.48f)
            .clip(cardShape)
            .background(colors.cardSurface)
            .padding(14.dp),
    ) {
        if (tags.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .orangeMinTouchTarget()
                            .orangeHoverFocus(cornerRadius = 14.dp, enabled = enabled)
                            .semantics {
                                role = Role.Button
                                contentDescription = "${strings.deleteTag} $tag"
                            }
                            .clickable(
                                enabled = enabled,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.perform(OrangeHapticType.Tick)
                                    onTagsChange(tags.filterNot { it == tag })
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(colors.primary.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OrangeText(
                                text = tag,
                                color = colors.primary,
                                style = OrangeTheme.typography.label,
                            )
                            Spacer(Modifier.width(5.dp))
                            OrangeText(
                                text = "×",
                                color = colors.primary.copy(alpha = 0.8f),
                                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrangeTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = placeholder,
                singleLine = true,
                enabled = enabled,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { tryAddTag() }),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            val canAdd = enabled && draft.trim().isNotEmpty() && tags.size < maxTags
            OrangeButton(
                text = strings.add,
                style = if (canAdd) OrangeButtonStyle.Primary else OrangeButtonStyle.Secondary,
                enabled = canAdd,
                cornerRadius = 14.dp,
                minHeight = OrangeSpacing.MinTouchTarget,
                onClick = ::tryAddTag,
            )
        }
    }
}
