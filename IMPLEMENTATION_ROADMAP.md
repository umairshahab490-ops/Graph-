# IMPLEMENTATION_ROADMAP.md

Staged plan with gates. A stage is complete only when its acceptance criteria **and evidence** are supplied — not because code compiles.

| Stage | Focus | Primary deliverable | Status |
|---|---|---|---|
| A | Foundation + feasibility audit | Skeleton, docs, dependency audit, interfaces, data plan, tests, clean build | **Complete; owner accepted defined scope** |
| B | Mathematical parser | Lexer, parser, AST, validation, evaluator + golden tests | **Implementation branch in review; not complete** |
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

## Stage A — completed scope

- Existing repository audit and toolchain compatibility verification.
- Project configuration and logical package structure.
- Core SI quantity arithmetic and validation.
- Result-status and expression-limit contracts.
- Navigation/Home placeholders and domain/rendering contracts.
- Dependency audit, tests and clean CI build.
- Owner accepted this defined foundation scope on 2026-12-26. No device/emulator or thermal validation is claimed.

## Stage B — current implementation increment

See `docs/NEXT_STAGE_PLAN.md` and `MATHEMATICS_ENGINE.md`. The first branch implements the lexer/parser, typed AST production, semantic validator, bounded numeric evaluator and JUnit tests. It remains incomplete until independent review, CI and owner-approved merge.

## Explicitly out of scope for this increment

Adaptive graph sampling/rendering, calculus, symbolic algebra, scientific calculator UI, physics simulations, 3D, learning content, persistence integration and release packaging remain in later stages.

## Hard gates

- Never execute user expression text as code.
- Never label approximate/unresolved results as exact.
- No expensive computation on the main thread.
- No dependency added without documented need and approval.
- No stage complete without its acceptance evidence and owner approval.
