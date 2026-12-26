package com.academicgraphlab.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.academicgraphlab.presentation.common.PlaceholderScreen
import com.academicgraphlab.presentation.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val GRAPH = "graph"
    const val PHYSICS = "physics"
    const val CALCULATOR = "calculator"
    const val LEARN = "learn"
    const val PROJECTS = "projects"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(onOpen = { route -> navController.navigate(route) })
        }
        composable(Routes.GRAPH) {
            PlaceholderScreen(
                title = "Graph Studio",
                plannedStage = "Stages C–D",
                description = "Adaptive 2D plotting with discontinuity handling, trace, zoom/pan and graph analysis. The sampler and renderer contracts are defined; implementation follows the roadmap.",
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.PHYSICS) {
            PlaceholderScreen(
                title = "Physics Lab",
                plannedStage = "Stages F–G",
                description = "Unit-aware mechanics simulations with stated assumptions, analytical validation and interactive parameters. Model and solver contracts are defined.",
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.CALCULATOR) {
            PlaceholderScreen(
                title = "Calculator",
                plannedStage = "Stages B and E",
                description = "Scientific calculator built on the safe expression engine (lexer, parser, AST, validator, evaluator). No user text is ever executed as code.",
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.LEARN) {
            PlaceholderScreen(
                title = "Learn",
                plannedStage = "Stages I–J",
                description = "Universal concept library, lessons, worked examples and practice with provenance tracking. Curriculum packs come later.",
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.PROJECTS) {
            PlaceholderScreen(
                title = "My Projects",
                plannedStage = "Stage K",
                description = "Saved graphs and experiments with reproducible settings. The data model and migration strategy are defined in DATABASE_SCHEMA.md.",
                onBack = { navController.popBackStack() },
            )
        }
    }
}
