package com.academicgraphlab.core.common

/**
 * Version stamps persisted with saved projects for reproducibility (blueprint §11).
 * Bump the relevant constant whenever engine behaviour changes.
 */
object EngineVersion {
    const val EXPRESSION_ENGINE = "0.1.0-stage-a"
    const val PHYSICS_ENGINE = "0.1.0-stage-a"
    const val PROJECT_FORMAT = 1
}
