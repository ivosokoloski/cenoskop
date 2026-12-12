#!/usr/bin/env bash
# Azure resources of the demo (docs/plan.md, step 9; ADR-0011).
# They were first created by hand in the portal; this script records the same steps.
# Run it only after reading it: it creates resources. Requires `az login` (with MFA). No secrets in this file.
set -euo pipefail

RG=rg-cenoskop
LOCATION=denmarkeast
VAULT=kv-cenoskop-7f3a
STORAGE=stcenoskop7f3a

# Resource providers (once per subscription).
for p in Microsoft.Compute Microsoft.Network Microsoft.Storage Microsoft.KeyVault; do
  az provider register --namespace "$p" --wait
done

az group create --name "$RG" --location "$LOCATION" --tags project=cenoskop

# Key Vault: access is decided by Azure roles (RBAC); purge protection stays off.
az keyvault create --name "$VAULT" --resource-group "$RG" --location "$LOCATION" \
  --sku standard --enable-rbac-authorization true --retention-days 7 --tags project=cenoskop

# The person running the script may add secrets.
az role assignment create --role "Key Vault Secrets Officer" \
  --assignee "$(az ad signed-in-user show --query id -o tsv)" \
  --scope "$(az keyvault show --name "$VAULT" --query id -o tsv)"

# Database password: random, never printed. The new role can take a few minutes to apply.
az keyvault secret set --vault-name "$VAULT" --name db-password \
  --value "$(openssl rand -hex 24)" --output none

# Blob Storage: no anonymous access and no account keys; access only through Azure roles.
az storage account create --name "$STORAGE" --resource-group "$RG" --location "$LOCATION" \
  --sku Standard_LRS --kind StorageV2 --access-tier Hot --https-only true --min-tls-version TLS1_2 \
  --allow-blob-public-access false --allow-shared-key-access false --tags project=cenoskop

az role assignment create --role "Storage Blob Data Contributor" \
  --assignee "$(az ad signed-in-user show --query id -o tsv)" \
  --scope "$(az storage account show --name "$STORAGE" --resource-group "$RG" --query id -o tsv)"

# Both containers are private. The new role can take a few minutes to apply.
for c in receipts backups; do
  az storage container create --account-name "$STORAGE" --name "$c" --auth-mode login
done

# Receipt photos are deleted after 30 days (privacy); the extracted data stays in the database.
az storage account management-policy create --account-name "$STORAGE" --resource-group "$RG" --policy '{
  "rules": [{
    "enabled": true,
    "name": "delete-receipts-after-30-days",
    "type": "Lifecycle",
    "definition": {
      "filters": { "blobTypes": ["blockBlob"], "prefixMatch": ["receipts/"] },
      "actions": { "baseBlob": { "delete": { "daysAfterModificationGreaterThan": 30 } } }
    }
  }]
}'

# Virtual machine. The key pair is made on the operator's computer, never in the repository:
#   ssh-keygen -t rsa -b 4096 -f ~/.ssh/vm-cenoskop -C vm-cenoskop
# No SSH rule is created (--nsg-rule NONE); commands are run with `az vm run-command`.
az vm create --resource-group "$RG" --name vm-cenoskop --location "$LOCATION" \
  --image Ubuntu2404 --size Standard_B2ats_v2 \
  --admin-username azureuser --authentication-type ssh --ssh-key-values ~/.ssh/vm-cenoskop.pub \
  --assign-identity "[system]" \
  --public-ip-sku Standard --public-ip-address pip-cenoskop \
  --nsg nsg-cenoskop --nsg-rule NONE \
  --os-disk-size-gb 64 --storage-sku Premium_LRS \
  --os-disk-delete-option Delete --nic-delete-option Delete \
  --tags project=cenoskop

# Only HTTP and HTTPS are reachable from the internet.
az network nsg rule create --resource-group "$RG" --nsg-name nsg-cenoskop \
  --name allow-web --priority 100 --direction Inbound --access Allow --protocol Tcp \
  --destination-port-ranges 80 443

# The VM's managed identity: may read secrets, and read and write blobs. Nothing more.
VM_ID="$(az vm show --resource-group "$RG" --name vm-cenoskop --query identity.principalId -o tsv)"
az role assignment create --role "Key Vault Secrets User" \
  --assignee-object-id "$VM_ID" --assignee-principal-type ServicePrincipal \
  --scope "$(az keyvault show --name "$VAULT" --query id -o tsv)"
az role assignment create --role "Storage Blob Data Contributor" \
  --assignee-object-id "$VM_ID" --assignee-principal-type ServicePrincipal \
  --scope "$(az storage account show --name "$STORAGE" --resource-group "$RG" --query id -o tsv)"
