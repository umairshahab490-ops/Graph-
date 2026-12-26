package com.academicgraphlab.domain.mathematics

/**
 * Adaptive sampling contract (blueprint §5).
 *
 * Hard rules for any implementation (Stage C):
 * - sample over the visible domain and refine where curvature or suspicion is high;
 * - detect invalid values, steep changes and discontinuities;
 * - split the curve into separate branches at singularities — for y = 1/(x-2)
 *   the renderer must never receive a single branch bridging x = 2;
 * - fixed-step sampling alone is not acceptable;
 * - sampling runs off the main thread and respects the sampling budget.
 */
data class ViewportBounds(
    val xMin: Double,
    val xMax: Double,
    val yMin: Double,
    val yMax: Double,
) {
    init {
        require(xMin < xMax) { "xMin must be less than xMax" }
        require(yMin < yMax) { "yMin must be less than yMax" }
    }
}

/** y == null marks an undefined sample (out of domain); it must not be plotted. */
data class SamplePoint(val x: Double, val y: Double?)

data class CurveBranch(val points: List<SamplePoint>)

data class SamplingBudget(
    val maxPoints: Int = 4096,
    val maxRefinementDepth: Int = 8,
    val timeBudgetMillis: Long = 100,
)

data class SampledCurve(
    val branches: List<CurveBranch>,
    val warnings: List<String>,
)

interface FunctionSampler {
    fun sample(
        ast: ExpressionNode,
        variable: String,
        bounds: ViewportBounds,
        budget: SamplingBudget,
    ): SampledCurve
}
