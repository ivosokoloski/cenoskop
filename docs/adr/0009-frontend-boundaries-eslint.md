# ADR-0009: Frontend import boundaries enforced with eslint-plugin-boundaries

- Status: accepted
- Date: 2026-12-12
- Plan reference: `docs/plan.md`, step 12 (Frontend structure)

## Context

The plan splits `frontend/src` into `app/`, `features/`, `shared/` and `test/`, and says a feature uses another feature only through its `index.ts`. A rule that nobody checks is forgotten within weeks, and imports between features turn into a tangle. The backend already has the same kind of guard (ArchUnit, ADR-0005).

## Decision

- **`eslint-plugin-boundaries`** `7.x` (dev dependency) with one rule, `boundaries/dependencies`, default `disallow`, configured in `frontend/eslint.config.js`.
- Elements: `app` (`src/app`), `feature` (`src/features/*`, one element per feature), `shared` (`src/shared`), `test` (`src/test`).
- Allowed:
  - `app` -> `shared`, `app`, and a feature **only through its `index.ts(x)`**;
  - `feature` -> `shared`, and another feature **only through its `index.ts(x)`** (imports inside the same feature are always fine);
  - `shared` -> `shared` only (it never knows about features or the app);
  - a test file (`*.test.ts(x)`, wherever it lives) -> `src/test` (MSW server and handlers), and nothing else new; other files may not import `src/test`;
  - `test` -> anything.
- The resolver gets `.ts`, `.tsx` and `.js` extensions (`import/resolver` node), otherwise imports without an extension are not resolved and the rule silently sees nothing.
- The guard was proven by breaking it on purpose: a deep import into another feature and an import from `shared` into a feature both fail `pnpm lint`.

## Consequences

- `pnpm lint` (pre-push and CI) fails when a boundary is crossed.
- Every feature needs an `index.ts` that lists what other parts may use.
- The rule runs only on `src/**/*.{ts,tsx}`.
- Path aliases (for example `@/features/...`) would need their own resolver setting if added later.

## Alternatives considered

- **Built-in `no-restricted-imports`:** no new dependency, but it matches text patterns and cannot tell "my own feature" from "another feature" with relative imports.
- **`eslint-plugin-import` `no-restricted-paths`:** similar, with zones written as paths; less readable for per-feature rules.
- **Only code review:** does not scale and is forgotten.
