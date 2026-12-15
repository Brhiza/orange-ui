package com.origix.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.motion.OrigixLiquidSpec
import com.origix.core.motion.origixLiquidPress
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixTouchLightScene
import com.origix.glass.origixGlass
import com.origix.glass.origixTouchLight

/**
 * 右下角绝对拇指热区悬浮动作胶囊（对标 iPhone Duo / iOS 27 右下角独立 Liquid Glass 动作钮）。
 */
@Composable
fun OrigixHotCornerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    emphasized: Boolean = false,
    backdropState: OrigixGlassBackdropState? = null,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }

    val bgMod = if (emphasized) {
        Modifier
            .clip(shape)
            .background(colors.primary)
    } else {
        Modifier.origixGlass(
            level = OrigixGlassLevel.L1,
            shape = shape,
            cornerRadius = size / 2f,
            backdropState = backdropState,
            interactiveSpecular = true,
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(bgMod)
            .origixLiquidPress(enabled = true, spec = OrigixLiquidSpec.Fab)
            .origixTouchLight(scene = OrigixTouchLightScene.BOTTOM_NAV, shape = shape)
            .semantics {
                role = Role.Button
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrigixHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
        content = { content() },
    )
}
