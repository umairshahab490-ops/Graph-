# DATABASE_SCHEMA.md

Data model, persistence and reproducibility plan. Room/DataStore wiring is Stage K groundwork (dependencies audited but **not yet added** — no feature needs them in Stage A; see dependency policy).

## Technology

- **Room** for structured local data (schema migrations + integrity tests).
- **DataStore** for preferences (angle mode default, display units, theme).
- **kotlinx.serialization** for versioned project export/import (subject to compatibility review when added).

## Entities (proposed)

| Entity | Purpose |
|---|---|
| UserProfile | Local learner settings where needed |
| Workspace | Container for related saved work |
| SavedGraph | Graph project metadata + expression references |
| GraphExpression | Expression text, variable definitions, style/visibility |
| GraphViewport | Coordinate bounds, scale, viewport state |
| Experiment | Physics experiment identity, model, assumptions |
| ExperimentParameter | Named parameter values **with units** and constraints |
| ExperimentResult | Computed values and time-series outputs |
| Curriculum / AcademicTopic | Versioned curriculum packs, topic hierarchy |
| LearningProgress | Learner progress per concept/topic |
| Question / Attempt | Practice content and attempts |
| CalculationHistory | Optional local calculation history |

## Relationships

- Workspace 1—N SavedGraph, Experiment.
- SavedGraph 1—N GraphExpression; 1—1 GraphViewport.
- Experiment 1—N ExperimentParameter, ExperimentResult.
- Curriculum 1—N AcademicTopic; AcademicTopic 1—N Question, LearningProgress.
- Question 1—N Attempt.

## Reproducibility records (domain contracts exist now)

`domain/workspace/SavedGraphRecord`: format version, expression-engine version, original expression text, angle mode, viewport.
`domain/workspace/ExperimentRecord`: format version, physics-engine version, model ID, solver ID, angle mode, unit system (SI), assumptions, parameters as (SI value, unit symbol).

Illustrative record (example only, not a prescribed default):
```
projectType: projectile_motion   initialVelocity: 20 m/s   launchAngle: 45 deg
initialHeight: 0 m   gravity: 9.81 m/s²   airResistance: false   method: analytic   unitSystem: SI
```

## Integrity rules

- Stable IDs, explicit relationships; units stored with physical values.
- Transactions for multi-record changes.
- Version serialized project formats (`EngineVersion.PROJECT_FORMAT`).
- Room migrations only; **never silently discard user data**; test migrations against real prior-version fixtures.
- Validate imported files and serialized data; bound import size.
- Saved work is independent of screen layout and reproducible after app updates.
