# Next Stage Plan — Stage B Mathematical Parser

**Planning gate only. Stage B implementation is not authorized by this document.**

## Goal

Implement the safe expression pipeline defined in `MATHEMATICS_ENGINE.md`:

`Lexer → Parser → AST → Semantic Validator → Evaluator`

User-entered text becomes typed AST data and is never executed as code.

## Binding specifications

`MASTER_SPECIFICATION.md`, `ARCHITECTURE.md`, `MATHEMATICS_ENGINE.md`, `VALIDATION_AND_TESTING.md`, `IMPLEMENTATION_ROADMAP.md` and `DECISION_LOG.md`.

## Proposed breakdown — owner approval required

1. Ratify grammar/precedence with golden tests, including unary minus vs exponentiation and implicit multiplication.
2. Implement lexer and source-offset-aware token/error reporting.
3. Implement parser and typed AST nodes.
4. Implement semantic validation: function names/arity, variable scope and domains.
5. Implement bounded numeric evaluation using explicit angle mode and existing result-status semantics.
6. Add golden, domain, safety and resource-limit tests.
7. Run CI and report exact evidence and limitations.

This is a proposal, not permission to code. Confirm interfaces/file placement against current source. The grammar policies still marked proposed in `MATHEMATICS_ENGINE.md` must be ratified before implementation.

## Existing acceptance examples

- `2+3×4 = 14`
- `sin(30°) = 0.5` in explicit degree mode
- `x²` at `x=3` gives `9`
- `1/(x−2)` at `x=2` returns `Undefined`
- Precedence/nesting, unary-minus/power, implicit multiplication, unknown names, function arity, domains, division by zero and resource limits.

See `VALIDATION_AND_TESTING.md` for the complete catalogue.

## Approval gate

The owner must approve the detailed tasks/criteria, unresolved grammar choices, assignment and branch. Any dependency needs a separate documented justification and approval. Until then B-PLAN remains Backlog and parser/evaluator code must not be changed.
