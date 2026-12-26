package com.academicgraphlab.core.units

/**
 * Physical dimension expressed as exponents of the seven SI base dimensions.
 * Angles are intentionally NOT a base dimension here: angle mode (degrees/radians)
 * is tracked explicitly via [AngleMode] and saved with the project (blueprint §7).
 */
data class Dimension(
    val length: Int = 0,
    val mass: Int = 0,
    val time: Int = 0,
    val electricCurrent: Int = 0,
    val temperature: Int = 0,
    val amountOfSubstance: Int = 0,
    val luminousIntensity: Int = 0,
) {
    val isDimensionless: Boolean
        get() = this == DIMENSIONLESS

    operator fun times(other: Dimension): Dimension = Dimension(
        length + other.length,
        mass + other.mass,
        time + other.time,
        electricCurrent + other.electricCurrent,
        temperature + other.temperature,
        amountOfSubstance + other.amountOfSubstance,
        luminousIntensity + other.luminousIntensity,
    )

    operator fun div(other: Dimension): Dimension = Dimension(
        length - other.length,
        mass - other.mass,
        time - other.time,
        electricCurrent - other.electricCurrent,
        temperature - other.temperature,
        amountOfSubstance - other.amountOfSubstance,
        luminousIntensity - other.luminousIntensity,
    )

    companion object {
        val DIMENSIONLESS = Dimension()
        val LENGTH = Dimension(length = 1)
        val MASS = Dimension(mass = 1)
        val TIME = Dimension(time = 1)
        val AREA = Dimension(length = 2)
        val VOLUME = Dimension(length = 3)
        val VELOCITY = Dimension(length = 1, time = -1)
        val ACCELERATION = Dimension(length = 1, time = -2)
        val FORCE = Dimension(length = 1, mass = 1, time = -2)
        val ENERGY = Dimension(length = 2, mass = 1, time = -2)
        val POWER = Dimension(length = 2, mass = 1, time = -3)
        val MOMENTUM = Dimension(length = 1, mass = 1, time = -1)
    }
}
