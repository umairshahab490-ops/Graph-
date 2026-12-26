package com.academicgraphlab.domain.mathematics

import com.academicgraphlab.core.common.ResultStatus
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import kotlin.math.*

/** Bounded numeric evaluator. Run semantic validation before calling this API. */
class DefaultExpressionEvaluator : ExpressionEvaluator {
    override fun evaluate(
        ast: ExpressionNode,
        bindings: Map<String, Double>,
        angleMode: AngleMode,
        limits: ExpressionLimits
    ): ResultStatus<Double> {
        val start = System.nanoTime()
        val budget = if (limits.evaluationBudgetMillis > Long.MAX_VALUE / 1_000_000L)
            Long.MAX_VALUE else limits.evaluationBudgetMillis * 1_000_000L
        val state = State(start, budget, limits.maxEvaluationOperations, limits.maxAstDepth)
        val values = bindings.mapKeys { it.key.lowercase() }
        return try {
            val result = visit(ast, values, angleMode, state, 1)
            if (result.isFinite()) ResultStatus.Numerical(result, "IEEE-754 Double AST evaluation", Math.ulp(result))
            else ResultStatus.Unresolved("The expression produced a non-finite numeric result")
        } catch (e: Undefined) {
            ResultStatus.Undefined(e.message ?: "Outside mathematical domain")
        } catch (e: Limit) {
            ResultStatus.Unresolved(e.message ?: "Evaluation limit exceeded")
        } catch (e: CannotEvaluate) {
            ResultStatus.Unresolved(e.message ?: "The engine could not evaluate this expression")
        }
    }

    private fun visit(node: ExpressionNode, vars: Map<String, Double>, mode: AngleMode,
                      state: State, depth: Int): Double {
        state.tick(depth)
        return when (node) {
            is ExpressionNode.NumberLiteral -> node.value
            is ExpressionNode.Variable -> when (node.name.lowercase()) {
                "pi" -> PI
                "e" -> E
                else -> vars[node.name.lowercase()]?.takeIf { it.isFinite() }
                    ?: throw CannotEvaluate("No finite value was supplied for '${node.name}'")
            }
            is ExpressionNode.Unary -> -visit(node.operand, vars, mode, state, depth + 1)
            is ExpressionNode.Binary -> {
                val a = visit(node.left, vars, mode, state, depth + 1)
                val b = visit(node.right, vars, mode, state, depth + 1)
                when (node.operator) {
                    BinaryOperator.ADD -> a + b
                    BinaryOperator.SUBTRACT -> a - b
                    BinaryOperator.MULTIPLY -> a * b
                    BinaryOperator.DIVIDE -> { if (b == 0.0) throw Undefined("Division by zero"); a / b }
                    BinaryOperator.POWER -> {
                        if (a == 0.0 && b < 0.0) throw Undefined("Zero cannot be raised to a negative power")
                        if (a < 0.0 && b % 1.0 != 0.0)
                            throw Undefined("A negative base requires an integer exponent in the real-number engine")
                        a.pow(b)
                    }
                }
            }
            is ExpressionNode.FunctionCall -> {
                if (node.arguments.size != 1) throw CannotEvaluate("Function '${node.name}' has invalid arity")
                function(node.name.lowercase(), visit(node.arguments.single(), vars, mode, state, depth + 1), mode)
            }
        }
    }

    private fun function(name: String, x: Double, mode: AngleMode): Double {
        val radians = mode.toRadians(x)
        return when (name) {
            "sin" -> sin(radians)
            "cos" -> cos(radians)
            "tan" -> { if (abs(cos(radians)) < 1e-12) throw Undefined("tan is undefined at this angle"); tan(radians) }
            "asin" -> { if (x !in -1.0..1.0) throw Undefined("asin requires an input from -1 to 1"); mode.fromRadians(asin(x)) }
            "acos" -> { if (x !in -1.0..1.0) throw Undefined("acos requires an input from -1 to 1"); mode.fromRadians(acos(x)) }
            "atan" -> mode.fromRadians(atan(x))
            "sinh" -> sinh(x)
            "cosh" -> cosh(x)
            "tanh" -> tanh(x)
            "exp" -> exp(x)
            "ln" -> { if (x <= 0.0) throw Undefined("ln requires an input greater than zero"); ln(x) }
            "log" -> { if (x <= 0.0) throw Undefined("log requires an input greater than zero"); log10(x) }
            "sqrt" -> { if (x < 0.0) throw Undefined("sqrt requires a non-negative input"); sqrt(x) }
            "abs" -> abs(x)
            "floor" -> floor(x)
            "ceil" -> ceil(x)
            else -> throw CannotEvaluate("Unsupported function '$name'")
        }
    }

    private class State(private val start: Long, private val budget: Long,
                        private val maxOps: Long, private val maxDepth: Int) {
        private var operations = 0L
        fun tick(depth: Int) {
            operations++
            if (operations > maxOps) throw Limit("Evaluation exceeded the operation limit")
            if (depth > maxDepth) throw Limit("Evaluation exceeded the AST depth limit")
            if (System.nanoTime() - start > budget) throw Limit("Evaluation exceeded the time budget")
        }
    }
    private class Undefined(message: String) : IllegalArgumentException(message)
    private class Limit(message: String) : IllegalArgumentException(message)
    private class CannotEvaluate(message: String) : IllegalArgumentException(message)
    private companion object { const val E = 2.718281828459045 }
}
