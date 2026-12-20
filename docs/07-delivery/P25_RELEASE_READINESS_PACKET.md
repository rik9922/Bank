# P25 Release-Readiness & External Go/No-Go Packet

**Document ID:** `DEL-P25-001`  
**Phase:** `P25 — External Pilot, Partner Certification & Production Gate`  
**Version:** `1.0.0`  
**Local `SIMULATED` Demo Verdict:** **`GO` (`P00`–`P24` + live vertical slice verified)**  
**`PRODUCTION` / Live-Funds Verdict:** **`NO-GO` — Blocked on external approvals, funded infra & security audits below**  
**Last updated:** `2026-12-20`  
**Related Docs:** [RELEASE_GATES.md](../00-governance/RELEASE_GATES.md), [PARTNER_APPROVAL_CHECKLISTS.md](../02-regulatory/PARTNER_APPROVAL_CHECKLISTS.md), [P24_VERIFICATION_REPORT.md](P24_VERIFICATION_REPORT.md)

---

## 1. Release Gate Matrix (`G1`–`G8`)

| Gate | Scope | Local `SIMULATED` Evidence | External / `PRODUCTION` Status |
|---|---|---|---|
| `G1` | Design & UX lock | Territory B (`PDR-028`), `tokens.json`, `17` WCAG AA contrast pairs, `239` screen states | **PENDING:** Live Figma files, trademark/domain (`OQ-001`), font licence (`OQ-006`), moderated usability runs (`P04`) |
| `G2` | Architecture & Security baseline | `29` schemas, `22` DB-invariant tables, `14/14` negative SQL tests, Keycloak PKCE `S256` / 2-role realm (`verify-oidc-realm.sh`), `RS256` `JwtVerifier`/`JwksKeyLoader`/`ApiAuthPolicy` | **PENDING:** External threat-model & IAM review; Spring Boot `4.2.x` migration spike (`PDR-010`) |
| `G3` | Core domain & financial invariants | `47/47` Java 25 (`11` modules), `6/6` Python `document-ai` HTTP worker, `9/9` Flutter (`HomeScreen` + `PayScreen`), `3/3` web builds (`0` vulns) | **PENDING:** Remaining frontend-to-backend domain flows |
| `G4` | Provider sandbox & contract tests | `7` fault-injecting local HTTP simulators (`6/6`), live `APISIX:9080→HTTP:8088→PG:5433→RMQ4.2→Simulators` vertical slice (`8/8` checks) | **PENDING:** Signed partner sandbox credentials & official provider API specs |
| `G5` | Operational & DR readiness | `RB-001`–`RB-007`, live `RB-006` restore drill (`452ms` local RTO), `run-local-apps.sh --smoke`, all `11` Docker Compose services + `8/8` health probes `200` | **PENDING:** Production HA topology, encrypted off-site backups, measured prod RTO/RPO, k6/chaos load tests |
| `G6` | Security, Privacy & A11y QA | Secret scan `CLEAN`, `0` npm vulns, `0` PAN/CVV/PIN columns, T5 log redaction, masked refs enforced, real **Android 14 (`arm64`)** debug APK installed + APISIX `adb reverse` verified (`DEP-003`) | **PENDING:** Independent pen-test, OWASP ZAP/DAST, TalkBack/VoiceOver audits, iOS Simulator/device build |
| `G7` | Legal, Regulatory & Compliance | India regulatory matrix (`REG-001`–`REG-015`), DPDP consent baseline, assistive-only AI guard, non-custody DB checks | **PENDING (HARD BLOCKER):** Qualified Indian legal counsel sign-off, RBI/NPCI/UIDAI/BBPS/DPDP partner compliance & CERT-In procedures |
| `G8` | Pilot / Production Launch | N/A — local `SIMULATED` baseline only | **PENDING (HARD BLOCKER):** Executed partner contracts, `PRODUCTION` auth axis approval, dual-control launch sign-off, funded prod infra |

---

## 2. Reproducible Local Verification Commands

```bash
# Full local SIMULATED verification (all tests, builds, DB/MQ invariants, DR drill, vertical slice, OIDC, health probes)
./scripts/verify-all.sh --live
```

*(Never treat `SIMULATED` test passes as legal advice, bank partnership approval, PCI/SOC2 certification, or production readiness.)*
