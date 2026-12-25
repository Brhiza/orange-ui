package com.orange.catalog.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.orange.core.adaptive.OrangeContentWidthPolicy
import com.orange.core.motion.orangeOverScroll
import com.orange.core.motion.rememberOrangeTopAppBarScrollBehavior
import com.orange.core.theme.OrangeTexturedTier
import com.orange.core.theme.OrangeTheme
import com.orange.glass.LocalOrangeGlassBackdrop
import com.orange.glass.LocalOrangeGlassQuality
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeGlassQuality
import com.orange.glass.OrangeGlassSpecs
import com.orange.glass.OrangeGlassSourceBox
import com.orange.glass.rememberOrangeGlassBackdrop
import com.orange.navigation.OrangeAdaptiveColumns
import com.orange.navigation.OrangeCenteredContent
import com.orange.navigation.OrangeSupportingPaneLayout
import com.orange.navigation.OrangeTabletopLayout
import com.orange.ui.OrangeButton
import com.orange.ui.OrangeButtonStyle
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeGlassCard
import com.orange.ui.OrangeListItem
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
    val windowInfo = OrangeTheme.windowInfo
    val layoutDir = LocalLayoutDirection.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val scrollBehavior = rememberOrangeTopAppBarScrollBehavior(collapseDistance = 1.dp)
    val localBackdrop = rememberOrangeGlassBackdrop()
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var cornerDp by rememberSaveable { mutableFloatStateOf(20f) }
    var showInspector by rememberSaveable { mutableStateOf(false) }
    var selectedLevelIndex by rememberSaveable { mutableIntStateOf(1) }
    val tiers = OrangeTexturedTier.entries
    val glassQuality = LocalOrangeGlassQuality.current
    val levels = remember {
        listOf(
            OrangeGlassLevel.L0 to "L0 · 极薄高透",
            OrangeGlassLevel.L1 to "L1 · 工具栏 / 胶囊",
            OrangeGlassLevel.L2 to "L2 · 浮动面板",
            OrangeGlassLevel.L3 to "L3 · 遮罩覆盖层",
            OrangeGlassLevel.L4 to "L4 · 弹窗 / 菜单",
            OrangeGlassLevel.L5 to "L5 · 紧凑浮层",
        )
    }

    val startPad = contentPadding.calculateStartPadding(layoutDir)
    val endPad = contentPadding.calculateEndPadding(layoutDir)
    val bottomPad = contentPadding.calculateBottomPadding()
    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val safeLevelIndex = selectedLevelIndex.coerceIn(0, levels.lastIndex)
    val (selectedLevel, selectedLevelTitle) = levels[safeLevelIndex]
    val selectedSpec = OrangeGlassSpecs.resolve(selectedLevel, texturedTier, darkTheme)

    Box(modifier = Modifier.fillMaxSize()) {
        OrangeGlassSourceBox(
            state = localBackdrop,
            modifier = Modifier.fillMaxSize(),
        ) {
            OriginBackdropCanvas(isDark = darkTheme, accentColor = colors.primary)
        }

        CompositionLocalProvider(LocalOrangeGlassBackdrop provides localBackdrop) {
            OrangeSupportingPaneLayout(
                showSupportingPane = showInspector,
                onDismissSupportingPane = { showInspector = false },
                supportingTitle = "光学参数",
                supportingWidth = 320.dp,
                minMainWidth = 420.dp,
                useGlass = true,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = startPad, end = endPad),
            mainContent = {
                OrangeTabletopLayout(
                    topContent = {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .orangeOverScroll()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = windowInfo.adaptiveSpec.horizontalMargin)
                                    .padding(top = topBarHeightDp + 8.dp, bottom = 16.dp),
                            ) {
                                OrangeCenteredContent(policy = OrangeContentWidthPolicy.Content) {
                                    GlassLevelsGrid(
                                        levels = levels,
                                        selectedLevelIndex = safeLevelIndex,
                                        cornerDp = cornerDp,
                                        texturedTier = texturedTier,
                                        darkTheme = darkTheme,
                                        backdropState = localBackdrop,
                                        onSelectLevel = { idx ->
                                            selectedLevelIndex = idx
                                            showInspector = true
                                        },
                                    )
                                }
                            }
                            OrangeTopAppBar(
                                title = "液态玻璃",
                                largeTitle = false,
                                glassOnScroll = false,
                                backdropState = localBackdrop,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .onSizeChanged { topBarHeightPx = it.height },
                                actions = {
                                    OrangeButton(
                                        text = if (showInspector) "隐藏面板" else "参数面板",
                                        onClick = { showInspector = !showInspector },
                                        style = OrangeButtonStyle.Ghost,
                                        minHeight = 36.dp,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                },
                            )
                        }
                    },
                    bottomContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.pageBackground)
                                .orangeOverScroll()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = windowInfo.adaptiveSpec.horizontalMargin)
                                .padding(top = 12.dp, bottom = bottomPad + 44.dp),
                        ) {
                            OrangeCenteredContent(policy = OrangeContentWidthPolicy.Form) {
                                CompositionLocalProvider(LocalOrangeGlassBackdrop provides null) {
                                    GlassQuickControlsCard(
                                        glassQuality = glassQuality,
                                        tiers = tiers,
                                        texturedTier = texturedTier,
                                        onTexturedTierChange = onTexturedTierChange,
                                        darkTheme = darkTheme,
                                        onDarkThemeChange = onDarkThemeChange,
                                        touchLightEnabled = touchLightEnabled,
                                        onTouchLightChange = onTouchLightChange,
                                        cornerDp = cornerDp,
                                        onCornerDpChange = { cornerDp = it },
                                        backdropState = null,
                                    )
                                }
                            }
                        }
                    },
                    flatContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(scrollBehavior.nestedScrollConnection),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .orangeOverScroll()
                                    .verticalScroll(scrollState)
                                    .padding(horizontal = windowInfo.adaptiveSpec.horizontalMargin)
                                    .padding(top = topBarHeightDp + 8.dp, bottom = bottomPad + 44.dp),
                            ) {
                                OrangeCenteredContent(policy = OrangeContentWidthPolicy.Content) {
                                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        GlassQuickControlsCard(
                                            glassQuality = glassQuality,
                                            tiers = tiers,
                                            texturedTier = texturedTier,
                                            onTexturedTierChange = onTexturedTierChange,
                                            darkTheme = darkTheme,
                                            onDarkThemeChange = onDarkThemeChange,
                                            touchLightEnabled = touchLightEnabled,
                                            onTouchLightChange = onTouchLightChange,
                                            cornerDp = cornerDp,
                                            onCornerDpChange = { cornerDp = it },
                                            backdropState = localBackdrop,
                                        )
                                        GlassLevelsGrid(
                                            levels = levels,
                                            selectedLevelIndex = safeLevelIndex,
                                            cornerDp = cornerDp,
                                            texturedTier = texturedTier,
                                            darkTheme = darkTheme,
                                            backdropState = localBackdrop,
                                            onSelectLevel = { idx ->
                                                selectedLevelIndex = idx
                                                showInspector = true
                                            },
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
                                actions = {
                                    OrangeButton(
                                        text = if (showInspector) "隐藏面板" else "参数面板",
                                        onClick = { showInspector = !showInspector },
                                        style = OrangeButtonStyle.Ghost,
                                        minHeight = 36.dp,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                },
                            )
                        }
                    },
                )
            },
            supportingContent = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BasicText(
                        text = selectedLevelTitle,
                        style = OrangeTheme.typography.listTitle.merge(TextStyle(color = colors.textPrimary)),
                    )
                    OrangeSegmentedTabRow(
                        tabs = levels.map { it.first.name },
                        selectedIndex = safeLevelIndex,
                        onTabSelected = { selectedLevelIndex = it },
                    )
                    OrangeListItem(
                        title = "模糊半径",
                        metaText = "${selectedSpec.blurRadiusDp.roundToInt()}dp",
                    )
                    OrangeDivider()
                    OrangeListItem(
                        title = "折射强度",
                        metaText = "${selectedSpec.refractionIntensity.roundToInt()}",
                    )
                    OrangeDivider()
                    OrangeListItem(
                        title = "折射范围",
                        metaText = "${selectedSpec.refractionRangeDp.roundToInt()}dp",
                    )
                    OrangeDivider()
                    OrangeListItem(
                        title = "内高光描边",
                        metaText = "${(selectedSpec.innerLightIntensity * 100).roundToInt()}%",
                    )
                    OrangeDivider()
                    OrangeListItem(
                        title = "采样档位",
                        subtitle = glassQuality.displayName,
                        metaText = "${glassQuality.captureScale}x",
                    )
                    Spacer(Modifier.height(4.dp))
                    OrangeButton(
                        text = "重置圆角",
                        style = OrangeButtonStyle.Secondary,
                        onClick = { cornerDp = 20f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
        )
        }
    }
}

@Composable
private fun GlassQuickControlsCard(
    glassQuality: OrangeGlassQuality,
    tiers: List<OrangeTexturedTier>,
    texturedTier: OrangeTexturedTier,
    onTexturedTierChange: (OrangeTexturedTier) -> Unit,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    touchLightEnabled: Boolean,
    onTouchLightChange: (Boolean) -> Unit,
    cornerDp: Float,
    onCornerDpChange: (Float) -> Unit,
    backdropState: OrangeGlassBackdropState?,
) {
    val colors = OrangeTheme.colors
    OrangeGlassCard(
        level = OrangeGlassLevel.L1,
        cornerRadius = cornerDp.dp,
        backdropState = backdropState,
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
            text = "G2 圆角：${cornerDp.roundToInt()}dp",
            style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
        )
        OrangeSlider(
            value = cornerDp,
            onValueChange = onCornerDpChange,
            valueRange = 8f..32f,
        )
    }
}

@Composable
private fun GlassLevelsGrid(
    levels: List<Pair<OrangeGlassLevel, String>>,
    selectedLevelIndex: Int,
    cornerDp: Float,
    texturedTier: OrangeTexturedTier,
    darkTheme: Boolean,
    backdropState: OrangeGlassBackdropState?,
    onSelectLevel: (Int) -> Unit,
) {
    val colors = OrangeTheme.colors
    OrangeAdaptiveColumns(
        itemCount = levels.size,
        minItemWidth = 260.dp,
        minColumns = 1,
        maxColumns = 3,
        verticalSpacing = 12.dp,
    ) { index ->
        val (level, title) = levels[index]
        val spec = OrangeGlassSpecs.resolve(level, texturedTier, darkTheme)
        val isSelected = index == selectedLevelIndex
        OrangeGlassCard(
            level = level,
            cornerRadius = cornerDp.dp,
            backdropState = backdropState,
            onClick = { onSelectLevel(index) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            BasicText(
                text = if (isSelected) "$title · 当前" else title,
                style = OrangeTheme.typography.listTitle.merge(
                    TextStyle(color = if (isSelected) colors.actionLink else colors.textPrimary),
                ),
            )
            Spacer(Modifier.height(4.dp))
            BasicText(
                text = "模糊 ${spec.blurRadiusDp.roundToInt()}dp · 折射 ${spec.refractionIntensity.roundToInt()} · 范围 ${spec.refractionRangeDp.roundToInt()}dp · 描边 ${(spec.innerLightIntensity * 100).roundToInt()}%",
                style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
            )
        }
    }
}

@Composable
private fun OriginBackdropCanvas(
    isDark: Boolean,
    accentColor: Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF05070C), Color(0xFF0A0E17), Color(0xFF06070A))
                } else {
                    listOf(Color(0xFFF4F5F9), Color(0xFFECEFF5), Color(0xFFF5F2EE))
                },
            ),
        )

        val topGlowRadius = size.maxDimension * 0.56f
        val leftGlowRadius = size.maxDimension * 0.52f
        val warmGlowRadius = size.maxDimension * 0.44f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = if (isDark) 0.20f else 0.13f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.84f, size.height * 0.16f),
                radius = topGlowRadius,
            ),
            radius = topGlowRadius,
            center = Offset(size.width * 0.84f, size.height * 0.16f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF6B8DD6).copy(alpha = if (isDark) 0.22f else 0.12f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.14f, size.height * 0.72f),
                radius = leftGlowRadius,
            ),
            radius = leftGlowRadius,
            center = Offset(size.width * 0.14f, size.height * 0.72f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE2A87E).copy(alpha = if (isDark) 0.12f else 0.10f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.78f, size.height * 0.56f),
                radius = warmGlowRadius,
            ),
            radius = warmGlowRadius,
            center = Offset(size.width * 0.78f, size.height * 0.56f),
        )

        val arcBrush1 = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = if (isDark) 0.06f else 0.35f),
                Color.Transparent,
            ),
            start = Offset(0f, size.height * 0.22f),
            end = Offset(size.width, size.height * 0.44f),
        )
        drawLine(
            brush = arcBrush1,
            start = Offset(-40f, size.height * 0.26f),
            end = Offset(size.width + 40f, size.height * 0.40f),
            strokeWidth = 2.dp.toPx(),
        )
        val arcBrush2 = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                accentColor.copy(alpha = if (isDark) 0.08f else 0.07f),
                Color.Transparent,
            ),
            start = Offset(0f, size.height * 0.54f),
            end = Offset(size.width, size.height * 0.72f),
        )
        drawLine(
            brush = arcBrush2,
            start = Offset(-40f, size.height * 0.58f),
            end = Offset(size.width + 40f, size.height * 0.68f),
            strokeWidth = 3.dp.toPx(),
        )
    }
}
