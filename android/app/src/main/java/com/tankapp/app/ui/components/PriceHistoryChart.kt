package com.tankapp.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tankapp.app.data.model.ChartData
import com.tankapp.app.data.model.ChartPoint
import com.tankapp.app.ui.theme.TankColors

private const val VIEW_W = 300f
private const val VIEW_H = 84f

/**
 * Ported from the inline SVG in the station bottom sheet: 7-day history
 * (solid green) + 3-step forecast (dashed orange), plus the two faint
 * gridlines at y=12 and y=72 of the original 300x84 viewBox.
 */
@Composable
fun PriceHistoryChart(chart: ChartData, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp),
    ) {
        val scaleX = size.width / VIEW_W
        val scaleY = size.height / VIEW_H
        fun toOffset(p: ChartPoint) = Offset(p.x * scaleX, p.y * scaleY)

        drawLine(
            color = TankColors.Border,
            start = Offset(0f, 72f * scaleY),
            end = Offset(size.width, 72f * scaleY),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = TankColors.Border,
            start = Offset(0f, 12f * scaleY),
            end = Offset(size.width, 12f * scaleY),
            strokeWidth = 1.dp.toPx(),
        )

        val historyPath = Path().apply {
            chart.historyPoints.forEachIndexed { i, p ->
                val o = toOffset(p)
                if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
            }
        }
        drawPath(
            path = historyPath,
            color = TankColors.Accent,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val forecastPath = Path().apply {
            chart.forecastPoints.forEachIndexed { i, p ->
                val o = toOffset(p)
                if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
            }
        }
        drawPath(
            path = forecastPath,
            color = TankColors.FavoriteStar,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())),
            ),
        )
    }
}
