package com.academicgraphlab.core.validation

class ExpressionLimitException(message: String) : IllegalArgumentException(message)

/**
 * Resource limits applied to user-supplied expressions (blueprint §4 Safety, §14).
 * User text is never executed as code; it is parsed into an AST and evaluated
 * only within these bounds.
 */
data class ExpressionLimits(
    val maxTextLength: Int = 512,
    val maxAstDepth: Int = 64,
    val maxAstNodes: Int = 256,
    val maxEvaluationOperations: Long = 10_000,
    val evaluationBudgetMillis: Long = 50,
) {
    init {
        require(maxTextLength > 0) { "maxTextLength must be positive" }
        require(maxAstDepth > 0) { "maxAstDepth must be positive" }
        require(maxAstNodes > 0) { "maxAstNodes must be positive" }
        require(maxEvaluationOperations > 0) { "maxEvaluationOperations must be positive" }
        require(evaluationBudgetMillis > 0) { "evaluationBudgetMillis must be positive" }
    }

    /** First gate: raw text length, checked before any parsing work. */
    fun checkText(text: String) {
        if (text.length > maxTextLength) {
            throw ExpressionLimitException(
                "Expression exceeds the maximum length of $maxTextLength characters (was ${text.length})"
            )
        }
    }
}
