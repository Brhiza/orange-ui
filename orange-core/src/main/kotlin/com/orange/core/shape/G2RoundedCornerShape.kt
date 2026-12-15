package com.orange.core.shape

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class G2CornerMode {
    STANDARD,
    SMALL,
    NORMAL_ROUND_RECT,
}

internal data class G2CornerMetrics(
    val mode: G2CornerMode,
    val effectiveRadius: Float,
    val smoothRadius: Float,
    val rectLineShort: Float,
    val rectLineLong: Float,
    val controlX: Float,
    val controlY: Float,
)

private val COS_25 = cos(Math.toRadians(25.0)).toFloat()
private val SIN_25 = sin(Math.toRadians(25.0)).toFloat()

/**
 * 计算 OriginOS 7 G2 连续曲率平滑圆角的几何控制参数。
 * 规则：25° 切入三阶贝塞尔 + 40° 中心圆弧。
 */
internal fun computeG2CornerMetrics(
    width: Float,
    height: Float,
    radius: Float,
): G2CornerMetrics {
    val minSide = min(width, height)
    if (radius <= 0f || minSide <= 0f) {
        return G2CornerMetrics(G2CornerMode.NORMAL_ROUND_RECT, 0f, 0f, 0f, 0f, 0f, 0f)
    }
    if (radius * 2.2f > minSide) {
        val clamped = min(radius, minSide / 2f)
        return G2CornerMetrics(G2CornerMode.NORMAL_ROUND_RECT, clamped, clamped, 0f, 0f, 0f, 0f)
    }
    val isStandard = minSide > radius * 2.6f
    val smoothRadius = radius * (if (isStandard) 1.3f else 1.1f)
    val controlX = radius * (if (isStandard) -0.013f else -0.008f)
    val controlY = radius * (if (isStandard) 0.61f else 0.40f)
    val rectLineShort = radius - radius * COS_25
    val rectLineLong = radius - radius * SIN_25
    return G2CornerMetrics(
        mode = if (isStandard) G2CornerMode.STANDARD else G2CornerMode.SMALL,
        effectiveRadius = radius,
        smoothRadius = smoothRadius,
        rectLineShort = rectLineShort,
        rectLineLong = rectLineLong,
        controlX = controlX,
        controlY = controlY,
    )
}

/**
 * OriginOS 7 G2 连续曲率平滑圆角 [CornerBasedShape]。
 */
@Immutable
class G2RoundedCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    constructor(size: CornerSize) : this(size, size, size, size)
    constructor(radius: Dp) : this(CornerSize(radius))
    constructor(
        topStart: Dp,
        topEnd: Dp,
        bottomEnd: Dp,
        bottomStart: Dp,
    ) : this(CornerSize(topStart), CornerSize(topEnd), CornerSize(bottomEnd), CornerSize(bottomStart))

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        val tl = if (layoutDirection == LayoutDirection.Ltr) topStart else topEnd
        val tr = if (layoutDirection == LayoutDirection.Ltr) topEnd else topStart
        val br = if (layoutDirection == LayoutDirection.Ltr) bottomEnd else bottomStart
        val bl = if (layoutDirection == LayoutDirection.Ltr) bottomStart else bottomEnd

        if (tl + tr + br + bl <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        val uniform = maxOf(tl, tr, br, bl)
        val metrics = computeG2CornerMetrics(size.width, size.height, uniform)
        if (metrics.mode == G2CornerMode.NORMAL_ROUND_RECT) {
            return Outline.Rounded(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    topLeftCornerRadius = androidx.compose.ui.geometry.CornerRadius(min(tl, metrics.effectiveRadius)),
                    topRightCornerRadius = androidx.compose.ui.geometry.CornerRadius(min(tr, metrics.effectiveRadius)),
                    bottomRightCornerRadius = androidx.compose.ui.geometry.CornerRadius(min(br, metrics.effectiveRadius)),
                    bottomLeftCornerRadius = androidx.compose.ui.geometry.CornerRadius(min(bl, metrics.effectiveRadius)),
                ),
            )
        }
        val path = buildG2Path(
            width = size.width,
            height = size.height,
            tl = computeG2CornerMetrics(size.width, size.height, tl),
            tr = computeG2CornerMetrics(size.width, size.height, tr),
            br = computeG2CornerMetrics(size.width, size.height, br),
            bl = computeG2CornerMetrics(size.width, size.height, bl),
        )
        return Outline.Generic(path)
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = G2RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is G2RoundedCornerShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        return result
    }
}

/**
 * 仅顶部带 G2 平滑圆角（常用于 BottomSheet 弹窗）。
 */
fun G2TopRoundedCornerShape(radius: Dp): G2RoundedCornerShape = G2RoundedCornerShape(
    topStart = CornerSize(radius),
    topEnd = CornerSize(radius),
    bottomEnd = ZeroCornerSize,
    bottomStart = ZeroCornerSize,
)

private fun buildG2Path(
    width: Float,
    height: Float,
    tl: G2CornerMetrics,
    tr: G2CornerMetrics,
    br: G2CornerMetrics,
    bl: G2CornerMetrics,
): Path = Path().apply {
    // 顶部起笔（顺时针）
    if (tl.effectiveRadius > 0f) {
        moveTo(0f, tl.smoothRadius)
        cubicTo(
            0f, tl.smoothRadius - tl.controlY,
            tl.rectLineShort - tl.controlX, tl.rectLineLong,
            tl.rectLineShort, tl.rectLineLong,
        )
        arcTo(
            rect = Rect(0f, 0f, tl.effectiveRadius * 2f, tl.effectiveRadius * 2f),
            startAngleDegrees = 205f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            tl.rectLineLong, tl.rectLineShort - tl.controlX,
            tl.smoothRadius - tl.controlY, 0f,
            tl.smoothRadius, 0f,
        )
    } else {
        moveTo(0f, 0f)
    }

    // 右上角
    if (tr.effectiveRadius > 0f) {
        lineTo(width - tr.smoothRadius, 0f)
        cubicTo(
            width - tr.smoothRadius + tr.controlY, 0f,
            width - tr.rectLineLong, tr.rectLineShort - tr.controlX,
            width - tr.rectLineLong, tr.rectLineShort,
        )
        arcTo(
            rect = Rect(width - tr.effectiveRadius * 2f, 0f, width, tr.effectiveRadius * 2f),
            startAngleDegrees = 295f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            width - tr.rectLineShort + tr.controlX, tr.rectLineLong,
            width, tr.smoothRadius - tr.controlY,
            width, tr.smoothRadius,
        )
    } else {
        lineTo(width, 0f)
    }

    // 右下角
    if (br.effectiveRadius > 0f) {
        lineTo(width, height - br.smoothRadius)
        cubicTo(
            width, height - br.smoothRadius + br.controlY,
            width - br.rectLineShort + br.controlX, height - br.rectLineLong,
            width - br.rectLineShort, height - br.rectLineLong,
        )
        arcTo(
            rect = Rect(width - br.effectiveRadius * 2f, height - br.effectiveRadius * 2f, width, height),
            startAngleDegrees = 25f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            width - br.rectLineLong, height - br.rectLineShort + br.controlX,
            width - br.smoothRadius + br.controlY, height,
            width - br.smoothRadius, height,
        )
    } else {
        lineTo(width, height)
    }

    // 左下角
    if (bl.effectiveRadius > 0f) {
        lineTo(bl.smoothRadius, height)
        cubicTo(
            bl.smoothRadius - bl.controlY, height,
            bl.rectLineLong, height - bl.rectLineShort + bl.controlX,
            bl.rectLineLong, height - bl.rectLineShort,
        )
        arcTo(
            rect = Rect(0f, height - bl.effectiveRadius * 2f, bl.effectiveRadius * 2f, height),
            startAngleDegrees = 115f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            bl.rectLineShort - bl.controlX, height - bl.rectLineLong,
            0f, height - bl.smoothRadius + bl.controlY,
            0f, height - bl.smoothRadius,
        )
    } else {
        lineTo(0f, height)
    }

    close()
}
