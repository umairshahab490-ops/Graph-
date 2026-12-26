package com.academicgraphlab.presentation.graph
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academicgraphlab.core.units.AngleMode
import com.academicgraphlab.core.validation.ExpressionLimits
import com.academicgraphlab.domain.mathematics.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
data class GraphUiState(val expression:String="sin(x)",val viewport:ViewportBounds=ViewportBounds(-10.0,10.0,-5.0,5.0),val curve:SampledCurve?=null,val traceX:Double?=null,val angleMode:AngleMode=AngleMode.RADIANS,val message:String="Enter a function of x and tap Plot.",val isPlotting:Boolean=false)
class GraphStudioViewModel:ViewModel(){
 private val parser=DefaultExpressionParser();private val validator=DefaultSemanticValidator();private val sampler=DefaultFunctionSampler(validator,DefaultExpressionEvaluator())
 private val _state=MutableStateFlow(GraphUiState());val state:StateFlow<GraphUiState> = _state.asStateFlow()
 private var plotJob:Job?=null
 init{plot()}
 fun setExpression(v:String){_state.value=_state.value.copy(expression=v)}
 fun setAngleMode(v:AngleMode){_state.value=_state.value.copy(angleMode=v);plot()}
 fun setTrace(v:Double?){_state.value=_state.value.copy(traceX=v)}
 fun setViewport(v:ViewportBounds){_state.value=_state.value.copy(viewport=v);schedulePlot()}
 fun resetViewport()=setViewport(ViewportBounds(-10.0,10.0,-5.0,5.0))
 private fun schedulePlot(){plotJob?.cancel();plotJob=viewModelScope.launch{delay(120);runPlot()}}
 fun plot(){plotJob?.cancel();plotJob=viewModelScope.launch{runPlot()}}
 private suspend fun runPlot(){
  val s=_state.value;if(s.expression.isBlank()){_state.value=s.copy(curve=null,message="Enter an expression.",isPlotting=false);return}
  _state.value=s.copy(isPlotting=true,message="Plotting…")
  val result=withContext(Dispatchers.Default){
   when(val p=parser.parse(s.expression,ExpressionLimits())){
    is ParseOutcome.Success->when(val v=validator.validate(p.ast,setOf("x"))){is ValidationOutcome.Valid->sampler.sample(p.ast,"x",s.viewport,s.angleMode);is ValidationOutcome.Invalid->SampledCurve(emptyList(),listOf(v.reason))}
    is ParseOutcome.InvalidSyntax->SampledCurve(emptyList(),listOf(p.message+" (at "+p.offset+")"))
    is ParseOutcome.Rejected->SampledCurve(emptyList(),listOf(p.reason))
   }
  }
  _state.value=_state.value.copy(curve=result,message=result.warnings.firstOrNull()?:if(result.branches.isEmpty())"No curve to display." else "Plot ready · "+result.branches.size+" branch(es)",isPlotting=false)
 }
}