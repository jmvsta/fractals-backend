package com.jmvsta.fractalsbackend

import com.jmvsta.fractalsbackend.routes.FractalRouter.register
import com.typesafe.config.ConfigFactory
import io.ktor.server.application.install
import io.ktor.server.config.ApplicationConfig
import io.ktor.server.config.HoconApplicationConfig
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import org.slf4j.event.Level
import io.ktor.server.application.Application
import io.ktor.server.metrics.micrometer.MicrometerMetrics
import io.ktor.server.routing.get
import io.micrometer.prometheusmetrics.*

fun Application.module() {

    val prometheusRegistry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)

    install(MicrometerMetrics) {
        registry = prometheusRegistry
    }

    install(CallLogging) {
        level = Level.DEBUG
    }

    install(WebSockets)

    routing {
        register(this)
    }

    routing {
        get("/metrics") {
            call.respond(prometheusRegistry.scrape(), null)
        }
    }
}

fun main() {

    val config: ApplicationConfig = HoconApplicationConfig(ConfigFactory.load())

    val port = config.property("ktor.deployment.port").getString().toInt()
    val host = config.property("ktor.deployment.host").getString()

    embeddedServer(Netty, port = port, module = Application::module, host = host).start(wait = true)
}

