package com.jmvsta.fractalsbackend.fractals

import com.jmvsta.fractalsbackend.models.Rectangle2D

abstract class IFractalCalculator(
    open var width: Int,
    open var height: Int,
    open var fractal: IFractal,
    open var range: Rectangle2D = Rectangle2D(width = 4.0 * width / height)
) {

    abstract suspend fun drawFractal(
        x: Int,
        y: Int,
        operation: String,
        direction: Double? = null,
        onPixelRendered: suspend (Int, Int, String) -> Unit,
    )

    protected fun toHexColor(color: Int): String {
        return String.format("#%06X", 0xFFFFFF and color)
    }

    protected fun hsbToRgb(hue: Double, saturation: Double, brightness: Double): Int {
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