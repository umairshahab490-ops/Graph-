# AI Task Board — Academic Graph Lab

GitHub issues/PRs and commits are the execution evidence; this file is the concise cross-model queue.

## Status meanings

- **Backlog:** not approved.
- **Ready:** owner-approved scope and acceptance criteria.
- **In Progress:** one named contributor owns a task branch.
- **Review:** PR submitted for independent review.
- **Changes Requested:** defects/evidence gaps remain.
- **Verified:** independently checked; owner merge approval still required.
- **Accepted:** owner has accepted the defined stage gate; stated limitations remain.
- **Merged:** owner-approved PR merged to `main`.

## Current board

| ID | Stage | Task | Owner | Status | Branch / PR | Notes |
|---|---|---|---|---|---|---|
| OPS-001 | Governance | Shared AI collaboration control centre | ChatGPT | Merged | `chore/ai-team-control-center` / PR #1 | Merge commit `a35d115`; docs only |
| A-ACCEPT | A | Owner acceptance of Stage A gate | Project owner | Accepted | — | Accepted for defined foundation scope; no device/emulator validation claimed |
| B-PLAN | B | Ratify parser grammar and acceptance criteria | ChatGPT + owner | Verified | `docs/NEXT_STAGE_PLAN.md` | Grammar decisions recorded in D-014 |
| B-IMPL | B | Lexer, parser, AST, validator, evaluator and tests | ChatGPT | Review | `feat/stage-b-expression-engine` / PR pending | Initial implementation; CI and independent review required |

## Next work

- Claude: independently review the Stage B branch for parser edge cases, correctness, Kotlin compilation and safety limits.
- Qwen: do not duplicate the same implementation; inspect the branch and report any concrete defects or missing tests.
- ChatGPT: resolve review findings, inspect CI and report evidence.
- Project owner: review the PR and approve merge only after checks are satisfactory.

Rules: every code change maps to a task ID; one implementer per task; split stages into reviewable tasks; update status only when the real state changes; Verified is not Merged.
