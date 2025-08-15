package com.jmvsta.fractalsbackend.routes

import com.jmvsta.fractalsbackend.fractals.BurningShip
import com.jmvsta.fractalsbackend.fractals.FractalGPUCalculator
import com.jmvsta.fractalsbackend.fractals.fractalCalculator
import com.jmvsta.fractalsbackend.fractals.IFractalCalculator
import com.jmvsta.fractalsbackend.fractals.Julia
import com.jmvsta.fractalsbackend.fractals.Mandelbrot
import com.jmvsta.fractalsbackend.models.FractalParams
import com.jmvsta.fractalsbackend.models.PixelData
import io.ktor.server.routing.Routing
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object FractalRouter {

    private var fractalCalculator: IFractalCalculator? = null

    fun register(routing: Routing) {
        routing.webSocket("/fractal") {
            val width = call.request.queryParameters["width"]?.toIntOrNull() ?: 600
            val height = call.request.queryParameters["height"]?.toIntOrNull() ?: 600
            val iterations = call.request.queryParameters["iterations"]?.toIntOrNull() ?: 1000
            val fractalType = call.request.queryParameters["type"] ?: "Mandelbrot"


            fractalCalculator = fractalCalculator(
                width,
                height,
                when (fractalType) {
                    "Mandelbrot" -> Mandelbrot(iterations)
                    "Julia" -> Julia(iterations)
                    "BurningShip" -> BurningShip(iterations)
                    else -> Mandelbrot(iterations)
                }
            )

            launch {
                fractalCalculator?.drawFractal(0, 0, "init") { x, y, color ->
                    val pixelData = PixelData(x, y, color)
                    send(Frame.Text(Json.encodeToString(pixelData)))
                }
            }
            try {
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val params = Json.decodeFromString<FractalParams>(frame.readText())

                        if (fractalCalculator != null && params.x != null && params.y != null) {
                            launch {
                                fractalCalculator?.drawFractal(
                                    params.x,
                                    params.y,
                                    params.operation,
                                    params.direction
                                ) { x, y, color ->
                                    val pixelData = PixelData(x, y, color)
                                    send(Frame.Text(Json.encodeToString(pixelData)))
                                }
                            }
                        } else {
                            send(Frame.Text(Json.encodeToString(mapOf("error" to "Fractal not initialized"))))
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        routing.webSocket("/fractal-gpu") {
            val width = call.request.queryParameters["width"]?.toIntOrNull() ?: 600
            val height = call.request.queryParameters["height"]?.toIntOrNull() ?: 600
            val iterations = call.request.queryParameters["iterations"]?.toIntOrNull() ?: 1000
            val fractalType = call.request.queryParameters["type"] ?: "Mandelbrot"


            fractalCalculator = FractalGPUCalculator(
                width,
                height,
                when (fractalType) {
                    "Mandelbrot" -> Mandelbrot(iterations)
                    "Julia" -> Julia(iterations)
                    "BurningShip" -> BurningShip(iterations)
                    else -> Mandelbrot(iterations)
                }
            )

            launch {
                fractalCalculator?.drawFractal(0, 0, "init") { x, y, color ->
                    val pixelData = PixelData(x, y, color)
                    send(Frame.Text(Json.encodeToString(pixelData)))
                }
            }
            try {
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val params = Json.decodeFromString<FractalParams>(frame.readText())

                        if (fractalCalculator != null && params.x != null && params.y != null) {
                            launch {
                                fractalCalculator?.drawFractal(
                                    params.x,
                                    params.y,
                                    params.operation,
                                    params.direction
                                ) { x, y, color ->
                                    val pixelData = PixelData(x, y, color)
                                    send(Frame.Text(Json.encodeToString(pixelData)))
                                }
                            }
                        } else {
                            send(Frame.Text(Json.encodeToString(mapOf("error" to "Fractal not initialized"))))
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}