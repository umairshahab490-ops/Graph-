package com.academicgraphlab.rendering.graph2d
import org.junit.Assert.*
import org.junit.Test
class AxisTicksTest{
 @Test fun picksNiceStep(){val s=AxisTicks.step(-10.0,10.0);assertTrue(s==2.0||s==2.5||s==5.0)}
 @Test fun ticksStayInRange(){val t=AxisTicks.values(-3.0,7.0);assertTrue(t.isNotEmpty());assertTrue(t.all{it.value>=-3.0-1e-8&&it.value<=7.0+1e-8})}
}