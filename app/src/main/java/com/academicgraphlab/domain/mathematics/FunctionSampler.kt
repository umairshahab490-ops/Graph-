package com.academicgraphlab.domain.mathematics
import com.academicgraphlab.core.units.AngleMode
data class ViewportBounds(val xMin:Double,val xMax:Double,val yMin:Double,val yMax:Double) {
 init { require(xMin.isFinite() && xMax.isFinite() && yMin.isFinite() && yMax.isFinite()); require(xMin<xMax); require(yMin<yMax) }
}
data class SamplePoint(val x:Double,val y:Double?)
data class CurveBranch(val points:List<SamplePoint>)
data class SamplingBudget(val maxPoints:Int=4096,val maxRefinementDepth:Int=8,val timeBudgetMillis:Long=100) {
 init { require(maxPoints>=3 && maxRefinementDepth>=0 && timeBudgetMillis>0) }
}
data class SampledCurve(val branches:List<CurveBranch>,val warnings:List<String>)
interface FunctionSampler {
 fun sample(ast:ExpressionNode,variable:String,bounds:ViewportBounds,angleMode:AngleMode,budget:SamplingBudget=SamplingBudget()):SampledCurve
}