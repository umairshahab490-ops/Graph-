# CHANGELOG.md

Versioned record of approved changes.

## [0.1.0-stage-a] — 2026-12-26

Stage A: project foundation and feasibility audit (blueprint §16, Stage A exact scope).

### Added
- Gradle/AGP/Kotlin/Compose project skeleton; single `:app` module; package structure per `ARCHITECTURE.md`.
- Toolchain baseline verified by clean build: JDK 17, Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, SDK 35 / minSdk 24 (D-001, D-002).
- Core foundation (implemented + unit-tested): `core/units` (Dimension, Quantity, SiUnit, AngleMode), `core/common` (ResultStatus, EngineVersion), `core/validation` (ExpressionLimits).
- Engine/renderer contracts (interfaces only): expression engine + AST, function sampler, graph analyzer, physics model + solver, 2D renderer boundary, learning concept/provenance, workspace reproducibility records.
- Navigation + Home skeleton; honest "not implemented yet" placeholder screens naming planned stages.
- 11 source-of-truth documents; dependency/license audit; decision log.
- Test infrastructure: JUnit4 unit tests (21 golden cases for the foundation, all passing), Compose UI test declared (device required; not executed headless).
- No INTERNET permission; offline-first manifest.

### Not included (by design)
- Functional parser/evaluator, graphing, calculus, calculator keypad, physics models, lessons content, persistence wiring, 3D. These are Stages B–L.
