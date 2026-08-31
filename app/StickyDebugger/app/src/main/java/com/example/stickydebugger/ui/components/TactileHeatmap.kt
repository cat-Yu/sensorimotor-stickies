package com.example.stickydebugger.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas

/**
 * Renders an 8x8 tactile pressure matrix as a grayscale heatmap.
 *
 * Higher pressure values are drawn darker. Ported from the SensorimotorStickies app's
 * TactileHeatmap (itself originally ported from this app) to keep both apps' tactile
 * visualization visually consistent.
 *
 * @param matrix 64-element array (8x8, row-major) of pressure values
 * @param modifier Composable modifier
 * @param showValues Whether to overlay numeric values on each cell
 * @param maxValue Maximum expected value for normalization (default 255)
 */
@Composable
fun TactileHeatmap(
    matrix: FloatArray,
    modifier: Modifier = Modifier,
    showValues: Boolean = false,
    maxValue: Float = 255f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        val gridSize = 8
        val cellWidth = size.width / gridSize
        val cellHeight = size.height / gridSize

        for (row in 0 until gridSize) {
            for (col in 0 until gridSize) {
                val index = row * gridSize + col
                val value = if (index < matrix.size) matrix[index] else 0f
                val norm = (1f - (value / maxValue).coerceIn(0f, 1f))
                val color = Color(norm, norm, norm)

                drawRect(
                    color = color,
                    topLeft = Offset(col * cellWidth, row * cellHeight),
                    size = Size(cellWidth, cellHeight)
                )
            }
        }

        if (showValues) {
            val paint = android.graphics.Paint().apply {
                textSize = cellWidth * 0.3f
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
            }
            for (row in 0 until gridSize) {
                for (col in 0 until gridSize) {
                    val index = row * gridSize + col
                    val value = if (index < matrix.size) matrix[index] else 0f
                    val norm = value / maxValue
                    paint.color = if (norm > 0.5f) {
                        android.graphics.Color.WHITE
                    } else {
                        android.graphics.Color.BLACK
                    }
                    val cx = col * cellWidth + cellWidth / 2
                    val cy = row * cellHeight + cellHeight / 2 + paint.textSize / 3
                    drawContext.canvas.nativeCanvas.drawText(
                        value.toInt().toString(), cx, cy, paint
                    )
                }
            }
        }
    }
}
