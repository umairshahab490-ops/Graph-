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

data class GraphUiState(
    val expression: String = "sin(x)",
    val viewport: ViewportBounds = ViewportBounds(-10.0, 10.0, -5.0, 5.0),
    val curve: SampledCurve? = null,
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

    init {
        plot()
    }

    fun setExpression(value: String) {
        _state.value = _state.value.copy(expression = value)
    }

    fun setAngleMode(value: AngleMode) {
        _state.value = _state.value.copy(angleMode = value)
        plot()
    }

    fun setTrace(value: Double?) {
        val current = _state.value
        val readout = value?.let { x ->
            val y = current.curve?.branches?.firstNotNullOfOrNull { branch ->
                branch.points.zipWithNext().firstNotNullOfOrNull { (left, right) ->
                    val leftY = left.y
                    val rightY = right.y
                    if (leftY != null && rightY != null && x >= left.x && x <= right.x && right.x > left.x) {
                        val fraction = (x - left.x) / (right.x - left.x)
                        leftY + fraction * (rightY - leftY)
                    } else {
                        null
                    }
                }
            }
            if (y != null && y.isFinite()) {
                "x = ${"%.4f".format(Locale.US, x)}    y = ${"%.4f".format(Locale.US, y)}"
            } else {
                "x = ${"%.4f".format(Locale.US, x)}    y is undefined here"
            }
        }
        _state.value = current.copy(traceX = value, traceReadout = readout)
    }

    fun clearTrace() {
        setTrace(null)
    }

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
        plotJob = viewModelScope.launch {
            delay(120)
            runPlot()
        }
    }

    fun plot() {
        plotJob?.cancel()
        plotJob = viewModelScope.launch { runPlot() }
    }

    private suspend fun runPlot() {
        val snapshot = _state.value
        if (snapshot.expression.isBlank()) {
            _state.value = snapshot.copy(curve = null, message = "Enter an expression.", isPlotting = false)
            return
        }

        _state.value = snapshot.copy(isPlotting = true, message = "Plotting…")
        val result = withContext(Dispatchers.Default) {
            when (val parsed = parser.parse(snapshot.expression, ExpressionLimits())) {
                is ParseOutcome.Success -> when (val validation = validator.validate(parsed.ast, setOf("x"))) {
                    is ValidationOutcome.Valid ->
                        sampler.sample(parsed.ast, "x", snapshot.viewport, snapshot.angleMode)
                    is ValidationOutcome.Invalid -> SampledCurve(emptyList(), listOf(validation.reason))
                }
                is ParseOutcome.InvalidSyntax ->
                    SampledCurve(emptyList(), listOf(parsed.message + " (at " + parsed.offset + ")"))
                is ParseOutcome.Rejected -> SampledCurve(emptyList(), listOf(parsed.reason))
            }
        }

        if (snapshot.expression != _state.value.expression ||
            snapshot.viewport != _state.value.viewport ||
            snapshot.angleMode != _state.value.angleMode
        ) {
            return
        }

        _state.value = _state.value.copy(
            curve = result,
            traceReadout = null,
            message = result.warnings.firstOrNull()
                ?: if (result.branches.isEmpty()) "No curve to display."
                else "Plot ready · ${result.branches.size} branch(es)",
            isPlotting = false,
        )
    }
}
