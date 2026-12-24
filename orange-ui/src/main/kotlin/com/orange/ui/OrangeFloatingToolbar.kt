package com.orange.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeLiquidSpec
import com.orange.core.motion.orangeEdgeFade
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

private val FloatingToolbarItemRadius = 20.dp

@Immutable
data class OrangeToolbarAction(
    val label: String,
    val icon: @Composable () -> Unit,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

/**
 * OriginOS 7 上下文悬浮工具栏（对标系统 `VLinearMenu`），锁定最小高度 `54.dp`、胶囊液态玻璃基底，窄屏支持横向滚动。
 */
@Composable
fun OrangeFloatingToolbar(
    actions: List<OrangeToolbarAction>,
    modifier: Modifier = Modifier,
    useGlass: Boolean = true,
    backdropState: OrangeGlassBackdropState? = null,
    enabled: Boolean = true,
) {
    if (actions.isEmpty()) return
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val barShape = remember { G2RoundedCornerShape(OrangeSpacing.FloatingBarRadius) }
    val itemShape = remember { G2RoundedCornerShape(FloatingToolbarItemRadius) }
    val scrollState = rememberScrollState()

    val bgMod = if (useGlass) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L2,
            shape = barShape,
            cornerRadius = OrangeSpacing.FloatingBarRadius,
            backdropState = backdropState,
        )
    } else {
        Modifier
            .clip(barShape)
            .background(colors.floatingSurface)
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = OrangeSpacing.FloatingBarHeight)
            .then(bgMod)
            .orangeEdgeFade(
                fadeStart = scrollState.canScrollBackward,
                fadeEnd = scrollState.canScrollForward,
                fadeWidth = 20.dp,
            )
            .horizontalScroll(scrollState)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { action ->
            val itemEnabled = enabled && action.enabled
            val itemContentColor = if (itemEnabled) colors.textPrimary else colors.textDisabled
            Column(
                modifier = Modifier
                    .defaultMinSize(minWidth = 56.dp, minHeight = OrangeSpacing.MinTouchTarget)
                    .orangeLiquidPress(spec = OrangeLiquidSpec.Toolbar, enabled = itemEnabled)
                    .clip(itemShape)
                    .orangeHoverFocus(
                        cornerRadius = FloatingToolbarItemRadius,
                        hoverColor = colors.hoverOverlay,
                        focusRingColor = colors.focusRing,
                        enabled = itemEnabled,
                    )
                    .orangeTouchLight(
                        scene = OrangeTouchLightScene.BOTTOM_NAV,
                        shape = itemShape,
                        enabled = if (itemEnabled) null else false,
                    )
                    .clickable(
                        enabled = itemEnabled,
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            action.onClick()
                        },
                    )
                    .graphicsLayer { alpha = if (itemEnabled) 1f else 0.5f }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CompositionLocalProvider(LocalOrangeContentColor provides itemContentColor) {
                    action.icon()
                }
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = action.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(fontSize = 10.sp, color = itemContentColor),
                    ),
                )
            }
        }
    }
}
