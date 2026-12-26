# DECISION_LOG.md

Significant technology decisions, open questions, evidence and approvals. A pending decision is not permission to guess.

## Decided

### D-001 — Toolchain baseline (Stage A, 2026-12-26)
- **Chosen:** JDK 17 (Temurin), Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21 + `org.jetbrains.kotlin.plugin.compose`, Compose BOM 2024.12.01, compileSdk/targetSdk 35, build-tools 35.0.0.
- **Why:** a known-compatible stable combination verified by a clean build; see `docs/STAGE_A_REPORT.md`.
- **Trade-off:** the baseline prioritizes reproducibility over novelty.
- **Status:** approved for Stage A by build evidence.

### D-002 — Minimum Android API
- **Chosen:** minSdk 24 (Android 7.0), target/compile 35.
- **Status:** approved for Stage A; revisit only with device-coverage evidence.

### D-003 — Single Gradle module
- **Chosen:** one `:app` module with logical package boundaries.
- **Status:** approved.

### D-004 — No persistence dependencies yet
- **Chosen:** Room/DataStore/kotlinx-serialization are audited but not added until a stage needs them.
- **Status:** approved.

### D-009 — Gradle wrapper JAR committed
- **Chosen:** commit wrapper JAR, scripts and properties together for reproducible clean checkouts.
- **Status:** approved.

### D-012 — Release signing and versioning
- One permanent release key is held in GitHub Actions secrets and an offline backup, never committed.
- Signed release workflow runs only on version tags matching `v*`; ordinary CI never requires signing secrets.
- **Status:** approved release workflow policy; validate signing configuration before first release.

### D-013 — Least-privilege CI permissions
- Default workflow permissions are `contents: read`; only the tag-triggered signed-release job receives `contents: write`.
- **Status:** applied in `.github/workflows/android.yml`.

### D-014 — Stage B expression grammar and numeric semantics (2026-12-26)
- **Precedence:** addition/subtraction < multiplication/division < unary sign < exponentiation.
- **Associativity:** exponentiation is right-associative; `-x^2` is `-(x^2)`; `2^-2` is valid.
- **Implicit multiplication:** only number-variable and number-parenthesis forms are accepted (`2x`, `2(x+1)`). Function calls require parentheses and are not silently multiplied.
- **Constants:** `pi`/`π` and `e`; scientific notation is supported.
- **Angles:** `AngleMode` is explicit; degree annotation is accepted on a numeric literal, while the selected mode controls trig evaluation.
- **Functions:** supported v1 functions are one-argument `sin cos tan asin acos atan sinh cosh tanh exp ln log sqrt abs floor ceil`. `ln` is natural logarithm; `log` is base 10.
- **Domains:** real-domain errors, division by zero and detected real tangent poles are `Undefined`; missing bindings and resource exhaustion are `Unresolved`.
- **Why:** deterministic syntax and predictable numeric behavior are required before graph sampling and UI integration.
- **Status:** owner-authorized for Stage B implementation; branch CI/review must validate the implementation before merge.

## Open (decision gates)

| ID | Decision | What must be checked | Gate |
|---|---|---|---|
| D-005 | 3D renderer | Prototype OpenGL ES vs maintained libraries; measure performance/memory on target phones; licensing, maintenance, mesh accuracy | Before Stage H |
| D-006 | Symbolic algebra library | Correctness, coverage, license, maintenance, integration cost | Before advanced symbolic work |
| D-007 | Curriculum pack format | Versioning, offline delivery, localization, provenance, updates | Before Stage J |
| D-008 | Content licensing | Permission to reproduce textbooks, questions, diagrams, exam material | Before content distribution |
| D-010 | Device performance baseline | Representative low/mid/high-tier phones; sustained workload tests (5/10/20 min) | Requires real devices |
| D-011 | AI assistant in v1.0 | Privacy, offline expectations, reliability, cost, user value | Before v1.0 scope freeze |

## Approvals

- 2026-12-26: user approved Stage A-only scope and target repository `umairshahab490-ops/Graph-`.
- 2026-12-26: user instructed implementation to proceed toward app completion; Stage B implementation authorized. Stage A is accepted for its defined foundation scope only; no device/emulator validation is implied.
