package com.orange.core.theme

import androidx.compose.ui.unit.dp

/**
 * OriginOS 7（Fold6 `rom17_0` / `_4_fold`）间距、圆角与控件高度唯一真值表。
 */
object OrangeSpacing {
    // 通用间距与无障碍最小触控热区
    val MinTouchTarget = 48.dp
    val SpaceXs = 4.dp
    val SpaceSm = 8.dp
    val SpaceMd = 12.dp
    val SpaceLg = 16.dp
    val SpaceXl = 24.dp
    val Space2Xl = 32.dp

    // 分组卡片与列表
    val CardCornerRadius = 12.dp
    val CardHorizontalMargin = 14.dp
    val CardPaddingHorizontal = 14.dp
    val CardPaddingVertical = 13.dp
    val CardSectionGap = 20.dp
    val ListSingleItemMinHeight = 46.dp
    val ListMultiLineMinHeight = 60.dp
    val HairlineDivider = 0.33.dp

    // 顶栏（VToolbar）
    val ToolbarHeight = 64.dp
    val ToolbarCompactHeight = 52.dp
    val ToolbarHorizontalPadding = 24.dp
    val ToolbarButtonSize = 38.dp
    val ToolbarButtonRadiusM = 19.dp
    val ToolbarButtonRadiusS = 16.dp

    // 悬浮底栏与侧边栏（VLinearMenu / BottomNav）
    val FloatingBarHeight = 54.dp
    val FloatingBarRadius = 27.dp
    val FloatingBarIconSize = 22.dp
    val NavigationRailWidth = 84.dp
    val NavigationRailItemHeight = 60.dp

    // 分段标签栏（VTabLayout）
    val SegmentedTabHeight = 40.dp
    val SegmentedTabPadding = 3.dp

    // 弹窗与菜单（VDialog / VSheet / VMenuPopupWindow）
    val PopupMenuCornerRadius = 17.dp
    val PopupMenuItemMinHeight = 48.dp
    val PopupMenuMinWidth = 148.dp
    val PopupMenuMaxWidth = 280.dp

    val DialogCornerRadius = 30.dp
    val DialogMarginPhone = 16.dp
    val DialogMarginFold = 28.dp
    val DialogMaxWidthFold = 420.dp
    val DialogButtonMinHeight = 46.dp

    val SheetTopCornerRadius = 28.dp
    val SheetHandleWidth = 36.dp
    val SheetHandleHeight = 4.dp

    // 开关与滑块（VMoveBoolButton / VGearSeekbar）
    val SwitchWidth = 50.dp
    val SwitchHeight = 28.dp
    val SwitchThumbSize = 22.dp
    val SliderTrackHeight = 8.dp
    val SliderThumbSize = 22.dp
}
