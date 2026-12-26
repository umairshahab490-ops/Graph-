package com.academicgraphlab.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.academicgraphlab.presentation.common.PlaceholderScreen
import com.academicgraphlab.presentation.home.HomeScreen
import com.academicgraphlab.presentation.graph.GraphStudioScreen
object Routes { const val HOME="home"; const val GRAPH="graph"; const val PHYSICS="physics"; const val CALCULATOR="calculator"; const val LEARN="learn"; const val PROJECTS="projects" }
@Composable fun AppNavigation(){
 val nav=rememberNavController()
 NavHost(navController=nav,startDestination=Routes.HOME){
  composable(Routes.HOME){HomeScreen(onOpen={nav.navigate(it)})}
  composable(Routes.GRAPH){GraphStudioScreen(onBack={nav.popBackStack()})}
  composable(Routes.PHYSICS){PlaceholderScreen("Physics Lab","Stages F–G","Unit-aware mechanics simulations with stated assumptions, analytical validation and interactive parameters.",onBack={nav.popBackStack()})}
  composable(Routes.CALCULATOR){PlaceholderScreen("Calculator","Stages B and E","Scientific calculator built on the safe expression engine. User text is never executed as code.",onBack={nav.popBackStack()})}
  composable(Routes.LEARN){PlaceholderScreen("Learn","Stages I–J","Universal concept library, lessons, worked examples and practice. Curriculum packs come later.",onBack={nav.popBackStack()})}
  composable(Routes.PROJECTS){PlaceholderScreen("My Projects","Stage K","Saved graphs and experiments with reproducible settings. Persistence integration is planned.",onBack={nav.popBackStack()})}
 }
}