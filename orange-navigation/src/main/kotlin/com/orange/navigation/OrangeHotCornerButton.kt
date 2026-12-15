package com.orange.navigation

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
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

/**
 * 右下角绝对拇指热区悬浮动作胶囊（对标 iPhone Duo / iOS 27 右下角独立 Liquid Glass 动作钮）。
 */
@Composable
fun OrangeHotCornerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    emphasized: Boolean = false,
    backdropState: OrangeGlassBackdropState? = null,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }

    val bgMod = if (emphasized) {
        Modifier
            .clip(shape)
            .background(colors.primary)
    } else {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L1,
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
            .orangeLiquidPress(enabled = true, spec = OrangeLiquidSpec.Fab)
            .orangeTouchLight(scene = OrangeTouchLightScene.BOTTOM_NAV, shape = shape)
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
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
        content = { content() },
    )
}
