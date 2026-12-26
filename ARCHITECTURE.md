# ARCHITECTURE.md

Layer boundaries, package structure and dependency direction. Binding for all stages.

## Layers and dependency direction

```
PRESENTATION   Compose screens • navigation • ViewModels
      │  depends inward
DOMAIN ENGINES Mathematics • Physics • Analysis • Learning • Workspace
      │
RENDERING      2D graphs • (3D later) • equations • experiment visuals
      │
DATA & CONTENT Room • DataStore • repositories • curriculum packs (later stages)
```

UI depends inward; engines never depend on UI. Rendering receives data from domain engines and never owns authoritative calculations.

| Layer | Responsibilities | Must NOT own |
|---|---|---|
| Presentation | Compose screens, navigation, ViewModels, UI state | Scientific algorithms, database implementation details |
| Domain | Math, physics, analysis, learning, workspace rules | Android views, Canvas drawing, Room annotations |
| Rendering | Drawing, coordinate transforms, gesture→viewport mapping | Authoritative scientific calculations |
| Data | Room, DataStore, repositories, persistence, migrations | UI state, numerical engine logic |

## Package structure (single Gradle module for now)

```
com.academicgraphlab/
  MainActivity.kt
  navigation/                 AppNavigation, routes
  presentation/
    common/                   theme, shared scaffolds (PlaceholderScreen)
    home/                     HomeScreen
    graph/ physics/ calculator/ learning/ workspace/   (stubs land here per stage)
  domain/
    mathematics/              ExpressionEngine contracts, AST, FunctionSampler
    physics/                  PhysicsModel, NumericalSolver contracts
    analysis/                 GraphAnalyzer contract
    learning/                 Concept, ContentProvenance
    workspace/                SavedGraphRecord, ExperimentRecord
  rendering/
    graph2d/                  GraphRenderer boundary contract
    graph3d/ equations/ experiments/   (created when needed; 3D gated on benchmark)
  data/
    database/ repository/ preferences/   (Stage K groundwork; schema in DATABASE_SCHEMA.md)
  core/
    units/                    Dimension, Quantity, SiUnit, AngleMode  [implemented, tested]
    common/                   ResultStatus, EngineVersion             [implemented, tested]
    validation/               ExpressionLimits                        [implemented, tested]
    numerical/                (numerical methods land here in Stages D/F)
```

Assets will be grouped under `curriculum/`, `lessons/`, `diagrams/` when content exists.

## Rules

- Domain and core packages contain **no Android imports** (enforced by review; a lint/arch test is planned for Stage B).
- Async: coroutines + StateFlow; heavy parsing/sampling/solving off the main thread (ViewModel scope, `Dispatchers.Default`).
- Split into Gradle modules only when boundaries and build benefits justify it; premature modularization is overhead.
- Engine-to-renderer communication uses explicit data contracts (`GraphFrame`, `SampledCurve`), never shared mutable state.
- Saved project records live in `domain/workspace` and are layout-independent.

## Stage A reality check

Implemented: `core/units`, `core/common`, `core/validation`, navigation + Home + honest placeholders, all engine/renderer contracts. Everything else is interface-only by design — see `IMPLEMENTATION_ROADMAP.md`.
