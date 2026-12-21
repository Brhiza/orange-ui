package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeVerticalDivider

/**
 * 专业创作横屏分栏骨架（修图/剪辑/批处理）：
 * - 左侧主画布 `weight(1f)` 吃满剩余视口空间；
 * - 右侧属性面板先在固定宽度外侧应用 `safeDrawing(Top + End + Bottom)` 安全区，避免挖孔或导航条挤压控件内部宽度；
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
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBackground),
    ) {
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
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(sides))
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
                    .width(sidePanelWidth)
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
                                WindowInsets.safeDrawing.only(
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
