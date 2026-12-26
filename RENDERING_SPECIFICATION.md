# RENDERING_SPECIFICATION.md

Rendering contracts, interaction and performance rules. 2D implementation is Stage C; 3D is gated on a benchmark (Stage H).

## Boundary rule

A renderer receives geometry/data produced by the domain engine (`GraphFrame` ← `SampledCurve`). It may interpolate for display but **must not change authoritative numerical results** and must not bridge branches the sampler separated at a discontinuity. Rendering is not computation.

## 2D (Stage C)

- Android Canvas behind the `rendering/graph2d/GraphRenderer` boundary.
- World coordinates separate from screen coordinates; a viewport transform maps math x/y → pixels. Gestures update the **viewport**, never the function.
- Axes, grid, tick labels, origin, negative coordinates; independent x/y scaling; readable ticks across zoom levels.
- Pinch zoom, pan, reset view, coordinate trace; multiple functions with add/edit/hide/remove; parameter sliders.
- Clip to viewport; never draw undefined samples (`SamplePoint.y == null`); never connect across a singularity.
- Cache reusable results; invalidate by expression/viewport/parameter change; bound cache sizes.
- Sampling and heavy math on `Dispatchers.Default`; the main thread only draws.

## Correctness anchor

`y = 1/(x−2)`: undefined at x=2. The sampler emits two branches; the renderer draws two branches. A continuous line through x=2 is a **critical defect**, covered by a golden test at the sampler contract level.

## 3D decision gate (before Stage H)

Do not lock a renderer until a small benchmark compares OpenGL ES with maintained libraries on target phones. Criteria: Android compatibility, device coverage, performance, memory, maintenance, licensing, scientific mesh accuracy, integration complexity. Record evidence in `DECISION_LOG.md` (D-005). The blueprint's surface mesh is a concept illustration, not a commitment.

3D scope when approved: Cartesian coordinates, surfaces, parametric surfaces, vector arrows, camera rotation/zoom/pan, depth/occlusion, lighting, selection; bounded mesh resolution.

## Performance targets (proposed goals, not measurements)

- Responsive interaction, 60 FPS where hardware permits.
- Basic graph update < 100 ms for a defined benchmark case.
- Bound mesh resolution, time-series history, cached geometry.
- Pause simulations when not visible/backgrounded; no uncontrolled animation loops.
- Verify with sustained 5/10/20-minute workloads on real devices (frame time, dropped frames, memory, thermal trend). Do not promise the app stays cool on every phone.
