package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeVerticalDivider

internal fun resolveSidePanelWidth(
    sidePanelWidth: Dp,
    availableWidth: Dp,
    hasRail: Boolean,
    minCanvasWidth: Dp = 120.dp,
    reservedRailWidth: Dp = 64.dp,
): Dp {
    val safeSide = sidePanelWidth.coerceAtLeast(0.dp)
    if (availableWidth <= 0.dp) return safeSide
    val railReserve = if (hasRail) reservedRailWidth else 0.dp
    val maxForPanel = (availableWidth - minCanvasWidth - railReserve).coerceAtLeast(0.dp)
    val softCap = (availableWidth * 0.55f).coerceAtLeast(0.dp)
    return if (safeSide + railReserve + minCanvasWidth <= availableWidth) {
        safeSide
    } else {
        safeSide.coerceAtMost(minOf(maxForPanel, softCap)).coerceAtMost(availableWidth)
    }
}

/**
 * 专业创作横屏分栏骨架（修图/剪辑/批处理）：
 * - 左侧主画布 `weight(1f)` 吃满剩余视口空间，窄屏自动限制侧面板宽度防画布归零；
 * - 右侧属性面板先在固定宽度外侧应用系统栏 + 挖孔安全区（不含键盘 `ime`，防止横屏弹出输入法时压扁面板/工具轨）；
 * - 可选最右侧竖向工具轨 [railContent]。
 */
@Composable
fun OrangeCanvasSideSplitLayout(
    sidePanelWidth: Dp,
    canvasContent: @Composable BoxScope.() -> Unit,
    panelContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    canvasBackground: Color = OrangeTheme.colors.pageBackground,
    panelBackground: Color = OrangeTheme.colors.sheetSurface,
    showDivider: Boolean = true,
    applySafeDrawingToPanel: Boolean = true,
    railContent: (@Composable () -> Unit)? = null,
) {
    val chromeInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBackground),
    ) {
        val effectivePanelWidth = if (constraints.hasBoundedWidth) {
            resolveSidePanelWidth(
                sidePanelWidth = sidePanelWidth,
                availableWidth = maxWidth,
                hasRail = railContent != null,
            )
        } else {
            sidePanelWidth
        }

        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                content = canvasContent,
            )
            if (showDivider) {
                OrangeVerticalDivider()
            }
            val insetMod = if (applySafeDrawingToPanel) {
                val sides = if (railContent != null) {
                    WindowInsetsSides.Top + WindowInsetsSides.Bottom
                } else {
                    WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom
                }
                Modifier.windowInsetsPadding(chromeInsets.only(sides))
            } else {
                Modifier
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(panelBackground)
                    .then(insetMod),
            ) {
                Column(
                    modifier = Modifier
                        .width(effectivePanelWidth)
                        .fillMaxHeight(),
                    content = panelContent,
                )
            }
            if (railContent != null) {
                if (showDivider) {
                    OrangeVerticalDivider()
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(panelBackground)
                        .then(
                            if (applySafeDrawingToPanel) {
                                Modifier.windowInsetsPadding(
                                    chromeInsets.only(
                                        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
                                    ),
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    railContent()
                }
            }
        }
    }
}
