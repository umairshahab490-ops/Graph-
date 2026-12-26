# Stage B — Mathematical Parser Implementation Plan

**Owner authorization:** Stage B implementation authorized on 2026-12-26. This branch is the first implementation increment; merge and stage completion remain gated by review, CI, acceptance tests and owner approval.

## Goal

Implement the safe expression pipeline:

`Lexer → Parser → AST → Semantic Validator → Evaluator`

User-entered text becomes typed AST data and is never executed as code.

## Ratified grammar decisions

1. Precedence from low to high: addition/subtraction; multiplication/division; unary sign; exponentiation.
2. Exponentiation is right-associative: `2^3^2 = 512`.
3. Unary minus binds less tightly than exponentiation: `-x^2 = -(x^2)`; signed exponents remain valid: `2^-2 = 0.25`.
4. Implicit multiplication is supported only for number-variable and number-parenthesis forms: `2x`, `2(x+1)`. Function calls must use parentheses; `2sin(x)` is not silently accepted.
5. Angle mode is explicit evaluator input. A degree symbol may annotate a numeric literal; the selected `AngleMode` controls trigonometric interpretation.
6. `pi`/`π` and `e` are constants. `ln` is natural logarithm; `log` is base-10 logarithm.
7. Supported one-argument functions: `sin cos tan asin acos atan sinh cosh tanh exp ln log sqrt abs floor ceil`.
8. Real-domain violations and division by zero return `Undefined`; missing bindings, unsupported runtime cases or resource exhaustion return `Unresolved`/parse rejection rather than fabricated numbers.

## Implementation increment

- Lexer with source offsets, decimal/scientific numbers, mathematical operator glyphs and superscript exponents.
- Pratt parser creating the existing typed AST nodes.
- Semantic validator for function names/arity, variable scope and finite numeric literals.
- Bounded Double evaluator with operation/time/depth budgets and explicit angle mode.
- JUnit golden tests for precedence, superscripts, implicit multiplication, functions, domains, syntax offsets and limits.

## Acceptance examples

- `2+3×4 = 14`
- `sin(30°) = 0.5` in degree mode
- `x²` at `x=3` gives `9`
- `1/(x−2)` at `x=2` returns `Undefined`
- `2^3^2 = 512`, `-2^2 = -4`, `2^-2 = 0.25`
- Unknown functions/variables and wrong function arity are rejected.
- Deep/large expressions and expensive evaluations remain bounded.

## Review and completion gate

CI must compile and pass unit tests. Claude should independently review parsing, numeric-domain behavior, precedence, safety limits and tests. Report any tests not run. Device/emulator validation is not required to merge this pure domain-engine increment, but no runtime/device claims may be made. Owner approval is required before merge.
