package com.academicgraphlab.core.units

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class QuantityTest {

    @Test
    fun `addition of compatible dimensions succeeds`() {
        val sum = Quantity.of(2.0, SiUnit.METER) + Quantity.of(3.0, SiUnit.METER)
        assertEquals(5.0, sum.valueIn(SiUnit.METER), 0.0)
    }

    @Test
    fun `5 m plus 3 s is rejected`() {
        assertThrows(DimensionMismatchException::class.java) {
            Quantity.of(5.0, SiUnit.METER) + Quantity.of(3.0, SiUnit.SECOND)
        }
    }

    @Test
    fun `subtraction of incompatible dimensions is rejected`() {
        assertThrows(DimensionMismatchException::class.java) {
            Quantity.of(5.0, SiUnit.KILOGRAM) - Quantity.of(3.0, SiUnit.SECOND)
        }
    }

    @Test
    fun `unit conversion round trip preserves value`() {
        val distance = Quantity.of(5.0, SiUnit.KILOMETER)
        assertEquals(5000.0, distance.valueIn(SiUnit.METER), 0.0)
        assertEquals(5.0, distance.valueIn(SiUnit.KILOMETER), 1e-12)
    }

    @Test
    fun `km per hour converts to meters per second`() {
        val speed = Quantity.of(36.0, SiUnit.KILOMETER_PER_HOUR)
        assertEquals(10.0, speed.valueIn(SiUnit.METER_PER_SECOND), 1e-12)
    }

    @Test
    fun `F equals m a has force dimension`() {
        val mass = Quantity.of(2.0, SiUnit.KILOGRAM)
        val acceleration = Quantity.of(3.0, SiUnit.METER_PER_SECOND_SQUARED)
        val force = mass * acceleration
        assertEquals(Dimension.FORCE, force.dimension)
        assertEquals(6.0, force.valueIn(SiUnit.NEWTON), 0.0)
    }

    @Test
    fun `velocity times time yields length`() {
        val product = Quantity.of(10.0, SiUnit.METER_PER_SECOND) * Quantity.of(4.0, SiUnit.SECOND)
        assertEquals(Dimension.LENGTH, product.dimension)
        assertEquals(40.0, product.valueIn(SiUnit.METER), 0.0)
    }

    @Test
    fun `length divided by length is dimensionless`() {
        val ratio = Quantity.of(10.0, SiUnit.METER) / Quantity.of(4.0, SiUnit.METER)
        assertTrue(ratio.dimension.isDimensionless)
        assertEquals(2.5, ratio.siValue, 0.0)
    }

    @Test
    fun `kinetic energy has energy dimension`() {
        val mass = Quantity.of(2.0, SiUnit.KILOGRAM)
        val speed = Quantity.of(3.0, SiUnit.METER_PER_SECOND)
        val energy = (mass * speed * speed).scaled(0.5)
        assertEquals(Dimension.ENERGY, energy.dimension)
        assertEquals(9.0, energy.valueIn(SiUnit.JOULE), 0.0)
    }

    @Test
    fun `expressing a quantity in a mismatched unit is rejected`() {
        assertThrows(DimensionMismatchException::class.java) {
            Quantity.of(5.0, SiUnit.METER).valueIn(SiUnit.SECOND)
        }
    }

    @Test
    fun `NaN and infinity are rejected at input boundaries`() {
        assertThrows(IllegalArgumentException::class.java) {
            Quantity.of(Double.NaN, SiUnit.METER)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Quantity.of(Double.POSITIVE_INFINITY, SiUnit.SECOND)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Quantity.si(Double.NEGATIVE_INFINITY, Dimension.LENGTH)
        }
    }

    @Test
    fun `division by positive and negative zero is rejected`() {
        val numerator = Quantity.of(1.0, SiUnit.METER)
        for (zero in listOf(0.0, -0.0)) {
            assertThrows(ArithmeticException::class.java) {
                numerator / Quantity.si(zero, Dimension.DIMENSIONLESS)
            }
        }
    }

    @Test
    fun `arithmetic overflow is rejected`() {
        val huge = Quantity.si(Double.MAX_VALUE, Dimension.LENGTH)
        val two = Quantity.si(2.0, Dimension.DIMENSIONLESS)
        assertThrows(ArithmeticException::class.java) { huge * two }
        assertThrows(ArithmeticException::class.java) {
            huge + Quantity.si(Double.MAX_VALUE, Dimension.LENGTH)
        }
        assertThrows(ArithmeticException::class.java) {
            huge.scaled(2.0)
        }
    }

    @Test
    fun `non-finite scaling factors are rejected`() {
        val quantity = Quantity.of(2.0, SiUnit.METER)
        assertThrows(IllegalArgumentException::class.java) { quantity.scaled(Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { quantity.scaled(Double.POSITIVE_INFINITY) }
    }

    @Test
    fun `unit input conversion overflow is rejected`() {
        assertThrows(ArithmeticException::class.java) {
            Quantity.of(Double.MAX_VALUE, SiUnit.KILOMETER)
        }
    }

    @Test
    fun `unit output conversion overflow is rejected`() {
        val huge = Quantity.si(Double.MAX_VALUE, Dimension.LENGTH)
        assertThrows(ArithmeticException::class.java) {
            huge.valueIn(SiUnit.MILLIMETER)
        }
    }
}
