package com.academicgraphlab.core.units

/**
 * Named units with an exact scale factor to the SI representation of their dimension.
 * Values are stored internally in SI; conversion happens only at input/output
 * boundaries (blueprint §7). Display rounding is a presentation concern.
 */
enum class SiUnit(val symbol: String, val toSiFactor: Double, val dimension: Dimension) {
    METER("m", 1.0, Dimension.LENGTH),
    KILOMETER("km", 1000.0, Dimension.LENGTH),
    CENTIMETER("cm", 0.01, Dimension.LENGTH),
    MILLIMETER("mm", 0.001, Dimension.LENGTH),

    SECOND("s", 1.0, Dimension.TIME),
    MILLISECOND("ms", 0.001, Dimension.TIME),
    MINUTE("min", 60.0, Dimension.TIME),
    HOUR("h", 3600.0, Dimension.TIME),

    KILOGRAM("kg", 1.0, Dimension.MASS),
    GRAM("g", 0.001, Dimension.MASS),

    METER_PER_SECOND("m/s", 1.0, Dimension.VELOCITY),
    KILOMETER_PER_HOUR("km/h", 1000.0 / 3600.0, Dimension.VELOCITY),

    METER_PER_SECOND_SQUARED("m/s²", 1.0, Dimension.ACCELERATION),

    NEWTON("N", 1.0, Dimension.FORCE),
    JOULE("J", 1.0, Dimension.ENERGY),
    WATT("W", 1.0, Dimension.POWER),
    KILOGRAM_METER_PER_SECOND("kg·m/s", 1.0, Dimension.MOMENTUM),

    ONE("", 1.0, Dimension.DIMENSIONLESS),
}
