package com.orange.catalog.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.orange.core.motion.orangeOverScroll
import com.orange.core.motion.rememberOrangeTopAppBarScrollBehavior
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.LocalOrangeGlassQuality
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeGlassSpecs
import com.orange.glass.OrangeGlassSourceBox
import com.orange.glass.rememberOrangeGlassBackdrop
import com.orange.ui.OrangeGlassCard
import com.orange.ui.OrangeSegmentedTabRow
import com.orange.ui.OrangeSlider
import com.orange.ui.OrangeSwitch
import com.orange.ui.OrangeTopAppBar
import kotlin.math.roundToInt

@Composable
fun GlassLabScreen(
    contentPadding: PaddingValues,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    texturedTier: OrangeTexturedTier,
    onTexturedTierChange: (OrangeTexturedTier) -> Unit,
    touchLightEnabled: Boolean,
    onTouchLightChange: (Boolean) -> Unit,
) {
    val colors = OrangeTheme.colors
    val layoutDir = LocalLayoutDirection.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val scrollBehavior = rememberOrangeTopAppBarScrollBehavior(collapseDistance = 1.dp)
    val localBackdrop = rememberOrangeGlassBackdrop()
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var cornerDp by remember { mutableFloatStateOf(20f) }
    val tiers = OrangeTexturedTier.entries
    val glassQuality = LocalOrangeGlassQuality.current

    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
        OrangeGlassSourceBox(
            state = localBackdrop,
            modifier = Modifier.fillMaxSize(),
        ) {
            VividWallpaperCanvas(isDark = darkTheme)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .orangeOverScroll()
                .verticalScroll(scrollState)
                .padding(start = startPad + OrangeSpacing.CardHorizontalMargin, end = endPad + OrangeSpacing.CardHorizontalMargin)
                .padding(top = topBarHeightDp + 8.dp, bottom = bottomPad + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrangeGlassCard(
                level = OrangeGlassLevel.L1,
                cornerRadius = cornerDp.dp,
                backdropState = localBackdrop,
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicText(
                    text = "界面质感档位（${glassQuality.displayName} · ${glassQuality.captureScale}x）",
                    style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(10.dp))
                OrangeSegmentedTabRow(
                    tabs = tiers.map { it.displayName },
                    selectedIndex = tiers.indexOf(texturedTier),
                    onTabSelected = { onTexturedTierChange(tiers[it]) },
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onDarkThemeChange(!darkTheme) },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "深色模式",
                        style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                        modifier = Modifier.weight(1f),
                    )
                    OrangeSwitch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTouchLightChange(!touchLightEnabled) },
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "点触光感",
                        style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                        modifier = Modifier.weight(1f),
                    )
                    OrangeSwitch(checked = touchLightEnabled, onCheckedChange = onTouchLightChange)
                }
                Spacer(Modifier.height(10.dp))
                BasicText(
                    text = "G2 圆角：${cornerDp.roundToInt()} dp",
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
                OrangeSlider(
                    value = cornerDp,
                    onValueChange = { cornerDp = it },
                    valueRange = 8f..32f,
                )
            }

            val levels = listOf(
                OrangeGlassLevel.L0 to "L0 · 极薄高透",
                OrangeGlassLevel.L1 to "L1 · 工具栏 / 胶囊",
                OrangeGlassLevel.L2 to "L2 · 浮动面板",
                OrangeGlassLevel.L3 to "L3 · 遮罩覆盖层",
                OrangeGlassLevel.L4 to "L4 · 弹窗 / 菜单",
                OrangeGlassLevel.L5 to "L5 · 紧凑浮层",
            )
            levels.forEach { (level, title) ->
                val spec = OrangeGlassSpecs.resolve(level, texturedTier, darkTheme)
                OrangeGlassCard(
                    level = level,
                    cornerRadius = cornerDp.dp,
                    backdropState = localBackdrop,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BasicText(
                        text = title,
                        style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        text = "模糊 ${spec.blurRadiusDp.roundToInt()}dp · 折射 ${spec.refractionIntensity.roundToInt()} · 范围 ${spec.refractionRangeDp.roundToInt()}dp · 描边 ${(spec.innerLightIntensity * 100).roundToInt()}%",
                        style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                }
            }
        }

        OrangeTopAppBar(
            title = "液态玻璃",
            largeTitle = false,
            scrollBehavior = scrollBehavior,
            glassOnScroll = true,
            backdropState = localBackdrop,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { topBarHeightPx = it.height },
        )
    }
}

@Composable
private fun VividWallpaperCanvas(isDark: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF0A1428), Color(0xFF1F1238), Color(0xFF0A2424))
                } else {
                    listOf(Color(0xFFD6E8FF), Color(0xFFF3DFFF), Color(0xFFD8F6EE))
                },
            ),
        )
        val stripeColors = listOf(
            Color(0xFF0F77FF),
            Color(0xFFFF5B5B),
            Color(0xFF1EC88B),
            Color(0xFFFFB020),
            Color(0xFF8A5CFF),
        )
        val step = size.height / 7f
        stripeColors.forEachIndexed { idx, c ->
            val y = step * (idx + 1.15f)
            drawLine(
                color = c.copy(alpha = if (isDark) 0.62f else 0.56f),
                start = Offset(-60f, y),
                end = Offset(size.width + 60f, y + 180f),
                strokeWidth = 34.dp.toPx(),
            )
        }
        drawCircle(
            color = Color(0xFFFF4D8D).copy(alpha = 0.55f),
            radius = size.minDimension * 0.24f,
            center = Offset(size.width * 0.78f, size.height * 0.28f),
        )
        drawCircle(
            color = Color(0xFF00B4D8).copy(alpha = 0.55f),
            radius = size.minDimension * 0.28f,
            center = Offset(size.width * 0.24f, size.height * 0.68f),
        )
    }
}
