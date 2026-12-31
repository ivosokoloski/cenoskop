# ADR-0017: Normalizing product names in the catalog

- Status: accepted
- Date: 2026-12-31
- Plan reference: `docs/plan.md`, steps 3 and 5

## Context

Price lists have no product code, so a product is found by its name within a chain (`store_product.normalized_name`). A small difference, such as an extra space, must not create a second product. The plan left the exact rules open.

## Decision

For M1 the normalized name follows three rules:

- spaces at both ends are removed;
- repeated spaces become one;
- all letters are upper case.

The original name is stored too, in `store_product.name`. The function is in `shared`, because receipts will need it as well.

## Consequences

- The rules never join products that differ in a word, a number or a unit.
- Two published names can become equal only after normalization, so ambiguous names (ADR-0016) must be compared by the normalized name before prices are saved.
- Asterisks, codes, units and Cyrillic/Latin letters are handled in M3, when there are real receipts to test with. The normalized names must then be calculated again from the original ones.

## Alternatives considered

- **All rules from step 5 now:** without real receipts we would be guessing, and rules that are too strong can join two different products.
- **No normalization:** every change of a space would start a new product and break its price history.
