# Deposits, Savings Goals & Rewards Core (`P17`)

Pure **Java 25 LTS** domain core enforcing:
- **Zero platform custody (`PDR-002`)**: every `SavingsGoal` and `DepositReference` requires `platformHoldsFunds = false` and carries partner provenance (`providerId` / `issuerProviderId` + `sourceTimestampUtc`).
- **Integer minor units (`PDR-013`)**: `targetMinor`, `contributedMinor`, `principalMinor`, and `indicativeSimpleInterestMinor()` use exact `long` math — zero floats.
- **Idempotent rewards ledger**: prevents duplicate point awards/redemptions on event retry and blocks negative point balances.

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home \
  mvn -f services/deposits-savings/pom.xml test
```
