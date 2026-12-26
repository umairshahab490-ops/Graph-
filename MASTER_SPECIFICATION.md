# MASTER_SPECIFICATION.md

Source of truth for product scope. Derived from *Academic Graph Lab — Master Project Blueprint v1.0* (consolidated 25 December 2026). This repository implements that blueprint stage by stage; this file records what is confirmed and what is not.

## Product

**Academic Graph Lab** — an offline-first Android app for mathematics, physics and learning, built as a professional scientific instrument: accuracy first, explicit result status, no faked results.

Three pillars share engines but stay decoupled:
- **Mathematics** — scientific calculator, safe expression engine, 2D graphing, numerical analysis; symbolic only for implemented cases.
- **Physics** — physically defined models, unit-aware parameters, numerical solvers, interactive experiments, validation.
- **Learning** — universal concepts, lessons, worked examples, practice, local progress; curriculum adapters later.

A lesson may call a graph or experiment; educational content must never be embedded inside the evaluator or physics solver.

## Confirmed decisions

| Decision | Status |
|---|---|
| Name: Academic Graph Lab | Confirmed |
| Android / Kotlin / Jetpack Compose + Material 3 | Confirmed |
| Clean Architecture principles + MVVM presentation | Confirmed |
| Offline-first; no account; no INTERNET permission for core | Confirmed |
| Accuracy-first; explicit result status (Exact / Numerical / Estimated / Undefined / Unresolved) | Confirmed |
| SI units internally; explicit angle mode | Confirmed |
| Staged development A–L with acceptance gates | Confirmed |
| 2D + 3D long-term; 3D renderer not yet chosen | Confirmed direction, open choice |

## v1.0 scope (first release)

- Scientific calculator; safe parser; algebraic/trigonometric/exponential/logarithmic functions; 2D graphing; basic roots/intersections/extrema; numerical differentiation/integration.
- Vectors; kinematics; projectile motion; Newton's laws; work/energy; momentum/collisions; interactive parameters.
- Starter concept library, lessons, worked examples, practice, local progress.
- Professional responsive UI (portrait/landscape), offline storage, saved projects, test coverage.

**Not in v1.0 without explicit approval:** full symbolic algebra, advanced ODEs/complex analysis, large 3D environments, every curriculum/exam board, cloud/sync/social, AI assistant.

## Hard rules (non-negotiable)

1. Computation is independent of UI; rendering never alters scientific results.
2. Never execute user expression text as code — parse to AST, validate, evaluate supported nodes only, under resource limits.
3. Never label an unresolved/approximate result as exact.
4. No expensive computation on the main thread.
5. Educational content is data, never hardcoded into engines.
6. Saved projects are layout-independent and reproducible (model, solver, constants, units, angle mode, engine version).
7. Preserve user data through tested migrations; never silently discard.
8. Unsupported features say so; failure states are visible.
9. No dependency added without a documented need and audit (see `docs/DEPENDENCY_AUDIT.md`).
10. No claim of scientific correctness without validation evidence.

## Open decisions

Tracked in `DECISION_LOG.md`: 3D renderer, symbolic algebra library, curriculum pack format, content licensing, AI assistance in v1.0, device performance baseline. A pending decision is not permission to guess.

## Current status

Stage A (foundation) — see `docs/STAGE_A_REPORT.md` and `IMPLEMENTATION_ROADMAP.md`. No functional math/physics engines exist yet; contracts and tests for the foundation are in place.
