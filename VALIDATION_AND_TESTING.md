# VALIDATION_AND_TESTING.md

Testing layers, golden cases and release gates. A passing unit suite is necessary but does not by itself establish scientific accuracy.

## Layers

| Layer | Coverage | Stage A status |
|---|---|---|
| Unit (JUnit4, `app/src/test`) | Parser, evaluator, dimensional analysis, numerical methods, models, validation rules | Infrastructure live; foundation golden cases pass (see STAGE_A_REPORT.md) |
| Integration | Engine↔renderer contracts, repositories, persistence, serialized round trips | Planned with the stages that introduce the pieces |
| UI (Compose test, `app/src/androidTest`) | Navigation, editing, gestures, accessibility, orientation, state | `HomeScreenTest` declared; **requires device/emulator — not executed in the headless Stage A environment** |
| Scientific validation | Analytical solutions / independently validated references | Catalogues below; executed in Stages B–F |
| Device | Performance, thermal, offline, memory, lifecycle | Not possible headless; planned on real devices |

## Mathematics golden cases (catalogue)

| Test | Expected | Stage |
|---|---|---|
| `2+3×4` | 14 | B |
| `sin(30°)` | 0.5 with explicit degree mode | B (angle conversion tested in A) |
| `x²` at x=3 | 9 | B |
| `2x+3=7` | x=2 | D+ (equation solving) |
| `d/dx(x²)` | 2x (supported symbolic cases only) | D |
| `∫2x dx` | x²+C (supported cases only) | D |
| `1/(x−2)` at x=2 | Undefined | B; branch-splitting in C |

Also: precedence/nesting; unary minus vs power; implicit multiplication policy; unknown variables/functions; angle modes; log/sqrt domain boundaries; division by zero and near-singular values; oversized/deep expressions vs limits; sampling near discontinuities and sharp curvature.

## Physics validation cases (catalogue, Stage F)

Constant velocity; constant acceleration/free fall; ideal projectile vs analytic (u=20, θ=45°, g=9.81 → T≈2.883 s, H≈10.194 m, R≈40.775 m); frictionless incline energy conservation; elastic collision momentum conservation; SHM period/energy.

## Numerical quality tests

Floating-point edges and error accumulation; convergence under step refinement; stability and solver failure detection; domain boundaries/singularities; dimensional consistency and conversion round trips; reproducibility from saved records.

## Stage A golden cases (implemented and executed)

- `5 m + 3 s` rejected; compatible addition works; km↔m and km/h↔m/s round trips.
- `F=ma` → force dimension; `v·t` → length; `m/m` dimensionless; `½mv²` → energy.
- `sin(30°)=0.5` via explicit `AngleMode.DEGREES`; degree/radian round trip.
- Expression text-length gate; invalid limit configs rejected; non-finite quantities rejected.
- Viewport bounds validation; result-status semantics.

## Release gates (v1.0)

All critical math/physics reference tests pass • no critical data-loss/crash/blocking defects • portrait+landscape verified • offline verified • Room migrations tested • performance/thermal measured on real devices.

## Honesty rules

Report tests actually executed with outcomes; never claim device verification that did not happen; never save invalid results as verified; instrumented tests must run on a device before any release claim.
