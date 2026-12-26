# AI Task Board — Academic Graph Lab

GitHub issues/PRs and commits are the execution evidence; this file is the concise cross-model queue.

## Status meanings

- **Backlog:** not approved.
- **Ready:** owner-approved scope and acceptance criteria.
- **In Progress:** one named contributor owns a task branch.
- **Review:** PR submitted for independent review.
- **Changes Requested:** defects/evidence gaps remain.
- **Verified:** independently checked; owner merge approval still required.
- **Merged:** owner-approved PR merged to `main`.

## Current board

| ID | Stage | Task | Owner | Status | Branch / PR | Notes |
|---|---|---|---|---|---|---|
| OPS-001 | Governance | Shared AI collaboration control centre | ChatGPT | Review | `chore/ai-team-control-center` / PR #1 | Documentation only |
| A-ACCEPT | A | Owner acceptance of Stage A gate | Project owner | Backlog | — | CI passed; device tests not claimed |
| B-PLAN | B | Prepare and approve detailed parser plan | ChatGPT + owner | Backlog | — | Planning only |
| B-IMPL | B | Implement approved parser tasks | Unassigned | Backlog | — | Wait for B-PLAN approval |

## Add tasks

| ID | Stage | Task | Owner | Status | Branch / PR | Notes |
|---|---|---|---|---|---|---|
| TASK-### | Stage | Specific deliverable | AI/human | Backlog | — | Scope/acceptance criteria |

Rules: every code change maps to a task ID; one implementer per task; split stages into reviewable tasks; update status only when the real state changes; Verified is not Merged.
