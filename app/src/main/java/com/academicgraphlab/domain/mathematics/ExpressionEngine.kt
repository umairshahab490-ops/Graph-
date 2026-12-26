package com.academicgraphlab.domain.mathematics

import com.academicgraphlab.core.common.ResultStatus
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits

/**
 * Typed AST nodes (blueprint §4). Expressions are structured data, never
 * executable source code. Stage A defines the contract; the lexer/parser that
 * produces these nodes is Stage B.
 */
sealed interface ExpressionNode {
    data class NumberLiteral(val value: Double) : ExpressionNode
    data class Variable(val name: String) : ExpressionNode
    data class Unary(val operator: UnaryOperator, val operand: ExpressionNode) : ExpressionNode
    data class Binary(val operator: BinaryOperator, val left: ExpressionNode, val right: ExpressionNode) : ExpressionNode
    data class FunctionCall(val name: String, val arguments: List<ExpressionNode>) : ExpressionNode
}

enum class UnaryOperator { NEGATE }

enum class BinaryOperator { ADD, SUBTRACT, MULTIPLY, DIVIDE, POWER }

sealed interface ParseOutcome {
    data class Success(val ast: ExpressionNode) : ParseOutcome
    data class InvalidSyntax(val message: String, val offset: Int) : ParseOutcome
    data class Rejected(val reason: String) : ParseOutcome
}

/** Lexer + parser + structural limits. Implemented in Stage B. */
interface ExpressionParser {
    fun parse(text: String, limits: ExpressionLimits): ParseOutcome
}

/** Checks function names, arity, domains, variable scope (blueprint §4). Stage B. */
interface SemanticValidator {
    fun validate(ast: ExpressionNode, allowedVariables: Set<String>): ValidationOutcome
}

sealed interface ValidationOutcome {
    data object Valid : ValidationOutcome
    data class Invalid(val reason: String) : ValidationOutcome
}

/**
 * Numeric evaluation of validated ASTs only. Angle mode is an explicit input.
 * Division by zero / out-of-domain inputs return [ResultStatus.Undefined],
 * never a fabricated number. Stage B.
 */
interface ExpressionEvaluator {
    fun evaluate(
        ast: ExpressionNode,
        bindings: Map<String, Double>,
        angleMode: AngleMode,
        limits: ExpressionLimits,
    ): ResultStatus<Double>
}
