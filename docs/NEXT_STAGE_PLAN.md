# Stage C — 2D Graph Studio Implementation Plan

Owner instruction: plan and execute the next stage on 2026-12-26. Work is isolated on feat/stage-c-2d-graph-studio. The project owner retains merge authority.

## Goal
Deliver the first usable 2D graphing workflow using the Stage B parser and evaluator. The mathematical engine produces numeric samples; rendering only visualizes those samples.

## Work packages
- C1: bounded adaptive sampling with a point, time and depth budget; discontinuity branch splitting.
- C2: readable nice-axis tick generation and world-to-screen mapping.
- C3: Compose Canvas rendering with grid, axes, independent x/y scales and branch-preserving paths.
- C4: Graph Studio screen, expression input, plot action and explicit degree/radian selection.
- C5: drag pan, pinch zoom, reset viewport and tap-to-trace.
- C6: automated tests, CI, documentation and independent review.

## Non-negotiable correctness
- Expressions are parsed into ASTs; never execute user text as code.
- Sampling uses explicit angle mode and runs on Dispatchers.Default.
- Undefined values and suspicious jumps split curve branches.
- Renderer must not connect separate branches or alter numerical results.
- Sampling is bounded to at most 4096 points per curve and a default 100 ms budget.
- No new dependencies, network permission, persistence schema or unrelated UI work.

## Acceptance tests
- Plot sin(x) in radians and degrees.
- Plot x^2, sqrt(x), and 1/(x-2).
- Reciprocal singularity has separate branches; no branch crosses x=2.
- Axis ticks remain finite and within visible bounds.
- Pan, pinch zoom, reset and coordinate trace update the viewport only.
- CI builds debug APK and passes unit tests.

## Evidence limits
CI success establishes compilation and automated tests only. Device/emulator interaction, frame rate, thermal behaviour and scientific visual QA are not claimed without real-device evidence.
