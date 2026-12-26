# IMPLEMENTATION_ROADMAP.md

Staged plan with gates. A stage is complete only when its acceptance criteria **and evidence** are supplied — not because code compiles.

| Stage | Focus | Primary deliverable | Status |
|---|---|---|---|
| A | Foundation + feasibility audit | Skeleton, docs, dependency audit, interfaces, data plan, tests, clean build | **This commit** |
| B | Mathematical parser | Lexer, parser, AST, validation, evaluator + golden tests | Pending |
| C | 2D Graph Studio | Adaptive sampler, renderer, viewport gestures, graph UI | Pending |
| D | Calculus and analysis | Supported derivatives, numerical integration, roots, extrema | Pending |
| E | Scientific calculator | Polished calculator, history, unit-aware functions | Pending |
| F | Physics mechanics engine | Models, quantities, solvers, validation | Pending |
| G | Interactive Physics Lab | Simulation visuals, controls, graphs, saving | Pending |
| H | 3D engine | Benchmark-selected renderer + core 3D primitives | Gated on D-005 |
| I | Learning Center | Concepts, lessons, worked examples, progress | Pending |
| J | Curriculum management | Versioned packs + concept mappings | Gated on D-007/008 |
| K | Integration | Cross-feature workflows, persistence, performance | Pending |
| L | Release | QA, privacy review, docs, release packaging | Pending |

## Stage A — exact scope (what this commit does)

- Inspect the existing repository (`Graph-` contained only a README; no prior project assumed).
- Verify toolchain compatibility with an actual clean build (JDK 17, Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile/target SDK 35, min SDK 24) — evidence in `docs/STAGE_A_REPORT.md`.
- Project configuration + logical directory structure per `ARCHITECTURE.md`.
- Architecture, math-engine, physics-engine, rendering, testing contracts (the 11 source-of-truth docs).
- Dependency + license audit; unresolved choices registered in `DECISION_LOG.md`.
- Initial data models and database strategy (`DATABASE_SCHEMA.md`, domain records).
- Navigation + UI skeleton: Home with five entry points; honest "not implemented yet" placeholders.
- Unit/integration/UI test infrastructure; unit golden cases for the implemented foundation.

**Stage A must not implement** graphing, symbolic calculus, 3D rendering or physics simulations. It makes the foundation safe and feasible.

## Stage completion report (required every stage)

Changed-file inventory • what was implemented • build result • tests executed and outcomes • screenshots/evidence where useful • known limitations • performance observations • dependency changes • next proposed stage. No unrelated changes, no silent scope expansion.

## Next proposed stage

**Stage B — mathematical parser**: implement lexer/parser/AST/validator/evaluator against `MATHEMATICS_ENGINE.md`, with the golden cases (`2+3×4=14`, `sin(30°)=0.5`, `x²@3=9`, `1/(x−2)@2=Undefined`, precedence/unary-minus/implicit-multiplication policy, resource limits). Requires an approved plan before implementation.
