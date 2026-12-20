# Bills & Recharge Core (`P14`)

Pure **Java 25 LTS** domain core satisfying `BIL-002` and `BIL-003`:
- **Schema-driven billers** (`BillerSchema`): dynamic regex validation, masked consumer refs (`XXXX ****`), rejects disabled/unsupported billers.
- **LKG recharge safety**: blocks unpublished plans and price-change mismatches; preserves `catalogueVersion` & `staleCatalogueUsed`.
- **Honest fulfilment semantics**: HTTP 200 ACK maps to `PENDING` (never premature `SUCCESS`); timeout maps to `UNKNOWN`; idempotent by `(tenantId, customerId, idempotencyKey)`.

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home \
  mvn -f services/bills-recharge/pom.xml test
```
