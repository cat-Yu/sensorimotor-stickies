package com.example.stickydebugger.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.stickydebugger.data.ImuSample
import com.example.stickydebugger.ui.theme.ChartColorX
import com.example.stickydebugger.ui.theme.ChartColorY
import com.example.stickydebugger.ui.theme.ChartColorZ
import com.example.stickydebugger.ui.theme.Gray70
import kotlin.math.abs

/** Which IMU channel a chart plots — the sticky reports both accel and gyro per sample. */
enum class ImuChannel { ACCEL, GYRO }

/**
 * Live X/Y/Z line chart for IMU samples, styled to match the SensorimotorStickies app's
 * calibration IMU plot (same colors, same Path-based Canvas technique). Unlike that plot,
 * which fixes a ±5g window for its gravity-derived signal, this auto-scales the vertical
 * range to the window's peak magnitude since raw accel/gyro readings here can span much
 * wider bounds during motion.
 *
 * @param samples oldest-to-newest sliding window, capped at [maxSamples] by the caller
 * @param channel which fields to plot (ax/ay/az or wx/wy/wz)
 * @param maxSamples width of the sliding window; controls horizontal scale
 */
@Composable
fun ImuLineChart(
    samples: List<ImuSample>,
    channel: ImuChannel,
    modifier: Modifier = Modifier,
    maxSamples: Int = 100
) {
    Canvas(modifier = modifier) {
        if (samples.isEmpty()) return@Canvas

        val width = size.width
        val height = size.height
        val padding = 4f

        val triples = samples.map { s ->
            when (channel) {
                ImuChannel.ACCEL -> Triple(s.ax, s.ay, s.az)
                ImuChannel.GYRO -> Triple(s.wx, s.wy, s.wz)
            }
        }
        val floor = if (channel == ImuChannel.ACCEL) 1f else 50f
        val maxAbs = triples.flatMap { listOf(it.first, it.second, it.third) }
            .maxOfOrNull { abs(it) } ?: 0f
        val halfRange = maxOf(maxAbs, floor)
        val range = halfRange * 2f

        val xPoints = Path()
        val yPoints = Path()
        val zPoints = Path()

        fun mapValue(v: Float) = ((1f - (v + halfRange) / range) * (height - 2 * padding)) + padding

        triples.forEachIndexed { index, (vx, vy, vz) ->
            val x = (index.toFloat() / (maxSamples - 1)) * width
            val pyX = mapValue(vx)
            val pyY = mapValue(vy)
            val pyZ = mapValue(vz)

            if (index == 0) {
                xPoints.moveTo(x, pyX)
                yPoints.moveTo(x, pyY)
                zPoints.moveTo(x, pyZ)
            } else {
                xPoints.lineTo(x, pyX)
                yPoints.lineTo(x, pyY)
                zPoints.lineTo(x, pyZ)
            }
        }

        drawPath(xPoints, ChartColorX, style = Stroke(width = 1.5.dp.toPx()))
        drawPath(yPoints, ChartColorY, style = Stroke(width = 1.5.dp.toPx()))
        drawPath(zPoints, ChartColorZ, style = Stroke(width = 1.5.dp.toPx()))

        // Center line (0)
        drawLine(
            Gray70.copy(alpha = 0.5f),
            start = Offset(0f, height / 2),
            end = Offset(width, height / 2),
            strokeWidth = 1f
        )
    }
}
