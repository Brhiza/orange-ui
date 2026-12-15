package com.origix.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.origix.core.motion.OrigixMotion
import com.origix.core.theme.OrigixTheme
import com.origix.glass.LocalOrigixGlassBackdrop
import com.origix.glass.OrigixGlassBackdropState
import com.origix.glass.OrigixGlassSourceBox
import com.origix.glass.rememberOrigixGlassBackdrop

/**
 * OriginOS 7 单页脚手架（对标 MIUIX `Scaffold`）：
 * 统一托管液态玻璃背景源、同窗浮层宿主（`OrigixDialog`/`OrigixBottomSheet`）、顶栏、底栏与提示条，
 * 并确保内容与浮层在组合树上严格隔离，杜绝循环录制。
 */
@Composable
fun OrigixScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: OrigixSnackbarHostState = rememberOrigixSnackbarHostState(),
    backdropState: OrigixGlassBackdropState = rememberOrigixGlassBackdrop(),
    overlayHostState: OrigixOverlayHostState = rememberOrigixOverlayHostState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OrigixTheme.colors
    val density = LocalDensity.current
    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }

    val contentPadding = with(density) {
        PaddingValues(
            top = topBarHeightPx.toDp(),
            bottom = bottomBarHeightPx.toDp(),
        )
    }

    CompositionLocalProvider(LocalOrigixOverlayHost provides overlayHostState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.pageBackground),
        ) {
            OrigixGlassSourceBox(
                state = backdropState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.pageBackground),
            ) {
                content(contentPadding)
            }

            CompositionLocalProvider(LocalOrigixGlassBackdrop provides backdropState) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .onSizeChanged { topBarHeightPx = it.height },
                ) {
                    topBar()
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .onSizeChanged { bottomBarHeightPx = it.height },
                ) {
                    bottomBar()
                }

                val snackbarDodge by animateDpAsState(
                    targetValue = if (snackbarHostState.currentData != null) 68.dp else 0.dp,
                    animationSpec = OrigixMotion.snappySpring(),
                    label = "fab_snackbar_dodge",
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            bottom = with(density) { bottomBarHeightPx.toDp() } + 16.dp + snackbarDodge,
                            end = 16.dp,
                        )
                        .navigationBarsPadding(),
                ) {
                    floatingActionButton()
                }

                OrigixSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = with(density) { bottomBarHeightPx.toDp() } + 12.dp)
                        .navigationBarsPadding(),
                )

                OrigixOverlayHost(state = overlayHostState)
            }
        }
    }
}
