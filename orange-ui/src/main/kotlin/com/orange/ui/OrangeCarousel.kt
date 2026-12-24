package com.orange.ui

import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orange.core.shape.G2RoundedCornerShape
import kotlinx.coroutines.delay

/**
 * OriginOS 7 G2 平滑圆角横向轮播容器：
 * 内置 `HorizontalPager` 与联动 `OrangePagerIndicator`，可选自动轮播（用户拖拽时自动暂停）。
 */
@Composable
fun OrangeCarousel(
    pageCount: Int,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState(pageCount = { pageCount.coerceAtLeast(0) }),
    height: Dp = 180.dp,
    cornerRadius: Dp = 20.dp,
    pageSpacing: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    showIndicator: Boolean = true,
    autoPlayIntervalMs: Long = 0L,
    autoPlayPaused: Boolean = false,
    content: @Composable (page: Int) -> Unit,
) {
    if (pageCount <= 0) return
    val itemShape = remember(cornerRadius) { G2RoundedCornerShape(cornerRadius) }
    val context = LocalContext.current
    val animationsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        }.getOrDefault(true)
    }

    if (autoPlayIntervalMs > 0L && pageCount > 1 && !autoPlayPaused && animationsEnabled) {
        LaunchedEffect(pagerState, pageCount, autoPlayIntervalMs, pagerState.isScrollInProgress, autoPlayPaused, animationsEnabled) {
            if (!pagerState.isScrollInProgress && !autoPlayPaused && animationsEnabled) {
                delay(autoPlayIntervalMs.coerceAtLeast(1000L))
                val next = (pagerState.currentPage + 1) % pageCount
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = pageSpacing,
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(itemShape),
                contentAlignment = Alignment.Center,
            ) {
                content(page)
            }
        }

        if (showIndicator && pageCount > 1) {
            OrangePagerIndicator(
                pageCount = pageCount,
                currentPage = pagerState.currentPage,
                pageOffsetFraction = pagerState.currentPageOffsetFraction,
            )
        }
    }
}
