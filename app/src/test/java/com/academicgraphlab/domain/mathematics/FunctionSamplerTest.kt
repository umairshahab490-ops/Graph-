package com.academicgraphlab.domain.mathematics

import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FunctionSamplerTest {
    private val parser = DefaultExpressionParser()
    private val sampler = DefaultFunctionSampler()

    private fun ast(expression: String): ExpressionNode {
        val parsed = parser.parse(expression, ExpressionLimits())
        return (parsed as ParseOutcome.Success).ast
    }

    @Test
    fun reciprocalSingularityProducesSeparateBranches() {
        val curve = sampler.sample(
            ast("1/(x-2)"),
            "x",
            ViewportBounds(-5.0, 5.0, -10.0, 10.0),
            AngleMode.RADIANS,
        )

        assertTrue("Expected drawable samples on both sides of the pole", curve.branches.size >= 2)
        assertTrue(curve.branches.any { branch -> branch.points.any { point -> point.x < 2.0 } })
        assertTrue(curve.branches.any { branch -> branch.points.any { point -> point.x > 2.0 } })

        val crossesPole = curve.branches.any { branch ->
            val xValues = branch.points.map(SamplePoint::x)
            val minimumX = xValues.minOrNull()
            val maximumX = xValues.maxOrNull()
            minimumX != null && maximumX != null && minimumX < 2.0 && maximumX > 2.0
        }
        assertFalse("A rendered branch must not bridge the singularity at x = 2", crossesPole)
    }

    @Test
    fun sineProducesFiniteBranch() {
        val curve = sampler.sample(
            ast("sin(x)"),
            "x",
            ViewportBounds(-6.0, 6.0, -2.0, 2.0),
            AngleMode.RADIANS,
        )

        assertTrue("Expected at least one sine branch", curve.branches.isNotEmpty())
        val points = curve.branches.flatMap { branch -> branch.points }
        assertTrue("All drawable sine samples must have finite y values", points.all { point ->
            point.y?.isFinite() == true
        })
    }

    @Test
    fun pointBudgetIsBoundedAcrossAllBranches() {
        val maximumPoints = 60
        val curve = sampler.sample(
            ast("sin(x*x)"),
            "x",
            ViewportBounds(-100.0, 100.0, -2.0, 2.0),
            AngleMode.RADIANS,
            SamplingBudget(maximumPoints, 8, 100),
        )

        val sampledPointCount = curve.branches.sumOf { branch -> branch.points.size }
        assertTrue(
            "Total points across every branch must not exceed the configured budget",
            sampledPointCount <= maximumPoints,
        )
    }
}
