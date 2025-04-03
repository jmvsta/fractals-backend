package com.jmvsta.fractalsbackend.models

import kotlinx.serialization.Serializable

@Serializable
data class PixelData(val x: Int, val y: Int, val color: String)

@Serializable
data class FractalParams(
    val width: Int? = null,
    val height: Int? = null,
    val iterations: Int? = null,
    val type: String? = null,
    val operation: String,
    val direction: Double? = null,
    val x: Int? = null,
    val y: Int? = null
)

data class Rectangle2D(var width: Double = 8.0, var height: Double = 4.0, var x: Double = -3.0, var y: Double = -1.7)