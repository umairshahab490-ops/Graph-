package com.academicgraphlab.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.academicgraphlab.navigation.Routes

private data class Entry(
    val route: String,
    val title: String,
    val subtitle: String,
    val available: Boolean,
)

private val entries = listOf(
    Entry(Routes.GRAPH, "Graph Studio", "Interactive 2D function plotting", available = true),
    Entry(Routes.PHYSICS, "Physics Lab", "Mechanics simulations · Planned stage F–G", available = false),
    Entry(Routes.CALCULATOR, "Calculator", "Scientific calculator · Planned stage E", available = false),
    Entry(Routes.LEARN, "Learn", "Lessons and practice · Planned stages I–J", available = false),
    Entry(Routes.PROJECTS, "My Projects", "Saved work · Planned stage K", available = false),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpen: (String) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Academic Graph Lab") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "Explore mathematical functions with an interactive graph. More academic tools are in development.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            entries.forEach { entry ->
                Card(
                    onClick = { if (entry.available) onOpen(entry.route) },
                    enabled = entry.available,
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (entry.available) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                    ),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(entry.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            entry.subtitle,
                            modifier = Modifier.padding(top = 5.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!entry.available) {
                            Text(
                                "Coming later",
                                modifier = Modifier.padding(top = 8.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
