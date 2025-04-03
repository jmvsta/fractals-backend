package com.jmvsta.fractalsbackend.fractals

import com.jmvsta.fractalsbackend.models.Rectangle2D
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlin.math.ln

class FractalExplorer(
    private var width: Int,
    private var height: Int,
    private var fractal: IFractal
) {
    private var range: Rectangle2D = Rectangle2D(width = 4.0 * width / height)

    suspend fun drawFractal(
        x: Int,
        y: Int,
        operation: String,
        direction: Double? = null,
        onPixelRendered: suspend (Int, Int, String) -> Unit
    ) {
        val xCoordinate = getCoord(range.x, range.x + range.width, width, x)
        val yCoordinate = getCoord(range.y, range.y + range.height, height, y)

        when (operation) {
            "init" -> fractal.recenter(range, xCoordinate, yCoordinate)
            "move" -> fractal.recenter(range, xCoordinate, yCoordinate)
            "zoom" -> {
                fractal.zoom(range, xCoordinate, yCoordinate, direction!!)
            }
            else -> throw IllegalArgumentException("Invalid operation: $operation")
        }

        computeFractal(onPixelRendered)
    }

    private suspend fun computeFractal(onPixelRendered: suspend (Int, Int, String) -> Unit) = withContext(Dispatchers.Default) {
        (0 until width).map { x ->
            async {
                for (y in 0 until height) {
                    val color = computePixel(x, y)
                    onPixelRendered(x, y, color)
                }
            }
        }.awaitAll()
    }

    private fun computePixel(x: Int, y: Int): String {
        val xCoordinate = getCoord(range.x, range.x + range.width, width, x)
        val yCoordinate = getCoord(range.y, range.y + range.height, height, y)
        val iterRes = fractal.numIterations(xCoordinate, yCoordinate)

        return toHexColor(if (iterRes.iterations == -1) {
            java.awt.Color.black.rgb
        } else {
            val smoothIteration = iterRes.iterations + 1 - ln(ln(iterRes.zx2 + iterRes.zy2)) / ln(2.0)
            hsbToRgb(smoothIteration % 1.0, 1.0, 1.0)
        })
    }

    fun toHexColor(color: Int): String {
        return String.format("#%06X", 0xFFFFFF and color)
    }

    private fun getCoord(rangeMin: Double, rangeMax: Double, size: Int, coord: Int): Double {
        return rangeMin + (rangeMax - rangeMin) * coord.toDouble() / size
    }

    private fun hsbToRgb(hue: Double, saturation: Double, brightness: Double): Int {
        val h = (hue % 1.0) * 6.0
        val c = brightness * saturation
        val x = c * (1 - Math.abs(h % 2 - 1))
        val m = brightness - c

        val (r, g, b) = when (h.toInt()) {
            0 -> Triple(c, x, 0.0)
            1 -> Triple(x, c, 0.0)
            2 -> Triple(0.0, c, x)
            3 -> Triple(0.0, x, c)
            4 -> Triple(x, 0.0, c)
            else -> Triple(c, 0.0, x)
        }

        return java.awt.Color(
            ((r + m) * 255).toInt().coerceIn(0, 255),
            ((g + m) * 255).toInt().coerceIn(0, 255),
            ((b + m) * 255).toInt().coerceIn(0, 255)
        ).rgb
    }
}
