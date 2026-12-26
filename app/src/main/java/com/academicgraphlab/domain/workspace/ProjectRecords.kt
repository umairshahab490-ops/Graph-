package com.academicgraphlab.domain.workspace

import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.domain.mathematics.ViewportBounds

/**
 * Reproducibility records (blueprint §11). Saved work is independent of UI
 * layout and must reopen with identical settings after app updates.
 * These are domain-level records; Room entities and serialization are Stage K
 * groundwork defined in DATABASE_SCHEMA.md.
 */
data class SavedGraphRecord(
    val formatVersion: Int,
    val expressionEngineVersion: String,
    val expressions: List<String>,
    val angleMode: AngleMode,
    val viewport: ViewportBounds,
)

data class ExperimentRecord(
    val formatVersion: Int,
    val physicsEngineVersion: String,
    val modelId: String,
    val solverId: String,
    val angleMode: AngleMode,
    val unitSystem: String,
    val assumptions: List<String>,
    /** Parameter name to (SI value, unit symbol) pairs; units stored with values. */
    val parameters: Map<String, Pair<Double, String>>,
)
