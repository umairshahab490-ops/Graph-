# AI Work Protocol — Academic Graph Lab

Applies to ChatGPT, Claude, Qwen and human contributors.

## Shared source of truth

GitHub is the durable shared workspace. Private AI chats and old summaries are not authoritative. Before work, inspect the latest repository, branch, commit and open PRs; read `PROJECT_STATUS.md`, `AI_TASK_BOARD.md`, `AI_HANDOFF.md`, `MASTER_SPECIFICATION.md`, `IMPLEMENTATION_ROADMAP.md` and relevant technical specs. If chat context conflicts with GitHub, follow GitHub and report the conflict.

## Branch and merge safety

- Never commit directly to `main`.
- Use one task branch per implementation, e.g. `ai/qwen/stage-b-lexer`, `ai/claude/review-stage-b`.
- Open a pull request into `main`; include task ID, scope, files, tests, build/CI evidence, risks and handoff.
- The repository owner must approve every merge. Do not merge on silence or implied consent.
- Never force-push, rewrite shared history, delete another contributor's branch or overwrite unreviewed work.
- One contributor implements a given task at a time; others can review that branch.
- Reconcile changes if the base branch moved.

A PR provides reviewability but does not itself enforce branch protection. Configure GitHub branch rules separately if desired and available.

## Task lifecycle

Use: `Backlog → Ready → In Progress → Review → Changes Requested → Verified → Merged`.

Backlog is not approved. Only the owner/delegated lead moves tasks to Ready. In Progress has one named implementer and branch. Review requires a PR and evidence. Verified means independently checked, not merged. Merged requires owner approval. An AI must not independently approve its own implementation.

## Engineering rules

Preserve `MASTER_SPECIFICATION.md`, `ARCHITECTURE.md`, roadmap, decision log and technical contracts. No stage skipping, unapproved scope expansion, speculative dependencies or silent architecture changes. No network permission/online service in the core app without explicit approval and a documented decision. Never execute user expressions as code. Scientific results need explicit status and validation. If a spec is ambiguous or a decision gate is open, present options and ask before making an irreversible choice.

## Evidence required

Every implementation PR reports task ID, approved scope, base commit, branch, changed files, tests actually run and outcomes, build/CI link, device checks (or says not run), limitations, exact commit SHA and next action. Never claim built/tested/verified without evidence. CI success does not prove device behaviour or scientific correctness.

## Shared handoff and efficient free-tier use

Before stopping, update `AI_HANDOFF.md` and `AI_TASK_BOARD.md` to reflect actual state. Keep handoffs concise and evidence-based.

Suggested division (flexible): Qwen implements; Claude independently reviews/debugs; ChatGPT plans, checks cross-stage consistency, verifies evidence and maintains owner-facing status. Any model may implement or review when assigned. They do not share private chat histories automatically; repository files, branches, commits and PRs are the handoff mechanism.

Avoid asking all three models to repeat the same full audit. Give each model the latest repo state, exact task and only the relevant specs/files, while requiring it to inspect the branch before editing.

## Owner authority

The owner controls stage approval, scope changes, merges and releases. AI recommendations are advisory. No AI may start a new stage or merge without explicit approval.
