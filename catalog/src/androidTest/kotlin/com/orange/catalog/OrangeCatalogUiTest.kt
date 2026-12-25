package com.orange.catalog

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrangeCatalogUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tabsSwitchAndBasicFormComponentsWork() {
        rule.onNodeWithText("界面质感档位", substring = true).assertIsDisplayed()

        // 切至「组件」页 -> 校验基础组件、Chip、可折叠表单校验
        rule.onNodeWithText("组件").performClick()
        rule.onNodeWithText("折叠适配").performClick()

        val expandableHeader = rule.onNodeWithText("展开查看高级表单与骨架")
        expandableHeader.performScrollTo()
        expandableHeader.performClick()

        val remarkInput = rule.onNodeWithContentDescription("备注名称")
        remarkInput.performScrollTo()
        remarkInput.performTextInput("1234567890123")
        rule.onNodeWithText("显示加载骨架屏").performScrollTo()
        rule.onNodeWithText("超过推荐长度 12 字").assertIsDisplayed()
        rule.onNodeWithText("13/16").assertIsDisplayed()
    }

    @Test
    fun pickersAndInWindowOverlayFlowsWork() {
        rule.onNodeWithText("组件").performClick()

        // 「选择器」页：日期选择器 + 同窗自适应玻璃下拉菜单
        rule.onNodeWithText("选择器").performClick()
        rule.onNodeWithText("滚轮日期选择器").assertIsDisplayed()
        rule.onNodeWithText("真实质感").performClick()
        rule.onNodeWithText("柔和质感").performClick()
        rule.onNodeWithText("柔和质感").assertIsDisplayed()

        // 「浮层」页：同窗弹窗、底部面板、提示条、页面转场栈
        rule.onNodeWithText("浮层").performClick()
        rule.onNodeWithText("玻璃弹窗").performClick()
        rule.onNodeWithText("OriginOS 7 对话框").assertIsDisplayed()
        rule.onNodeWithText("确认").performClick()

        rule.onNodeWithText("底部面板").performClick()
        rule.onNodeWithText("完成").performClick()

        rule.onNodeWithText("提示条").performClick()
        rule.onNodeWithText("液态玻璃提示条（支持撤销）").assertIsDisplayed()

        rule.onRoot().performTouchInput { swipeUp() }
        rule.onNodeWithText("进入详情页栈").performScrollTo().performClick()
        rule.onNodeWithText("第 1 级详情页").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("返回上页").performClick()

        // 切至「设置」页（先上滑恢复被滚动收纳的 Duo 胶囊）
        rule.onRoot().performTouchInput { swipeDown(startY = 500f, endY = 2000f) }
        rule.waitUntil(timeoutMillis = 3_000) {
            rule.onAllNodesWithText("设置").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("设置").performClick()
        rule.onNodeWithText("视觉与触感").assertIsDisplayed()
    }

    @Test
    fun themeSeedAndDuoNavigationControlsWork() {
        rule.onNodeWithText("设置").performClick()
        rule.onNodeWithText("OriginOS 蓝").performClick()
        rule.onNodeWithText("翠绿").performClick()
        rule.onNodeWithText("翠绿").assertIsDisplayed()

        rule.onNodeWithText("高画质").performClick()
        rule.onNodeWithText("均衡").performClick()
        rule.onNodeWithText("均衡").assertIsDisplayed()

        val compactRailItem = rule.onNodeWithText("纯图标精简侧栏")
        compactRailItem.performScrollTo()
        compactRailItem.performClick()

        rule.onNodeWithText("滚动自动收纳导航").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun richListAndAdvancedOverlaysWork() {
        rule.onNodeWithText("组件").performClick()

        // 切至「浮层」页验证操作菜单、侧滑抽屉与大图预览
        rule.onNodeWithText("浮层").performClick()

        rule.onNodeWithText("操作菜单").performClick()
        rule.onNodeWithText("导出与归档选项").assertIsDisplayed()
        rule.onNodeWithText("取消").performClick()

        rule.onNodeWithText("侧滑抽屉").performClick()
        rule.onNodeWithText("会话历史").assertIsDisplayed()
        rule.onNodeWithText("关闭抽屉").performClick()

        rule.onNodeWithText("大图预览").performClick()
        rule.onNodeWithText("壁纸预览 · 1/1").assertIsDisplayed()
        rule.onNodeWithContentDescription("关闭预览").performClick()

        // 切至「列表」页签：滚动页签、指标卡、通用头像列表行、步进器、OTP 与 AI 输入栏
        rule.onNodeWithText("列表").performClick()
        rule.onNodeWithText("在线节点").assertIsDisplayed()
        rule.onNodeWithText("NAS 主力集群").performScrollTo().assertIsDisplayed()

        rule.onNodeWithContentDescription("增加").performScrollTo().performClick()
        rule.onNodeWithText("5").assertIsDisplayed()
        rule.onNodeWithContentDescription("向 AI 助手或团队发送消息...").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun extendedAndProComponentsInteractWithoutCrash() {
        rule.onNodeWithText("组件").performClick()

        // 「扩展」页：面包屑回跳、月历跨月点击、加载遮罩、轮播与 HUD 胶囊
        rule.onNodeWithText("扩展").performClick()
        rule.onNodeWithText("组件模块").performScrollTo().performClick()
        rule.onNodeWithText("恢复完整路径").performScrollTo().performClick()

        rule.onNodeWithContentDescription("2026年12月24日", substring = true).performScrollTo()
        rule.onNodeWithContentDescription("下个月").performClick()
        rule.onNodeWithText("2027 年 1 月").assertIsDisplayed()
        rule.onNodeWithContentDescription("2027年1月15日", substring = true).performClick()

        rule.onNodeWithText("唤起全局加载遮罩").performScrollTo().performClick()
        rule.onNodeWithText("正在校验扩展组件状态…").assertIsDisplayed()
        rule.onAllNodesWithText("取消").onLast().performClick()

        rule.onNodeWithText("100% · 120Hz").performScrollTo().performClick()
        rule.onNodeWithText("卡片轮播页 #1").assertIsDisplayed()
        rule.onNodeWithText("同步中").assertIsDisplayed()

        // 「进阶」页：真正下拉回到顶部展开顶栏与标签栏，再切页验证
        repeat(4) {
            rule.onRoot().performTouchInput { swipeDown(startY = 500f, endY = 2000f) }
        }
        rule.onNodeWithText("进阶").performClick()
        rule.onNodeWithText("Orange UI Pro 套件", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("关闭公告").performScrollTo().performClick()
        rule.onNodeWithText("Orange UI Pro 套件", substring = true).assertDoesNotExist()

        rule.onNodeWithText("重置页码").performScrollTo().performClick()
        rule.onNodeWithText("恢复公告").performScrollTo().performClick()
        rule.onNodeWithText("Orange UI Pro 套件", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun newDialogsSideSheetButtonsAndSettingsWork() {
        rule.onNodeWithText("组件").performClick()

        // 「基础」页：新按钮风格、分裂按钮与扩展 FAB
        rule.onNodeWithText("描边").performScrollTo().performClick()
        rule.onNodeWithText("幽灵").performScrollTo().performClick()
        rule.onNodeWithText("导出").performScrollTo().performClick()
        rule.onNodeWithText("新建任务").performScrollTo().performClick()

        // 「选择器」页：日期与时间选择弹窗
        rule.onNodeWithText("选择器").performClick()
        rule.onNodeWithText("弹窗选择日期").performScrollTo().performClick()
        rule.onNodeWithText("选择日期").assertIsDisplayed()
        rule.onNodeWithText("确定").performClick()

        rule.onNodeWithText("弹窗选择时间").performScrollTo().performClick()
        rule.onNodeWithText("选择时间").assertIsDisplayed()
        rule.onNodeWithText("确定").performClick()

        // 「浮层」页：侧边面板开关
        rule.onNodeWithText("浮层").performClick()
        rule.onNodeWithText("侧边面板").performScrollTo().performClick()
        rule.onNodeWithText("关闭侧边面板").assertIsDisplayed()
        rule.onNodeWithText("关闭侧边面板").performClick()

        // 「设置」页：滑块设置项与单栏返回
        rule.onNodeWithText("设置").performClick()
        rule.onNodeWithText("字号缩放预览").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("质感档位详解").performScrollTo().performClick()
        rule.onNodeWithText("质感档位").assertIsDisplayed()
        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithText("质感档位详解").assertIsDisplayed()
    }

    @Test
    fun foldablePatternsAndAdaptiveSheetWork() {
        // GlassLabScreen：「参数面板」切换辅助面板（兼容手机 BottomSheet / 折叠屏 SideSheet / 宽屏 SideBySide）
        rule.onNodeWithText("参数面板").assertIsDisplayed().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("光学参数").assertIsDisplayed()

        when {
            rule.onAllNodesWithContentDescription("关闭面板").fetchSemanticsNodes().isNotEmpty() -> {
                rule.onNodeWithContentDescription("关闭面板").performClick()
            }
            rule.onAllNodesWithContentDescription("关闭").fetchSemanticsNodes().isNotEmpty() -> {
                rule.onNodeWithContentDescription("关闭").performClick()
            }
            rule.onAllNodesWithContentDescription("向下滑动关闭面板").fetchSemanticsNodes().isNotEmpty() -> {
                rule.onNodeWithContentDescription("向下滑动关闭面板")
                    .performSemanticsAction(SemanticsActions.OnClick)
            }
            else -> {
                rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            }
        }
        rule.waitUntil(timeoutMillis = 3_000) {
            rule.onAllNodesWithText("光学参数").fetchSemanticsNodes().isEmpty()
        }
        rule.waitForIdle()
        rule.onNodeWithText("参数面板").assertIsDisplayed()

        // ComponentsScreen ->「浮层」：「自适应面板」展开与关闭
        rule.onNodeWithText("组件").performClick()
        rule.onNodeWithText("浮层").performClick()
        rule.onNodeWithText("自适应面板").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("关闭自适应面板").assertIsDisplayed().performClick()
        rule.waitUntil(timeoutMillis = 3_000) {
            rule.onAllNodesWithText("关闭自适应面板").fetchSemanticsNodes().isEmpty()
        }
    }
}
