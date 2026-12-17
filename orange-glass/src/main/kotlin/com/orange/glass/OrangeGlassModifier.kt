package com.orange.glass

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.orange.core.theme.LocalOrangeIsDark
import com.orange.core.theme.LocalOrangeTexturedTier
import com.orange.core.theme.OrangeTexturedTier
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * 为组件应用 OriginOS 7 液态玻璃材质（基于 `Modifier.Node`，零 `composed` 重组开销）。
 * - API 33+、同窗背景源存在且 [useLiveBackdrop] 为 true：实时截取背景层并执行模糊 + 缓存的 AGSL 折射。
 * - [OrangeTexturedTier.SOFT]：关闭折射，保留实时模糊与遮罩。
 * - 独立窗口（`useLiveBackdrop = false`）、`< API 33` 或 [OrangeTexturedTier.OFF]：自动降级为通透磨砂底色 + 高光边框。
 * - 支持通过 [quality]（默认读 [LocalOrangeGlassQuality]）调整降采样与省电策略，以及通过 [interactiveSpecular] 开启跟手边缘高光。
 */
fun Modifier.orangeGlass(
    level: OrangeGlassLevel = OrangeGlassLevel.L1,
    shape: Shape,
    cornerRadius: Dp = 12.dp,
    backdropState: OrangeGlassBackdropState? = null,
    tier: OrangeTexturedTier? = null,
    enabled: Boolean = true,
    useLiveBackdrop: Boolean = true,
    intensity: Float = 1f,
    quality: OrangeGlassQuality? = null,
    interactiveSpecular: Boolean = false,
): Modifier = this
    .clip(shape)
    .then(
        OrangeGlassElement(
            level = level,
            shape = shape,
            cornerRadius = cornerRadius,
            backdropState = backdropState,
            tier = tier,
            enabled = enabled,
            useLiveBackdrop = useLiveBackdrop,
            intensity = intensity,
            quality = quality,
            interactiveSpecular = interactiveSpecular,
        ),
    )

/**
 * 随滚动进度 [progress]（`0f..1f`）渐显的液态玻璃材质，适用于顶栏等滚动吸顶容器。
 */
fun Modifier.orangeProgressiveGlass(
    progress: Float,
    level: OrangeGlassLevel = OrangeGlassLevel.L1,
    shape: Shape = RectangleShape,
    cornerRadius: Dp = 0.dp,
    backdropState: OrangeGlassBackdropState? = null,
    tier: OrangeTexturedTier? = null,
): Modifier = orangeGlass(
    level = level,
    shape = shape,
    cornerRadius = cornerRadius,
    backdropState = backdropState,
    tier = tier,
    enabled = true,
    useLiveBackdrop = true,
    intensity = progress.coerceIn(0f, 1f),
)

private data class OrangeGlassElement(
    val level: OrangeGlassLevel,
    val shape: Shape,
    val cornerRadius: Dp,
    val backdropState: OrangeGlassBackdropState?,
    val tier: OrangeTexturedTier?,
    val enabled: Boolean,
    val useLiveBackdrop: Boolean,
    val intensity: Float,
    val quality: OrangeGlassQuality?,
    val interactiveSpecular: Boolean,
) : ModifierNodeElement<OrangeGlassNode>() {
    override fun create(): OrangeGlassNode = OrangeGlassNode(
        level = level,
        shape = shape,
        cornerRadius = cornerRadius,
        backdropState = backdropState,
        tier = tier,
        enabled = enabled,
        useLiveBackdrop = useLiveBackdrop,
        intensity = intensity,
        quality = quality,
        interactiveSpecular = interactiveSpecular,
    )

    override fun update(node: OrangeGlassNode) {
        node.updateParams(
            level = level,
            shape = shape,
            cornerRadius = cornerRadius,
            backdropState = backdropState,
            tier = tier,
            enabled = enabled,
            useLiveBackdrop = useLiveBackdrop,
            intensity = intensity,
            quality = quality,
            interactiveSpecular = interactiveSpecular,
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "orangeGlass"
        properties["level"] = level
        properties["cornerRadius"] = cornerRadius
        properties["enabled"] = enabled
        properties["useLiveBackdrop"] = useLiveBackdrop
        properties["intensity"] = intensity
        properties["quality"] = quality
        properties["interactiveSpecular"] = interactiveSpecular
    }
}

private class OrangeGlassNode(
    private var level: OrangeGlassLevel,
    private var shape: Shape,
    private var cornerRadius: Dp,
    private var backdropState: OrangeGlassBackdropState?,
    private var tier: OrangeTexturedTier?,
    private var enabled: Boolean,
    private var useLiveBackdrop: Boolean,
    private var intensity: Float,
    private var quality: OrangeGlassQuality?,
    private var interactiveSpecular: Boolean,
) : DelegatingNode(),
    CompositionLocalConsumerModifierNode,
    GlobalPositionAwareModifierNode,
    PointerInputModifierNode,
    DrawModifierNode {

    private var widgetOffsetInWindow: Offset = Offset.Zero
    private var pointerOffset: Offset = Offset.Zero
    private val pointerGlowAnim = Animatable(0f)
    private var captureLayer: GraphicsLayer? = null
    private val effectCache: OrangeGlassEffectCache? =
        if (Build.VERSION.SDK_INT >= 33) OrangeGlassEffectCache() else null

    private val pointerNode = delegate(
        SuspendingPointerInputModifierNode {
            awaitPointerEventScope {
                while (true) {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!enabled || !interactiveSpecular) continue
                    pointerOffset = down.position
                    coroutineScope.launch {
                        pointerGlowAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 900f),
                        )
                    }
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        val active = event.changes.firstOrNull { it.pressed } ?: event.changes.firstOrNull()
                        if (active != null && active.position != pointerOffset) {
                            pointerOffset = active.position
                            invalidateDraw()
                        }
                    } while (event.changes.any { it.pressed })
                    coroutineScope.launch {
                        pointerGlowAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 360f),
                        )
                    }
                }
            }
        },
    )

    override fun onAttach() {
        if (captureLayer == null) {
            captureLayer = requireGraphicsContext().createGraphicsLayer()
        }
    }

    override fun onDetach() {
        captureLayer?.let { layer ->
            requireGraphicsContext().releaseGraphicsLayer(layer)
        }
        captureLayer = null
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (interactiveSpecular && enabled) {
            pointerNode.onPointerEvent(pointerEvent, pass, bounds)
        }
    }

    override fun onCancelPointerInput() {
        pointerNode.onCancelPointerInput()
        if (isAttached && pointerGlowAnim.value > 0f) {
            coroutineScope.launch { pointerGlowAnim.snapTo(0f) }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val pos = coordinates.positionInWindow()
        if (pos.x.isFinite() && pos.y.isFinite() && pos != widgetOffsetInWindow) {
            widgetOffsetInWindow = pos
            invalidateDraw()
        }
    }

    fun updateParams(
        level: OrangeGlassLevel,
        shape: Shape,
        cornerRadius: Dp,
        backdropState: OrangeGlassBackdropState?,
        tier: OrangeTexturedTier?,
        enabled: Boolean,
        useLiveBackdrop: Boolean,
        intensity: Float,
        quality: OrangeGlassQuality?,
        interactiveSpecular: Boolean,
    ) {
        val changed = this.level != level ||
            this.shape != shape ||
            this.cornerRadius != cornerRadius ||
            this.backdropState != backdropState ||
            this.tier != tier ||
            this.enabled != enabled ||
            this.useLiveBackdrop != useLiveBackdrop ||
            this.intensity != intensity ||
            this.quality != quality ||
            this.interactiveSpecular != interactiveSpecular
        this.level = level
        this.shape = shape
        this.cornerRadius = cornerRadius
        this.backdropState = backdropState
        this.tier = tier
        this.enabled = enabled
        this.useLiveBackdrop = useLiveBackdrop
        this.intensity = intensity
        this.quality = quality
        this.interactiveSpecular = interactiveSpecular
        if (changed) {
            if ((!enabled || !interactiveSpecular) && isAttached) {
                coroutineScope.launch { pointerGlowAnim.snapTo(0f) }
            }
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        if (!enabled) {
            drawContent()
            return
        }
        val alpha = intensity.coerceIn(0f, 1f)
        if (alpha <= 0.01f) {
            drawContent()
            return
        }

        val activeBackdrop = if (useLiveBackdrop && !currentValueOf(LocalOrangeRecordingSubtree)) {
            backdropState ?: currentValueOf(LocalOrangeGlassBackdrop)
        } else {
            null
        }
        val activeTier = tier ?: currentValueOf(LocalOrangeTexturedTier)
        val activeQuality = quality ?: currentValueOf(LocalOrangeGlassQuality)
        val effectiveTier = if (activeQuality == OrangeGlassQuality.LowPower && activeTier != OrangeTexturedTier.OFF) {
            OrangeTexturedTier.SOFT
        } else {
            activeTier
        }
        val isDark = currentValueOf(LocalOrangeIsDark)
        val spec = OrangeGlassSpecs.resolve(level, effectiveTier, isDark)
        val layer = captureLayer
        val glow = if (interactiveSpecular) pointerGlowAnim.value else 0f

        var drewLive = false
        if (Build.VERSION.SDK_INT >= 33 &&
            effectCache != null &&
            layer != null &&
            !layer.isReleased &&
            activeBackdrop != null &&
            activeBackdrop.hasRecorded &&
            !activeBackdrop.graphicsLayer.isReleased &&
            activeBackdrop.recordingDepth == 0 &&
            effectiveTier != OrangeTexturedTier.OFF &&
            size.width > 2f &&
            size.height > 2f
        ) {
            val captureScale = activeQuality.captureScale
            val dx = widgetOffsetInWindow.x - activeBackdrop.sourceOffsetInWindow.x
            val dy = widgetOffsetInWindow.y - activeBackdrop.sourceOffsetInWindow.y
            val scaledW = (size.width * captureScale).roundToInt()
            val scaledH = (size.height * captureScale).roundToInt()
            if (dx.isFinite() && dy.isFinite() && scaledW in 1..4096 && scaledH in 1..4096) {
                val renderScaleX = scaledW.toFloat() / size.width
                val renderScaleY = scaledH.toFloat() / size.height
                val blurPx = (spec.blurRadiusDp.dp.toPx() * captureScale).coerceAtLeast(1f)
                val rangePx = spec.refractionRangeDp.dp.toPx() * captureScale
                val radiusPx = cornerRadius.toPx() * captureScale
                val targetEffect = runCatching {
                    effectCache.getOrCreate(
                        spec = spec,
                        widthPx = scaledW.toFloat(),
                        heightPx = scaledH.toFloat(),
                        cornerRadiusPx = radiusPx,
                        blurPx = blurPx,
                        refractionRangePx = rangePx,
                        intensity = alpha,
                        pointerX = pointerOffset.x * renderScaleX,
                        pointerY = pointerOffset.y * renderScaleY,
                        pointerGlow = glow,
                        strokeScale = captureScale,
                    )
                }.getOrNull()
                if (targetEffect != null) {
                    layer.record(size = IntSize(scaledW, scaledH)) {
                        scale(scaleX = renderScaleX, scaleY = renderScaleY, pivot = Offset.Zero) {
                            translate(-dx, -dy) {
                                drawLayer(activeBackdrop.graphicsLayer)
                            }
                        }
                    }
                    if (layer.renderEffect !== targetEffect) {
                        layer.renderEffect = targetEffect
                    }
                    layer.alpha = alpha
                    scale(scaleX = 1f / renderScaleX, scaleY = 1f / renderScaleY, pivot = Offset.Zero) {
                        drawLayer(layer)
                    }
                    if (effectiveTier == OrangeTexturedTier.SOFT) {
                        drawRect(spec.mask1.color.copy(alpha = spec.mask1.opacity * alpha))
                        drawRect(spec.mask2.color.copy(alpha = spec.mask2.opacity * 0.45f * alpha))
                        if (glow > 0.01f) {
                            drawOutline(
                                outline = shape.createOutline(size, layoutDirection, this),
                                brush = Brush.radialGradient(
                                    listOf(Color.White.copy(alpha = glow * alpha * 0.24f), Color.Transparent),
                                    center = pointerOffset,
                                    radius = size.maxDimension * 0.65f,
                                ),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                    drewLive = true
                }
            }
        }
        if (!drewLive) {
            val isFlatBar = shape == RectangleShape && cornerRadius <= 0.dp
            if (isFlatBar) {
                val baseSurface = if (isDark) Color(0xEB0A0A0C) else Color(0xECF2F2F5)
                drawRect(baseSurface.copy(alpha = baseSurface.alpha * alpha))
            } else {
                val baseSurface = if (isDark) Color(0xD92C2C2E) else Color(0xD9F7F7FA)
                drawRect(baseSurface.copy(alpha = baseSurface.alpha * alpha))
                val outline = shape.createOutline(size, layoutDirection, this)
                val sheenAlpha = (if (isDark) 0.16f else 0.42f) * alpha
                drawOutline(
                    outline = outline,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = sheenAlpha),
                            Color.Transparent,
                        ),
                    ),
                )
                val borderColor = if (isDark) Color(0x26FFFFFF) else Color(0x14000000)
                drawOutline(
                    outline = outline,
                    color = borderColor.copy(alpha = borderColor.alpha * alpha),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }
        drawContent()
    }
}
