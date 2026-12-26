# DECISION_LOG.md

Significant technology decisions, open questions, evidence and approvals. A pending decision is not permission to guess.

## Decided

### D-001 — Toolchain baseline (Stage A, 2026-12-26)
- **Chosen:** JDK 17 (Temurin), Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21 + `org.jetbrains.kotlin.plugin.compose`, Compose BOM 2024.12.01, compileSdk/targetSdk 35, build-tools 35.0.0.
- **Why:** a known-compatible stable combination (AGP 8.7 requires Gradle ≥ 8.9 and JDK 17; Kotlin 2.0.21 ships the matching Compose compiler plugin; BOM 2024.12.01 aligns with Kotlin 2.0.x). Verified by an actual clean build in this environment — see `docs/STAGE_A_REPORT.md`.
- **Trade-off:** newer stable versions exist (it is Dec 2026); this baseline prioritizes a verified, reproducible build over novelty. Upgrades are a deliberate later decision with a re-run of the test suite.
- **Status:** approved for Stage A by build evidence.

### D-002 — Minimum Android API (Stage A, 2026-12-26)
- **Chosen:** minSdk 24 (Android 7.0), target/compile 35.
- **Why:** Compose requires ≥ 21; 24 avoids legacy multidex and old TLS issues and covers the very large majority of active devices. No feature in v1.0 scope needs > 24.
- **Status:** approved for Stage A; revisit only with device-coverage evidence.

### D-003 — Single Gradle module (Stage A, 2026-12-26)
- **Chosen:** one `:app` module with logical package boundaries.
- **Why:** blueprint §3 — split only when boundaries/build benefits justify it; premature modularization adds overhead.
- **Status:** approved.

### D-004 — No persistence dependencies yet (Stage A, 2026-12-26)
- **Chosen:** Room/DataStore/kotlinx-serialization are audited (`docs/DEPENDENCY_AUDIT.md`) but **not added** until a stage needs them (K groundwork, export later).
- **Why:** dependency policy — no dependency without a clear feature need.
- **Status:** approved.

### D-009 — Gradle wrapper jar not committed (Stage A, 2026-12-26)
- **Chosen:** commit `gradle/wrapper/gradle-wrapper.properties` + `gradlew` scripts; the binary `gradle-wrapper.jar` is generated locally via `gradle wrapper --gradle-version 8.9` (the GitHub push tooling used for this commit accepts text files only).
- **Why:** keep the repo honest and buildable; document the one-time regeneration instead of committing an unverifiable binary.
- **Status:** approved; regenerate the jar in the first commit made from a full git client.

## Open (decision gates)

| ID | Decision | What must be checked | Gate |
|---|---|---|---|
| D-005 | 3D renderer | Prototype OpenGL ES vs maintained libraries; measure performance/memory on target phones; licensing, maintenance, mesh accuracy | Before Stage H |
| D-006 | Symbolic algebra library | Correctness, coverage, license, maintenance, integration cost; avoid large libs until evaluated | Before advanced symbolic work |
| D-007 | Curriculum pack format | Versioning, offline delivery, localization, provenance, updates | Before Stage J |
| D-008 | Content licensing | Permission to reproduce textbooks, questions, diagrams, exam material | Before content distribution |
| D-010 | Device performance baseline | Representative low/mid/high-tier phones; sustained workload tests (5/10/20 min) | Stage A onward — **not possible in this headless environment; requires real devices** |
| D-011 | AI assistant in v1.0 | Privacy, offline expectations, reliability, cost, user value | Before v1.0 scope freeze |

## Approvals

- 2026-12-26: user approved Stage A-only scope (blueprint-strict) and target repository `umairshahab490-ops/Graph-` (branch + PR workflow).

## D-012 - Release signing and versioning
- One permanent release key, held in GitHub Actions secrets and an offline backup, never committed.
- versionCode = workflow run number + 1; versionName from the VERSION_NAME repository variable.
- Supersedes D-009: gradle-wrapper.jar is now committed.
