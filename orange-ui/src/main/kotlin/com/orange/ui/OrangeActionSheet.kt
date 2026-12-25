package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.adaptive.resolveOrangeVerticalHingeSafeRegion
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.LocalOrangeContentColor
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.OrangeTouchLightScene
import com.orange.glass.orangeGlass
import com.orange.glass.orangeTouchLight

@Immutable
data class OrangeActionSheetItem(
    val title: String,
    val subtitle: String? = null,
    val destructive: Boolean = false,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit,
)

/**
 * OriginOS 7 / Duo 风格同窗液态玻璃底部操作表：
 * 支持标题描述、可滚动选项列表、点击屏障防穿透、可选取消钮与大屏居中限宽。
 */
@Composable
fun OrangeActionSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    items: List<OrangeActionSheetItem>,
    title: String? = null,
    subtitle: String? = null,
    cancelText: String? = OrangeTheme.strings.cancel,
    useGlass: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val cardShape = remember { G2RoundedCornerShape(22.dp) }
    val checkPath = remember { Path() }

    OrangeOverlayPortal(
        visible = visible,
        onDismissRequest = { if (dismissOnBackPress) onDismissRequest() },
    ) { transitionState, useLiveBackdrop ->
        val windowInfo = OrangeTheme.windowInfo
        val avoidVerticalHinge = windowInfo.hasOccludingHinge &&
            windowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL
        val surfaceMod = if (useGlass) {
            Modifier.orangeGlass(
                level = OrangeGlassLevel.L4,
                shape = cardShape,
                cornerRadius = 22.dp,
                useLiveBackdrop = useLiveBackdrop,
            )
        } else {
            Modifier
                .clip(cardShape)
                .background(colors.sheetSurface)
        }

        val scrimContent: @Composable () -> Unit = {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (dismissOnClickOutside && transitionState.targetState) {
                                    onDismissRequest()
                                }
                            },
                        ),
                )
            }
        }

        val sheetContent: @Composable () -> Unit = {
            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInVertically(OrangeMotion.snappySpring()) { it } + fadeIn(tween(160)),
                exit = slideOutVertically(tween(170)) { it } + fadeOut(tween(140)),
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .widthIn(max = windowInfo.adaptiveSpec.actionSheetMaxWidth)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = if (windowInfo.isCompactHeight) 8.dp else 14.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .then(surfaceMod),
                    ) {
                        if (!title.isNullOrEmpty() || !subtitle.isNullOrEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (!title.isNullOrEmpty()) {
                                    OrangeText(
                                        text = title,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = OrangeTheme.typography.sectionHeader.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.semantics { heading() },
                                    )
                                }
                                if (!subtitle.isNullOrEmpty()) {
                                    OrangeText(
                                        text = subtitle,
                                        color = colors.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        style = OrangeTheme.typography.caption,
                                    )
                                }
                            }
                            OrangeDivider()
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            items.forEachIndexed { index, item ->
                                val itemColor = when {
                                    !item.enabled -> colors.textDisabled
                                    item.destructive -> colors.destructive
                                    item.selected -> colors.primary
                                    else -> colors.textPrimary
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .orangeTouchLight(
                                            scene = OrangeTouchLightScene.MENU,
                                            shape = RectangleShape,
                                            enabled = if (item.enabled) null else false,
                                        )
                                        .semantics {
                                            role = Role.Button
                                            if (item.selected) selected = true
                                        }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            enabled = item.enabled,
                                            onClick = {
                                                if (!transitionState.targetState) return@clickable
                                                haptics.perform(OrangeHapticType.Click)
                                                onDismissRequest()
                                                item.onClick()
                                            },
                                        )
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (item.leadingIcon != null) {
                                        Box(modifier = Modifier.alpha(if (item.enabled) 1f else 0.45f)) {
                                            CompositionLocalProvider(
                                                LocalOrangeContentColor provides itemColor,
                                                content = item.leadingIcon,
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        OrangeText(
                                            text = item.title,
                                            color = itemColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = OrangeTheme.typography.listTitle.copy(
                                                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                        )
                                        if (!item.subtitle.isNullOrEmpty()) {
                                            OrangeText(
                                                text = item.subtitle,
                                                color = if (item.enabled) colors.textSecondary else colors.textDisabled,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                style = OrangeTheme.typography.listSummary,
                                            )
                                        }
                                    }
                                    if (item.selected) {
                                        Spacer(Modifier.width(8.dp))
                                        Canvas(modifier = Modifier.size(18.dp)) {
                                            checkPath.reset()
                                            checkPath.moveTo(size.width * 0.18f, size.height * 0.52f)
                                            checkPath.lineTo(size.width * 0.44f, size.height * 0.78f)
                                            checkPath.lineTo(size.width * 0.85f, size.height * 0.24f)
                                            drawPath(
                                                path = checkPath,
                                                color = colors.primary,
                                                style = Stroke(
                                                    width = 2.dp.toPx(),
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round,
                                                ),
                                            )
                                        }
                                    }
                                }
                                if (index < items.lastIndex) {
                                    OrangeDivider(startIndent = 18.dp, endIndent = 18.dp)
                                }
                            }
                        }
                    }

                    if (!cancelText.isNullOrEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .then(surfaceMod)
                                .orangeTouchLight(scene = OrangeTouchLightScene.BUTTON, shape = cardShape)
                                .semantics { role = Role.Button }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!transitionState.targetState) return@clickable
                                        haptics.perform(OrangeHapticType.Click)
                                        onDismissRequest()
                                    },
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            OrangeText(
                                text = cancelText,
                                color = colors.primary,
                                style = OrangeTheme.typography.button.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
            }
        }

        if (!avoidVerticalHinge) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                scrimContent()
                sheetContent()
            }
        } else {
            val density = LocalDensity.current
            var hostLeftPx by remember { mutableStateOf<Float?>(null) }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { hostLeftPx = it.positionInWindow().x },
                contentAlignment = Alignment.BottomCenter,
            ) {
                val safeRegion = resolveOrangeVerticalHingeSafeRegion(
                    containerWidthDp = maxWidth,
                    containerLeftDp = with(density) { (hostLeftPx ?: 0f).toDp() },
                    hinge = windowInfo.hinge,
                )
                scrimContent()
                Box(
                    modifier = (
                        if (safeRegion.isConstrained) {
                            Modifier
                                .align(AbsoluteAlignment.BottomLeft)
                                .absoluteOffset(x = safeRegion.startOffsetDp)
                                .width(safeRegion.widthDp)
                        } else {
                            Modifier.align(Alignment.BottomCenter)
                        }
                        ).alpha(if (hostLeftPx != null) 1f else 0f),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    sheetContent()
                }
            }
        }
    }
}
