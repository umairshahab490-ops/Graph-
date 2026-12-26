package com.academicgraphlab.domain.mathematics
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import org.junit.Assert.*
import org.junit.Test
class FunctionSamplerTest{
 private val parser=DefaultExpressionParser();private val sampler=DefaultFunctionSampler()
 private fun ast(s:String)=(parser.parse(s,ExpressionLimits()) as ParseOutcome.Success).ast
 @Test fun reciprocalSingularityProducesSeparateBranches(){
  val c=sampler.sample(ast("1/(x-2)"),"x",ViewportBounds(-5.0,5.0,-10.0,10.0),AngleMode.RADIANS)
  assertTrue(c.branches.size>=2)
  assertFalse(c.branches.any{val xs=it.points.map{p->p.x};xs.minOrNull()!!<2.0&&xs.maxOrNull()!!>2.0})
 }
 @Test fun sineProducesFiniteBranch(){
  val c=sampler.sample(ast("sin(x)"),"x",ViewportBounds(-6.0,6.0,-2.0,2.0),AngleMode.RADIANS)
  assertTrue(c.branches.isNotEmpty());assertTrue(c.branches.flatten().all{it.y?.isFinite()==true})
 }
 @Test fun pointBudgetIsBounded(){
  val c=sampler.sample(ast("sin(x*x)"),"x",ViewportBounds(-100.0,100.0,-2.0,2.0),AngleMode.RADIANS,SamplingBudget(60,8,100))
  assertTrue(c.branches.flatten().size<=60)
 }
}