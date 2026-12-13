# ADR-0014: Automatic deploy from GitHub Actions with OIDC

- Status: accepted
- Date: 2026-12-13
- Plan reference: `docs/plan.md`, step 9 (Deploy)

## Context

The plan says a merge to `main` reaches the demo by itself, without stored keys and without an open SSH port. Deploys so far were run by hand (ADR-0013).

## Decision

- A `deploy` job in `.github/workflows/publish.yml` runs after both images are pushed, only on a push to `main`.
- GitHub signs in to Azure with **OIDC**: a user-assigned managed identity `id-cenoskop-github` with a federated credential. The repository uses immutable subject claims, so the subject contains the owner and repository IDs and allows only the `main` branch.
- The identity has a custom role, `Cenoskop VM deploy`, with two actions: read a virtual machine and run a command on it. It is assigned on `rg-cenoskop`.
- The job runs `infra/deploy.sh` with Run Command, using the commit SHA for both the image tag and the configuration files.
- Run Command succeeds even when the script fails, so the job requires the `DEPLOY_OK <sha>` line in the output.
- A deploy in progress is never cancelled by a newer push.

## Consequences

- No passwords or keys for Azure are stored in GitHub; the three IDs are kept as secrets.
- Run Command runs as root, so this identity has full control inside the VM. It cannot delete or resize the machine.
- The role could be narrowed from the resource group to the single VM.
- Every merge to `main` deploys, also when only documents change.
- Going back to the previous version after a failed smoke test is **not** built yet (plan, step 9). A failed deploy only turns the job red. It will be added as a manual rollback workflow when versions differ visibly.

## Alternatives considered

- **A service principal with a client secret:** a long-lived secret that can leak and has to be rotated.
- **`Virtual Machine Contributor`:** built in, but also allows deleting and resizing the machine.
- **An app registration for OIDC:** needs rights in the school tenant; a managed identity is a resource in the subscription.
