package com.orange.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.LocalOrangeSuppressStatusBarsPadding
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass
import com.orange.ui.LocalOrangeOverlayHost
import com.orange.ui.OrangeBottomSheet
import com.orange.ui.OrangeDivider
import com.orange.ui.OrangeSideSheet
import com.orange.ui.OrangeText
import com.orange.ui.OrangeVerticalDivider

enum class OrangeSupportingPaneMode {
    SideBySide,
    SideSheet,
    BottomSheet,
}

/**
 * 按容器宽度与高度档位决定辅助面板（属性/批注/筛选器）的呈现形态：
 * - 宽屏且非矮屏且能同时容纳主栏与辅助栏：`SideBySide` 并排停靠；
 * - 展开折叠屏/平板但不足以并排（`>= 600dp` 且非矮屏）：`SideSheet` 侧边弹层；
 * - 窄屏或矮屏横屏：`BottomSheet` 底部弹层。
 */
fun resolveSupportingPaneMode(
    availableWidth: Dp,
    isCompactHeight: Boolean,
    minMainWidth: Dp = 420.dp,
    supportingWidth: Dp = 320.dp,
    dividerWidth: Dp = 1.dp,
): OrangeSupportingPaneMode {
    if (isCompactHeight) return OrangeSupportingPaneMode.BottomSheet
    val requiredWidth = minMainWidth.coerceAtLeast(0.dp) +
        supportingWidth.coerceAtLeast(0.dp) +
        dividerWidth.coerceAtLeast(0.dp)
    return when {
        availableWidth >= requiredWidth -> OrangeSupportingPaneMode.SideBySide
        availableWidth >= 600.dp -> OrangeSupportingPaneMode.SideSheet
        else -> OrangeSupportingPaneMode.BottomSheet
    }
}

/**
 * 自适应主内容 + 辅助面板骨架（`SideBySide` / `SideSheet` / `BottomSheet` 三态平滑切换，主内容经 `movableContentOf` 保活）。
 */
@Composable
fun OrangeSupportingPaneLayout(
    showSupportingPane: Boolean,
    onDismissSupportingPane: () -> Unit,
    mainContent: @Composable () -> Unit,
    supportingContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    supportingTitle: String? = null,
    supportingWidth: Dp = 320.dp,
    minMainWidth: Dp = 420.dp,
    useGlassSheet: Boolean = true,
    supportingHeaderTrailing: (@Composable () -> Unit)? = null,
    useGlass: Boolean = false,
) {
    val colors = OrangeTheme.colors
    val strings = OrangeTheme.strings
    val windowInfo = OrangeTheme.windowInfo
    val haptics = rememberOrangeHaptics()
    val railMinimizeHost = LocalOrangeScaffoldRailMinimizeRequests.current
    val overlayHost = LocalOrangeOverlayHost.current
    val minimizeKey = remember { Any() }
    val safeSupportingWidth = supportingWidth.coerceAtLeast(0.dp)

    val latestMain by rememberUpdatedState(mainContent)
    val latestSupporting by rememberUpdatedState(supportingContent)
    val latestOnDismiss by rememberUpdatedState(onDismissSupportingPane)
    val movableMain = remember {
        movableContentOf { latestMain() }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val mode = resolveSupportingPaneMode(
            availableWidth = maxWidth,
            isCompactHeight = windowInfo.isCompactHeight,
            minMainWidth = minMainWidth,
            supportingWidth = safeSupportingWidth,
            dividerWidth = 1.dp,
        )
        val isSideBySideOpen = showSupportingPane && mode == OrangeSupportingPaneMode.SideBySide
        val shouldMinimizeRail = isSideBySideOpen && windowInfo.widthDp < 900.dp

        DisposableEffect(railMinimizeHost, shouldMinimizeRail, minimizeKey) {
            if (railMinimizeHost != null && shouldMinimizeRail) {
                railMinimizeHost.acquire(minimizeKey)
            }
            onDispose {
                railMinimizeHost?.release(minimizeKey)
            }
        }

        BackHandler(enabled = isSideBySideOpen) {
            latestOnDismiss()
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    if (isSideBySideOpen &&
                        overlayHost?.hasActiveOverlays != true &&
                        event.type == KeyEventType.KeyUp &&
                        event.key == Key.Escape
                    ) {
                        latestOnDismiss()
                        true
                    } else {
                        false
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                movableMain()
            }
            AnimatedVisibility(
                visible = isSideBySideOpen,
                enter = fadeIn(tween(180)) + expandHorizontally(
                    expandFrom = Alignment.End,
                    animationSpec = OrangeMotion.snappySpring(),
                ),
                exit = fadeOut(tween(140)) + shrinkHorizontally(
                    shrinkTowards = Alignment.End,
                    animationSpec = tween(180),
                ),
            ) {
                val suppressStatusBars = LocalOrangeSuppressStatusBarsPadding.current
                val cutoutSides = if (suppressStatusBars) {
                    WindowInsetsSides.End + WindowInsetsSides.Bottom
                } else {
                    WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom
                }
                // 使用 union 避免打孔屏与软键盘叠加双倍留白
                val dockedInsets = WindowInsets.displayCutout.only(cutoutSides)
                    .let { insets ->
                        if (suppressStatusBars) {
                            insets
                        } else {
                            insets.union(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                        }
                    }
                    .union(WindowInsets.navigationBars.only(WindowInsetsSides.End + WindowInsetsSides.Bottom))
                    .union(WindowInsets.ime.only(WindowInsetsSides.Bottom))
                val panelSurfaceMod = if (useGlass) {
                    Modifier.orangeGlass(
                        level = OrangeGlassLevel.L4,
                        shape = RectangleShape,
                        cornerRadius = 0.dp,
                    )
                } else {
                    Modifier.background(colors.sheetSurface)
                }
                Row(modifier = Modifier.fillMaxHeight()) {
                    OrangeVerticalDivider()
                    Column(
                        modifier = Modifier
                            .width(safeSupportingWidth)
                            .fillMaxHeight()
                            .then(panelSurfaceMod)
                            .windowInsetsPadding(dockedInsets),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (!supportingTitle.isNullOrEmpty()) {
                                OrangeText(
                                    text = supportingTitle,
                                    modifier = Modifier
                                        .weight(1f)
                                        .semantics { heading() },
                                    style = OrangeTheme.typography.dialogTitle.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary,
                                    ),
                                    maxLines = 1,
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                            if (supportingHeaderTrailing != null) {
                                supportingHeaderTrailing()
                            }
                            SupportingPaneCloseButton(
                                contentDescription = strings.closePanel,
                                onClick = {
                                    haptics.perform(OrangeHapticType.Click)
                                    latestOnDismiss()
                                },
                            )
                        }
                        OrangeDivider()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            latestSupporting()
                        }
                    }
                }
            }
        }

        OrangeSideSheet(
            visible = showSupportingPane && mode == OrangeSupportingPaneMode.SideSheet,
            onDismissRequest = latestOnDismiss,
            title = supportingTitle,
            maxWidth = safeSupportingWidth,
            useGlass = useGlassSheet,
            headerTrailing = supportingHeaderTrailing,
            content = latestSupporting,
        )

        OrangeBottomSheet(
            visible = showSupportingPane && mode == OrangeSupportingPaneMode.BottomSheet,
            onDismissRequest = latestOnDismiss,
            title = supportingTitle,
            useGlass = useGlassSheet,
            headerTrailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (supportingHeaderTrailing != null) {
                        supportingHeaderTrailing()
                    }
                    SupportingPaneCloseButton(
                        contentDescription = strings.closePanel,
                        onClick = {
                            haptics.perform(OrangeHapticType.Click)
                            latestOnDismiss()
                        },
                    )
                }
            },
            content = latestSupporting,
        )
    }
}

@Composable
private fun SupportingPaneCloseButton(
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = OrangeTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(12.dp)) {
            val stroke = 1.8.dp.toPx()
            drawLine(colors.textSecondary, Offset.Zero, Offset(size.width, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(colors.textSecondary, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}
