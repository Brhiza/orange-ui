package com.orange.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.orange.core.motion.OrangeMotion
import com.orange.core.theme.OrangeTheme
import com.orange.glass.LocalOrangeGlassBackdrop
import com.orange.glass.OrangeGlassBackdropState
import com.orange.glass.OrangeGlassSourceBox
import com.orange.glass.rememberOrangeGlassBackdrop

/**
 * OriginOS 7 单页脚手架（`SubcomposeLayout` 零首帧跳动，统一托管玻璃背景源、同窗浮层宿主、顶栏、底栏与提示条）。
 */
@Composable
fun OrangeScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = OrangeTheme.colors.pageBackground,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars,
    snackbarHostState: OrangeSnackbarHostState = rememberOrangeSnackbarHostState(),
    backdropState: OrangeGlassBackdropState = rememberOrangeGlassBackdrop(),
    overlayHostState: OrangeOverlayHostState = rememberOrangeOverlayHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    var snackbarHeightPx by remember { mutableIntStateOf(0) }
    val insetPadding = contentWindowInsets.asPaddingValues()
    val startInset = insetPadding.calculateStartPadding(layoutDirection)
    val endInset = insetPadding.calculateEndPadding(layoutDirection)

    val hideBehindOverlay = if (overlayHostState.hasActiveOverlays) {
        Modifier.clearAndSetSemantics {}
    } else {
        Modifier
    }

    CompositionLocalProvider(LocalOrangeOverlayHost provides overlayHostState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(containerColor),
        ) {
            SubcomposeLayout(modifier = Modifier.fillMaxSize()) { constraints ->
                val loose = constraints.copy(minWidth = 0, minHeight = 0)
                val topPlaceable = subcompose("topBar") {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        Box(modifier = Modifier.fillMaxWidth().then(hideBehindOverlay)) { topBar() }
                    }
                }.single().measure(loose)

                val bottomPlaceable = subcompose("bottomBar") {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        Box(modifier = Modifier.fillMaxWidth().then(hideBehindOverlay)) { bottomBar() }
                    }
                }.single().measure(loose)

                val topPadding = maxOf(
                    with(density) { topPlaceable.height.toDp() },
                    insetPadding.calculateTopPadding(),
                )
                val bottomPadding = maxOf(
                    with(density) { bottomPlaceable.height.toDp() },
                    insetPadding.calculateBottomPadding(),
                )
                val contentPadding = PaddingValues(
                    start = startInset,
                    top = topPadding,
                    end = endInset,
                    bottom = bottomPadding,
                )

                val bodyConstraints = if (constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
                    Constraints.fixed(constraints.maxWidth, constraints.maxHeight)
                } else {
                    constraints
                }
                val bodyPlaceable = subcompose("body") {
                    OrangeGlassSourceBox(
                        state = backdropState,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(containerColor)
                            .then(hideBehindOverlay),
                    ) {
                        content(contentPadding)
                    }
                }.single().measure(bodyConstraints)

                val chromePlaceable = subcompose("chrome") {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val imeBottomDp = with(density) { WindowInsets.ime.getBottom(this).toDp() }
                            val effectiveBottom = maxOf(bottomPadding, imeBottomDp)
                            val snackbarDodge by animateDpAsState(
                                targetValue = if (snackbarHostState.currentData != null) {
                                    with(density) { snackbarHeightPx.toDp() } + 12.dp
                                } else {
                                    0.dp
                                },
                                animationSpec = OrangeMotion.snappySpring(),
                                label = "fab_snackbar_dodge",
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(
                                        bottom = effectiveBottom + 16.dp + snackbarDodge,
                                        end = endInset + 16.dp,
                                    )
                                    .then(hideBehindOverlay),
                            ) {
                                floatingActionButton()
                            }
                        }
                    }
                }.single().measure(bodyConstraints)

                val overlayPlaceable = subcompose("overlayHost") {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        OrangeOverlayHost(state = overlayHostState)
                    }
                }.single().measure(bodyConstraints)

                val snackbarPlaceable = subcompose("snackbarHost") {
                    CompositionLocalProvider(LocalOrangeGlassBackdrop provides backdropState) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val imeBottomDp = with(density) { WindowInsets.ime.getBottom(this).toDp() }
                            val effectiveBottom = maxOf(bottomPadding, imeBottomDp)
                            OrangeSnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(
                                        start = startInset,
                                        end = endInset,
                                        bottom = effectiveBottom + 12.dp,
                                    )
                                    .onSizeChanged { snackbarHeightPx = it.height },
                            )
                        }
                    }
                }.single().measure(bodyConstraints)

                layout(bodyPlaceable.width, bodyPlaceable.height) {
                    bodyPlaceable.placeRelative(0, 0)
                    topPlaceable.placeRelative(0, 0)
                    bottomPlaceable.placeRelative(0, bodyPlaceable.height - bottomPlaceable.height)
                    chromePlaceable.placeRelative(0, 0)
                    overlayPlaceable.placeRelative(0, 0)
                    // Render Snackbar above modal overlays so feedback fired in dialogs/sheets stays visible & announced.
                    snackbarPlaceable.placeRelative(0, 0)
                }
            }
        }
    }
}
