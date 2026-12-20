# Accounts & Beneficiaries Core (`P12`)

Pure **Java 25 LTS** domain core implementing `ACC-001`–`ACC-004`:
- Partner-sourced `AccountSnapshot` with mandatory `sourceTimestampUtc`, stale warning (`> 5 min`), masked numbers (`XXXX ****`), and `platformAuthoritativeBalance = false`.
- Owner + tenant scoped statement access checks (`ACC-002`).
- Bank-authorised closure requests require step-up auth and block AI initiation (`ACC-003`).
- `Beneficiary` 24-hour cooling period enforcement + soft-delete history retention (`ACC-004`).

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home \
  mvn -f services/accounts/pom.xml test
```
