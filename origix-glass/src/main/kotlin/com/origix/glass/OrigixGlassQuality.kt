package com.origix.glass

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 液态玻璃采样分辨率与性能档位，用于平衡光学画质与高刷帧率稳定性：
 * - [High]：`1.0x` 全分辨率采样 + 完整 AGSL 折射与高光；
 * - [Balanced]：`0.75x` 降采样离屏缓存，兼顾折射质感与 120Hz 负载；
 * - [LowPower]：`0.50x` 降采样且自动关闭高开销光学折射，保留模糊与高光边框。
 */
@Immutable
enum class OrigixGlassQuality(
    val displayName: String,
    val captureScale: Float,
) {
    High("高画质", 1.0f),
    Balanced("均衡", 0.75f),
    LowPower("省电", 0.50f),
}

val LocalOrigixGlassQuality = staticCompositionLocalOf { OrigixGlassQuality.High }
