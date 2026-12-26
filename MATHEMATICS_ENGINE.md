# MATHEMATICS_ENGINE.md

Contracts for the expression engine. Implementation is Stage B (parser/evaluator), C (sampler), D (analysis). This document is binding for those stages.

## Pipeline

```
LEXER → PARSER → AST → SEMANTIC VALIDATOR → EVALUATOR → SAMPLER → RENDERER
tokens   syntax   typed   meaning+domains    numeric      adaptive   screen
                 nodes                      result       points
```

Three capabilities stay distinct: **symbolic mathematics**, **numerical computation**, **geometric visualization**. A plotted curve is not proof of a symbolic identity; a numerical approximation is not an exact result.

## Contracts (defined in `domain/mathematics/`)

- `ExpressionParser.parse(text, limits): ParseOutcome` — `Success(ast)`, `InvalidSyntax(message, offset)`, `Rejected(reason)`. Invalid input preserves the user's text and explains the problem.
- `SemanticValidator.validate(ast, allowedVariables)` — function names, arity, domains, variable scope.
- `ExpressionEvaluator.evaluate(ast, bindings, angleMode, limits): ResultStatus<Double>` — numeric evaluation of validated ASTs only.
- `FunctionSampler.sample(ast, variable, bounds, budget): SampledCurve` — adaptive sampling, branch-splitting at discontinuities.

AST nodes: `NumberLiteral`, `Variable`, `Unary`, `Binary`, `FunctionCall` — typed data, never executable source.

## Result status (mandatory)

Every result is one of: `Exact` (proven form), `Numerical` (value + method + precision), `Estimated` (value + method + tolerance), `Undefined` (out of domain), `Unresolved` (engine cannot establish a result). Never present approximate/unresolved as exact. Use operation-specific tolerances, not one universal epsilon.

## Grammar decisions for Stage B (to ratify with tests)

- Precedence: parentheses > function call > power (right-assoc) > unary minus > `*` `/` > `+` `-`. **Unary minus vs exponentiation must be pinned by golden tests** (`-x^2` = `-(x^2)`).
- Implicit multiplication (`2x`, `2(x+1)`): proposed **supported** for number–identifier and number–parenthesis; must be explicit in the grammar and tested.
- Angle mode is an explicit evaluator input (`AngleMode`), never a hidden global.
- Supported functions v1.0: `sin cos tan asin acos atan sinh cosh tanh exp ln log sqrt abs floor ceil` (arity checked; domains enforced).
- `1/(x−2)` at `x=2` → `Undefined`, never a number.

## Safety limits (`core/validation/ExpressionLimits`)

Defaults: text ≤ 512 chars, AST depth ≤ 64, nodes ≤ 256, evaluation ops ≤ 10 000, evaluation budget 50 ms. Limits are checked before and during work; exceeding them yields `Rejected`/`Unresolved`, never a crash or hang. User text is never executed as Kotlin/JS/anything.

## Sampling rules (Stage C)

- Sample the visible domain; refine on high curvature/suspicion; fixed-step alone is unacceptable.
- Detect invalid values and discontinuities; **split into branches** — the renderer must never bridge a singularity.
- Budget: ≤ 4096 points, refinement depth ≤ 8, ≤ 100 ms per curve (proposed targets; verify on devices).
- Runs on `Dispatchers.Default`, never on the main thread.

## Symbolic support

Only implemented, tested cases may be labelled symbolic/exact (e.g. polynomial differentiation in Stage D). No large symbolic library until audited (`DECISION_LOG.md` D-006). `d/dx(x²)=2x` and `∫2x dx = x²+C` are golden targets **for the stage that implements them**, not claims about current capability.
