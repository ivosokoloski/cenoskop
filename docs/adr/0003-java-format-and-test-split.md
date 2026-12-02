# ADR-0003: Java formatting (Spotless + palantir) and unit/integration test split

- Status: accepted
- Date: 2026-12-02
- Plan reference: `docs/plan.md`, steps 7 and 8

## Context

Java formatting should be automatic and identical for every commit and in CI. Step 7 separates fast unit tests from Testcontainers integration tests; step 8 says hooks must be fast and heavy tests run only in CI.

## Decision

- **Spotless Maven plugin** with `palantirJavaFormat` (4 spaces, 120 columns) and `removeUnusedImports`. It works on Java 25. `spotless:check` is bound to the `verify` phase, so `mvnw verify` fails on badly formatted code.
- **Test split by name**:
  - `*Test` are unit tests, run by Surefire in the `test` phase.
  - `*IT` are integration tests (Testcontainers, Spring context), run by Failsafe in `verify`.
  - `BackendApplicationTests` was renamed to `BackendApplicationIT`.
- **Hooks**:
  - `pre-commit`: `spotless:apply` only on staged `.java` files (through lint-staged and `-DspotlessFiles`).
  - `pre-push`: `spotless:check`, `mvnw test` (unit only), frontend `tsc -b` and ESLint.
  - Integration tests and E2E run only in CI.

## Consequences

- Formatting is never discussed in review; the existing code was reformatted once (tabs to spaces).
- Pushing is fast because Docker is not needed for unit tests.
- A test that needs Spring or a database must be named `*IT`, otherwise it runs in the unit phase and breaks the fast hook.
- Spotless runs after the tests in `verify`, so a formatting error is reported last; the hooks catch it earlier.

## Alternatives considered

- `google-java-format`: also fine, but 2-space indent and 100 columns; palantir is closer to the common 4-space style and works with Java 25 (fallback was google-java-format).
- Checkstyle: checks style but does not reformat.
- One test suite for all: a push would need Docker and take minutes (decision 14).
