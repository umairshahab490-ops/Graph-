package com.academicgraphlab.domain.mathematics

import org.junit.Assert.assertThrows
import org.junit.Test

class ViewportBoundsTest {

    @Test
    fun `valid bounds are accepted`() {
        ViewportBounds(xMin = -10.0, xMax = 10.0, yMin = -5.0, yMax = 5.0)
    }

    @Test
    fun `degenerate or inverted bounds are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            ViewportBounds(xMin = 10.0, xMax = -10.0, yMin = -5.0, yMax = 5.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ViewportBounds(xMin = -10.0, xMax = 10.0, yMin = 5.0, yMax = 5.0)
        }
    }
}
