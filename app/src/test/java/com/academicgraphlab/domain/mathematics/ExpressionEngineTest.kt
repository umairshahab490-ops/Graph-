package com.academicgraphlab.domain.mathematics

import com.academicgraphlab.core.common.ResultStatus
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import org.junit.Assert.*
import org.junit.Test

class ExpressionEngineTest {
    private val parser = DefaultExpressionParser()
    private val validator = DefaultSemanticValidator()
    private val evaluator = DefaultExpressionEvaluator()
    private val limits = ExpressionLimits()

    private fun evaluate(source: String, vars: Map<String, Double> = emptyMap(),
                         mode: AngleMode = AngleMode.RADIANS): ResultStatus<Double> {
        val parsed = parser.parse(source, limits)
        assertTrue("Expected parse success for $source but got $parsed", parsed is ParseOutcome.Success)
        val ast = (parsed as ParseOutcome.Success).ast
        assertEquals(ValidationOutcome.Valid, validator.validate(ast, vars.keys))
        return evaluator.evaluate(ast, vars, mode, limits)
    }

    private fun value(result: ResultStatus<Double>): Double {
        assertTrue("Expected numerical result but got $result", result is ResultStatus.Numerical)
        return (result as ResultStatus.Numerical).value
    }

    @Test fun arithmeticPrecedence() { assertEquals(14.0, value(evaluate("2+3*4")), 1e-12) }
    @Test fun powerIsRightAssociative() { assertEquals(512.0, value(evaluate("2^3^2")), 1e-12) }
    @Test fun unaryMinusPrecedence() {
        assertEquals(-4.0, value(evaluate("-2^2")), 1e-12)
        assertEquals(0.25, value(evaluate("2^-2")), 1e-12)
    }
    @Test fun unicodeSuperscriptExponent() {
        assertEquals(9.0, value(evaluate("x²", mapOf("x" to 3.0))), 1e-12)
        assertEquals(0.25, value(evaluate("2⁻²")), 1e-12)
    }
    @Test fun approvedImplicitMultiplication() {
        assertEquals(7.0, value(evaluate("2x+3", mapOf("x" to 2.0))), 1e-12)
        assertEquals(6.0, value(evaluate("2(x+1)", mapOf("x" to 2.0))), 1e-12)
        assertEquals(2.0 * Math.E, value(evaluate("2e")), 1e-12)
    }
    @Test fun explicitDegreeMode() {
        assertEquals(0.5, value(evaluate("sin(30°)", mode = AngleMode.DEGREES)), 1e-12)
    }
    @Test fun constantsAndScientificNotation() {
        assertEquals(Math.PI, value(evaluate("pi")), 1e-12)
        assertEquals(1000.0, value(evaluate("1e3")), 1e-12)
    }
    @Test fun domainErrorsAreUndefined() {
        assertTrue(evaluate("1/0") is ResultStatus.Undefined)
        assertTrue(evaluate("1/(x-2)", mapOf("x" to 2.0)) is ResultStatus.Undefined)
        assertTrue(evaluate("sqrt(-1)") is ResultStatus.Undefined)
        assertTrue(evaluate("ln(0)") is ResultStatus.Undefined)
        assertTrue(evaluate("tan(90)", mode = AngleMode.DEGREES) is ResultStatus.Undefined)
    }
    @Test fun unknownFunctionAndWrongArityAreRejected() {
        val unknown = parser.parse("mystery(x)", limits) as ParseOutcome.Success
        assertTrue(validator.validate(unknown.ast, setOf("x")) is ValidationOutcome.Invalid)
        val arity = parser.parse("sin(1,2)", limits) as ParseOutcome.Success
        assertTrue(validator.validate(arity.ast, emptySet()) is ValidationOutcome.Invalid)
    }
    @Test fun syntaxOffsetsAndLimits() {
        val bad = parser.parse("2+@", limits)
        assertTrue(bad is ParseOutcome.InvalidSyntax)
        assertEquals(2, (bad as ParseOutcome.InvalidSyntax).offset)
        assertTrue(parser.parse("1+2+3+4", limits.copy(maxAstNodes = 3)) is ParseOutcome.Rejected)
        assertTrue(parser.parse("123456", limits.copy(maxTextLength = 5)) is ParseOutcome.Rejected)
        assertTrue(parser.parse("((((1))))", limits.copy(maxAstDepth = 3)) is ParseOutcome.Rejected)
    }
    @Test fun missingBindingIsUnresolved() {
        val ast = (parser.parse("x+1", limits) as ParseOutcome.Success).ast
        assertTrue(evaluator.evaluate(ast, emptyMap(), AngleMode.RADIANS, limits) is ResultStatus.Unresolved)
    }
}
