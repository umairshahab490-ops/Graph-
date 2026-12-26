package com.academicgraphlab.presentation.graph

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.academicgraphlab.domain.mathematics.SampledCurve
import com.academicgraphlab.domain.mathematics.ViewportBounds
import com.academicgraphlab.rendering.graph2d.AxisTicks
import kotlin.math.abs

private val functionPalette = listOf(
    Color(0xFF55C8F2), Color(0xFFFFB45B), Color(0xFF78D69A), Color(0xFFE79BEF)
)

@Composable
fun GraphCanvas(
    curves: List<SampledCurve?>,
    bounds: ViewportBounds,
    traceX: Double?,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF111E2B))
        val left = 58f
        val right = size.width - 16f
        val top = 18f
        val bottom = size.height - 38f
        if (right <= left || bottom <= top) return@Canvas

        val plotWidth = right - left
        val plotHeight = bottom - top
        fun screenX(x: Double) = left + ((x - bounds.xMin) / (bounds.xMax - bounds.xMin)).toFloat() * plotWidth
        fun screenY(y: Double) = bottom - ((y - bounds.yMin) / (bounds.yMax - bounds.yMin)).toFloat() * plotHeight

        val gridColor = Color(0xFF293B4D)
        val axisColor = Color(0xFF7890A6)
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(177, 195, 211)
            textSize = 12.dp.toPx()
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val nativeCanvas = drawContext.canvas.nativeCanvas

        clipRect(left, top, right, bottom) {
            AxisTicks.values(bounds.xMin, bounds.xMax).forEach { tick ->
                val x = screenX(tick.value)
                drawLine(gridColor, Offset(x, top), Offset(x, bottom), 1f)
            }
            AxisTicks.values(bounds.yMin, bounds.yMax).forEach { tick ->
                val y = screenY(tick.value)
                drawLine(gridColor, Offset(left, y), Offset(right, y), 1f)
            }
            if (bounds.xMin <= 0.0 && bounds.xMax >= 0.0) {
                drawLine(axisColor, Offset(screenX(0.0), top), Offset(screenX(0.0), bottom), 1.5f)
            }
            if (bounds.yMin <= 0.0 && bounds.yMax >= 0.0) {
                drawLine(axisColor, Offset(left, screenY(0.0)), Offset(right, screenY(0.0)), 1.5f)
            }

            curves.forEachIndexed { curveIndex, curve ->
                val curveColor = functionPalette[curveIndex % functionPalette.size]
                curve?.branches?.forEach { branch ->
                    if (branch.points.size >= 2) {
                        val path = Path()
                        var started = false
                        branch.points.forEach { point ->
                            val y = point.y
                            if (y == null) {
                                started = false
                            } else {
                                val xPx = screenX(point.x)
                                val yPx = screenY(y)
                                if (!started) path.moveTo(xPx, yPx) else path.lineTo(xPx, yPx)
                                started = true
                            }
                        }
                        drawPath(path, curveColor, style = Stroke(width = 3.dp.toPx()))
                    }
                }
            }

            traceX?.let { xValue ->
                if (xValue in bounds.xMin..bounds.xMax) {
                    val xPx = screenX(xValue)
                    drawLine(Color(0xFFFFD08A), Offset(xPx, top), Offset(xPx, bottom), 1.5.dp.toPx())
                    curves.forEachIndexed { index, curve ->
                        val point = curve?.branches?.asSequence()
                            ?.flatMap { it.points.asSequence() }
                            ?.filter { it.y != null }
                            ?.minByOrNull { abs(it.x - xValue) }
                        point?.y?.let { yValue ->
                            if (abs(point.x - xValue) <= (bounds.xMax - bounds.xMin) / 48.0) {
                                drawCircle(
                                    color = functionPalette[index % functionPalette.size],
                                    radius = 5.dp.toPx(),
                                    center = Offset(screenX(point.x), screenY(yValue)),
                                )
                            }
                        }
                    }
                }
            }
        }

        AxisTicks.values(bounds.xMin, bounds.xMax).forEach { tick ->
            val x = screenX(tick.value)
            val textWidth = labelPaint.measureText(tick.label)
            nativeCanvas.drawText(tick.label, x - textWidth / 2f, bottom + 20.dp.toPx(), labelPaint)
        }
        AxisTicks.values(bounds.yMin, bounds.yMax).forEach { tick ->
            val y = screenY(tick.value)
            val textWidth = labelPaint.measureText(tick.label)
            nativeCanvas.drawText(tick.label, left - textWidth - 9.dp.toPx(), y + labelPaint.textSize / 3f, labelPaint)
        }

        val axisTitlePaint = Paint(labelPaint).apply {
            color = android.graphics.Color.WHITE
            textSize = 13.dp.toPx()
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        nativeCanvas.drawText("x", right - 2.dp.toPx(), bottom + 35.dp.toPx(), axisTitlePaint)
        nativeCanvas.drawText("y", left - 24.dp.toPx(), top + 4.dp.toPx(), axisTitlePaint)
    }
}
