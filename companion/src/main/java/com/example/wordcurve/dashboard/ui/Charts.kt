package com.example.wordcurve.dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.wordcurve.dashboard.domain.DayCount
import androidx.compose.foundation.layout.Column

/** 一行等宽的小文字，用来给自绘柱状图加数值/标签（与 Canvas 的等分槽位对齐）。 */
@Composable
private fun LabelRow(labels: List<String>) {
    Row(Modifier.fillMaxWidth()) {
        labels.forEach {
            Text(
                it, Modifier.weight(1f), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 各记忆阶段的单词数量柱状图（0 新词 … 8 已掌握）。 */
@Composable
fun StageBarChart(counts: List<Int>, modifier: Modifier = Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val max = (counts.maxOrNull() ?: 0).coerceAtLeast(1)

    Column(modifier) {
        LabelRow(counts.map { it.toString() })
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val slot = size.width / counts.size
            val barW = slot * 0.6f
            counts.forEachIndexed { i, c ->
                val h = size.height * c / max
                drawRect(
                    color = barColor,
                    topLeft = Offset(i * slot + (slot - barW) / 2, size.height - h),
                    size = Size(barW, h)
                )
            }
        }
        LabelRow(counts.indices.map { if (it == 0) "新" else if (it == counts.lastIndex) "掌握" else "$it" })
    }
}

/** 最近 N 天每日复习量：下面是答对（主色），上面是答错（红色）。 */
@Composable
fun DailyBarChart(days: List<DayCount>, modifier: Modifier = Modifier) {
    val okColor = MaterialTheme.colorScheme.primary
    val badColor = MaterialTheme.colorScheme.error
    val max = (days.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)

    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val slot = size.width / days.size
            val barW = slot * 0.6f
            days.forEachIndexed { i, d ->
                val x = i * slot + (slot - barW) / 2
                val okH = size.height * d.correct / max
                val badH = size.height * d.wrong / max
                drawRect(okColor, Offset(x, size.height - okH), Size(barW, okH))
                drawRect(badColor, Offset(x, size.height - okH - badH), Size(barW, badH))
            }
        }
        LabelRow(days.map { it.dayOfMonth.toString() })
    }
}

/** 正确率圆环；没有数据时显示"—"。 */
@Composable
fun AccuracyRing(ratio: Double?, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val arc = MaterialTheme.colorScheme.primary
    Box(modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(96.dp)) {
            val stroke = 12.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            if (ratio != null) {
                drawArc(arc, -90f, (360 * ratio).toFloat(), false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Text(
            if (ratio == null) "—" else "${(ratio * 100).toInt()}%",
            style = MaterialTheme.typography.titleMedium
        )
    }
}
