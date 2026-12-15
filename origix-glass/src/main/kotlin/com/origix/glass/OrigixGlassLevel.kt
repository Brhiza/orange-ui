package com.origix.glass

/**
 * OriginOS 7 液态玻璃 6 级场景预设（对应 `GLASS_EFFECT_L0` .. `L5`）。
 */
enum class OrigixGlassLevel {
    /** 极薄高透（图标/小徽标等） */
    L0,
    /** 工具栏、搜索框、悬浮胶囊底栏与 FAB */
    L1,
    /** 全屏或浮动半透明面板 */
    L2,
    /** 深色/高对比覆盖层 */
    L3,
    /** 对话框、底部弹窗与弹出菜单 */
    L4,
    /** 紧凑型浮动卡片 */
    L5,
}
