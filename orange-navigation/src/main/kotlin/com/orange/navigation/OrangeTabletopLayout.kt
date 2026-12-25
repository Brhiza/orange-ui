package com.orange.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.LocalOrangeSuppressStatusBarsPadding
import com.orange.core.adaptive.OrangeFoldPosture
import com.orange.core.adaptive.OrangeHingeInfo
import com.orange.core.adaptive.OrangeHingeOrientation
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme
import com.orange.ui.OrangeDivider

/**
 * 判断是否应激活半折叠悬停（`TABLETOP`）上下分屏；激活时返回上半屏高度（`Dp`），否则返回 `null`。
 */
internal fun shouldActivateTabletop(
    posture: OrangeFoldPosture,
    hinge: OrangeHingeInfo,
    localHeight: Dp,
    containerTopDp: Dp,
    minPaneHeight: Dp,
    enableTabletop: Boolean,
): Dp? {
    if (!enableTabletop || posture != OrangeFoldPosture.TABLETOP) return null
    if (!hinge.isSeparating || hinge.orientation != OrangeHingeOrientation.HORIZONTAL) return null
    val safeMinPane = minPaneHeight.coerceAtLeast(0.dp)
    val hingeGap = hinge.hingeHeightDp.coerceAtLeast(0.dp)
    val topHeight = hinge.boundsTopDp - containerTopDp
    val bottomHeight = localHeight - topHeight - hingeGap
    return if (topHeight >= safeMinPane && bottomHeight >= safeMinPane) topHeight else null
}

/**
 * 主动 opt-in 的悬停半折叠（`TABLETOP`）上下双栏布局（适用于视频播放/相机取景/控制台等）：
 * - 仅在真正处于水平悬停态且上下两栏均满足 [minPaneHeight] 时按真实铰链坐标上下拆分；
 * - 未激活时回退为 [flatContent] 或垂直均分双栏，并通过 `movableContentOf` 在折叠/展开间保活子组件状态。
 */
@Composable
fun OrangeTabletopLayout(
    topContent: @Composable () -> Unit,
    bottomContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    minPaneHeight: Dp = 180.dp,
    enableTabletop: Boolean = true,
    flatContent: (@Composable () -> Unit)? = null,
) {
    val windowInfo = OrangeTheme.windowInfo
    val colors = OrangeTheme.colors
    val density = LocalDensity.current
    var containerWindowTopPx by remember { mutableFloatStateOf(0f) }
    var containerPositioned by remember { mutableStateOf(false) }

    val stateHolder = rememberSaveableStateHolder()
    val latestTop by rememberUpdatedState(topContent)
    val latestBottom by rememberUpdatedState(bottomContent)
    val movableTop = remember(stateHolder) {
        movableContentOf {
            stateHolder.SaveableStateProvider("top") { latestTop() }
        }
    }
    val movableBottom = remember(stateHolder) {
        movableContentOf {
            stateHolder.SaveableStateProvider("bottom") { latestBottom() }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerWindowTopPx = coords.positionInWindow().y
                if (!containerPositioned) containerPositioned = true
            },
    ) {
        val topPaneHeight = if (containerPositioned) {
            val containerTopDp = with(density) { containerWindowTopPx.toDp() }
            shouldActivateTabletop(
                posture = windowInfo.posture,
                hinge = windowInfo.hinge,
                localHeight = maxHeight,
                containerTopDp = containerTopDp,
                minPaneHeight = minPaneHeight,
                enableTabletop = enableTabletop,
            )
        } else {
            null
        }

        if (topPaneHeight != null) {
            val hingeGap = windowInfo.hinge.hingeHeightDp.coerceAtLeast(OrangeSpacing.HairlineDivider)
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .height(topPaneHeight)
                        .fillMaxWidth(),
                ) {
                    movableTop()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(hingeGap)
                        .background(colors.pageBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    OrangeDivider()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    CompositionLocalProvider(LocalOrangeSuppressStatusBarsPadding provides true) {
                        movableBottom()
                    }
                }
            }
        } else if (flatContent != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                stateHolder.SaveableStateProvider("flat") {
                    flatContent()
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    movableTop()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    CompositionLocalProvider(LocalOrangeSuppressStatusBarsPadding provides true) {
                        movableBottom()
                    }
                }
            }
        }
    }
}
