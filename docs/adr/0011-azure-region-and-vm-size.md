# ADR-0011: Azure region Denmark East and an x64 virtual machine

- Status: accepted
- Date: 2026-12-12
- Plan reference: `docs/plan.md`, step 9 (Infrastructure)

## Context

The plan chose an ARM machine (`B2pts v2`) in the region of the resource group `rg-cenoskop` (West Europe). Read-only checks on the Azure for Students subscription showed:

- a policy allows resources only in Germany West Central, Denmark East, Austria East, Poland Central and France Central (not West Europe);
- the ARM size is reported as not available for this subscription;
- small sizes without restrictions were found only in Denmark East (`B1s`, `B2ats v2`, `B2als v2`), all x64. This did not change after registering the resource providers.

## Decision

- All resources, including the (still empty) resource group, are in **Denmark East**.
- The machine is **`Standard_B2ats_v2`** (2 vCPU, 1 GiB, x64), the free-tier size closest to the planned one.
- Images are built for **`amd64`**.

## Consequences

- Images are built and run on the same CPU type as the owner's computer and the CI runners, so no emulation is needed.
- The memory limit of about 1 GB stays as planned: limited Java heap, small Postgres cache, swap file.
- Free hours apply for 12 months; the public IP and Key Vault are paid from the credits, as in the plan. Costs are watched in Cost Management.

## Alternatives considered

- **`B2als v2` (4 GiB):** more comfortable, but paid from the credits.
- **`B1s` (1 vCPU, 1 GiB):** free, but weaker.
- **Waiting for ARM capacity or asking for a quota change:** unknown time and result, and it would block M0.
