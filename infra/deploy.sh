#!/usr/bin/env bash
# Deploys the demo on the VM (docs/plan.md, step 9). Runs as root through `az vm run-command`
# or the portal. The VM reads the database password from Key Vault with its managed identity.
# Never add `set -x` here: it would print the password.
set -euo pipefail

# Run Command passes parameters as arguments, for example: IMAGE_TAG=<sha> REF=<sha>
for arg in "$@"; do
  case "$arg" in IMAGE_TAG=* | REF=*) export "${arg?}" ;; esac
done

SITE_ADDRESS="${SITE_ADDRESS:-9.205.252.229.sslip.io}"
REF="${REF:-main}"                     # git branch or commit the two config files come from
export IMAGE_TAG="${IMAGE_TAG:-latest}" # a commit SHA here goes back to an older build
VAULT=kv-cenoskop-7f3a
DIR=/opt/cenoskop/infra
RAW="https://raw.githubusercontent.com/ivosokoloski/cenoskop/$REF/infra"

mkdir -p "$DIR"
cd "$DIR"
curl -fsSL "$RAW/docker-compose.demo.yml" -o docker-compose.demo.yml
curl -fsSL "$RAW/Caddyfile" -o Caddyfile

# A short-lived token for this VM (no stored password), then the secret.
json_field() { python3 -c "import json,sys; print(json.load(sys.stdin)['$1'])"; }
TOKEN="$(curl -fsS -H 'Metadata: true' \
  'http://169.254.169.254/metadata/identity/oauth2/token?api-version=2018-02-01&resource=https%3A%2F%2Fvault.azure.net' \
  | json_field access_token)"
DB_PASSWORD="$(curl -fsS -H "Authorization: Bearer $TOKEN" \
  "https://$VAULT.vault.azure.net/secrets/db-password?api-version=7.4" | json_field value)"
export DB_PASSWORD SITE_ADDRESS

docker compose -f docker-compose.demo.yml pull --quiet
docker compose -f docker-compose.demo.yml up -d --no-build --wait --wait-timeout 300

# Smoke test from outside the containers, through HTTPS. The certificate can take a moment.
curl -fsS --retry 20 --retry-delay 5 --retry-all-errors "https://$SITE_ADDRESS/api/health"
echo
docker compose -f docker-compose.demo.yml ps --format 'table {{.Service}}\t{{.Status}}'

# Run Command reports success even when the script fails, so the workflow looks for this line.
echo "DEPLOY_OK $IMAGE_TAG"
