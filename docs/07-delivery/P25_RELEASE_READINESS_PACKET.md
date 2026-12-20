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
| `G2` | Architecture & Security baseline | `29` schemas, `22` DB-invariant tables, `14/14` negative SQL tests, Keycloak PKCE `S256` / 2-role realm verified (`verify-oidc-realm.sh`) | **PENDING:** External threat-model & IAM review; Spring Boot `4.2.x` migration spike (`PDR-010`) |
| `G3` | Core domain & financial invariants | `40/40` Java 25 unit tests (`11` modules), `3/3` Python `document-ai`, `4/4` Flutter, `3/3` web builds (`0` vulns) | **PENDING:** Full frontend-to-backend API wiring across all domains |
| `G4` | Provider sandbox & contract tests | `7` fault-injecting local HTTP simulators (`6/6`), live `HTTP→PG:5433→RMQ4.2→Simulators` vertical slice (`7/7` checks) | **PENDING:** Signed partner sandbox credentials & official provider API specs |
| `G5` | Operational & DR readiness | `RB-001`–`RB-007`, live `RB-006` restore drill (`639ms` local RTO), all `11` Docker Compose services + `8/8` health probes `200` | **PENDING:** Production HA topology, encrypted off-site backups, measured prod RTO/RPO, k6/chaos load tests |
| `G6` | Security, Privacy & A11y QA | Secret scan `CLEAN`, `0` npm vulns, `0` PAN/CVV/PIN columns, T5 log redaction, masked refs enforced in DB + Java | **PENDING:** Independent pen-test, OWASP ZAP/DAST, TalkBack/VoiceOver audits, `ANDROID_HOME`/`flutter doctor` (`DEP-003`) |
| `G7` | Legal, Regulatory & Compliance | India regulatory matrix (`REG-001`–`REG-015`), DPDP consent baseline, assistive-only AI guard, non-custody DB checks | **PENDING (HARD BLOCKER):** Qualified Indian legal counsel sign-off, RBI/NPCI/UIDAI/BBPS/DPDP partner compliance & CERT-In procedures |
| `G8` | Pilot / Production Launch | N/A — local `SIMULATED` baseline only | **PENDING (HARD BLOCKER):** Executed partner contracts, `PRODUCTION` auth axis approval, dual-control launch sign-off, funded prod infra |

---

## 2. Reproducible Local Verification Commands

```bash
# Full local SIMULATED verification (all tests, builds, DB/MQ invariants, DR drill, vertical slice, OIDC, health probes)
./scripts/verify-all.sh --live
```

*(Never treat `SIMULATED` test passes as legal advice, bank partnership approval, PCI/SOC2 certification, or production readiness.)*
