package com.origix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

@Immutable
data class OrigixToolbarAction(
    val label: String,
    val icon: @Composable () -> Unit,
    val onClick: () -> Unit,
)

/**
 * OriginOS 7 上下文悬浮工具栏（对标系统 `VLinearMenu`），锁定高度 `54.dp`、胶囊液态玻璃基底。
 */
@Composable
fun OrigixFloatingToolbar(
    actions: List<OrigixToolbarAction>,
    modifier: Modifier = Modifier,
    useGlass: Boolean = true,
) {
    if (actions.isEmpty()) return
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val barShape = remember { G2RoundedCornerShape(27.dp) }
    val itemShape = remember { G2RoundedCornerShape(20.dp) }

    val bgMod = if (useGlass) {
        Modifier.origixGlass(
            level = OrigixGlassLevel.L2,
            shape = barShape,
            cornerRadius = 27.dp,
        )
    } else {
        Modifier
            .clip(barShape)
            .background(colors.floatingSurface)
    }

    Row(
        modifier = modifier
            .height(54.dp)
            .then(bgMod)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { action ->
            Column(
                modifier = Modifier
                    .defaultMinSize(minWidth = 56.dp)
                    .clip(itemShape)
                    .origixLiquidPress(spec = OrigixLiquidSpec.Toolbar)
                    .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = itemShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrigixHapticType.Click)
                            action.onClick()
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                action.icon()
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = action.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrigixTheme.typography.caption.merge(
                        TextStyle(fontSize = 10.sp, color = colors.textPrimary),
                    ),
                )
            }
        }
    }
}
