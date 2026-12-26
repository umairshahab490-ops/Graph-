package com.academicgraphlab.core.units

import kotlin.math.PI

/**
 * Angle mode is explicit, never implicit (blueprint §7). It must be saved with
 * every project and shown in the UI. No engine may silently change it.
 */
enum class AngleMode {
    DEGREES,
    RADIANS;

    fun toRadians(value: Double): Double = when (this) {
        DEGREES -> value * PI / 180.0
        RADIANS -> value
    }

    fun fromRadians(radians: Double): Double = when (this) {
        DEGREES -> radians * 180.0 / PI
        RADIANS -> radians
    }
}
