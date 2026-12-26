package com.academicgraphlab.core.common

/**
 * Every computed result carries an explicit status (blueprint §4).
 * An approximate or unresolved result must never be labelled exact.
 * Numerical and estimated results must state their method and precision/tolerance.
 */
sealed interface ResultStatus<out T> {
    /** Proven symbolic form or exact representation. */
    data class Exact<T>(val value: T, val form: String) : ResultStatus<T>

    /** Computed numeric value with stated method and precision. */
    data class Numerical<T>(val value: T, val method: String, val precision: Double) : ResultStatus<T>

    /** Approximation with identified method and tolerance. */
    data class Estimated<T>(val value: T, val method: String, val tolerance: Double) : ResultStatus<T>

    /** Expression is outside its mathematical domain. */
    data class Undefined(val reason: String) : ResultStatus<Nothing>

    /** The engine cannot establish a result. Never present this as a value. */
    data class Unresolved(val reason: String) : ResultStatus<Nothing>
}
