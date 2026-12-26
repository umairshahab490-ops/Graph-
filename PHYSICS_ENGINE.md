# PHYSICS_ENGINE.md

Contracts for physics models and solvers. Implementation is Stage F (engine), G (interactive lab). Binding for those stages.

## Principle

Simulations represent **defined physical models**, not plausible-looking animation. Every experiment identifies its assumptions and governing equations in the UI and in the saved record.

## Experiment definition (`domain/physics/ExperimentDefinition`)

| Field | Content |
|---|---|
| Physical system | What is modelled |
| Independent variables | Learner-changeable inputs (`ParameterSpec` with `Quantity` defaults/bounds) |
| Initial conditions | Positions, velocities, angles, etc. |
| Governing equations | Named laws/model equations |
| Constants and units | Named constants; SI internally |
| Numerical method | `solverId`: analytic where available, else chosen solver |
| Results | Time series, derived quantities (`ResultStatus<Quantity>`), summaries |
| Validation | Analytical checks, conservation checks, stability/domain checks |

## Contracts

- `PhysicsModel.solve(inputs): ModelOutcome` — `Success(result)`, `InvalidInputs(reasons)`, `Unstable(reason)`. Invalid mass, negative time step, out-of-range parameters → `InvalidInputs`, never a silent clamp.
- `NumericalSolver.advance(state, t, dt, derivs)` — planned: analytic, Euler (teaching/comparison), improved Euler/midpoint, RK4, symplectic for conservative systems. **No single solver is best for every problem**; the model selects and records it.

## Initial modules (Stage F order)

1. Kinematics / motion graphs (uniform motion, constant acceleration)
2. Projectile motion (ideal reference below)
3. Newton's laws / free-body diagrams
4. Work, energy, power
5. Momentum and collisions
6. Circular motion / rotational mechanics
Later: waves, electricity, magnetism, optics.

## Projectile reference model (validation anchor)

Ideal projectile, launch and landing at the same height, no air resistance, constant g:

```
T = 2u·sin(θ)/g      H = u²·sin²(θ)/(2g)      R = u²·sin(2θ)/g
```

These equations **do not apply unchanged** with drag or different landing height. The experiment must state assumptions, not hide them. Golden test: u=20 m/s, θ=45°, g=9.81 m/s² → T≈2.883 s, H≈10.194 m, R≈40.775 m (analytic reference, tolerance stated in test).

## Units and conventions

- SI internally (`core/units`); conversion at boundaries only; dimensions attached to every physical value.
- `5 m + 3 s` is rejected (implemented and tested in Stage A).
- Gravity default **9.81 m/s²**, named and model-configurable; recorded in the saved experiment.
- Angle mode explicit and saved. Significant figures/rounding are display policy, never internal.
- Reproducibility: save model, solver, constants, units, angle mode, initial conditions, engine version (`ExperimentRecord`).

## Validation requirements (Stage F gate)

Constant velocity/acceleration vs analytic; ideal projectile vs analytic; frictionless incline energy conservation; elastic collision momentum conservation; SHM period/energy; solver convergence under step refinement; stability/failure detection; dimensional consistency; reproducibility from saved records.
