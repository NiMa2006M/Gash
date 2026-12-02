package com.example.gash.feature.animal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.domain.model.WeightRecord
import com.example.gash.feature.weight.formatWeight
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextSecondary


@Composable
fun WeightHistoryChart(
    history: List<WeightRecord>,
    modifier: Modifier = Modifier
) {
    if (history.size < 2) {
        Box(modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.icon_weight_chart),
                    contentDescription = null,
                    tint = GashGreen,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.animal_detail_weight_chart_not_enough_data),
                    color = GashTextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        return
    }

    val locale = rememberWeighingLocale()
    val sorted = remember(history) { history.sortedWith(compareBy({ it.recordedAt }, { it.id })) }
    val minWeight = sorted.minOf { it.weightKg }
    val maxWeight = sorted.maxOf { it.weightKg }
    val padding = ((maxWeight - minWeight).takeIf { it > 0.0 } ?: 1.0) * 0.18
    val yMin = minWeight - padding
    val yMax = maxWeight + padding
    val yRange = yMax - yMin

    val measurer = rememberTextMeasurer()
    val labelStyle = remember { TextStyle(fontSize = 10.sp, color = GashTextSecondary) }
    val firstDate = remember(sorted, locale) { formatDate(sorted.first().recordedAt, locale) }
    val lastDate = remember(sorted, locale) { formatDate(sorted.last().recordedAt, locale) }
    val yLabels = remember(yMin, yMax, locale) {
        listOf(yMax, (yMax + yMin) / 2, yMin).map { formatWeight(it, locale, decimals = 0) }
    }

    Canvas(modifier = modifier.fillMaxWidth().height(190.dp)) {
        val left = 34.dp.toPx()
        val right = 10.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = 24.dp.toPx()
        val chartW = size.width - left - right
        val chartH = size.height - top - bottom

        // grid + y labels
        for (i in 0..2) {
            val y = top + chartH * i / 2f
            drawLine(
                color = GashBorder,
                start = Offset(left, y),
                end = Offset(size.width - right, y),
                strokeWidth = 1.dp.toPx()
            )
            val layout = measurer.measure(yLabels[i], labelStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(left - layout.size.width - 6.dp.toPx(), y - layout.size.height / 2f)
            )
        }

        val t0 = sorted.first().recordedAt
        val span = (sorted.last().recordedAt - t0).coerceAtLeast(1L).toFloat()
        val points = sorted.map { record ->
            val x = left + chartW * ((record.recordedAt - t0) / span)
            val y = top + chartH * (1f - ((record.weightKg - yMin) / yRange).toFloat())
            Offset(x, y)
        }

        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
        }
        val area = Path().apply {
            addPath(line)
            lineTo(points.last().x, top + chartH)
            lineTo(points.first().x, top + chartH)
            close()
        }
        drawPath(
            path = area,
            brush = Brush.verticalGradient(
                colors = listOf(GashGreen.copy(alpha = 0.22f), GashGreen.copy(alpha = 0f)),
                startY = top,
                endY = top + chartH
            )
        )
        drawPath(
            path = line,
            color = GashGreen,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        points.forEachIndexed { index, point ->
            val isLast = index == points.lastIndex
            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = point)
            drawCircle(
                color = if (isLast) GashOrange else GashGreen,
                radius = if (isLast) 5.dp.toPx() else 3.5.dp.toPx(),
                center = point
            )
        }

        val firstLayout = measurer.measure(firstDate, labelStyle)
        val lastLayout = measurer.measure(lastDate, labelStyle)
        val labelY = top + chartH + 6.dp.toPx()
        drawText(firstLayout, topLeft = Offset(left, labelY))
        drawText(lastLayout, topLeft = Offset(size.width - right - lastLayout.size.width, labelY))
    }
}
