package com.academicgraphlab.domain.analysis

import com.academicgraphlab.core.common.ResultStatus
import com.academicgraphlab.domain.mathematics.ExpressionNode

/**
 * Graph analysis contract (blueprint §5, Stage D).
 * Every reported feature carries its status, method and search interval.
 * A curve crossing a pixel row is not a root; features must be established
 * numerically or symbolically, never visually.
 */
data class GraphFeature(
    val x: Double,
    val y: ResultStatus<Double>,
    val method: String,
    val searchInterval: ClosedFloatingPointRange<Double>,
)

interface GraphAnalyzer {
    fun roots(ast: ExpressionNode, variable: String, interval: ClosedFloatingPointRange<Double>): List<GraphFeature>
    fun intersections(
        left: ExpressionNode,
        right: ExpressionNode,
        variable: String,
        interval: ClosedFloatingPointRange<Double>,
    ): List<GraphFeature>
    fun extrema(ast: ExpressionNode, variable: String, interval: ClosedFloatingPointRange<Double>): List<GraphFeature>
}
