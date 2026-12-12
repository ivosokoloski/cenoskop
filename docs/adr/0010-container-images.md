# ADR-0010: Container images with multi-stage Dockerfiles

- Status: accepted; the `arm64` target is replaced by `amd64` (ADR-0011)
- Date: 2026-12-12
- Plan reference: `docs/plan.md`, step 9 (Deploy)

## Context

The demo runs with Docker Compose on a small ARM virtual machine (about 1 GB of RAM). Images are built elsewhere (the owner's x86 computer, GitHub Actions) and must run on `arm64`.

## Decision

- **Backend** (`backend/Dockerfile`): build stage on `eclipse-temurin:25-jdk`, run stage on `eclipse-temurin:25-jre`. The jar is extracted into layers (dependencies, loader, snapshot dependencies, application). The process runs as a non-root user.
- **Frontend** (`frontend/Dockerfile`): build stage on `node:22-alpine`, run stage on `caddy:2-alpine` with the built files in `/usr/share/caddy`. The same Caddy container will later terminate HTTPS and proxy `/api`.
- Build stages use `--platform=$BUILDPLATFORM`: the jar and the static files do not depend on the CPU, so they are built natively and only the run stage is `arm64`.
- Tests are not run inside the image build. CI runs them; they need Docker.

## Consequences

- Run images have no compiler, Maven, Node or source code.
- A code change rebuilds and pushes only the small application layer.
- The Caddy image runs as root by default. This is accepted for now and revisited with the demo compose file.
- Image tags follow Java 25, Node 22 and pnpm 12 and must be changed together with the workflows.

## Alternatives considered

- **Spring Boot buildpacks** (`spring-boot:build-image`): no Dockerfile to maintain, but harder to explain and to control, and cross-building for `arm64` is more awkward.
- **Single-stage images:** simpler file, much larger images that contain the build tools.
- **A plain Caddy container with the frontend files mounted from the machine:** files would have to be copied to the machine separately from the images.
