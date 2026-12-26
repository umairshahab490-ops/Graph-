package com.academicgraphlab.domain.mathematics
import com.academicgraphlab.core.common.ResultStatus
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import kotlin.math.abs
class DefaultFunctionSampler(private val validator:SemanticValidator=DefaultSemanticValidator(),private val evaluator:ExpressionEvaluator=DefaultExpressionEvaluator()):FunctionSampler {
 override fun sample(ast:ExpressionNode,variable:String,bounds:ViewportBounds,angleMode:AngleMode,budget:SamplingBudget):SampledCurve {
  if(validator.validate(ast,setOf(variable)) !is ValidationOutcome.Valid) return SampledCurve(emptyList(),listOf("Invalid expression for variable "+variable))
  val start=System.nanoTime(); val values=sortedMapOf<Double,Double?>(); val warnings=linkedSetOf<String>()
  val limit=budget.maxPoints.coerceAtMost(4096); val yr=bounds.yMax-bounds.yMin; val tolerance=yr*0.0125; val jumpLimit=yr*0.35
  val limits=ExpressionLimits(maxEvaluationOperations=10000,evaluationBudgetMillis=10)
  fun expired()=(System.nanoTime()-start)/1000000L>=budget.timeBudgetMillis
  fun at(x:Double):Double? {
   if(values.containsKey(x)) return values[x]
   if(values.size>=limit || expired()){warnings.add("Sampling stopped at its time or point budget.");return null}
   val y=when(val r=evaluator.evaluate(ast,mapOf(variable to x),angleMode,limits)){
    is ResultStatus.Numerical->r.value.takeIf{it.isFinite()}
    is ResultStatus.Estimated->r.value.takeIf{it.isFinite()}
    else->null
   }; values[x]=y; return y
  }
  fun refine(x0:Double,y0:Double?,x1:Double,y1:Double?,depth:Int){
   if(depth>=budget.maxRefinementDepth || values.size>=limit || expired()) return
   val xm=x0+(x1-x0)/2.0; if(xm==x0 || xm==x1)return
   val ym=at(xm)
   val split=when { y0==null || y1==null || ym==null->true; abs(y1-y0)>jumpLimit->true; else->abs(ym-(y0+y1)/2.0)>tolerance }
   if(split){refine(x0,y0,xm,ym,depth+1);refine(xm,ym,x1,y1,depth+1)}
  }
  var lx=bounds.xMin; var ly=at(lx)
  for(i in 1..48){val rx=bounds.xMin+(bounds.xMax-bounds.xMin)*i/48.0;val ry=at(rx);refine(lx,ly,rx,ry,0);lx=rx;ly=ry;if(values.size>=limit||expired()){warnings.add("Sampling stopped at its time or point budget.");break}}
  val branches=mutableListOf<CurveBranch>();var current=mutableListOf<SamplePoint>()
  fun flush(){if(current.size>=2)branches.add(CurveBranch(current.toList()));current=mutableListOf()}
  for((x,y) in values){val py=current.lastOrNull()?.y;val jump=py!=null&&y!=null&&abs(y-py)>jumpLimit
   if(y==null||jump){flush();if(y==null)continue};current.add(SamplePoint(x,y))
  };flush()
  if(branches.isEmpty())warnings.add("No drawable curve was found in this viewport.")
  return SampledCurve(branches,warnings.toList())
 }
}