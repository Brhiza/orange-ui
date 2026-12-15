package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme

/**
 * 多标签芯片输入组件：展示已添加标签（点 `×` 删除），并支持输入新增且自动去重。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrangeTagInput(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "输入标签并添加",
    maxTags: Int = 10,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    var draft by remember { mutableStateOf("") }
    val cardShape = remember { G2RoundedCornerShape(16.dp) }
    val chipShape = remember { G2RoundedCornerShape(14.dp) }

    fun tryAddTag() {
        val clean = draft.trim()
        if (clean.isEmpty() || tags.size >= maxTags || clean in tags) {
            draft = ""
            return
        }
        haptics.perform(OrangeHapticType.Click)
        onTagsChange(tags + clean)
        draft = ""
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.cardSurface)
            .padding(14.dp),
    ) {
        if (tags.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(colors.primary.copy(alpha = 0.12f))
                            .orangeHoverFocus(
                                cornerRadius = 14.dp,
                                hoverColor = colors.textPrimary.copy(alpha = 0.05f),
                                focusRingColor = colors.primary.copy(alpha = 0.72f),
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.perform(OrangeHapticType.Tick)
                                    onTagsChange(tags.filterNot { it == tag })
                                },
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText(
                            text = tag,
                            style = TextStyle(
                                color = colors.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                        Spacer(Modifier.width(5.dp))
                        BasicText(
                            text = "×",
                            style = TextStyle(
                                color = colors.primary.copy(alpha = 0.8f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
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
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { tryAddTag() }),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            OrangeButton(
                text = "添加",
                style = OrangeButtonStyle.Primary,
                enabled = draft.trim().isNotEmpty() && tags.size < maxTags,
                cornerRadius = 14.dp,
                onClick = ::tryAddTag,
            )
        }
    }
}
