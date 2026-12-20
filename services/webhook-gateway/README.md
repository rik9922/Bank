# Webhook Gateway & Event Verification Core (`P09`)

Pure **Java 25 LTS** implementation of [WEBHOOK_STANDARD.md](../../docs/04-integrations/WEBHOOK_STANDARD.md):
- Strict 256 KiB payload size cap
- Constant-time HMAC-SHA256 verification (`MessageDigest.isEqual`)
- Timestamp tolerance (`±5 min`) & inbox deduplication `(providerId, eventId)`
- Monotonic out-of-order `stateVersion` guard
- Bounded retry → DLQ & audited `SUPER_ADMIN` manual replay

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home \
  mvn -f services/webhook-gateway/pom.xml test
```
