package com.origix.ui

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origix.core.haptics.OrigixHapticType
import com.origix.core.haptics.rememberOrigixHaptics
import com.origix.core.shape.G2RoundedCornerShape
import com.origix.core.theme.OrigixTheme
import android.graphics.Color as AndroidColor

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

/**
 * OriginOS 7 调色板组件（对标 MIUIX `ColorPicker`），支持 HSV 色相条、饱和度/明度微调与预设色块。
 */
@Composable
fun OrigixColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    presets: List<Color> = DefaultOriginPalette,
) {
    val colors = OrigixTheme.colors
    val haptics = rememberOrigixHaptics()
    val initialHsv = remember(color) {
        FloatArray(3).also { AndroidColor.colorToHSV(color.toArgb(), it) }
    }
    var hue by remember(color) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(color) { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember(color) { mutableFloatStateOf(initialHsv[2]) }

    fun emitColor(h: Float, s: Float, v: Float) {
        hue = h.coerceIn(0f, 360f)
        saturation = s.coerceIn(0f, 1f)
        brightness = v.coerceIn(0f, 1f)
        val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
        onColorChange(Color(argb))
    }

    val hexLabel = remember(color) {
        val rgb = color.toArgb() and 0x00FFFFFF
        "#%06X".format(rgb)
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
                style = OrigixTheme.typography.listTitle.merge(
                    TextStyle(color = colors.textPrimary, fontWeight = FontWeight.SemiBold),
                ),
                modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    val selected = (preset.toArgb() and 0xFFFFFF) == (color.toArgb() and 0xFFFFFF)
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(preset)
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) colors.textPrimary else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    haptics.perform(OrigixHapticType.Tick)
                                    val hsv = FloatArray(3)
                                    AndroidColor.colorToHSV(preset.toArgb(), hsv)
                                    emitColor(hsv[0], hsv[1], hsv[2])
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
            onFractionChange = { f -> emitColor(f * 360f, saturation, brightness) },
        )

        // 饱和度滑动条
        SpectrumSliderBar(
            fraction = saturation,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(AndroidColor.HSVToColor(floatArrayOf(hue, 0f, brightness))),
                    Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, brightness))),
                ),
            ),
            onFractionChange = { f -> emitColor(hue, f, brightness) },
        )

        // 明度滑动条
        SpectrumSliderBar(
            fraction = brightness,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Black,
                    Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, 1f))),
                ),
            ),
            onFractionChange = { f -> emitColor(hue, saturation, f) },
        )
    }
}

@Composable
private fun SpectrumSliderBar(
    fraction: Float,
    brush: Brush,
    onFractionChange: (Float) -> Unit,
) {
    val barShape = remember { G2RoundedCornerShape(10.dp) }
    val clamped = fraction.coerceIn(0f, 1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(barShape)
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    onFractionChange((pos.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onFractionChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            },
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(radius, radius),
        )
        val thumbRadius = size.height * 0.42f
        val thumbX = (thumbRadius + (size.width - thumbRadius * 2f) * clamped)
        val center = Offset(thumbX, size.height / 2f)
        drawCircle(
            color = Color.Black.copy(alpha = 0.25f),
            radius = thumbRadius + 1.dp.toPx(),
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
