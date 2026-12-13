# ADR-0012: Build container images in GitHub Actions and publish them to GHCR

- Status: accepted
- Date: 2026-12-13
- Plan reference: `docs/plan.md`, step 9 (Deploy)

## Context

The demo VM has about 1 GB of memory, too little to build a Java application. The plan says a merge to `main` builds the images and pushes them to GHCR.

## Decision

- Workflow `.github/workflows/publish.yml` with one job per image (`backend-image`, `frontend-image`).
- On a **push to `main`** the images are built and pushed; on a **pull request** they are only built, so a broken Dockerfile fails before the merge.
- Images are `ghcr.io/<owner>/cenoskop-backend` and `-frontend`, `linux/amd64` (ADR-0011).
- Two tags per build: `latest` (what the server pulls) and the commit SHA (to roll back).
- Login uses the run's `GITHUB_TOKEN` with `packages: write`; no stored password.
- Layer cache in GitHub Actions cache, one scope per image.

## Consequences

- The server only downloads images.
- A new GHCR package is private by default. How the server gets read access (public package or a token) is decided with the deploy step.
- Both images are rebuilt on every merge, also when only docs change; the cache keeps this short (same choice as ADR-0008).

## Alternatives considered

- **Building on the VM:** too little memory, and source code would have to be on the server.
- **Azure Container Registry:** costs money; GHCR is free for this public repository.
- **Only the `latest` tag:** no way to go back to an earlier build.
