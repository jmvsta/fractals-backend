package com.jmvsta.fractalsbackend.routes

import com.jmvsta.fractalsbackend.fractals.BurningShip
import com.jmvsta.fractalsbackend.fractals.FractalExplorer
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

    private var fractalExplorer: FractalExplorer? = null

    fun register(routing: Routing) {
        routing.webSocket("/init") {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val params = Json.decodeFromString<FractalParams>(frame.readText())

                    fractalExplorer = FractalExplorer(
                        params.width,
                        params.height,
                        when (params.type) {
                            "Mandelbrot" -> Mandelbrot(params.iterations)
                            "Julia" -> Julia(params.iterations)
                            "BurningShip" -> BurningShip(params.iterations)
                            else -> Mandelbrot(params.iterations)
                        }
                    )

                    launch {
                        fractalExplorer?.drawFractal(0, 0, "init") { x, y, color ->
                            val pixelData = PixelData(x, y, color)
                            send(Frame.Text(Json.encodeToString(pixelData)))
                        }
                    }
                }
            }
            routing.webSocket("/fractal") {
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val params = Json.decodeFromString<FractalParams>(frame.readText())

                        if (fractalExplorer != null && params.x != null && params.y != null) {
                            launch {
                                fractalExplorer?.drawFractal(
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
            }
        }
    }
}