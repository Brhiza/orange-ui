package com.orange.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orange.core.theme.OrangeTheme

enum class OrangeTimelineNodeStatus {
    Completed,
    Active,
    Pending,
    Error,
}

@Immutable
data class OrangeTimelineItem(
    val title: String,
    val time: String = "",
    val description: String = "",
    val status: OrangeTimelineNodeStatus = OrangeTimelineNodeStatus.Completed,
)

/**
 * 纵向时间线组件（适合任务流水、物流进度、系统更新日志）。
 */
@Composable
fun OrangeTimeline(
    items: List<OrangeTimelineItem>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val colors = OrangeTheme.colors
    val isZh = OrangeTheme.strings.isChineseLocale()
    val typography = OrangeTheme.typography
    val checkPath = remember { Path() }

    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { idx, item ->
            val isLast = idx == items.lastIndex
            val nodeColor = when (item.status) {
                OrangeTimelineNodeStatus.Completed -> colors.success
                OrangeTimelineNodeStatus.Active -> colors.primary
                OrangeTimelineNodeStatus.Error -> colors.destructive
                OrangeTimelineNodeStatus.Pending -> colors.divider
            }
            val statusLabel = when (item.status) {
                OrangeTimelineNodeStatus.Completed -> if (isZh) "已完成" else "Completed"
                OrangeTimelineNodeStatus.Active -> if (isZh) "进行中" else "Active"
                OrangeTimelineNodeStatus.Error -> if (isZh) "异常" else "Error"
                OrangeTimelineNodeStatus.Pending -> if (isZh) "待处理" else "Pending"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .semantics { stateDescription = statusLabel },
            ) {
                Column(
                    modifier = Modifier.width(24.dp).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .then(
                                when (item.status) {
                                    OrangeTimelineNodeStatus.Active ->
                                        Modifier.background(nodeColor.copy(alpha = 0.18f))
                                    OrangeTimelineNodeStatus.Pending ->
                                        Modifier
                                            .background(Color.Transparent)
                                            .border(2.dp, nodeColor, CircleShape)
                                    else -> Modifier.background(nodeColor)
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (item.status) {
                            OrangeTimelineNodeStatus.Completed -> {
                                Canvas(modifier = Modifier.size(9.dp)) {
                                    checkPath.reset()
                                    checkPath.moveTo(size.width * 0.16f, size.height * 0.52f)
                                    checkPath.lineTo(size.width * 0.44f, size.height * 0.78f)
                                    checkPath.lineTo(size.width * 0.86f, size.height * 0.24f)
                                    drawPath(
                                        path = checkPath,
                                        color = colors.onPrimary,
                                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                    )
                                }
                            }
                            OrangeTimelineNodeStatus.Active -> {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(nodeColor),
                                )
                            }
                            OrangeTimelineNodeStatus.Error -> {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.onPrimary),
                                )
                            }
                            OrangeTimelineNodeStatus.Pending -> Unit
                        }
                    }
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 4.dp)
                                .width(1.5.dp)
                                .background(colors.divider),
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 0.dp else 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        BasicText(
                            text = item.title,
                            style = typography.listTitle.copy(
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        if (item.time.isNotEmpty()) {
                            Spacer(Modifier.width(8.dp))
                            BasicText(
                                text = item.time,
                                maxLines = 1,
                                softWrap = false,
                                style = typography.listSummary.copy(
                                    color = colors.textSecondary,
                                    fontSize = 12.sp,
                                ),
                            )
                        }
                    }
                    if (item.description.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        BasicText(
                            text = item.description,
                            style = typography.listSummary.copy(
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}
