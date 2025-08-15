package com.jmvsta.fractalsbackend.fractals

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlin.math.ln

class FractalGPUCalculator(
    override var width: Int,
    override var height: Int,
    override var fractal: IFractal,
) : IFractalCalculator(width, height, fractal) {

    override suspend fun drawFractal(
        x: Int,
        y: Int,
        operation: String,
        direction: Double?,
        onPixelRendered: suspend (Int, Int, String) -> Unit,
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

    private suspend fun computeFractal(onPixelRendered: suspend (Int, Int, String) -> Unit) =
        withContext(Dispatchers.Default) {
            (0 until width).map { x ->
                async {
                    for (y in 0 until height) {
                        val color = computePixel(x, y)
                        onPixelRendered(x, y, color)
                    }
                }
            }.awaitAll()
        }

    protected fun computePixel(x: Int, y: Int): String {
        val xCoordinate = getCoord(range.x, range.x + range.width, width, x)
        val yCoordinate = getCoord(range.y, range.y + range.height, height, y)
        val iterRes = fractal.calculate(xCoordinate, yCoordinate)

        return toHexColor(
            if (iterRes.iterations == -1) {
                java.awt.Color.black.rgb
            } else {
                val smoothIteration = iterRes.iterations + 1 - ln(ln(iterRes.zx2 + iterRes.zy2)) / ln(2.0)
                hsbToRgb(smoothIteration % 1.0, 1.0, 1.0)
            }
        )
    }


    protected fun getCoord(rangeMin: Double, rangeMax: Double, size: Int, coord: Int): Double {
        return rangeMin + (rangeMax - rangeMin) * coord.toDouble() / size
    }
}