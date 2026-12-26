package com.academicgraphlab.rendering.graph2d

import com.academicgraphlab.domain.mathematics.SampledCurve
import com.academicgraphlab.domain.mathematics.ViewportBounds

/**
 * Renderer boundary contract (blueprint §8). The renderer receives geometry
 * produced by the domain engine. It may interpolate for display but must never
 * alter authoritative numerical results, and must not bridge branches that the
 * sampler separated at a discontinuity.
 *
 * World coordinates stay separate from screen coordinates; gestures update the
 * viewport, never the function. Implementation (Android Canvas behind this
 * boundary) is Stage C.
 */
data class ScreenSize(val widthPx: Int, val heightPx: Int)

data class GraphFrame(
    val curves: List<SampledCurve>,
    val viewport: ViewportBounds,
    val screenSize: ScreenSize,
    val traceX: Double? = null,
)

interface GraphRenderer {
    fun draw(frame: GraphFrame)
}
