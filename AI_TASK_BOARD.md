# AI Task Board — Academic Graph Lab

GitHub PRs, commits and CI runs are the execution evidence.

| ID | Stage | Task | Status | Evidence / notes |
|---|---|---|---|---|
| OPS-001 | Governance | Shared AI control centre | Merged | PR #1 |
| A-ACCEPT | A | Foundation gate | Accepted | Defined scope only |
| B-IMPL | B | Parser, validator, evaluator | Merged | PR #2 |
| C-IMPL | C | Initial 2D Graph Studio | Merged | PR #3 and test repair PR #4 |
| C-QUALITY | C | Graph readability and trace feedback | Merged | PR #5; PR #6 fixed Compose weight import; main CI run #17 passed |
| C-MULTI | C | Plot up to four functions in one viewport | In progress | feat/stage-c-multiple-functions; CI/review pending |

## C-MULTI acceptance criteria
- User can add and remove function rows, with at least one row retained.
- Maximum four functions; attempts beyond the cap are disabled/no-op.
- Each expression is parsed and validated independently; one invalid row does not prevent other valid functions from plotting.
- Curves are distinguishable by stable palette order and share viewport/angle mode.
- Trace displays sampled y readouts for each function where interpolation is possible.
- Pan, pinch zoom and reset continue to work.
- Debug build and unit tests pass on exact PR head.
- No new dependencies, permissions, persistence schema or unrelated architecture changes.

Claude/Qwen may independently review the PR after it opens. Project owner retains merge authority.
