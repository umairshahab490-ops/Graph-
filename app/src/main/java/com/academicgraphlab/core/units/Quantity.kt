package com.academicgraphlab.core.units

class DimensionMismatchException(message: String) : IllegalArgumentException(message)

/**
 * A numeric value with a physical dimension, stored in SI internally.
 *
 * Addition/subtraction require identical dimensions; multiplication/division
 * combine dimensions by dimensional algebra. Values must remain finite at every
 * input, arithmetic and conversion boundary.
 */
class Quantity private constructor(
    val siValue: Double,
    val dimension: Dimension,
) {
    init {
        if (!siValue.isFinite()) {
            throw ArithmeticException("Quantity result must be finite, was $siValue")
        }
    }

    operator fun plus(other: Quantity): Quantity {
        requireSameDimension(other, "add")
        return Quantity(siValue + other.siValue, dimension)
    }

    operator fun minus(other: Quantity): Quantity {
        requireSameDimension(other, "subtract")
        return Quantity(siValue - other.siValue, dimension)
    }

    operator fun times(other: Quantity): Quantity =
        Quantity(siValue * other.siValue, dimension * other.dimension)

    operator fun div(other: Quantity): Quantity {
        if (other.siValue == 0.0) {
            throw ArithmeticException("Cannot divide a quantity by zero")
        }
        return Quantity(siValue / other.siValue, dimension / other.dimension)
    }

    operator fun unaryMinus(): Quantity = Quantity(-siValue, dimension)

    fun scaled(factor: Double): Quantity {
        require(factor.isFinite()) { "Scale factor must be finite, was $factor" }
        return Quantity(siValue * factor, dimension)
    }

    /** Convert to a display unit of the same dimension. Output boundary only. */
    fun valueIn(unit: SiUnit): Double {
        if (unit.dimension != dimension) {
            throw DimensionMismatchException(
                "Cannot express dimension $dimension in unit '${unit.symbol}' (${unit.dimension})"
            )
        }
        val result = siValue / unit.toSiFactor
        if (!result.isFinite()) {
            throw ArithmeticException("Unit conversion produced a non-finite result")
        }
        return result
    }

    private fun requireSameDimension(other: Quantity, operation: String) {
        if (dimension != other.dimension) {
            throw DimensionMismatchException(
                "Cannot $operation quantities with incompatible dimensions: $dimension vs ${other.dimension}"
            )
        }
    }

    override fun equals(other: Any?): Boolean =
        other is Quantity && other.siValue == siValue && other.dimension == dimension

    override fun hashCode(): Int = 31 * siValue.hashCode() + dimension.hashCode()

    override fun toString(): String = "$siValue [SI, $dimension]"

    companion object {
        /** Input boundary: attach a unit and convert to the SI representation. */
        fun of(value: Double, unit: SiUnit): Quantity {
            require(value.isFinite()) { "Quantity value must be finite, was $value" }
            require(unit.toSiFactor.isFinite() && unit.toSiFactor > 0.0) {
                "Unit conversion factor must be finite and positive"
            }
            return Quantity(value * unit.toSiFactor, unit.dimension)
        }

        fun si(value: Double, dimension: Dimension): Quantity {
            require(value.isFinite()) { "Quantity value must be finite, was $value" }
            return Quantity(value, dimension)
        }
    }
}
