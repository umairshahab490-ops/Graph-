package com.academicgraphlab.presentation.graph

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import com.academicgraphlab.domain.mathematics.*
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FunctionInput(
    val id: Int,
    val expression: String,
    val curve: SampledCurve? = null,
    val error: String? = null,
)

data class GraphUiState(
    val functions: List<FunctionInput> = listOf(FunctionInput(1, "sin(x)")),
    val nextFunctionId: Int = 2,
    val viewport: ViewportBounds = ViewportBounds(-10.0, 10.0, -5.0, 5.0),
    val traceX: Double? = null,
    val traceReadout: String? = null,
    val angleMode: AngleMode = AngleMode.RADIANS,
    val message: String = "Enter a function of x and tap Plot.",
    val isPlotting: Boolean = false,
)

class GraphStudioViewModel : ViewModel() {
    private val parser = DefaultExpressionParser()
    private val validator = DefaultSemanticValidator()
    private val sampler = DefaultFunctionSampler(validator, DefaultExpressionEvaluator())
    private val _state = MutableStateFlow(GraphUiState())
    val state: StateFlow<GraphUiState> = _state.asStateFlow()
    private var plotJob: Job? = null

    init { plot() }

    fun setExpression(id: Int, value: String) {
        _state.value = _state.value.copy(
            functions = _state.value.functions.map { if (it.id == id) it.copy(expression = value, error = null) else it }
        )
    }

    fun addFunction() {
        val current = _state.value
        if (current.functions.size >= MAX_FUNCTIONS) return
        _state.value = current.copy(
            functions = current.functions + FunctionInput(current.nextFunctionId, ""),
            nextFunctionId = current.nextFunctionId + 1,
            message = "Add a function expression, then tap Plot.",
        )
    }

    fun removeFunction(id: Int) {
        val current = _state.value
        if (current.functions.size <= 1) return
        _state.value = current.copy(functions = current.functions.filterNot { it.id == id })
        plot()
    }

    fun setAngleMode(value: AngleMode) {
        _state.value = _state.value.copy(angleMode = value)
        plot()
    }

    fun setTrace(value: Double?) {
        val current = _state.value
        val readouts = current.functions.mapNotNull { function ->
            val y = function.curve?.branches?.firstNotNullOfOrNull { branch ->
                branch.points.zipWithNext().firstNotNullOfOrNull { (left, right) ->
                    val leftY = left.y
                    val rightY = right.y
                    if (leftY != null && rightY != null && value != null &&
                        value >= left.x && value <= right.x && right.x > left.x
                    ) {
                        val fraction = (value - left.x) / (right.x - left.x)
                        leftY + fraction * (rightY - leftY)
                    } else null
                }
            }
            if (y != null && y.isFinite()) "${function.expression}: y = ${"%.4f".format(Locale.US, y)}" else null
        }
        val readout = value?.let { x ->
            "x = ${"%.4f".format(Locale.US, x)}  ·  " +
                (readouts.takeIf { it.isNotEmpty() }?.joinToString("  |  ") ?: "no defined curve value here")
        }
        _state.value = current.copy(traceX = value, traceReadout = readout)
    }

    fun clearTrace() = setTrace(null)

    fun setViewport(value: ViewportBounds) {
        _state.value = _state.value.copy(viewport = value)
        schedulePlot()
    }

    fun resetViewport() {
        setViewport(ViewportBounds(-10.0, 10.0, -5.0, 5.0))
        clearTrace()
    }

    private fun schedulePlot() {
        plotJob?.cancel()
        plotJob = viewModelScope.launch { delay(160); runPlot() }
    }

    fun plot() {
        plotJob?.cancel()
        plotJob = viewModelScope.launch { runPlot() }
    }

    private suspend fun runPlot() {
        val snapshot = _state.value
        if (snapshot.functions.all { it.expression.isBlank() }) {
            _state.value = snapshot.copy(
                functions = snapshot.functions.map { it.copy(curve = null, error = null) },
                message = "Enter at least one function.",
                isPlotting = false,
            )
            return
        }
        _state.value = snapshot.copy(isPlotting = true, message = "Plotting functions…")
        val results = withContext(Dispatchers.Default) {
            snapshot.functions.map { function ->
                if (function.expression.isBlank()) function.copy(curve = null, error = null)
                else {
                    when (val parsed = parser.parse(function.expression, ExpressionLimits())) {
                        is ParseOutcome.Success -> when (val validation = validator.validate(parsed.ast, setOf("x"))) {
                            is ValidationOutcome.Valid -> function.copy(
                                curve = sampler.sample(parsed.ast, "x", snapshot.viewport, snapshot.angleMode),
                                error = null,
                            )
                            is ValidationOutcome.Invalid -> function.copy(curve = null, error = validation.reason)
                        }
                        is ParseOutcome.InvalidSyntax -> function.copy(
                            curve = null, error = parsed.message + " (at " + parsed.offset + ")"
                        )
                        is ParseOutcome.Rejected -> function.copy(curve = null, error = parsed.reason)
                    }
                }
            }
        }

        if (snapshot.functions.map { it.id to it.expression } != _state.value.functions.map { it.id to it.expression } ||
            snapshot.viewport != _state.value.viewport || snapshot.angleMode != _state.value.angleMode
        ) return

        val successful = results.count { it.curve?.branches?.isNotEmpty() == true }
        val errors = results.count { it.error != null }
        _state.value = _state.value.copy(
            functions = results,
            traceReadout = null,
            message = when {
                successful > 0 -> "Plotted $successful of ${results.count { it.expression.isNotBlank() }} function(s)" +
                    if (errors > 0) " · $errors error(s)" else ""
                errors > 0 -> "Check the function expressions."
                else -> "No drawable curves in this viewport."
            },
            isPlotting = false,
        )
    }

    private companion object { const val MAX_FUNCTIONS = 4 }
}
