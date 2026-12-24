package com.orange.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf

/**
 * Orange 组件库共享文案与无障碍描述，支持按语言/品牌通过 [OrangeTheme] 整体覆盖。
 *
 * 带 `%d` 占位符的字段为格式模板，调用方应使用 `String.format(Locale.ROOT, template, ...)` 格式化。
 */
@Immutable
data class OrangeStrings(
    // 通用操作
    val cancel: String = "取消",
    val confirm: String = "确定",
    val done: String = "完成",
    val close: String = "关闭",
    val back: String = "返回",
    val clear: String = "清除",
    val search: String = "搜索",
    val copy: String = "复制",
    val copied: String = "已复制",
    val retry: String = "重试",
    val moreOptions: String = "更多选项",
    val expand: String = "展开",
    val collapse: String = "收起",
    val emptyDefault: String = "暂无数据",
    val loadingDefault: String = "加载中",
    // 弹窗 / 面板 / 浮层 / 预览
    val closePanel: String = "关闭面板",
    val closeDialog: String = "关闭弹窗",
    val closePreview: String = "关闭预览",
    val closeNotice: String = "关闭公告",
    val dismiss: String = "关闭",
    // 输入与交互控件
    val showPassword: String = "显示密码",
    val hidePassword: String = "隐藏密码",
    val increase: String = "增加",
    val decrease: String = "减少",
    val deleteTag: String = "移除标签",
    val resend: String = "重发",
    val resendAfterSeconds: String = "%ds 后重发",
    val send: String = "发送",
    val stop: String = "停止生成",
    // 选择、状态与排序
    val selected: String = "已选中",
    val unselected: String = "未选中",
    val on: String = "已开启",
    val off: String = "已关闭",
    val sortAscending: String = "升序",
    val sortDescending: String = "降序",
    val sortable: String = "可排序",
    // 日历、选择器与分页
    val previousMonth: String = "上个月",
    val nextMonth: String = "下个月",
    val selectDate: String = "选择日期",
    val selectTime: String = "选择时间",
    val previousPage: String = "上一页",
    val nextPage: String = "下一页",
    val pageIndicator: String = "第 %d / %d 页",
    // 下拉刷新
    val pullToRefresh: String = "下拉刷新",
    val releaseToRefresh: String = "释放刷新",
    val refreshing: String = "正在刷新",
    // 导航与折叠屏分栏
    val expandNavigation: String = "展开导航",
    val unreadCount: String = "%d 条未读",
    val hasUnread: String = "有新消息",
    val focusDetail: String = "专注全屏",
    val restoreSplit: String = "恢复双栏",
    val resizeDivider: String = "调整分栏比例",
) {
    companion object {
        /** 默认简体中文文案，与既有组件默认标签及无障碍描述 1:1 保持一致。 */
        val Chinese: OrangeStrings = OrangeStrings()

        /** 内置英文文案预设。 */
        val English: OrangeStrings = OrangeStrings(
            cancel = "Cancel",
            confirm = "Confirm",
            done = "Done",
            close = "Close",
            back = "Back",
            clear = "Clear",
            search = "Search",
            copy = "Copy",
            copied = "Copied",
            retry = "Retry",
            moreOptions = "More options",
            expand = "Expand",
            collapse = "Collapse",
            emptyDefault = "No data",
            loadingDefault = "Loading",
            closePanel = "Close panel",
            closeDialog = "Close dialog",
            closePreview = "Close preview",
            closeNotice = "Close notice",
            dismiss = "Dismiss",
            showPassword = "Show password",
            hidePassword = "Hide password",
            increase = "Increase",
            decrease = "Decrease",
            deleteTag = "Remove tag",
            resend = "Resend",
            resendAfterSeconds = "Resend in %ds",
            send = "Send",
            stop = "Stop",
            selected = "Selected",
            unselected = "Not selected",
            on = "On",
            off = "Off",
            sortAscending = "Ascending",
            sortDescending = "Descending",
            sortable = "Sortable",
            previousMonth = "Previous month",
            nextMonth = "Next month",
            selectDate = "Select date",
            selectTime = "Select time",
            previousPage = "Previous page",
            nextPage = "Next page",
            pageIndicator = "Page %d of %d",
            pullToRefresh = "Pull to refresh",
            releaseToRefresh = "Release to refresh",
            refreshing = "Refreshing",
            expandNavigation = "Expand navigation",
            unreadCount = "%d unread",
            hasUnread = "Unread messages",
            focusDetail = "Focus detail",
            restoreSplit = "Restore split",
            resizeDivider = "Resize split pane",
        )
    }
}

val LocalOrangeStrings = compositionLocalOf { OrangeStrings.Chinese }
