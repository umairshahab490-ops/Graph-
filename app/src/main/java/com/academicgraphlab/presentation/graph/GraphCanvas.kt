package com.academicgraphlab.presentation.graph
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.academicgraphlab.domain.mathematics.*
import com.academicgraphlab.rendering.graph2d.AxisTicks
@Composable fun GraphCanvas(curve:SampledCurve?,bounds:ViewportBounds,traceX:Double?,modifier:Modifier=Modifier){
 Canvas(modifier.fillMaxSize()){
  val l=54f;val r=size.width-14f;val t=14f;val b=size.height-34f;if(r<=l||b<=t)return@Canvas
  val w=r-l;val h=b-t
  fun sx(x:Double)=l+((x-bounds.xMin)/(bounds.xMax-bounds.xMin)).toFloat()*w
  fun sy(y:Double)=b-((y-bounds.yMin)/(bounds.yMax-bounds.yMin)).toFloat()*h
  val grid=Color(0x55718096);val axis=Color(0xCC718096)
  val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=android.graphics.Color.GRAY;textSize=11f}
  AxisTicks.values(bounds.xMin,bounds.xMax).forEach{val x=sx(it.value);drawLine(grid,Offset(x,t),Offset(x,b));drawContext.canvas.nativeCanvas.drawText(it.label,x-8f,b+17f,paint)}
  AxisTicks.values(bounds.yMin,bounds.yMax).forEach{val y=sy(it.value);drawLine(grid,Offset(l,y),Offset(r,y));drawContext.canvas.nativeCanvas.drawText(it.label,3f,y+4f,paint)}
  if(bounds.xMin<=0&&bounds.xMax>=0)drawLine(axis,Offset(sx(0.0),t),Offset(sx(0.0),b),1.6f)
  if(bounds.yMin<=0&&bounds.yMax>=0)drawLine(axis,Offset(l,sy(0.0)),Offset(r,sy(0.0)),1.6f)
  clipRect(l,t,r,b){
   curve?.branches?.forEach{branch->if(branch.points.size>=2){val path=Path();branch.points.forEachIndexed{i,p->val y=p.y?:return@forEachIndexed;val px=sx(p.x);val py=sy(y);if(i==0)path.moveTo(px,py)else path.lineTo(px,py)};drawPath(path,Color(0xFF1976D2),style=Stroke(2.8f))}}
   traceX?.let{if(it in bounds.xMin..bounds.xMax){val x=sx(it);drawLine(Color(0xFFE65100),Offset(x,t),Offset(x,b),1.5f)}}
  }
 }
}