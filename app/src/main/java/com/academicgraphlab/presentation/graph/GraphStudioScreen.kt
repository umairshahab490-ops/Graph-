package com.academicgraphlab.presentation.graph

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.domain.mathematics.ViewportBounds
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphStudioScreen(
    onBack: () -> Unit,
    vm: GraphStudioViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val latestState by rememberUpdatedState(state)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("2D Graph Studio") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = { TextButton(onClick = vm::resetViewport) { Text("Reset") } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.functions.forEachIndexed { index, function ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = function.expression,
                        onValueChange = { vm.setExpression(function.id, it) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("f${index + 1}(x)") },
                        placeholder = { Text(if (index == 0) "e.g. sin(x), x^2, 1/x" else "Enter another function") },
                        isError = function.error != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { vm.plot() }),
                    )
                    if (state.functions.size > 1) {
                        TextButton(onClick = { vm.removeFunction(function.id) }) { Text("Remove") }
                    }
                }
                function.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = vm::addFunction, enabled = state.functions.size < 4) {
                    Text(if (state.functions.size < 4) "＋ Add function" else "4 function limit")
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = vm::plot, enabled = !state.isPlotting) {
                    Text(if (state.isPlotting) "Plotting…" else "Plot")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.angleMode == AngleMode.RADIANS,
                    onClick = { vm.setAngleMode(AngleMode.RADIANS) },
                    label = { Text("Radians") },
                )
                FilterChip(
                    selected = state.angleMode == AngleMode.DEGREES,
                    onClick = { vm.setAngleMode(AngleMode.DEGREES) },
                    label = { Text("Degrees") },
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = vm::clearTrace, enabled = state.traceX != null) { Text("Clear trace") }
            }

            Card(modifier = Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                GraphCanvas(
                    curves = state.functions.map { it.curve },
                    bounds = state.viewport,
                    traceX = state.traceX,
                    modifier = Modifier
                        .pointerInput(Unit) {
                            detectTransformGestures { centroid, pan, zoom, _ ->
                                val bounds = latestState.viewport
                                val left = 58.dp.toPx()
                                val right = 16.dp.toPx()
                                val top = 18.dp.toPx()
                                val bottom = 38.dp.toPx()
                                val plotWidth = (size.width - left - right).coerceAtLeast(1f).toDouble()
                                val plotHeight = (size.height - top - bottom).coerceAtLeast(1f).toDouble()
                                val safeZoom = zoom.coerceIn(0.5f, 2f).toDouble()
                                val newWidth = (bounds.xMax - bounds.xMin) / safeZoom
                                val newHeight = (bounds.yMax - bounds.yMin) / safeZoom
                                val anchorX = ((centroid.x - left) / plotWidth).coerceIn(0.0, 1.0)
                                val anchorY = ((centroid.y - top) / plotHeight).coerceIn(0.0, 1.0)
                                val worldX = bounds.xMin + anchorX * (bounds.xMax - bounds.xMin)
                                val worldY = bounds.yMax - anchorY * (bounds.yMax - bounds.yMin)
                                val xMin = worldX - anchorX * newWidth - pan.x / plotWidth * (bounds.xMax - bounds.xMin)
                                val yMax = worldY + anchorY * newHeight + pan.y / plotHeight * (bounds.yMax - bounds.yMin)
                                vm.setViewport(ViewportBounds(
                                    xMin, xMin + max(1e-6, newWidth),
                                    yMax - max(1e-6, newHeight), yMax
                                ))
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { position ->
                                val bounds = latestState.viewport
                                val left = 58.dp.toPx()
                                val right = 16.dp.toPx()
                                val plotWidth = (size.width - left - right).coerceAtLeast(1f)
                                if (position.x in left..(size.width - right)) {
                                    val x = bounds.xMin + (position.x - left).toDouble() / plotWidth *
                                        (bounds.xMax - bounds.xMin)
                                    vm.setTrace(x)
                                }
                            }
                        },
                )
            }

            Text(
                text = state.traceReadout ?: state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Drag to pan · Pinch to zoom · Tap to inspect all plotted functions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
