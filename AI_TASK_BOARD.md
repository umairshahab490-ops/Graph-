# AI Task Board — Academic Graph Lab

GitHub issues, PRs and commits are the execution evidence.

## Status meanings
- Backlog: not approved.
- Ready: owner-approved scope and acceptance criteria.
- In Progress: one named contributor owns a task branch.
- Review: PR submitted for independent review.
- Changes Requested: defects or evidence gaps remain.
- Verified: independently checked; owner merge approval still required.
- Accepted: owner accepted the defined stage gate.
- Merged: owner-approved PR merged to main.

## Current board
| ID | Stage | Task | Owner | Status | Branch / PR | Notes |
|---|---|---|---|---|---|---|
| OPS-001 | Governance | Shared AI collaboration control centre | ChatGPT | Merged | chore/ai-team-control-center / PR #1 | Merge commit a35d115 |
| A-ACCEPT | A | Owner acceptance of Stage A gate | Project owner | Accepted | — | Defined foundation scope only |
| B-IMPL | B | Parser, AST, validator, evaluator and tests | ChatGPT | Merged | feat/stage-b-expression-engine / PR #2 | Merged |
| C-IMPL | C | Adaptive sampler, 2D renderer and Graph Studio UI | ChatGPT | Merged | feat/stage-c-2d-graph-studio / PR #3 | Follow-up compilation repair merged in PR #4 |
| C-QUALITY | C | Improve graph readability, trace feedback and Home module availability | ChatGPT | In Progress | feat/stage-c-graph-quality | CI and review pending |

## Next work
- Claude: independently review the Stage C quality pass for Compose/API compatibility, coordinate mapping and accessibility/readability.
- Qwen: challenge graph interaction behaviour and mathematical display edge cases; do not duplicate implementation.
- ChatGPT: monitor CI, fix concrete findings, maintain evidence and handoff.
- Project owner: review PR and approve merge only when satisfied.

One implementer per task; no direct commits to main; no stage completion without acceptance evidence and owner approval.
