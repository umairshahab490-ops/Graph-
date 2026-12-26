package com.academicgraphlab.core.units

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Test

class AngleModeTest {

    @Test
    fun `sin of 30 degrees is one half when degree mode is explicit`() {
        assertEquals(0.5, sin(AngleMode.DEGREES.toRadians(30.0)), 1e-12)
    }

    @Test
    fun `radian mode passes values through unchanged`() {
        assertEquals(PI / 6.0, AngleMode.RADIANS.toRadians(PI / 6.0), 0.0)
    }

    @Test
    fun `degree radian round trip preserves the angle`() {
        val angle = 47.5
        assertEquals(angle, AngleMode.DEGREES.fromRadians(AngleMode.DEGREES.toRadians(angle)), 1e-12)
    }
}
