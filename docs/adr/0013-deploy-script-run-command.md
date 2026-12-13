# ADR-0013: Deploy with a script run on the VM through Azure Run Command

- Status: accepted
- Date: 2026-12-13
- Plan reference: `docs/plan.md`, step 9 (Deploy, Secrets and security)

## Context

The VM has no open SSH port. A deploy has to fetch the new images, give the database its password and restart the containers, without a password stored on the machine or in git.

## Decision

- `infra/vm-setup.sh` prepares the VM once: Docker, the compose plugin and 2 GB of swap.
- `infra/deploy.sh` deploys: it downloads the compose file and the Caddyfile from the public repository, reads `db-password` from Key Vault with the VM's managed identity, pulls the images and starts them, then calls `/api/health` over HTTPS.
- Both run through Azure **Run Command** (first by hand in the portal, later from GitHub Actions).
- The password is passed to compose as an environment variable; the script never writes it to a file or prints it.
- HTTPS certificates are obtained by Caddy for `<ip>.sslip.io`.

## Consequences

- No SSH and no stored secrets on the VM. The password is visible to root on the machine through the container settings.
- Containers restart by themselves after a reboot and keep their environment.
- The deploy takes the configuration from `main` by default; `REF` and `IMAGE_TAG` allow going back to an older version.
- `--wait` returns before Spring is ready (the app has no healthcheck), so the script retries the health request.

## Alternatives considered

- **SSH with a key stored in GitHub:** an open port and a long-lived secret.
- **A `.env` file with the password on the VM:** a secret lying on disk.
- **A self-hosted GitHub runner on the VM:** too heavy for about 1 GB of memory, and risky for a public repository.
