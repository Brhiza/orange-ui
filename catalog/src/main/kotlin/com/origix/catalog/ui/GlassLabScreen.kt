package com.origix.catalog.ui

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
import com.origix.core.motion.origixOverScroll
import com.origix.core.motion.rememberOrigixTopAppBarScrollBehavior
import com.origix.core.theme.OrigixSpacing
import com.origix.core.theme.OrigixTexturedTier
import com.origix.core.theme.OrigixTheme
import com.origix.glass.LocalOrigixGlassQuality
import com.origix.glass.OrigixGlassLevel
import com.origix.glass.OrigixGlassSpecs
import com.origix.glass.OrigixGlassSourceBox
import com.origix.glass.rememberOrigixGlassBackdrop
import com.origix.ui.OrigixGlassCard
import com.origix.ui.OrigixSegmentedTabRow
import com.origix.ui.OrigixSlider
import com.origix.ui.OrigixSwitch
import com.origix.ui.OrigixTopAppBar
import kotlin.math.roundToInt

@Composable
fun GlassLabScreen(
    contentPadding: PaddingValues,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    texturedTier: OrigixTexturedTier,
    onTexturedTierChange: (OrigixTexturedTier) -> Unit,
    touchLightEnabled: Boolean,
    onTouchLightChange: (Boolean) -> Unit,
) {
    val colors = OrigixTheme.colors
    val layoutDir = LocalLayoutDirection.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val scrollBehavior = rememberOrigixTopAppBarScrollBehavior(collapseDistance = 1.dp)
    val localBackdrop = rememberOrigixGlassBackdrop()
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var cornerDp by remember { mutableFloatStateOf(20f) }
    val tiers = OrigixTexturedTier.entries
    val glassQuality = LocalOrigixGlassQuality.current

    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
        OrigixGlassSourceBox(
            state = localBackdrop,
            modifier = Modifier.fillMaxSize(),
        ) {
            VividWallpaperCanvas(isDark = darkTheme)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .origixOverScroll()
                .verticalScroll(scrollState)
                .padding(start = startPad + OrigixSpacing.CardHorizontalMargin, end = endPad + OrigixSpacing.CardHorizontalMargin)
                .padding(top = topBarHeightDp + 8.dp, bottom = bottomPad + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OrigixGlassCard(
                level = OrigixGlassLevel.L1,
                cornerRadius = cornerDp.dp,
                backdropState = localBackdrop,
                modifier = Modifier.fillMaxWidth(),
            ) {
                BasicText(
                    text = "界面质感档位（${glassQuality.displayName} · ${glassQuality.captureScale}x）",
                    style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                )
                Spacer(Modifier.height(10.dp))
                OrigixSegmentedTabRow(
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
                        style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                        modifier = Modifier.weight(1f),
                    )
                    OrigixSwitch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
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
                        style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                        modifier = Modifier.weight(1f),
                    )
                    OrigixSwitch(checked = touchLightEnabled, onCheckedChange = onTouchLightChange)
                }
                Spacer(Modifier.height(10.dp))
                BasicText(
                    text = "G2 圆角：${cornerDp.roundToInt()} dp",
                    style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                )
                OrigixSlider(
                    value = cornerDp,
                    onValueChange = { cornerDp = it },
                    valueRange = 8f..32f,
                )
            }

            val levels = listOf(
                OrigixGlassLevel.L0 to "L0 · 极薄高透",
                OrigixGlassLevel.L1 to "L1 · 工具栏 / 胶囊",
                OrigixGlassLevel.L2 to "L2 · 浮动面板",
                OrigixGlassLevel.L3 to "L3 · 遮罩覆盖层",
                OrigixGlassLevel.L4 to "L4 · 弹窗 / 菜单",
                OrigixGlassLevel.L5 to "L5 · 紧凑浮层",
            )
            levels.forEach { (level, title) ->
                val spec = OrigixGlassSpecs.resolve(level, texturedTier, darkTheme)
                OrigixGlassCard(
                    level = level,
                    cornerRadius = cornerDp.dp,
                    backdropState = localBackdrop,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BasicText(
                        text = title,
                        style = OrigixTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        text = "模糊 ${spec.blurRadiusDp.roundToInt()}dp · 折射 ${spec.refractionIntensity.roundToInt()} · 范围 ${spec.refractionRangeDp.roundToInt()}dp · 描边 ${(spec.innerLightIntensity * 100).roundToInt()}%",
                        style = OrigixTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    )
                }
            }
        }

        OrigixTopAppBar(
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
