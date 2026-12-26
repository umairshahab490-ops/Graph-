package com.academicgraphlab.presentation.graph
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.domain.mathematics.ViewportBounds
import kotlin.math.max
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun GraphStudioScreen(onBack:()->Unit,vm:GraphStudioViewModel=viewModel()){
 val s by vm.state.collectAsState()
 val latest by rememberUpdatedState(s)
 Scaffold(topBar={TopAppBar(title={Text("2D Graph Studio")},navigationIcon={TextButton(onClick=onBack){Text("Back")}},actions={TextButton(onClick=vm::resetViewport){Text("Reset")}})}){pad->
  Column(Modifier.fillMaxSize().padding(pad).padding(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(s.expression,vm::setExpression,Modifier.weight(1f),singleLine=true,label={Text("f(x)")});Button(onClick=vm::plot,enabled=!s.isPlotting){Text("Plot")}}
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(s.angleMode==AngleMode.RADIANS,{vm.setAngleMode(AngleMode.RADIANS)},label={Text("Radians")});FilterChip(s.angleMode==AngleMode.DEGREES,{vm.setAngleMode(AngleMode.DEGREES)},label={Text("Degrees")})}
   Card(Modifier.weight(1f).fillMaxWidth(),shape=RoundedCornerShape(12.dp)){
    GraphCanvas(s.curve,s.viewport,s.traceX,Modifier.pointerInput(Unit){detectTransformGestures{c,pan,zoom,_->
     val b=latest.viewport;val w=size.width.coerceAtLeast(1).toDouble();val h=size.height.coerceAtLeast(1).toDouble();val z=zoom.coerceIn(.5f,2f).toDouble()
     val xr=(b.xMax-b.xMin)/z;val yr=(b.yMax-b.yMin)/z;val fx=(c.x/w).coerceIn(0.0,1.0);val fy=(c.y/h).coerceIn(0.0,1.0)
     val cx=b.xMin+fx*(b.xMax-b.xMin);val cy=b.yMax-fy*(b.yMax-b.yMin)
     val x0=cx-fx*xr-pan.x/w*(b.xMax-b.xMin);val y1=cy+fy*yr+pan.y/h*(b.yMax-b.yMin)
     vm.setViewport(ViewportBounds(x0,x0+max(1e-6,xr),y1-max(1e-6,yr),y1))
    }}.pointerInput(Unit){detectTapGestures{p->val b=latest.viewport;vm.setTrace(b.xMin+p.x.toDouble()/size.width.coerceAtLeast(1)*(b.xMax-b.xMin))}})
   }
   Text(s.message,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   Text("Drag to pan · Pinch to zoom · Tap to trace",style=MaterialTheme.typography.labelSmall)
  }
 }
}