package com.orange.core

import androidx.compose.ui.text.TextStyle
import com.orange.core.theme.OrangeImmutableList
import com.orange.core.theme.OrangeStrings
import com.orange.core.theme.OrangeTypography
import com.orange.core.theme.orangeImmutableListOf
import com.orange.core.theme.toOrangeImmutableList
import com.orange.core.theme.withTabularNums
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class OrangeStringsAndCollectionsTest {

    private fun OrangeStrings.allFields(): Map<String, String> = linkedMapOf(
        "cancel" to cancel,
        "confirm" to confirm,
        "done" to done,
        "close" to close,
        "back" to back,
        "clear" to clear,
        "search" to search,
        "copy" to copy,
        "copied" to copied,
        "retry" to retry,
        "moreOptions" to moreOptions,
        "expand" to expand,
        "collapse" to collapse,
        "emptyDefault" to emptyDefault,
        "loadingDefault" to loadingDefault,
        "closePanel" to closePanel,
        "closeDialog" to closeDialog,
        "closePreview" to closePreview,
        "closeNotice" to closeNotice,
        "dismiss" to dismiss,
        "showPassword" to showPassword,
        "hidePassword" to hidePassword,
        "increase" to increase,
        "decrease" to decrease,
        "deleteTag" to deleteTag,
        "resend" to resend,
        "resendAfterSeconds" to resendAfterSeconds,
        "send" to send,
        "stop" to stop,
        "selected" to selected,
        "unselected" to unselected,
        "on" to on,
        "off" to off,
        "sortAscending" to sortAscending,
        "sortDescending" to sortDescending,
        "sortable" to sortable,
        "previousMonth" to previousMonth,
        "nextMonth" to nextMonth,
        "selectDate" to selectDate,
        "selectTime" to selectTime,
        "previousPage" to previousPage,
        "nextPage" to nextPage,
        "pageIndicator" to pageIndicator,
        "pullToRefresh" to pullToRefresh,
        "releaseToRefresh" to releaseToRefresh,
        "refreshing" to refreshing,
        "expandNavigation" to expandNavigation,
        "unreadCount" to unreadCount,
        "hasUnread" to hasUnread,
        "focusDetail" to focusDetail,
        "restoreSplit" to restoreSplit,
        "resizeDivider" to resizeDivider,
        "expandedState" to expandedState,
        "collapsedState" to collapsedState,
        "swipeDownToClosePanel" to swipeDownToClosePanel,
        "generatingReply" to generatingReply,
        "inputPlaceholder" to inputPlaceholder,
        "expandFullText" to expandFullText,
        "getVerificationCode" to getVerificationCode,
        "noOptions" to noOptions,
        "notice" to notice,
        "processing" to processing,
        "decimalPoint" to decimalPoint,
        "backspace" to backspace,
        "indeterminateState" to indeterminateState,
        "addTagPlaceholder" to addTagPlaceholder,
        "add" to add,
        "invalidFormat" to invalidFormat,
        "invalidInput" to invalidInput,
        "invalidCode" to invalidCode,
        "hour" to hour,
        "minute" to minute,
        "monthHeaderTemplate" to monthHeaderTemplate,
        "dayAccessibilityTemplate" to dayAccessibilityTemplate,
        "sideNavDrawer" to sideNavDrawer,
        "resetSplitRatio" to resetSplitRatio,
        "hue" to hue,
        "saturation" to saturation,
        "brightness" to brightness,
        "alpha" to alpha,
        "ratingStarsTemplate" to ratingStarsTemplate,
        "selectedRange" to selectedRange,
        "rangeStart" to rangeStart,
        "rangeEnd" to rangeEnd,
        "today" to today,
        "marked" to marked,
    )

    @Test
    fun allChineseAndEnglishStringsAreNonBlank() {
        assertEquals(OrangeStrings.Chinese, OrangeStrings())
        OrangeStrings.Chinese.allFields().forEach { (name, value) ->
            assertTrue("Chinese.$name must not be blank", value.isNotBlank())
        }
        OrangeStrings.English.allFields().forEach { (name, value) ->
            assertTrue("English.$name must not be blank", value.isNotBlank())
        }
        assertEquals(86, OrangeStrings.Chinese.allFields().size)
        assertEquals(86, OrangeStrings.English.allFields().size)
        assertEquals(7, OrangeStrings.Chinese.weekdaysShort.size)
        assertEquals(7, OrangeStrings.English.weekdaysShort.size)
        assertTrue(OrangeStrings.Chinese.weekdaysShort.all { it.isNotBlank() })
        assertTrue(OrangeStrings.English.weekdaysShort.all { it.isNotBlank() })
    }

    @Test
    fun keyChineseDefaultsMatchExistingCatalogLabels() {
        val zh = OrangeStrings.Chinese
        assertEquals("取消", zh.cancel)
        assertEquals("确定", zh.confirm)
        assertEquals("完成", zh.done)
        assertEquals("关闭面板", zh.closePanel)
        assertEquals("关闭预览", zh.closePreview)
        assertEquals("关闭公告", zh.closeNotice)
        assertEquals("增加", zh.increase)
        assertEquals("减少", zh.decrease)
        assertEquals("上个月", zh.previousMonth)
        assertEquals("下个月", zh.nextMonth)
        assertEquals("选择日期", zh.selectDate)
        assertEquals("选择时间", zh.selectTime)
        assertEquals("%d 条未读", zh.unreadCount)
        assertEquals("有新消息", zh.hasUnread)
        assertEquals("专注全屏", zh.focusDetail)
        assertEquals("恢复双栏", zh.restoreSplit)
        assertEquals("升序", zh.sortAscending)
        assertEquals("降序", zh.sortDescending)
        assertEquals("可排序", zh.sortable)
        assertEquals("已复制", zh.copied)
        assertEquals("调整分栏比例", zh.resizeDivider)
        assertEquals("更多选项", zh.moreOptions)
        assertEquals("显示密码", zh.showPassword)
        assertEquals("隐藏密码", zh.hidePassword)
        assertEquals("下拉刷新", zh.pullToRefresh)
        assertEquals("正在刷新", zh.refreshing)
    }

    @Test
    fun templatesFormatProperlyWithRootLocale() {
        val zh = OrangeStrings.Chinese
        val en = OrangeStrings.English

        assertEquals("60s 后重发", String.format(Locale.ROOT, zh.resendAfterSeconds, 60))
        assertEquals("Resend in 60s", String.format(Locale.ROOT, en.resendAfterSeconds, 60))

        assertEquals("第 2 / 5 页", String.format(Locale.ROOT, zh.pageIndicator, 2, 5))
        assertEquals("Page 2 of 5", String.format(Locale.ROOT, en.pageIndicator, 2, 5))

        assertEquals("5 条未读", String.format(Locale.ROOT, zh.unreadCount, 5))
        assertEquals("5 unread", String.format(Locale.ROOT, en.unreadCount, 5))

        assertEquals("2026 年 12 月", String.format(Locale.ROOT, zh.monthHeaderTemplate, 2026, 12))
        assertEquals("12/2026", String.format(Locale.ROOT, en.monthHeaderTemplate, 2026, 12))

        assertEquals("2026年12月5日", String.format(Locale.ROOT, zh.dayAccessibilityTemplate, 2026, 12, 5))
        assertEquals("2026-12-05", String.format(Locale.ROOT, en.dayAccessibilityTemplate, 2026, 12, 5))

        assertEquals("4.5 星", String.format(Locale.ROOT, zh.ratingStarsTemplate, "4.5"))
        assertEquals("4.5 stars", String.format(Locale.ROOT, en.ratingStarsTemplate, "4.5"))
    }

    @Test
    fun typographyEnablesTabularNumsForNumericAndBodyStyles() {
        val type = OrangeTypography()
        assertEquals("tnum", type.display.fontFeatureSettings)
        assertEquals("tnum", type.headline.fontFeatureSettings)
        assertEquals("tnum", type.dialogButton.fontFeatureSettings)
        assertEquals("tnum", type.button.fontFeatureSettings)
        assertEquals("tnum", type.body.fontFeatureSettings)
        assertEquals("tnum", type.bodySmall.fontFeatureSettings)
        assertEquals("tnum", type.listSummary.fontFeatureSettings)
        assertEquals("tnum", type.subtitle.fontFeatureSettings)
        assertEquals("tnum", type.label.fontFeatureSettings)
        assertEquals("tnum", type.caption.fontFeatureSettings)
        assertEquals("tnum", type.code.fontFeatureSettings)
        assertEquals("tnum", TextStyle.Default.withTabularNums().fontFeatureSettings)
    }

    @Test
    fun immutableListDefensivelyCopiesAndReusesExistingInstances() {
        val emptyA = orangeImmutableListOf<String>()
        val emptyB = emptyList<String>().toOrangeImmutableList()
        assertSame(emptyA, emptyB)
        assertTrue(emptyA.isEmpty())
        assertEquals(emptyList<String>(), emptyA)

        val singleSource = mutableListOf("only")
        val singleCopy = singleSource.toOrangeImmutableList()
        singleSource[0] = "changed"
        assertEquals(listOf("only"), singleCopy)

        val multiSource = mutableListOf("a", "b")
        val wrapped = multiSource.toOrangeImmutableList()
        multiSource.add("c")
        multiSource[0] = "z"
        assertEquals(listOf("a", "b"), wrapped)
        assertEquals(2, wrapped.size)
        assertSame(wrapped, wrapped.toOrangeImmutableList())

        val varargSource = arrayOf("x", "y")
        val fromVararg: OrangeImmutableList<String> = orangeImmutableListOf(*varargSource)
        varargSource[0] = "mutated"
        assertEquals(listOf("x", "y"), fromVararg)

        val copy = orangeImmutableListOf("a", "b")
        assertNotSame(wrapped, copy)
        assertEquals(wrapped, copy)
        assertEquals(listOf("a", "b"), wrapped)
        assertEquals(wrapped, listOf("a", "b"))
        assertEquals(listOf("a", "b").hashCode(), wrapped.hashCode())
        assertEquals(listOf("a", "b").toString(), wrapped.toString())
        assertNotEquals(wrapped, orangeImmutableListOf("a", "c"))
    }
}
