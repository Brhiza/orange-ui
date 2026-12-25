package com.orange.glass

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.orange.core.theme.LocalOrangeIsDark
import com.orange.core.theme.LocalOrangeTexturedTier
import com.orange.core.theme.OrangeTexturedTier
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal const val MAX_GLASS_CAPTURE_DIM_PX = 4096

internal data class GlassCaptureSize(
    val widthPx: Int,
    val heightPx: Int,
    val effectiveScaleX: Float,
    val effectiveScaleY: Float,
)

internal fun resolveGlassCaptureSize(
    widthPx: Float,
    heightPx: Float,
    requestedScale: Float,
    maxDimPx: Int = MAX_GLASS_CAPTURE_DIM_PX,
): GlassCaptureSize? {
    if (!widthPx.isFinite() || !heightPx.isFinite() || widthPx <= 2f || heightPx <= 2f) return null
    if (!requestedScale.isFinite() || requestedScale <= 0f) return null
    val safeMax = maxDimPx.coerceAtLeast(1)
    val rawMaxDim = maxOf(widthPx * requestedScale, heightPx * requestedScale)
    val clampedScale = if (rawMaxDim > safeMax.toFloat()) {
        requestedScale * (safeMax.toFloat() / rawMaxDim)
    } else {
        requestedScale
    }
    val scaledW = (widthPx * clampedScale).roundToInt().coerceIn(1, safeMax)
    val scaledH = (heightPx * clampedScale).roundToInt().coerceIn(1, safeMax)
    return GlassCaptureSize(
        widthPx = scaledW,
        heightPx = scaledH,
        effectiveScaleX = scaledW.toFloat() / widthPx,
        effectiveScaleY = scaledH.toFloat() / heightPx,
    )
}

internal data class GlassCaptureKey(
    val backdropIdentity: Any,
    val recordVersion: Long,
    val windowToken: Any?,
    val widthPx: Int,
    val heightPx: Int,
    val dx: Float,
    val dy: Float,
    val scaleX: Float,
    val scaleY: Float,
)

internal fun canReuseCapturedLayer(previous: GlassCaptureKey?, current: GlassCaptureKey): Boolean {
    if (previous == null) return false
    if (!current.dx.isFinite() || !current.dy.isFinite()) return false
    if (!current.scaleX.isFinite() || !current.scaleY.isFinite()) return false
    return previous.backdropIdentity === current.backdropIdentity &&
        previous.recordVersion == current.recordVersion &&
        isCompatibleWindowToken(previous.windowToken, current.windowToken) &&
        previous.widthPx == current.widthPx &&
        previous.heightPx == current.heightPx &&
        abs(previous.dx - current.dx) < 0.5f &&
        abs(previous.dy - current.dy) < 0.5f &&
        abs(previous.scaleX - current.scaleX) < 0.001f &&
        abs(previous.scaleY - current.scaleY) < 0.001f
}

internal fun shouldUseL4FastPath(spec: OrangeGlassSpec): Boolean =
    spec.level == OrangeGlassLevel.L4 && spec.mask1.opacity >= 0.95f

internal fun computeLowProgressAlphaRamp(intensity: Float): Float {
    val safeIntensity = sanitizeClampedUnit(intensity)
    val t = (safeIntensity / 0.15f).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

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
): Modifier = if (!enabled) {
    this
} else {
    this
        .clip(shape)
        .then(
            OrangeGlassElement(
                level = level,
                shape = shape,
                cornerRadius = cornerRadius,
                backdropState = backdropState,
                tier = tier,
                enabled = true,
                useLiveBackdrop = useLiveBackdrop,
                intensity = intensity,
                quality = quality,
                interactiveSpecular = interactiveSpecular,
            ),
        )
}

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

    private var widgetOffsetInWindow: Offset = Offset.Unspecified
    private var pointerOffset: Offset = Offset.Zero
    private var lastInvalidatedPointerOffset: Offset = Offset.Unspecified
    private var pointerGlowValue by mutableFloatStateOf(0f)
    private var glowJob: Job? = null
    private var captureLayer: GraphicsLayer? = null
    private var lastCapturedLayer: GraphicsLayer? = null
    private var lastCaptureKey: GlassCaptureKey? = null
    private var subscribedBackdrop: OrangeGlassBackdropState? = null
    private val onFirstBackdropRecorded: () -> Unit = {
        if (isAttached) invalidateDraw()
    }
    private val effectCache: OrangeGlassEffectCache? =
        if (Build.VERSION.SDK_INT >= 33) OrangeGlassEffectCache() else null
    private var pointerNode: SuspendingPointerInputModifierNode? = null

    // 复用轮廓、描边与渐变画刷，避免绘制阶段逐帧分配 Path / Stroke / Brush
    private var cachedOutlineShape: Shape? = null
    private var cachedOutlineSize: Size = Size.Unspecified
    private var cachedOutlineDir: LayoutDirection? = null
    private var cachedOutline: Outline? = null
    private var cachedStroke1Px: Float = -1f
    private var cachedStroke1: Stroke? = null
    private var cachedContourStrokePx: Float = -1f
    private var cachedContourStroke: Stroke? = null
    private var cachedGlowCenter: Offset = Offset.Unspecified
    private var cachedGlowRadius: Float = -1f
    private var cachedGlowBrush: Brush? = null
    private var cachedSheenDark: Boolean? = null
    private var cachedSheenBrush: Brush? = null

    private fun createPointerInputNode(): SuspendingPointerInputModifierNode =
        SuspendingPointerInputModifierNode {
            awaitPointerEventScope {
                while (true) {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!enabled || !interactiveSpecular) continue
                    pointerOffset = down.position
                    lastInvalidatedPointerOffset = down.position
                    animateGlowTo(target = 1f, stiffness = 900f, damping = 0.85f)
                    invalidateDraw()
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        val active = event.changes.firstOrNull { it.pressed } ?: event.changes.firstOrNull()
                        if (active != null && active.position != pointerOffset) {
                            pointerOffset = active.position
                            val last = lastInvalidatedPointerOffset
                            if (!last.isSpecified ||
                                abs(active.position.x - last.x) >= 2f ||
                                abs(active.position.y - last.y) >= 2f
                            ) {
                                lastInvalidatedPointerOffset = active.position
                                invalidateDraw()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    lastInvalidatedPointerOffset = Offset.Unspecified
                    animateGlowTo(target = 0f, stiffness = 360f, damping = 0.9f)
                }
            }
        }

    private fun animateGlowTo(target: Float, stiffness: Float, damping: Float) {
        val start = pointerGlowValue
        glowJob?.cancel()
        glowJob = coroutineScope.launch {
            AnimationState(initialValue = start).animateTo(
                targetValue = target,
                animationSpec = spring(dampingRatio = damping, stiffness = stiffness),
            ) {
                pointerGlowValue = value
            }
        }
    }

    private fun syncPointerNode() {
        val want = isAttached && enabled && interactiveSpecular
        val current = pointerNode
        if (want && current == null) {
            pointerNode = delegate(createPointerInputNode())
        } else if (!want && current != null) {
            undelegate(current)
            pointerNode = null
            lastInvalidatedPointerOffset = Offset.Unspecified
        }
    }

    private fun updateBackdropSubscription(target: OrangeGlassBackdropState?) {
        val current = subscribedBackdrop
        if (current === target) return
        current?.removeFirstRecordListener(onFirstBackdropRecorded)
        subscribedBackdrop = target
        target?.addFirstRecordListener(onFirstBackdropRecorded)
    }

    override fun onAttach() {
        if (captureLayer == null) {
            captureLayer = requireGraphicsContext().createGraphicsLayer()
        }
        syncPointerNode()
    }

    override fun onDetach() {
        updateBackdropSubscription(null)
        glowJob?.cancel()
        glowJob = null
        pointerGlowValue = 0f
        lastInvalidatedPointerOffset = Offset.Unspecified
        if (Build.VERSION.SDK_INT >= 33) {
            effectCache?.clear()
        }
        cachedOutlineShape = null
        cachedOutlineSize = Size.Unspecified
        cachedOutlineDir = null
        cachedOutline = null
        cachedGlowBrush = null
        cachedGlowCenter = Offset.Unspecified
        cachedGlowRadius = -1f
        cachedSheenBrush = null
        cachedSheenDark = null
        captureLayer?.let { layer ->
            requireGraphicsContext().releaseGraphicsLayer(layer)
        }
        captureLayer = null
        lastCapturedLayer = null
        lastCaptureKey = null
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        pointerNode?.onPointerEvent(pointerEvent, pass, bounds)
    }

    override fun onCancelPointerInput() {
        pointerNode?.onCancelPointerInput()
        lastInvalidatedPointerOffset = Offset.Unspecified
        if (isAttached && pointerGlowValue > 0f) {
            animateGlowTo(target = 0f, stiffness = 360f, damping = 0.9f)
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
            syncPointerNode()
            if (!enabled || !interactiveSpecular) {
                glowJob?.cancel()
                glowJob = null
                pointerGlowValue = 0f
            }
            invalidateDraw()
        }
    }

    private fun ContentDrawScope.getCachedOutline(): Outline {
        val existing = cachedOutline
        if (existing != null &&
            cachedOutlineShape === shape &&
            cachedOutlineSize == size &&
            cachedOutlineDir == layoutDirection
        ) {
            return existing
        }
        return shape.createOutline(size, layoutDirection, this).also {
            cachedOutlineShape = shape
            cachedOutlineSize = size
            cachedOutlineDir = layoutDirection
            cachedOutline = it
        }
    }

    private fun getCachedStroke(widthPx: Float, isContour: Boolean): Stroke {
        return if (isContour) {
            val existing = cachedContourStroke
            if (existing != null && abs(cachedContourStrokePx - widthPx) <= 0.01f) existing
            else Stroke(width = widthPx).also {
                cachedContourStrokePx = widthPx
                cachedContourStroke = it
            }
        } else {
            val existing = cachedStroke1
            if (existing != null && abs(cachedStroke1Px - widthPx) <= 0.01f) existing
            else Stroke(width = widthPx).also {
                cachedStroke1Px = widthPx
                cachedStroke1 = it
            }
        }
    }

    private fun getCachedGlowBrush(center: Offset, radius: Float): Brush {
        val existing = cachedGlowBrush
        if (existing != null && cachedGlowCenter == center && abs(cachedGlowRadius - radius) <= 1f) {
            return existing
        }
        return Brush.radialGradient(
            colors = listOf(Color.White, Color.Transparent),
            center = center,
            radius = radius.coerceAtLeast(1f),
        ).also {
            cachedGlowCenter = center
            cachedGlowRadius = radius
            cachedGlowBrush = it
        }
    }

    private fun getCachedSheenBrush(isDark: Boolean): Brush {
        val existing = cachedSheenBrush
        if (existing != null && cachedSheenDark == isDark) {
            return existing
        }
        val baseAlpha = if (isDark) 0.14f else 0.36f
        return Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = baseAlpha), Color.Transparent),
        ).also {
            cachedSheenDark = isDark
            cachedSheenBrush = it
        }
    }

    override fun ContentDrawScope.draw() {
        if (!enabled) {
            drawContent()
            return
        }
        val alpha = sanitizeClampedUnit(intensity)
        if (alpha <= 0.01f) {
            drawContent()
            return
        }

        val activeBackdrop = if (useLiveBackdrop && !currentValueOf(LocalOrangeRecordingSubtree)) {
            backdropState ?: currentValueOf(LocalOrangeGlassBackdrop)
        } else {
            null
        }
        val nodeWindowToken = currentValueOf(LocalView).windowToken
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
        val glow = if (interactiveSpecular) sanitizeClampedUnit(pointerGlowValue) else 0f

        updateBackdropSubscription(
            if (activeBackdrop != null && !activeBackdrop.hasRecorded) activeBackdrop else null,
        )

        var drewLive = false
        val hasValidOffsets = widgetOffsetInWindow.isSpecified &&
            activeBackdrop != null &&
            activeBackdrop.sourceOffsetInWindow.isSpecified
        if (Build.VERSION.SDK_INT >= 31 &&
            hasValidOffsets &&
            layer != null &&
            !layer.isReleased &&
            activeBackdrop.hasRecorded &&
            isCompatibleWindowToken(activeBackdrop.windowToken, nodeWindowToken) &&
            !activeBackdrop.graphicsLayer.isReleased &&
            activeBackdrop.recordingDepth == 0 &&
            OrangeGlassRecordingGuard.current() == 0 &&
            effectiveTier != OrangeTexturedTier.OFF &&
            size.width > 2f &&
            size.height > 2f
        ) {
            val l4FastPath = shouldUseL4FastPath(spec)
            val captureScale = if (l4FastPath) {
                minOf(activeQuality.captureScale, 0.5f)
            } else {
                activeQuality.captureScale
            }
            val dx = widgetOffsetInWindow.x - activeBackdrop.sourceOffsetInWindow.x
            val dy = widgetOffsetInWindow.y - activeBackdrop.sourceOffsetInWindow.y
            val captureSize = resolveGlassCaptureSize(
                widthPx = size.width,
                heightPx = size.height,
                requestedScale = captureScale,
            )
            if (dx.isFinite() && dy.isFinite() && captureSize != null) {
                val renderScaleX = captureSize.effectiveScaleX
                val renderScaleY = captureSize.effectiveScaleY
                val effectiveUniformScale = minOf(renderScaleX, renderScaleY)
                val scaledW = captureSize.widthPx
                val scaledH = captureSize.heightPx
                val blurPx = (sanitizeNonNegativeFinite(spec.blurRadiusDp.dp.toPx()) * effectiveUniformScale)
                    .coerceAtLeast(1f)
                val rangePx = sanitizeNonNegativeFinite(spec.refractionRangeDp.dp.toPx()) * effectiveUniformScale
                val topLeftPx: Float
                val topRightPx: Float
                val bottomRightPx: Float
                val bottomLeftPx: Float
                val currentShape = shape
                if (currentShape is CornerBasedShape) {
                    val ts = sanitizeNonNegativeFinite(currentShape.topStart.toPx(size, this)) * effectiveUniformScale
                    val te = sanitizeNonNegativeFinite(currentShape.topEnd.toPx(size, this)) * effectiveUniformScale
                    val be = sanitizeNonNegativeFinite(currentShape.bottomEnd.toPx(size, this)) * effectiveUniformScale
                    val bs = sanitizeNonNegativeFinite(currentShape.bottomStart.toPx(size, this)) * effectiveUniformScale
                    if (layoutDirection == LayoutDirection.Rtl) {
                        topLeftPx = te
                        topRightPx = ts
                        bottomRightPx = bs
                        bottomLeftPx = be
                    } else {
                        topLeftPx = ts
                        topRightPx = te
                        bottomRightPx = be
                        bottomLeftPx = bs
                    }
                } else {
                    val r = sanitizeNonNegativeFinite(cornerRadius.toPx()) * effectiveUniformScale
                    topLeftPx = r
                    topRightPx = r
                    bottomRightPx = r
                    bottomLeftPx = r
                }
                val refractionScale = (density / 3f).coerceIn(0.5f, 1.5f) * effectiveUniformScale
                val targetEffect = if (Build.VERSION.SDK_INT >= 33 && effectCache != null) {
                    runCatching {
                        effectCache.getOrCreate(
                            spec = spec,
                            widthPx = scaledW.toFloat(),
                            heightPx = scaledH.toFloat(),
                            topRightRadiusPx = clampCornerRadiusPx(topRightPx, scaledW.toFloat(), scaledH.toFloat()),
                            bottomRightRadiusPx = clampCornerRadiusPx(bottomRightPx, scaledW.toFloat(), scaledH.toFloat()),
                            topLeftRadiusPx = clampCornerRadiusPx(topLeftPx, scaledW.toFloat(), scaledH.toFloat()),
                            bottomLeftRadiusPx = clampCornerRadiusPx(bottomLeftPx, scaledW.toFloat(), scaledH.toFloat()),
                            blurPx = blurPx,
                            refractionRangePx = rangePx,
                            intensity = alpha,
                            pointerX = sanitizeFiniteFloat(pointerOffset.x * renderScaleX),
                            pointerY = sanitizeFiniteFloat(pointerOffset.y * renderScaleY),
                            pointerGlow = glow,
                            strokeScale = effectiveUniformScale,
                            refractionScale = refractionScale,
                            skipRefraction = l4FastPath,
                        )
                    }.getOrNull()
                } else {
                    runCatching {
                        val effectiveBlur = (sanitizeNonNegativeFinite(blurPx) * alpha).coerceAtLeast(1f)
                        AndroidRenderEffect.createBlurEffect(
                            effectiveBlur,
                            effectiveBlur,
                            Shader.TileMode.CLAMP,
                        ).asComposeRenderEffect()
                    }.getOrNull()
                }
                if (targetEffect != null) {
                    val useShaderAlpha = Build.VERSION.SDK_INT >= 33 && effectiveTier != OrangeTexturedTier.SOFT
                    val captureKey = GlassCaptureKey(
                        backdropIdentity = activeBackdrop,
                        recordVersion = activeBackdrop.recordVersion,
                        windowToken = nodeWindowToken,
                        widthPx = scaledW,
                        heightPx = scaledH,
                        dx = dx,
                        dy = dy,
                        scaleX = renderScaleX,
                        scaleY = renderScaleY,
                    )
                    if (lastCapturedLayer !== layer || !canReuseCapturedLayer(lastCaptureKey, captureKey)) {
                        layer.record(size = IntSize(scaledW, scaledH)) {
                            scale(scaleX = renderScaleX, scaleY = renderScaleY, pivot = Offset.Zero) {
                                translate(-dx, -dy) {
                                    drawLayer(activeBackdrop.graphicsLayer)
                                }
                            }
                        }
                        lastCapturedLayer = layer
                        lastCaptureKey = captureKey
                    }
                    if (layer.renderEffect !== targetEffect) {
                        layer.renderEffect = targetEffect
                    }
                    // Shader 内部已缩放 mask/lift/glow；低 progress(0..0.15) 时再用平滑透明度淡入防止透明底闪白/闪黑
                    layer.alpha = if (useShaderAlpha) computeLowProgressAlphaRamp(alpha) else alpha
                    scale(scaleX = 1f / renderScaleX, scaleY = 1f / renderScaleY, pivot = Offset.Zero) {
                        drawLayer(layer)
                    }
                    if (effectiveTier == OrangeTexturedTier.SOFT || Build.VERSION.SDK_INT < 33) {
                        if (spec.mask1.opacity > 0.001f) {
                            drawRect(spec.mask1.color.copy(alpha = spec.mask1.opacity * alpha))
                        }
                        if (spec.mask2.opacity > 0.001f) {
                            drawRect(spec.mask2.color.copy(alpha = spec.mask2.opacity * 0.45f * alpha))
                        }
                        if (spec.mask3.opacity > 0.001f) {
                            drawRect(spec.mask3.color.copy(alpha = spec.mask3.opacity * 0.35f * alpha))
                        }
                        val outline = getCachedOutline()
                        val strokeAlpha = (spec.innerLightIntensity * (if (isDark) 0.55f else 0.72f) * alpha)
                            .coerceIn(0f, 0.55f)
                        // 外层已 .clip(shape)，双倍 Stroke 线宽可补偿被裁剪的外半侧，呈现精确 1.dp 内描边
                        val innerStroke1 = getCachedStroke(1.dp.toPx() * 2f, isContour = false)
                        if (strokeAlpha > 0.01f) {
                            drawOutline(
                                outline = outline,
                                color = Color.White.copy(alpha = strokeAlpha),
                                style = innerStroke1,
                            )
                        }
                        if (glow > 0.01f) {
                            drawOutline(
                                outline = outline,
                                brush = getCachedGlowBrush(pointerOffset, size.maxDimension * 0.65f),
                                alpha = glow * alpha * 0.24f,
                                style = innerStroke1,
                            )
                        }
                    } else if (!(shape == RectangleShape && cornerRadius <= 0.dp)) {
                        // 为圆角悬浮玻璃补极细内轮廓描边（双倍线宽抵消 .clip 半裁剪），防止浅底融底
                        val outline = getCachedOutline()
                        val contourColor = if (isDark) Color(0x22FFFFFF) else Color(0x18000000)
                        drawOutline(
                            outline = outline,
                            color = contourColor.copy(alpha = contourColor.alpha * alpha),
                            style = getCachedStroke(0.75.dp.toPx() * 2f, isContour = true),
                        )
                    }
                    drewLive = true
                }
            }
        }
        if (!drewLive) {
            if (lastCaptureKey != null) {
                lastCaptureKey = null
                lastCapturedLayer = null
            }
            val isFlatBar = shape == RectangleShape && cornerRadius <= 0.dp
            val specFallbackAlpha = if (effectiveTier == OrangeTexturedTier.OFF) {
                spec.mask1.opacity
            } else {
                spec.mask1.opacity.coerceIn(0.76f, 0.92f)
            }
            val fallbackBase = if (effectiveTier == OrangeTexturedTier.OFF) {
                spec.mask1.color
            } else if (isDark) {
                Color(0xFF222226)
            } else {
                Color(0xFFF6F6F9)
            }
            if (isFlatBar) {
                drawRect(fallbackBase.copy(alpha = specFallbackAlpha.coerceAtLeast(0.86f) * alpha))
            } else {
                drawRect(fallbackBase.copy(alpha = specFallbackAlpha * alpha))
                val outline = getCachedOutline()
                drawOutline(
                    outline = outline,
                    brush = getCachedSheenBrush(isDark),
                    alpha = alpha,
                )
                val borderColor = if (isDark) Color(0x28FFFFFF) else Color(0x16000000)
                drawOutline(
                    outline = outline,
                    color = borderColor.copy(alpha = borderColor.alpha * alpha),
                    style = getCachedStroke(1.dp.toPx() * 2f, isContour = false),
                )
            }
        }
        drawContent()
    }
}
