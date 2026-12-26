package com.academicgraphlab.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.academicgraphlab.navigation.Routes

private data class Entry(val route: String, val title: String, val subtitle: String)

private val entries = listOf(
    Entry(Routes.GRAPH, "Graph Studio", "2D plotting and analysis — Stages C–D"),
    Entry(Routes.PHYSICS, "Physics Lab", "Mechanics simulations — Stages F–G"),
    Entry(Routes.CALCULATOR, "Calculator", "Safe scientific calculator — Stages B, E"),
    Entry(Routes.LEARN, "Learn", "Concepts, lessons, practice — Stages I–J"),
    Entry(Routes.PROJECTS, "My Projects", "Saved work, offline — Stage K"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpen: (String) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Academic Graph Lab") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Stage A foundation build. Engines are contracted, not yet implemented — each area states its planned stage.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            entries.forEach { entry ->
                Card(
                    onClick = { onOpen(entry.route) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(entry.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            entry.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}
