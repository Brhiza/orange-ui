package com.orange.core.theme

import android.content.Context
import android.provider.Settings

/**
 * OriginOS 7「界面质感」三档与关闭状态枚举。
 * 对标系统设置 `Settings.Secure["vivo_textures_effects_state"]`：
 * - `0` = [REAL]（真实，高光学折射 + 轻模糊）
 * - `1` = [NATURAL]（自然，默认平衡折射与可读性）
 * - `2` = [SOFT]（柔和，关闭折射退回纯模糊）
 */
enum class OrangeTexturedTier(val settingValue: Int, val displayName: String) {
    REAL(0, "真实"),
    NATURAL(1, "自然"),
    SOFT(2, "柔和"),
    OFF(-1, "关闭");

    companion object {
        fun fromSettingValue(value: Int): OrangeTexturedTier = when (value) {
            -1 -> OFF
            0 -> REAL
            1 -> NATURAL
            2 -> SOFT
            else -> NATURAL
        }
    }
}

/**
 * 只读读取 OriginOS 系统「界面质感」设置；非 OriginOS 或无权限时安全回退为 [OrangeTexturedTier.NATURAL]。
 */
fun readSystemTexturedTier(context: Context): OrangeTexturedTier = runCatching {
    val raw = Settings.Secure.getInt(context.contentResolver, "vivo_textures_effects_state", 1)
    OrangeTexturedTier.fromSettingValue(raw)
}.getOrDefault(OrangeTexturedTier.NATURAL)

/**
 * 只读读取 OriginOS 系统「点触光感」开关状态；默认开启。
 */
fun readSystemTouchLightEnabled(context: Context): Boolean = runCatching {
    Settings.Secure.getInt(context.contentResolver, "vivo_touch_light_state", 1) != 0
}.getOrDefault(true)
