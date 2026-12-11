# ADR-0008: CI with GitHub Actions, one workflow per part, no path filters for now

- Status: accepted
- Date: 2026-12-11
- Plan reference: `docs/plan.md`, step 8 (CI)

## Context

Checks that run only on the owner's machine depend on the owner remembering to run them, and they can pass because of something hidden on that machine. The plan asks for CI from day one and for `main` to accept only pull requests with a green CI. The plan also asks for path filters, so that `backend/` and `frontend/` have separate jobs.

## Decision

- **GitHub Actions** with two workflows: `.github/workflows/ci.yml` (backend) and `.github/workflows/frontend.yml` (frontend). Each has its own job, so a failure shows which part broke.
- **Backend:** Java 25 (Temurin), `./mvnw -B verify`: Spotless check, unit tests, and `*IT` tests with Testcontainers (Docker is preinstalled on the runner).
- **Frontend:** Node 22, pnpm 12, `pnpm install --frozen-lockfile`, `pnpm lint`, `pnpm build` (which runs `tsc -b`, the typecheck). Vitest is added with the frontend step (M0, step C).
- **Workflows run on every pull request and on every push to `main`, with no `paths` filters.**
- Least privilege: `permissions: contents: read`. A newer run on the same branch cancels the older one. Every job has a timeout.
- Required checks on `main` are added in a separate step, after this one.

## Why

- A required check that never starts blocks a pull request. With `paths` filters, a pull request that changes only `docs/` would start no workflow, so its required checks would wait forever and the merge would be blocked.
- The project is small, so running everything on every pull request is fast enough and simple to explain.

## Consequences

- A docs-only pull request also runs both workflows (a few minutes of CI time).
- The plan's path filters are postponed. When runs get slow, they come back with job-level filters (for example `dorny/paths-filter`) and one always-running "gate" job as the only required check.
- Versions of Java, Node and pnpm are written in the workflows and must be changed together with the local ones.
- The OpenAPI comparison (`oasdiff`) and the JaCoCo threshold are not part of CI yet (see ADR-0007).

## Alternatives considered

- **Path filters with a gate job now:** follows the plan, but needs one more third-party action and more YAML before there is anything slow to optimize.
- **Path filters and no required checks:** the merge is never blocked, but then `main` is not protected by a green CI, which the plan requires.
- **One workflow file with both jobs:** `paths` applies to the whole workflow, so it cannot filter per job.
- **CI inside a Docker image or devcontainer:** one environment for the owner and CI, but one more image to maintain, and the standard `setup-java` and `setup-node` actions are simple and cached.
