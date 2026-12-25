package com.orange.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.adaptive.resolveOrangeVerticalHingeSafeRegion
import com.orange.core.motion.OrangeMotion
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.glass.OrangeGlassLevel
import com.orange.glass.orangeGlass

/**
 * OriginOS 7 对话框（G2 `30.dp` 圆角、`L4` 液态玻璃质感、折叠屏 `_4_fold` 限宽与间距自适应）。
 * 在 `OrangeScaffold` / `OrangeAdaptiveScaffold` 内自动使用同窗宿主以呈现真实实时 AGSL 折射。
 * [scrollable] 为静态内容提供内置滚动。传入 LazyColumn 等自带滚动的内容时保持默认值 false。
 */
@Composable
fun OrangeDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = onDismissRequest,
    destructiveConfirm: Boolean = false,
    confirmEnabled: Boolean = true,
    neutralText: String? = null,
    onNeutral: (() -> Unit)? = null,
    maxWidth: Dp = OrangeSpacing.DialogMaxWidthFold,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
    useGlass: Boolean = true,
    containerColor: Color? = null,
    scrollable: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(24.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlayHost = LocalOrangeOverlayHost.current
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible
    val shouldRender = transitionState.currentState || transitionState.targetState || !transitionState.isIdle

    if (overlayHost == null) {
        if (!shouldRender) return
        Dialog(
            onDismissRequest = { if (transitionState.targetState) onDismissRequest() },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = dismissOnClickOutside,
                dismissOnBackPress = dismissOnBackPress,
                decorFitsSystemWindows = false,
            ),
        ) {
            val dialogWindowInfo = OrangeTheme.windowInfo
            val avoidVerticalHinge = dialogWindowInfo.hasOccludingHinge &&
                dialogWindowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL
            val dialogCardContent: @Composable () -> Unit = {
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = fadeIn(tween(200)) + scaleIn(
                        initialScale = 0.90f,
                        animationSpec = OrangeMotion.snappySpring(),
                    ),
                    exit = fadeOut(tween(140)) + scaleOut(
                        targetScale = 0.94f,
                        animationSpec = tween(140),
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            .imePadding()
                            .then(
                                if (avoidVerticalHinge) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {},
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        OrangeDialogCard(
                            modifier = modifier,
                            title = title,
                            confirmText = confirmText,
                            onConfirm = onConfirm,
                            dismissText = dismissText,
                            onDismiss = onDismiss,
                            destructiveConfirm = destructiveConfirm,
                            confirmEnabled = confirmEnabled,
                            neutralText = neutralText,
                            onNeutral = onNeutral,
                            maxWidth = maxWidth,
                            useLiveBackdrop = false,
                            useGlass = useGlass,
                            containerColor = containerColor,
                            scrollable = scrollable,
                            contentPadding = contentPadding,
                            content = content,
                        )
                    }
                }
            }
            if (!avoidVerticalHinge) {
                dialogCardContent()
            } else {
                val density = LocalDensity.current
                var hostLeftPx by remember { mutableStateOf<Float?>(null) }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { hostLeftPx = it.positionInWindow().x }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (dismissOnClickOutside && transitionState.targetState) {
                                    onDismissRequest()
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val safeRegion = resolveOrangeVerticalHingeSafeRegion(
                        containerWidthDp = this@BoxWithConstraints.maxWidth,
                        containerLeftDp = with(density) { (hostLeftPx ?: 0f).toDp() },
                        hinge = dialogWindowInfo.hinge,
                    )
                    Box(
                        modifier = (
                            if (safeRegion.isConstrained) {
                                Modifier
                                    .align(AbsoluteAlignment.CenterLeft)
                                    .absoluteOffset(x = safeRegion.startOffsetDp)
                                    .width(safeRegion.widthDp)
                            } else {
                                Modifier.align(Alignment.Center)
                            }
                            ).alpha(if (hostLeftPx != null) 1f else 0f),
                        contentAlignment = Alignment.Center,
                    ) {
                        dialogCardContent()
                    }
                }
            }
        }
        return
    }

    val overlayId = remember { Any() }
    val latestOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val latestDismissOnBackPress by rememberUpdatedState(dismissOnBackPress)
    val latestDismissOnClickOutside by rememberUpdatedState(dismissOnClickOutside)
    val latestModifier by rememberUpdatedState(modifier)
    val latestTitle by rememberUpdatedState(title)
    val latestConfirmText by rememberUpdatedState(confirmText)
    val latestOnConfirm by rememberUpdatedState(onConfirm)
    val latestDismissText by rememberUpdatedState(dismissText)
    val latestOnDismiss by rememberUpdatedState(onDismiss)
    val latestDestructiveConfirm by rememberUpdatedState(destructiveConfirm)
    val latestConfirmEnabled by rememberUpdatedState(confirmEnabled)
    val latestNeutralText by rememberUpdatedState(neutralText)
    val latestOnNeutral by rememberUpdatedState(onNeutral)
    val latestMaxWidth by rememberUpdatedState(maxWidth)
    val latestUseGlass by rememberUpdatedState(useGlass)
    val latestContainerColor by rememberUpdatedState(containerColor)
    val latestScrollable by rememberUpdatedState(scrollable)
    val latestContentPadding by rememberUpdatedState(contentPadding)
    val latestContent by rememberUpdatedState(content)
    val backDismiss = remember {
        {
            if (latestDismissOnBackPress) latestOnDismissRequest()
        }
    }

    val overlayContent = remember<@Composable () -> Unit> {
        {
            val colors = OrangeTheme.colors
            val windowInfo = OrangeTheme.windowInfo
            val avoidVerticalHinge = windowInfo.hasOccludingHinge &&
                windowInfo.hinge.orientation == OrangeHingeOrientation.VERTICAL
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
                                    if (latestDismissOnClickOutside && transitionState.targetState) {
                                        latestOnDismissRequest()
                                    }
                                },
                            ),
                    )
                }
            }
            val cardContent: @Composable () -> Unit = {
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = fadeIn(tween(200)) + scaleIn(
                        initialScale = 0.90f,
                        animationSpec = OrangeMotion.snappySpring(),
                    ),
                    exit = fadeOut(tween(140)) + scaleOut(
                        targetScale = 0.94f,
                        animationSpec = tween(140),
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            ),
                    ) {
                        OrangeDialogCard(
                            modifier = latestModifier,
                            title = latestTitle,
                            confirmText = latestConfirmText,
                            onConfirm = latestOnConfirm,
                            dismissText = latestDismissText,
                            onDismiss = latestOnDismiss,
                            destructiveConfirm = latestDestructiveConfirm,
                            confirmEnabled = latestConfirmEnabled,
                            neutralText = latestNeutralText,
                            onNeutral = latestOnNeutral,
                            maxWidth = latestMaxWidth,
                            useLiveBackdrop = true,
                            useGlass = latestUseGlass,
                            containerColor = latestContainerColor,
                            scrollable = latestScrollable,
                            contentPadding = latestContentPadding,
                            content = latestContent,
                        )
                    }
                }
            }
            if (!avoidVerticalHinge) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    scrimContent()
                    cardContent()
                }
            } else {
                val density = LocalDensity.current
                var hostLeftPx by remember { mutableStateOf<Float?>(null) }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .onGloballyPositioned { hostLeftPx = it.positionInWindow().x },
                    contentAlignment = Alignment.Center,
                ) {
                    val safeRegion = resolveOrangeVerticalHingeSafeRegion(
                        containerWidthDp = this@BoxWithConstraints.maxWidth,
                        containerLeftDp = with(density) { (hostLeftPx ?: 0f).toDp() },
                        hinge = windowInfo.hinge,
                    )
                    scrimContent()
                    Box(
                        modifier = (
                            if (safeRegion.isConstrained) {
                                Modifier
                                    .align(AbsoluteAlignment.CenterLeft)
                                    .absoluteOffset(x = safeRegion.startOffsetDp)
                                    .width(safeRegion.widthDp)
                            } else {
                                Modifier.align(Alignment.Center)
                            }
                            ).alpha(if (hostLeftPx != null) 1f else 0f),
                        contentAlignment = Alignment.Center,
                    ) {
                        cardContent()
                    }
                }
            }
        }
    }

    SideEffect {
        if (shouldRender) {
            overlayHost.upsert(overlayId, backDismiss, transitionState, OrangeOverlayPriority.Dialog, overlayContent)
        }
    }
    DisposableEffect(overlayHost, shouldRender) {
        onDispose {
            if (shouldRender) {
                overlayHost.remove(overlayId)
            }
        }
    }
}

@Composable
private fun OrangeDialogCard(
    modifier: Modifier = Modifier,
    title: String?,
    confirmText: String?,
    onConfirm: (() -> Unit)?,
    dismissText: String?,
    onDismiss: (() -> Unit)?,
    destructiveConfirm: Boolean,
    confirmEnabled: Boolean,
    neutralText: String?,
    onNeutral: (() -> Unit)?,
    maxWidth: Dp,
    useLiveBackdrop: Boolean,
    useGlass: Boolean,
    containerColor: Color?,
    scrollable: Boolean,
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OrangeTheme.colors
    val windowInfo = OrangeTheme.windowInfo
    val shape = remember { G2RoundedCornerShape(OrangeSpacing.DialogCornerRadius) }
    val outerMargin = windowInfo.adaptiveSpec.dialogMargin
    val effectiveMaxWidth = if (maxWidth == OrangeSpacing.DialogMaxWidthFold) {
        windowInfo.adaptiveSpec.dialogMaxWidth
    } else {
        maxWidth
    }
    val effectiveContentPadding = if (windowInfo.isCompactHeight && contentPadding == PaddingValues(24.dp)) {
        PaddingValues(horizontal = 20.dp, vertical = 16.dp)
    } else {
        contentPadding
    }
    val maxBodyHeight = (windowInfo.heightDp - 180.dp).coerceIn(120.dp, 360.dp)
    val surfaceMod = if (useGlass && containerColor == null) {
        Modifier.orangeGlass(
            level = OrangeGlassLevel.L4,
            shape = shape,
            cornerRadius = OrangeSpacing.DialogCornerRadius,
            useLiveBackdrop = useLiveBackdrop,
        )
    } else {
        Modifier
            .clip(shape)
            .background(containerColor ?: colors.dialogSurface)
    }

    Column(
        modifier = modifier
            .padding(horizontal = outerMargin)
            .widthIn(max = effectiveMaxWidth)
            .fillMaxWidth()
            .then(surfaceMod)
            .padding(effectiveContentPadding),
    ) {
        if (!title.isNullOrEmpty()) {
            OrangeText(
                text = title,
                color = colors.textPrimary,
                style = OrangeTheme.typography.dialogTitle,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(12.dp))
        }

        val scrollModifier = if (scrollable) {
            Modifier.heightIn(max = maxBodyHeight).verticalScroll(rememberScrollState())
        } else {
            Modifier
        }
        Column(
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth().then(scrollModifier),
            content = content,
        )

        val hasNeutral = neutralText != null && onNeutral != null
        val hasDismiss = dismissText != null && onDismiss != null
        val hasConfirm = confirmText != null && onConfirm != null
        val buttonCount = (if (hasNeutral) 1 else 0) + (if (hasDismiss) 1 else 0) + (if (hasConfirm) 1 else 0)
        val stackVertically = buttonCount >= 3 && LocalDensity.current.fontScale >= 1.35f
        if (buttonCount > 0) {
            Spacer(Modifier.height(20.dp))
            if (stackVertically) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (hasNeutral) {
                        OrangeButton(
                            text = neutralText!!,
                            onClick = onNeutral!!,
                            style = OrangeButtonStyle.Secondary,
                            minHeight = OrangeSpacing.DialogButtonMinHeight,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (hasDismiss) {
                        OrangeButton(
                            text = dismissText!!,
                            onClick = onDismiss!!,
                            style = OrangeButtonStyle.Secondary,
                            minHeight = OrangeSpacing.DialogButtonMinHeight,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (hasConfirm) {
                        OrangeButton(
                            text = confirmText!!,
                            onClick = onConfirm!!,
                            style = if (destructiveConfirm) OrangeButtonStyle.Destructive else OrangeButtonStyle.Primary,
                            enabled = confirmEnabled,
                            minHeight = OrangeSpacing.DialogButtonMinHeight,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (hasNeutral) {
                        OrangeButton(
                            text = neutralText!!,
                            onClick = onNeutral!!,
                            style = OrangeButtonStyle.Secondary,
                            minHeight = OrangeSpacing.DialogButtonMinHeight,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (hasDismiss) {
                        OrangeButton(
                            text = dismissText!!,
                            onClick = onDismiss!!,
                            style = OrangeButtonStyle.Secondary,
                            minHeight = OrangeSpacing.DialogButtonMinHeight,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (hasConfirm) {
                        OrangeButton(
                            text = confirmText!!,
                            onClick = onConfirm!!,
                            style = if (destructiveConfirm) OrangeButtonStyle.Destructive else OrangeButtonStyle.Primary,
                            enabled = confirmEnabled,
                            minHeight = OrangeSpacing.DialogButtonMinHeight,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/** Retains the original positional call and JVM signature. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = onDismissRequest,
    destructiveConfirm: Boolean = false,
    legacyContent: @Composable ColumnScope.() -> Unit,
) = OrangeDialog(
    visible = visible,
    onDismissRequest = onDismissRequest,
    title = title,
    confirmText = confirmText,
    onConfirm = onConfirm,
    dismissText = dismissText,
    onDismiss = onDismiss,
    destructiveConfirm = destructiveConfirm,
    content = legacyContent,
    scrollable = false,
)
