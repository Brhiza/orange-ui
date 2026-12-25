package com.orange.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeFormFactor
import com.orange.core.adaptive.OrangeWindowInfo
import com.orange.core.theme.OrangeTheme

/**
 * 自适应弹出面板展示形态：
 * - [Auto]：按当前窗口特征自动决定（折叠屏展开/平板默认侧边面板，直板手机/横屏矮屏默认底部面板）；
 * - [BottomSheet]：强制使用 [OrangeBottomSheet]；
 * - [SideSheet]：强制使用 [OrangeSideSheet]。
 */
enum class OrangeAdaptiveSheetPresentation {
    Auto,
    BottomSheet,
    SideSheet,
}

fun resolveAdaptiveSheetPresentation(
    windowInfo: OrangeWindowInfo,
    presentation: OrangeAdaptiveSheetPresentation,
    preferBottomSheetOnFoldable: Boolean = false,
): OrangeAdaptiveSheetPresentation = when (presentation) {
    OrangeAdaptiveSheetPresentation.Auto -> {
        val useSideSheet = windowInfo.preferSideSheet &&
            !(preferBottomSheetOnFoldable && windowInfo.formFactor == OrangeFormFactor.FOLDABLE)
        if (useSideSheet) {
            OrangeAdaptiveSheetPresentation.SideSheet
        } else {
            OrangeAdaptiveSheetPresentation.BottomSheet
        }
    }
    OrangeAdaptiveSheetPresentation.BottomSheet -> OrangeAdaptiveSheetPresentation.BottomSheet
    OrangeAdaptiveSheetPresentation.SideSheet -> OrangeAdaptiveSheetPresentation.SideSheet
}

/**
 * OriginOS 7 自适应弹出面板：在直板手机/矮屏横屏下呈现 [OrangeBottomSheet]，
 * 在折叠屏展开/平板下默认呈现 [OrangeSideSheet]（可通过 [preferBottomSheetOnFoldable] 在折叠屏保持底部弹出）。
 */
@Composable
fun OrangeAdaptiveSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    presentation: OrangeAdaptiveSheetPresentation = OrangeAdaptiveSheetPresentation.Auto,
    preferBottomSheetOnFoldable: Boolean = false,
    sideEdge: OrangeSideSheetEdge = OrangeSideSheetEdge.End,
    sideMaxWidth: Dp = Dp.Unspecified,
    bottomMaxWidth: Dp? = null,
    useGlass: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    dismissOnBackPress: Boolean = true,
    dragEnabled: Boolean = true,
    headerTrailing: (@Composable () -> Unit)? = null,
    scrollable: Boolean = false,
    containerColor: Color? = null,
    contentPadding: PaddingValues? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolved = resolveAdaptiveSheetPresentation(
        windowInfo = OrangeTheme.windowInfo,
        presentation = presentation,
        preferBottomSheetOnFoldable = preferBottomSheetOnFoldable,
    )
    if (resolved == OrangeAdaptiveSheetPresentation.SideSheet) {
        OrangeSideSheet(
            visible = visible,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            title = title,
            edge = sideEdge,
            maxWidth = sideMaxWidth,
            useGlass = useGlass,
            containerColor = containerColor,
            dismissOnClickOutside = dismissOnClickOutside,
            dismissOnBackPress = dismissOnBackPress,
            dragEnabled = dragEnabled,
            scrollable = scrollable,
            contentPadding = contentPadding ?: PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            headerTrailing = headerTrailing,
            content = content,
        )
    } else {
        OrangeBottomSheet(
            visible = visible,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            title = title,
            maxWidth = bottomMaxWidth,
            contentPadding = contentPadding ?: PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            useGlass = useGlass,
            containerColor = containerColor,
            dismissOnClickOutside = dismissOnClickOutside,
            dismissOnBackPress = dismissOnBackPress,
            dragEnabled = dragEnabled,
            headerTrailing = headerTrailing,
            content = {
                if (scrollable) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        content = content,
                    )
                } else {
                    content()
                }
            },
        )
    }
}
