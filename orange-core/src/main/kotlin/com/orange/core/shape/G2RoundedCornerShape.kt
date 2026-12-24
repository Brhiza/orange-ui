package com.orange.core.shape

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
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
    val tangentDx: Float,
    val tangentDy: Float,
    val controlY: Float,
)

private val COS_25 = cos(Math.toRadians(25.0)).toFloat()
private val SIN_25 = sin(Math.toRadians(25.0)).toFloat()

/**
 * 计算 OriginOS 7 平滑圆角几何控制参数（$G^1$ 切线连续近似 G2 视觉观感）。
 * 规则：25° 切入三阶贝塞尔（控制点严格沿圆弧端点切线方向）+ 40° 中心圆弧，消除接缝折返尖点；
 * 注：端点曲率存在小幅跃变，属 $G^1$ 切线连续而非严格 $G^2$ 曲率连续。
 */
internal fun computeG2CornerMetrics(
    width: Float,
    height: Float,
    radius: Float,
): G2CornerMetrics {
    val minSide = min(width, height)
    if (radius <= 0f || minSide <= 0f) {
        return G2CornerMetrics(G2CornerMode.NORMAL_ROUND_RECT, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
    }
    if (radius * 2.2f > minSide) {
        val clamped = min(radius, minSide / 2f)
        return G2CornerMetrics(G2CornerMode.NORMAL_ROUND_RECT, clamped, clamped, 0f, 0f, 0f, 0f, 0f)
    }
    val isStandard = minSide > radius * 2.6f
    val smoothRadius = radius * (if (isStandard) 1.3f else 1.1f)
    val tangentLen = radius * (if (isStandard) 0.22f else 0.14f)
    val controlY = radius * (if (isStandard) 0.42f else 0.26f)
    val tangentDx = tangentLen * SIN_25
    val tangentDy = tangentLen * COS_25
    val rectLineShort = radius - radius * COS_25
    val rectLineLong = radius - radius * SIN_25
    return G2CornerMetrics(
        mode = if (isStandard) G2CornerMode.STANDARD else G2CornerMode.SMALL,
        effectiveRadius = radius,
        smoothRadius = smoothRadius,
        rectLineShort = rectLineShort,
        rectLineLong = rectLineLong,
        tangentDx = tangentDx,
        tangentDy = tangentDy,
        controlY = controlY,
    )
}

internal fun scaleG2Corners(
    width: Float,
    height: Float,
    tlRaw: Float,
    trRaw: Float,
    brRaw: Float,
    blRaw: Float,
): FloatArray {
    var scale = 1f
    if (tlRaw + trRaw > width && tlRaw + trRaw > 0f) scale = min(scale, width / (tlRaw + trRaw))
    if (blRaw + brRaw > width && blRaw + brRaw > 0f) scale = min(scale, width / (blRaw + brRaw))
    if (tlRaw + blRaw > height && tlRaw + blRaw > 0f) scale = min(scale, height / (tlRaw + blRaw))
    if (trRaw + brRaw > height && trRaw + brRaw > 0f) scale = min(scale, height / (trRaw + brRaw))
    return floatArrayOf(tlRaw * scale, trRaw * scale, brRaw * scale, blRaw * scale)
}

/**
 * OriginOS 7 平滑圆角 [CornerBasedShape]（$G^1$ 切线连续三阶贝塞尔 + 圆弧近似 G2 观感）。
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
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect.Zero)
        }
        val tlRaw = (if (layoutDirection == LayoutDirection.Ltr) topStart else topEnd).coerceAtLeast(0f)
        val trRaw = (if (layoutDirection == LayoutDirection.Ltr) topEnd else topStart).coerceAtLeast(0f)
        val brRaw = (if (layoutDirection == LayoutDirection.Ltr) bottomEnd else bottomStart).coerceAtLeast(0f)
        val blRaw = (if (layoutDirection == LayoutDirection.Ltr) bottomStart else bottomEnd).coerceAtLeast(0f)

        if (tlRaw + trRaw + brRaw + blRaw <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }

        // 按相邻边长比例缩减，避免单个大圆角被其他零圆角错误截断
        val scaled = scaleG2Corners(size.width, size.height, tlRaw, trRaw, brRaw, blRaw)
        val tl = scaled[0]
        val tr = scaled[1]
        val br = scaled[2]
        val bl = scaled[3]

        val tlM = computeG2CornerMetrics(size.width, size.height, tl)
        val trM = computeG2CornerMetrics(size.width, size.height, tr)
        val brM = computeG2CornerMetrics(size.width, size.height, br)
        val blM = computeG2CornerMetrics(size.width, size.height, bl)

        val smoothOverflow = (tlM.smoothRadius + trM.smoothRadius > size.width) ||
            (blM.smoothRadius + brM.smoothRadius > size.width) ||
            (tlM.smoothRadius + blM.smoothRadius > size.height) ||
            (trM.smoothRadius + brM.smoothRadius > size.height)
        val anyNormalFallback = (tl > 0f && tlM.mode == G2CornerMode.NORMAL_ROUND_RECT) ||
            (tr > 0f && trM.mode == G2CornerMode.NORMAL_ROUND_RECT) ||
            (br > 0f && brM.mode == G2CornerMode.NORMAL_ROUND_RECT) ||
            (bl > 0f && blM.mode == G2CornerMode.NORMAL_ROUND_RECT)

        if (smoothOverflow || anyNormalFallback) {
            return Outline.Rounded(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    topLeftCornerRadius = CornerRadius(tl),
                    topRightCornerRadius = CornerRadius(tr),
                    bottomRightCornerRadius = CornerRadius(br),
                    bottomLeftCornerRadius = CornerRadius(bl),
                ),
            )
        }

        val path = buildG2Path(
            width = size.width,
            height = size.height,
            tl = tlM,
            tr = trM,
            br = brM,
            bl = blM,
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
    // 左上角（顺时针）
    if (tl.effectiveRadius > 0f) {
        moveTo(0f, tl.smoothRadius)
        cubicTo(
            0f, tl.smoothRadius - tl.controlY,
            tl.rectLineShort - tl.tangentDx, tl.rectLineLong + tl.tangentDy,
            tl.rectLineShort, tl.rectLineLong,
        )
        arcTo(
            rect = Rect(0f, 0f, tl.effectiveRadius * 2f, tl.effectiveRadius * 2f),
            startAngleDegrees = 205f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            tl.rectLineLong + tl.tangentDy, tl.rectLineShort - tl.tangentDx,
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
            width - tr.rectLineLong - tr.tangentDy, tr.rectLineShort - tr.tangentDx,
            width - tr.rectLineLong, tr.rectLineShort,
        )
        arcTo(
            rect = Rect(width - tr.effectiveRadius * 2f, 0f, width, tr.effectiveRadius * 2f),
            startAngleDegrees = 295f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            width - tr.rectLineShort + tr.tangentDx, tr.rectLineLong + tr.tangentDy,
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
            width - br.rectLineShort + br.tangentDx, height - br.rectLineLong - br.tangentDy,
            width - br.rectLineShort, height - br.rectLineLong,
        )
        arcTo(
            rect = Rect(width - br.effectiveRadius * 2f, height - br.effectiveRadius * 2f, width, height),
            startAngleDegrees = 25f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            width - br.rectLineLong - br.tangentDy, height - br.rectLineShort + br.tangentDx,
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
            bl.rectLineLong + bl.tangentDy, height - bl.rectLineShort + bl.tangentDx,
            bl.rectLineLong, height - bl.rectLineShort,
        )
        arcTo(
            rect = Rect(0f, height - bl.effectiveRadius * 2f, bl.effectiveRadius * 2f, height),
            startAngleDegrees = 115f,
            sweepAngleDegrees = 40f,
            forceMoveTo = false,
        )
        cubicTo(
            bl.rectLineShort - bl.tangentDx, height - bl.rectLineLong - bl.tangentDy,
            0f, height - bl.smoothRadius + bl.controlY,
            0f, height - bl.smoothRadius,
        )
    } else {
        lineTo(0f, height)
    }

    close()
}
