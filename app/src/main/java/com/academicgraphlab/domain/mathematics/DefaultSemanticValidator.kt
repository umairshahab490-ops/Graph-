package com.academicgraphlab.domain.mathematics

/** Checks supported functions, arity, variable scope, and finite literals. */
class DefaultSemanticValidator : SemanticValidator {
    override fun validate(ast: ExpressionNode, allowedVariables: Set<String>): ValidationOutcome = try {
        visit(ast, allowedVariables.map { it.lowercase() }.toSet(), 1)
        ValidationOutcome.Valid
    } catch (e: IllegalArgumentException) {
        ValidationOutcome.Invalid(e.message ?: "Invalid expression")
    }

    private fun visit(node: ExpressionNode, allowed: Set<String>, depth: Int) {
        require(depth <= 256) { "Expression tree is too deeply nested" }
        when (node) {
            is ExpressionNode.NumberLiteral -> require(node.value.isFinite()) { "Numeric literals must be finite" }
            is ExpressionNode.Variable -> require(node.name == "pi" || node.name == "e" || node.name in allowed) {
                "Unknown variable '${node.name}'"
            }
            is ExpressionNode.Unary -> visit(node.operand, allowed, depth + 1)
            is ExpressionNode.Binary -> {
                visit(node.left, allowed, depth + 1)
                visit(node.right, allowed, depth + 1)
            }
            is ExpressionNode.FunctionCall -> {
                require(node.name in FUNCTIONS) { "Unknown function '${node.name}'" }
                require(node.arguments.size == 1) { "Function '${node.name}' expects exactly one argument" }
                node.arguments.forEach { visit(it, allowed, depth + 1) }
            }
        }
    }

    private companion object {
        val FUNCTIONS = setOf("sin", "cos", "tan", "asin", "acos", "atan", "sinh", "cosh", "tanh",
            "exp", "ln", "log", "sqrt", "abs", "floor", "ceil")
    }
}
