# ADR-0002: Git hooks with husky, commitlint, lint-staged and Prettier

- Status: accepted
- Date: 2026-12-02
- Plan reference: `docs/plan.md`, step 8 (decision 13)

## Context

Every change should pass the same machine: commit message check and formatting at commit, fast tests at push, everything else in CI. The repo is a monorepo, so hooks live at the root. Development is on Windows, the demo server is Linux.

## Decision

- **husky** (v9) runs hooks from `.husky/`. Installed through the root `prepare` script, so `pnpm install` activates them.
- **commitlint** with `config-conventional` and the types `feat fix refactor test docs chore ci perf db` checks the `commit-msg`.
- **lint-staged** runs `pre-commit` only on staged files: ESLint `--fix` and Prettier for `frontend/**/*.{ts,tsx}`, Prettier for css and json.
- **Prettier** is installed once at the root, configured in `.prettierrc`; `backend/` and `docs/` are ignored (Java uses Spotless, added later).
- **`.gitattributes`** `* text=auto eol=lf`: hook scripts must be LF to run in Git Bash and on Linux.
- The root `package.json` holds tooling only, no app code. Package manager is pnpm, as in `frontend/`.

## Consequences

- Bad commit messages and unformatted TypeScript cannot be committed (and `--no-verify` is forbidden by `CLAUDE.md`).
- Hooks are fast because they touch only changed files; slow tests stay in CI.
- Two `node_modules` (root and `frontend/`). Frontend-specific tools stay in `frontend/`; ESLint is called through `pnpm --dir frontend`.
- `pre-push` and Java formatting (Spotless) are not part of this change.

## Alternatives considered

- `lefthook` or `pre-commit` (Python): fewer ecosystem examples for a JS-based repo, and one more runtime.
- Running ESLint and Prettier on the whole project at commit: slow, and fails with many files on Windows (decision 14).
- Hooks only in CI: feedback comes too late and breaks the "small commits" flow.
