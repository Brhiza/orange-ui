package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.orange.core.haptics.OrangeHapticType
import com.orange.core.haptics.rememberOrangeHaptics
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import kotlin.math.abs
import kotlin.math.roundToInt

private val DefaultOriginPalette = listOf(
    Color(0xFF0F77FF),
    Color(0xFF456FFF),
    Color(0xFF12B85A),
    Color(0xFFFF9500),
    Color(0xFFFF3636),
    Color(0xFF9B51E0),
    Color(0xFF00B4D8),
    Color(0xFFFF2D78),
)

internal fun orangeRgbToHsv(argb: Int): FloatArray {
    val r = ((argb ushr 16) and 0xFF) / 255f
    val g = ((argb ushr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val h = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val s = if (max == 0f) 0f else delta / max
    return floatArrayOf(h, s, max)
}

internal fun orangeHsvToArgb(h: Float, s: Float, v: Float, a: Float = 1f): Int {
    val hue = ((h % 360f) + 360f) % 360f
    val sat = s.coerceIn(0f, 1f)
    val bri = v.coerceIn(0f, 1f)
    val alpha = (a.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
    val c = bri * sat
    val x = c * (1f - abs(((hue / 60f) % 2f) - 1f))
    val m = bri - c
    val (r1, g1, b1) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val r = ((r1 + m) * 255f).roundToInt().coerceIn(0, 255)
    val g = ((g1 + m) * 255f).roundToInt().coerceIn(0, 255)
    val b = ((b1 + m) * 255f).roundToInt().coerceIn(0, 255)
    return (alpha shl 24) or (r shl 16) or (g shl 8) or b
}

/**
 * OriginOS 7 调色板组件（对标 MIUIX `ColorPicker`），支持 HSV 色相条、饱和度/明度微调、可选透明度条与换行预设色块。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrangeColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    presets: List<Color> = DefaultOriginPalette,
    showAlpha: Boolean = false,
) {
    val colors = OrangeTheme.colors
    val haptics = rememberOrangeHaptics()
    val latestOnColorChange by rememberUpdatedState(onColorChange)
    val incomingArgb = color.toArgb()

    val initialHsv = remember { orangeRgbToHsv(incomingArgb) }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember { mutableFloatStateOf(initialHsv[2]) }
    var alpha by remember { mutableFloatStateOf(color.alpha.coerceIn(0f, 1f)) }
    var lastEmittedArgb by remember { mutableIntStateOf(incomingArgb) }

    LaunchedEffect(incomingArgb) {
        if (incomingArgb != lastEmittedArgb) {
            val hsv = orangeRgbToHsv(incomingArgb)
            if (hsv[1] > 0.001f) {
                hue = hsv[0]
            }
            saturation = hsv[1]
            brightness = hsv[2]
            alpha = ((incomingArgb ushr 24) and 0xFF) / 255f
            lastEmittedArgb = incomingArgb
        }
    }

    fun emitColor(h: Float, s: Float, v: Float, a: Float = alpha) {
        hue = h.coerceIn(0f, 360f)
        saturation = s.coerceIn(0f, 1f)
        brightness = v.coerceIn(0f, 1f)
        alpha = a.coerceIn(0f, 1f)
        val argb = orangeHsvToArgb(hue, saturation, brightness, alpha)
        lastEmittedArgb = argb
        latestOnColorChange(Color(argb))
    }

    val hexLabel = remember(incomingArgb, showAlpha) {
        if (showAlpha) {
            "#%08X".format(incomingArgb)
        } else {
            "#%06X".format(incomingArgb and 0x00FFFFFF)
        }
    }
    val effectiveAlphaBrush = remember(hue, saturation, brightness) {
        Brush.horizontalGradient(
            listOf(
                Color(orangeHsvToArgb(hue, saturation, brightness, 0f)),
                Color(orangeHsvToArgb(hue, saturation, brightness, 1f)),
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, colors.divider, CircleShape),
            )
            Spacer(Modifier.width(10.dp))
            BasicText(
                text = hexLabel,
                style = OrangeTheme.typography.listTitle.merge(
                    TextStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
                ),
            )
        }

        if (presets.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.forEach { preset ->
                    val presetArgb = preset.toArgb()
                    val isSelected = if (showAlpha) {
                        presetArgb == incomingArgb
                    } else {
                        (presetArgb and 0xFFFFFF) == (incomingArgb and 0xFFFFFF)
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(preset)
                            .border(
                                width = if (isSelected) 2.dp else 0.5.dp,
                                color = if (isSelected) colors.textPrimary else colors.divider,
                                shape = CircleShape,
                            )
                            .semantics {
                                contentDescription = "#%06X".format(presetArgb and 0xFFFFFF)
                                selected = isSelected
                            }
                            .clickable(
                                role = Role.Button,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.perform(OrangeHapticType.Tick)
                                    val hsv = orangeRgbToHsv(presetArgb)
                                    val nextHue = if (hsv[1] > 0.001f) hsv[0] else hue
                                    val nextAlpha = if (showAlpha) preset.alpha else alpha
                                    emitColor(nextHue, hsv[1], hsv[2], nextAlpha)
                                },
                            ),
                    )
                }
            }
        }

        // 色相虹彩条
        SpectrumSliderBar(
            fraction = hue / 360f,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFFFF0000),
                    Color(0xFFFFFF00),
                    Color(0xFF00FF00),
                    Color(0xFF00FFFF),
                    Color(0xFF0000FF),
                    Color(0xFFFF00FF),
                    Color(0xFFFF0000),
                ),
            ),
            contentDescription = "色相",
            onFractionChange = { f -> emitColor(f * 360f, saturation, brightness) },
        )

        // 饱和度滑动条
        SpectrumSliderBar(
            fraction = saturation,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(orangeHsvToArgb(hue, 0f, brightness)),
                    Color(orangeHsvToArgb(hue, 1f, brightness)),
                ),
            ),
            contentDescription = "饱和度",
            onFractionChange = { f -> emitColor(hue, f, brightness) },
        )

        // 明度滑动条
        SpectrumSliderBar(
            fraction = brightness,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Black,
                    Color(orangeHsvToArgb(hue, saturation, 1f)),
                ),
            ),
            contentDescription = "明度",
            onFractionChange = { f -> emitColor(hue, saturation, f) },
        )

        if (showAlpha) {
            SpectrumSliderBar(
                fraction = alpha,
                brush = effectiveAlphaBrush,
                contentDescription = "透明度",
                showCheckerboard = true,
                onFractionChange = { f -> emitColor(hue, saturation, brightness, f) },
            )
        }
    }
}

@Composable
private fun SpectrumSliderBar(
    fraction: Float,
    brush: Brush,
    contentDescription: String,
    showCheckerboard: Boolean = false,
    onFractionChange: (Float) -> Unit,
) {
    val colors = OrangeTheme.colors
    val clamped = fraction.coerceIn(0f, 1f)
    val latestOnFractionChange by rememberUpdatedState(onFractionChange)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    if (size.width > 0) {
                        latestOnFractionChange((pos.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (size.width > 0) {
                        latestOnFractionChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
            },
    ) {
        val barTop = (size.height - 20.dp.toPx()).coerceAtLeast(0f) * 0.5f
        val barHeight = size.height - barTop * 2f
        val thumbPad = 2.dp.toPx()
        val trackW = (size.width - thumbPad * 2f).coerceAtLeast(1f)
        val radius = barHeight / 2f
        if (showCheckerboard) {
            val cell = (barHeight * 0.5f).coerceAtLeast(4f)
            var x = thumbPad
            var col = 0
            while (x < thumbPad + trackW) {
                var row = 0
                var y = barTop
                while (y < barTop + barHeight) {
                    val isLight = (row + col) % 2 == 0
                    drawRect(
                        color = if (isLight) Color(0xFFDCDCE0) else Color(0xFF9C9CA4),
                        topLeft = Offset(x, y),
                        size = Size(minOf(cell, thumbPad + trackW - x), minOf(cell, barTop + barHeight - y)),
                    )
                    y += cell
                    row++
                }
                x += cell
                col++
            }
        }
        drawRoundRect(
            brush = brush,
            topLeft = Offset(thumbPad, barTop),
            size = Size(trackW, barHeight),
            cornerRadius = CornerRadius(radius, radius),
        )
        drawRoundRect(
            color = colors.divider,
            topLeft = Offset(thumbPad, barTop),
            size = Size(trackW, barHeight),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = 0.75.dp.toPx()),
        )
        val thumbRadius = (barHeight * 0.44f).coerceAtLeast(4f)
        val thumbX = thumbPad + thumbRadius + (trackW - thumbRadius * 2f).coerceAtLeast(0f) * clamped
        val center = Offset(thumbX, size.height / 2f)
        drawCircle(
            color = Color.Black.copy(alpha = 0.28f),
            radius = thumbRadius + 1.2.dp.toPx(),
            center = center,
        )
        drawCircle(
            color = Color.White,
            radius = thumbRadius,
            center = center,
            style = Stroke(width = 2.5.dp.toPx()),
        )
    }
}
