# Academic Graph Lab — Live Project Status

Last updated: 2026-12-26. Verify live GitHub state before relying on this document.

| Area | State |
|---|---|
| Repository | umairshahab490-ops/Graph- |
| Integration branch | main |
| Stage A | Owner accepted for defined foundation scope |
| Stage B | Mathematical expression engine merged |
| Stage C core | Single-function Graph Studio merged |
| Stage C quality | Graph readability/trace improvements and Compose import hotfix merged; CI passed |
| Stage C next increment | Multi-function plotting PR in progress |

## Implemented
- Bounded expression parsing, semantic validation and numeric evaluation.
- Adaptive function sampling with branch splitting.
- 2D Compose graph canvas, axes, ticks, pan, pinch zoom, reset and trace.
- Radian/degree mode and coordinate readout.
- Improved graph contrast and Home screen availability labels.

## In progress: multi-function plotting
- Add/remove up to four independent function expressions.
- Plot functions in one shared viewport with distinct curve colours.
- Preserve independent parse/validation errors per expression.
- Trace readout reports values for each plotted function where sampled interpolation is available.
- Existing pan/zoom/reset and angle mode apply to all curves.

## Not yet implemented
Parameter sliders, editable function metadata/visibility toggles, symbolic calculus, function tables, persistence of graph projects, device interaction/performance validation. No device/emulator or thermal validation is claimed.

## Stage gates
Stage C remains active until multi-function implementation CI and review pass, owner accepts the increment, and practical device QA is completed. Do not start Stage D solely because CI passes.
