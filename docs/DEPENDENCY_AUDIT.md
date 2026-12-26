# Dependency audit (Stage A — 2026-12-26)

Policy (blueprint §12): no dependency without a clear feature need; review license, compatibility, maintenance, performance, offline behaviour and APK size; prefer small, well-understood dependencies and platform APIs; record decisions in `DECISION_LOG.md`.

## Added in Stage A (all required by the skeleton/build)

| Dependency | Version | License | Need | Notes |
|---|---|---|---|---|
| AGP (`com.android.application`) | 8.7.3 | Apache-2.0 | Build plugin | Requires Gradle ≥ 8.9, JDK 17 (D-001) |
| Kotlin Android + Compose plugin | 2.0.21 | Apache-2.0 | Language + Compose compiler | Plugin version locked to Kotlin version |
| androidx.core:core-ktx | 1.15.0 | Apache-2.0 | Platform basics | Small, maintained |
| androidx.lifecycle (runtime-ktx, viewmodel-compose) | 2.8.7 | Apache-2.0 | MVVM, lifecycle-aware state | Blueprint §12 |
| androidx.activity:activity-compose | 1.9.3 | Apache-2.0 | Compose entry point | Standard |
| Compose BOM → ui, ui-graphics, ui-tooling-preview, material3 | BOM 2024.12.01 | Apache-2.0 | UI toolkit | BOM pins compatible Compose versions |
| androidx.navigation:navigation-compose | 2.8.5 | Apache-2.0 | Screen navigation | Standard, offline |
| kotlinx-coroutines-android / -test | 1.9.0 | Apache-2.0 | Async off main thread | Blueprint §12 |
| junit | 4.13.2 | EPL-1.0 | Unit tests | Test-only, no APK impact |
| androidx.test.ext:junit, espresso-core | 1.2.1 / 3.6.1 | Apache-2.0 | Instrumented tests | androidTest-only |
| Compose ui-test-junit4 / ui-test-manifest / ui-tooling | BOM | Apache-2.0 | UI tests / debug tooling | androidTest/debug-only, no release APK impact |

All runtime dependencies are offline-capable; none transmit data. No analytics, no network libraries.

## Audited, NOT added (no feature need yet — D-004)

| Dependency | Candidate version | License | Planned need | Gate |
|---|---|---|---|---|
| androidx.room (runtime, ktx, compiler) | 2.6.1 | Apache-2.0 | Structured local data | Stage K groundwork; KSP version alignment must be checked when added |
| androidx.datastore:datastore-preferences | 1.1.1 | Apache-2.0 | Preferences | With first persisted setting |
| org.jetbrains.kotlinx:kotlinx-serialization-json | 1.7.3 | Apache-2.0 | Versioned project export/import | Compatibility review at adoption (blueprint §12) |

## Explicitly deferred / rejected for now

- **Large symbolic algebra libraries** (e.g. Symja, MathEclipse-derived): GPL/licensing and correctness/integration risk; audit required before advanced symbolic work (D-006). v1.0 symbolic support is limited to implemented, tested cases.
- **3D renderer libraries**: no choice before the benchmark gate (D-005).
- **Expression-evaluator shortcuts that execute code** (JS engines, script evaluators): rejected outright — violates the safety rule (blueprint §4).
- **Analytics/crash-reporting SDKs**: rejected for v1.0 — privacy/offline rules (blueprint §14).

## APK size note

Release build enables R8 minification + resource shrinking. Stage A debug APK size is recorded in `docs/STAGE_A_REPORT.md`; release-size measurement belongs to Stage L.
