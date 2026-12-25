package com.orange.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.shape.G2RoundedCornerShape
import com.orange.core.theme.OrangeTheme
import com.orange.core.theme.withTabularNums

/** 状态标签语义色调。 */
enum class OrangeTagTone {
    Neutral,
    Primary,
    Success,
    Warning,
    Destructive,
}

internal fun resolveWarningTagColors(isDark: Boolean): Pair<Color, Color> =
    if (isDark) {
        // #FFB84D on #33240D => ~8.8:1 WCAG contrast
        Color(0xFF33240D) to Color(0xFFFFB84D)
    } else {
        // #8F4F00 on #FFF1DE => ~5.7:1 WCAG contrast
        Color(0xFFFFF1DE) to Color(0xFF8F4F00)
    }

@Composable
private fun resolveToneColor(tone: OrangeTagTone): Color {
    val colors = OrangeTheme.colors
    return when (tone) {
        OrangeTagTone.Neutral -> colors.textSecondary
        OrangeTagTone.Primary -> colors.primary
        OrangeTagTone.Success -> colors.success
        OrangeTagTone.Warning -> colors.warning
        OrangeTagTone.Destructive -> colors.destructive
    }
}

/**
 * 语义状态胶囊标签（支持柔和填充或描边样式）。
 */
@Composable
fun OrangeTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: OrangeTagTone = OrangeTagTone.Primary,
    outlined: Boolean = false,
) {
    val colors = OrangeTheme.colors
    val isDark = OrangeTheme.isDark
    val shape = remember { G2RoundedCornerShape(8.dp) }
    val toneColor = resolveToneColor(tone)
    val warningColors = remember(isDark) { resolveWarningTagColors(isDark) }
    val bgColor = when {
        outlined -> Color.Transparent
        tone == OrangeTagTone.Neutral -> colors.buttonGrayFill
        tone == OrangeTagTone.Warning -> warningColors.first
        else -> toneColor.copy(alpha = 0.13f)
    }
    val textColor = when (tone) {
        OrangeTagTone.Neutral -> colors.textPrimary
        OrangeTagTone.Warning -> warningColors.second
        else -> toneColor
    }
    val borderColor = if (tone == OrangeTagTone.Warning) warningColors.second else toneColor
    val borderMod = if (outlined) {
        Modifier.border(width = 1.dp, color = borderColor.copy(alpha = 0.45f), shape = shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .then(borderMod)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = OrangeTheme.typography.caption.merge(
                TextStyle(color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            ),
        )
    }
}

/**
 * 在线/运行态指示点，开启 [pulsing] 后呈呼吸波纹提示。
 */
@Composable
fun OrangeStatusDot(
    tone: OrangeTagTone = OrangeTagTone.Success,
    modifier: Modifier = Modifier,
    pulsing: Boolean = false,
    size: Dp = 8.dp,
) {
    val color = resolveToneColor(tone)
    val pulseScale: Float
    val pulseAlpha: Float
    if (pulsing) {
        val transition = rememberInfiniteTransition(label = "orange_status_pulse")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1300, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orange_status_phase",
        )
        pulseScale = 1f + phase * 1.35f
        pulseAlpha = (1f - phase) * 0.45f
    } else {
        pulseScale = 1f
        pulseAlpha = 0f
    }

    Canvas(modifier = modifier.size(size * 2.5f)) {
        val r = size.toPx() * 0.5f
        if (pulsing && pulseAlpha > 0.01f) {
            drawCircle(color = color.copy(alpha = pulseAlpha), radius = r * pulseScale)
        }
        drawCircle(color = color, radius = r)
    }
}

/**
 * 仪表盘指标统计卡片（支持大字数值、单位、涨跌/状态标签、内嵌进度条）。
 */
@Composable
fun OrangeStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    deltaText: String? = null,
    deltaTone: OrangeTagTone = OrangeTagTone.Success,
    progress: Float? = null,
    onClick: (() -> Unit)? = null,
    compact: Boolean = false,
    emphasizeValue: Boolean = false,
) {
    val colors = OrangeTheme.colors
    val valueColor = if (emphasizeValue) colors.primary else colors.textPrimary
    if (compact) {
        OrangeCard(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            onClick = onClick,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BasicText(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    BasicText(
                        text = value,
                        maxLines = 1,
                        softWrap = false,
                        style = OrangeTheme.typography.largeTitle.merge(
                            TextStyle(
                                color = valueColor,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        ).withTabularNums(),
                    )
                    if (!unit.isNullOrEmpty()) {
                        Spacer(Modifier.width(3.dp))
                        BasicText(
                            text = unit,
                            maxLines = 1,
                            softWrap = false,
                            style = OrangeTheme.typography.caption.merge(
                                TextStyle(color = colors.textTertiary, fontWeight = FontWeight.Medium),
                            ),
                            modifier = Modifier.padding(bottom = 1.dp),
                        )
                    }
                    if (!deltaText.isNullOrEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        OrangeTag(text = deltaText, tone = deltaTone)
                    }
                }
            }
            if (progress != null) {
                Spacer(Modifier.height(8.dp))
                OrangeLinearProgressIndicator(progress = progress.coerceFiniteIn(0f, 1f), height = 4.dp)
            }
        }
        return
    }
    OrangeCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BasicText(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.listSummary.merge(TextStyle(color = colors.textSecondary)),
                modifier = Modifier.weight(1f),
            )
            if (!deltaText.isNullOrEmpty()) {
                Spacer(Modifier.width(8.dp))
                OrangeTag(text = deltaText, tone = deltaTone)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            BasicText(
                text = value,
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = OrangeTheme.typography.largeTitle.merge(
                    TextStyle(
                        color = valueColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                ).withTabularNums(),
            )
            if (!unit.isNullOrEmpty()) {
                Spacer(Modifier.width(4.dp))
                BasicText(
                    text = unit,
                    maxLines = 1,
                    softWrap = false,
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(color = colors.textTertiary, fontWeight = FontWeight.Medium),
                    ),
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
        }
        if (progress != null) {
            Spacer(Modifier.height(10.dp))
            OrangeLinearProgressIndicator(progress = progress.coerceFiniteIn(0f, 1f), height = 5.dp)
        }
    }
}

/** Retains the original JVM signature prior to adding `compact` and `emphasizeValue`. */
@Deprecated("Retains the original JVM signature", level = DeprecationLevel.HIDDEN)
@Composable
fun OrangeStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    deltaText: String? = null,
    deltaTone: OrangeTagTone = OrangeTagTone.Success,
    progress: Float? = null,
    onClick: (() -> Unit)? = null,
) = OrangeStatCard(
    title = title,
    value = value,
    modifier = modifier,
    unit = unit,
    deltaText = deltaText,
    deltaTone = deltaTone,
    progress = progress,
    onClick = onClick,
    compact = false,
    emphasizeValue = false,
)

/**
 * 规整键值明细展示行（适合详情页、硬件参数、单据明细）。
 */
@Composable
fun OrangeKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = OrangeTheme.colors.textPrimary,
    monospace: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = OrangeTheme.colors
    val rowMod = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp)
    } else {
        modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    }
    Row(
        modifier = rowMod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        BasicText(
            text = label,
            modifier = Modifier.weight(0.45f, fill = false),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = OrangeTheme.typography.body.merge(TextStyle(color = colors.textSecondary)),
        )
        Spacer(Modifier.width(12.dp))
        BasicText(
            text = value,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = OrangeTheme.typography.body.merge(
                TextStyle(
                    color = valueColor,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    fontFamily = if (monospace) FontFamily.Monospace else null,
                ),
            ),
        )
    }
}

/**
 * 水平多步骤进度指示条（自动区分已完成勾号、当前进行中高亮圆环与未开始步骤）。
 */
@Composable
fun OrangeStepIndicator(
    steps: List<String>,
    currentStep: Int,
    modifier: Modifier = Modifier,
) {
    if (steps.isEmpty()) return
    val colors = OrangeTheme.colors
    val activeIdx = currentStep.coerceIn(0, steps.lastIndex)
    val checkPath = remember { Path() }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            steps.forEachIndexed { index, _ ->
                val done = index < activeIdx
                val current = index == activeIdx
                val nodeColor = when {
                    done || current -> colors.primary
                    else -> colors.divider
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (done) colors.primary else Color.Transparent)
                        .border(
                            width = if (current) 2.5.dp else 1.5.dp,
                            color = nodeColor,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (done) {
                        Canvas(modifier = Modifier.size(11.dp)) {
                            checkPath.reset()
                            checkPath.moveTo(size.width * 0.16f, size.height * 0.52f)
                            checkPath.lineTo(size.width * 0.42f, size.height * 0.78f)
                            checkPath.lineTo(size.width * 0.85f, size.height * 0.25f)
                            drawPath(
                                path = checkPath,
                                color = colors.onPrimary,
                                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                        }
                    } else if (current) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                        )
                    }
                }
                if (index < steps.lastIndex) {
                    val lineDone = index < activeIdx
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .padding(horizontal = 4.dp),
                    ) {
                        drawLine(
                            color = if (lineDone) colors.primary else colors.divider,
                            start = Offset(0f, size.height * 0.5f),
                            end = Offset(size.width, size.height * 0.5f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            steps.forEachIndexed { index, label ->
                val highlighted = index <= activeIdx
                val align = when (index) {
                    0 -> TextAlign.Start
                    steps.lastIndex -> TextAlign.End
                    else -> TextAlign.Center
                }
                BasicText(
                    text = label,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = OrangeTheme.typography.caption.merge(
                        TextStyle(
                            color = if (highlighted) colors.textPrimary else colors.textTertiary,
                            fontWeight = if (index == activeIdx) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 11.sp,
                            textAlign = align,
                        ),
                    ),
                )
            }
        }
    }
}
