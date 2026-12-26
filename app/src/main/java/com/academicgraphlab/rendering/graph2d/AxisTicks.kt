package com.academicgraphlab.rendering.graph2d
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.abs
data class AxisTick(val value:Double,val label:String)
object AxisTicks {
 fun step(min:Double,max:Double,targetCount:Int=8):Double {
  require(min.isFinite()&&max.isFinite()&&min<max&&targetCount>0)
  val raw=(max-min)/targetCount;val mag=10.0.pow(floor(log10(raw)));val n=raw/mag
  return (when{n<=1->1.0;n<=2->2.0;n<=2.5->2.5;n<=5->5.0;else->10.0})*mag
 }
 fun values(min:Double,max:Double,targetCount:Int=8):List<AxisTick>{
  val s=step(min,max,targetCount);val first=floor(min/s)*s
  return (0..64).map{first+it*s}.takeWhile{it<=max+s*1e-9}.filter{it>=min-s*1e-9}.map{AxisTick(it,format(it))}
 }
 private fun format(v:Double):String=when{abs(v)<1e-10->"0";abs(v)>=1e6||abs(v)<1e-4->"%.1e".format(v);else->"%.4f".format(v).trimEnd('0').trimEnd('.')}
}