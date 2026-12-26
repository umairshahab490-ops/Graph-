package com.academicgraphlab.domain.physics

import com.academicgraphlab.core.common.ResultStatus
import com.academicgraphlab.core.units.Quantity

/**
 * Physics model contracts (blueprint §6). Models are defined physical systems,
 * not plausible-looking animations. Every experiment states its assumptions,
 * governing equations, units, solver and validation checks.
 * Implementations are Stage F; interactive lab is Stage G.
 */
data class ParameterSpec(
    val name: String,
    val default: Quantity,
    val min: Quantity? = null,
    val max: Quantity? = null,
)

data class ExperimentDefinition(
    val modelId: String,
    val physicalSystem: String,
    val assumptions: List<String>,
    val governingEquations: List<String>,
    val parameters: List<ParameterSpec>,
    val solverId: String,
    val engineVersion: String,
)

data class ValidationCheck(val name: String, val passed: Boolean, val detail: String)

data class SimulationResult(
    val timeSeconds: List<Double>,
    val series: Map<String, List<Double>>,
    val derived: Map<String, ResultStatus<Quantity>>,
    val validation: List<ValidationCheck>,
)

sealed interface ModelOutcome {
    data class Success(val result: SimulationResult) : ModelOutcome
    data class InvalidInputs(val reasons: List<String>) : ModelOutcome
    data class Unstable(val reason: String) : ModelOutcome
}

interface PhysicsModel {
    val definition: ExperimentDefinition
    fun solve(inputs: Map<String, Quantity>): ModelOutcome
}

/**
 * Numerical solver contract. Solver choice depends on the model; no single
 * solver is best for every problem (blueprint §6). Planned implementations:
 * analytic where available, Euler (teaching/comparison), improved Euler,
 * RK4, and symplectic integration for conservative mechanical systems.
 */
interface NumericalSolver {
    val id: String
    fun advance(
        state: DoubleArray,
        time: Double,
        step: Double,
        derivatives: (state: DoubleArray, time: Double) -> DoubleArray,
    ): DoubleArray
}
