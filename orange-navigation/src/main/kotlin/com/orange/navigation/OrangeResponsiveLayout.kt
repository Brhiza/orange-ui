package com.orange.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.adaptive.OrangeWidthClass
import com.orange.core.theme.OrangeSpacing
import com.orange.core.theme.OrangeTheme

internal fun resolveContainerWidthClass(widthDp: Dp): OrangeWidthClass = when {
    widthDp < 600.dp -> OrangeWidthClass.COMPACT
    widthDp < 900.dp -> OrangeWidthClass.MEDIUM
    else -> OrangeWidthClass.EXPANDED
}

internal fun resolveAdaptiveColumnCount(
    widthClass: OrangeWidthClass,
    compactColumns: Int = 1,
    mediumColumns: Int = 2,
    expandedColumns: Int = 3,
): Int = when (widthClass) {
    OrangeWidthClass.COMPACT -> compactColumns.coerceAtLeast(1)
    OrangeWidthClass.MEDIUM -> mediumColumns.coerceAtLeast(1)
    OrangeWidthClass.EXPANDED -> expandedColumns.coerceAtLeast(1)
}

/**
 * 大屏/折叠屏单栏表单居中限宽容器（外屏窄屏全宽铺满，展开大屏自动限宽居中防一行过长）。
 */
@Composable
fun OrangeCenteredContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = OrangeTheme.windowInfo.adaptiveSpec.formMaxWidth,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth(),
        ) {
            content()
        }
    }
}

/**
 * 折叠屏与平板自适应多列网格容器（无嵌套滑动高度冲突，可直接放入任意 `Column`/`LazyColumn`）：
 * 外屏默认 1 列、Fold6 展开态 2 列、平板横屏 3 列。
 */
@Composable
fun OrangeAdaptiveColumns(
    itemCount: Int,
    modifier: Modifier = Modifier,
    compactColumns: Int = 1,
    mediumColumns: Int = 2,
    expandedColumns: Int = 3,
    horizontalSpacing: Dp = OrangeSpacing.SpaceMd,
    verticalSpacing: Dp = OrangeSpacing.SpaceMd,
    useContainerWidth: Boolean = true,
    itemContent: @Composable (index: Int) -> Unit,
) {
    if (itemCount <= 0) return
    val windowInfo = OrangeTheme.windowInfo

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthClass = if (useContainerWidth) {
            resolveContainerWidthClass(maxWidth)
        } else {
            when {
                windowInfo.usePermanentSidebar -> OrangeWidthClass.EXPANDED
                windowInfo.isLargeScreen -> OrangeWidthClass.MEDIUM
                else -> OrangeWidthClass.COMPACT
            }
        }
        val columns = resolveAdaptiveColumnCount(
            widthClass = widthClass,
            compactColumns = compactColumns,
            mediumColumns = mediumColumns,
            expandedColumns = expandedColumns,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        ) {
            var rowStart = 0
            while (rowStart < itemCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                ) {
                    for (col in 0 until columns) {
                        val idx = rowStart + col
                        if (idx < itemCount) {
                            Box(modifier = Modifier.weight(1f)) {
                                itemContent(idx)
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                rowStart += columns
            }
        }
    }
}
