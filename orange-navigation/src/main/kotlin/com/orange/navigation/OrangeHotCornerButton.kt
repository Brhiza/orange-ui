package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeHoverFocus
import com.orange.core.motion.orangeLiquidPress
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeSpacing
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
    size: Dp = OrangeSpacing.FloatingBarHeight,
    emphasized: Boolean = false,
    enabled: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val shape = remember(size) { G2RoundedCornerShape(size / 2f) }

    val bgMod = if (emphasized) {
        Modifier.background(colors.primary)
    } else {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L1,
            shape = shape,
            cornerRadius = size / 2f,
            backdropState = backdropState,
            interactiveSpecular = true,
        )
    }
    val fgColor = if (emphasized) colors.onPrimary else colors.textPrimary

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .size(size)
            .orangeLiquidPress(enabled = enabled, spec = OrangeLiquidSpec.Fab)
            .clip(shape)
            .then(bgMod)
            .orangeTouchLight(scene = OrangeTouchLightScene.BOTTOM_NAV, shape = shape, enabled = if (enabled) null else false)
            .orangeHoverFocus(cornerRadius = size / 2f, enabled = enabled)
            .semantics {
                role = Role.Button
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.perform(OrangeHapticType.Click)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalOrangeContentColor provides fgColor, content = content)
    }
}
