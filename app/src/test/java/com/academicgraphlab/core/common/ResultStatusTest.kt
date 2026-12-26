package com.academicgraphlab.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultStatusTest {

    @Test
    fun `numerical results carry method and precision`() {
        val status = ResultStatus.Numerical(0.3333333, method = "adaptive Simpson", precision = 1e-7)
        assertEquals("adaptive Simpson", status.method)
        assertTrue(status.precision > 0.0)
    }

    @Test
    fun `undefined and unresolved are distinct from value-bearing statuses`() {
        val undefined: ResultStatus<Double> = ResultStatus.Undefined("division by zero at x = 2")
        val unresolved: ResultStatus<Double> = ResultStatus.Unresolved("root search did not converge")
        assertTrue(undefined is ResultStatus.Undefined)
        assertTrue(unresolved is ResultStatus.Unresolved)
    }
}
