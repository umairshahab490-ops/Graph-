package com.academicgraphlab.presentation.home
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.academicgraphlab.navigation.Routes
private data class Entry(val route:String,val title:String,val subtitle:String)
private val entries=listOf(
 Entry(Routes.GRAPH,"Graph Studio","Interactive 2D function plotting — Stage C"),
 Entry(Routes.PHYSICS,"Physics Lab","Mechanics simulations — Stages F–G"),
 Entry(Routes.CALCULATOR,"Calculator","Safe scientific calculator — Stages B, E"),
 Entry(Routes.LEARN,"Learn","Concepts, lessons, practice — Stages I–J"),
 Entry(Routes.PROJECTS,"My Projects","Saved work, offline — Stage K")
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun HomeScreen(onOpen:(String)->Unit){
 Scaffold(topBar={TopAppBar(title={Text("Academic Graph Lab")})}){padding->
  Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Text("Stage C preview: plot functions, explore coordinates, and inspect curves. Other learning and physics areas are being built in later stages.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   entries.forEach{entry->Card(onClick={onOpen(entry.route)},modifier=Modifier.fillMaxWidth()){
    Column(Modifier.padding(16.dp)){Text(entry.title,style=MaterialTheme.typography.titleMedium);Text(entry.subtitle,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=4.dp))}
   }}
  }
 }
}