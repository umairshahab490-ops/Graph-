package com.academicgraphlab.core.validation

import org.junit.Assert.assertThrows
import org.junit.Test

class ExpressionLimitsTest {

    @Test
    fun `text within the limit passes the first gate`() {
        ExpressionLimits().checkText("2+3*4")
    }

    @Test
    fun `oversized text is rejected before parsing`() {
        val limits = ExpressionLimits(maxTextLength = 16)
        assertThrows(ExpressionLimitException::class.java) {
            limits.checkText("1+".repeat(20))
        }
    }

    @Test
    fun `non-positive limits are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { ExpressionLimits(maxTextLength = 0) }
        assertThrows(IllegalArgumentException::class.java) { ExpressionLimits(maxAstDepth = -1) }
        assertThrows(IllegalArgumentException::class.java) { ExpressionLimits(maxAstNodes = 0) }
        assertThrows(IllegalArgumentException::class.java) { ExpressionLimits(maxEvaluationOperations = 0) }
        assertThrows(IllegalArgumentException::class.java) { ExpressionLimits(evaluationBudgetMillis = 0) }
    }
}
