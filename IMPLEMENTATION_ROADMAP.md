# IMPLEMENTATION_ROADMAP.md

A stage is complete only when acceptance criteria and evidence are supplied — not because code compiles.

| Stage | Focus | Primary deliverable | Status |
|---|---|---|---|
| A | Foundation + feasibility audit | Skeleton, dependency audit, interfaces, tests | Complete; owner accepted defined scope |
| B | Mathematical parser | Lexer, parser, AST, validator, evaluator + tests | PR #2 merged; post-merge CI confirmation pending |
| C | 2D Graph Studio | Adaptive sampler, renderer, viewport gestures, graph UI | In progress on feature branch; PR/CI pending |
| D | Calculus and analysis | Supported derivatives, numerical integration, roots, extrema | Pending |
| E | Scientific calculator | Calculator UI, history, unit-aware functions | Pending |
| F | Physics mechanics engine | Models, quantities, solvers, validation | Pending |
| G | Interactive Physics Lab | Simulation visuals, controls, graphs, saving | Pending |
| H | 3D engine | Benchmark-selected renderer + core 3D primitives | Gated on D-005 |
| I | Learning Center | Concepts, lessons, worked examples, progress | Pending |
| J | Curriculum management | Versioned packs + concept mappings | Gated on D-007/008 |
| K | Integration | Cross-feature workflows, persistence, performance | Pending |
| L | Release | QA, privacy review, docs, release packaging | Pending |

## Stage A — accepted scope
Android project skeleton, core SI quantities, result status and expression limits, contracts, navigation placeholders, dependency audit, tests and CI. Owner accepted this scope on 2026-12-26; no device validation implied.

## Stage B — merged
The parser/evaluator implementation is merged in PR #2. See MATHEMATICS_ENGINE.md and DECISION_LOG.md for grammar and test details. Merge does not imply device validation or exact symbolic mathematics.

## Stage C — current increment
See docs/NEXT_STAGE_PLAN.md. This increment implements adaptive sampling, discontinuity-aware branches, axis ticks, Canvas rendering and basic Graph Studio interactions. Multiple graph management and device QA remain later increments.

## Hard gates
- Never execute user expression text as code.
- Never label approximate/unresolved results as exact.
- No expensive computation on the main thread.
- No dependency added without documented need and approval.
- No stage complete without acceptance evidence and owner approval.
