# Master Test & Quality Strategy

**Document ID:** `DEL-TST-001`  
**Phase:** `P05`–`P24`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** QA Lead  
**Related PDRs / Requirements:** `EXR-002`, `G3`–`G6`, [RELEASE_GATES.md](../00-governance/RELEASE_GATES.md)

## 1. Thirteen Required Test Layers (Blueprint §13.1)
1. **Unit tests** — Domain rules, decimal math, payment/provider state transitions (JUnit / Dart / Vitest / pytest)
2. **Repository / DB tests** — Constraints, migrations, tenant scoping, outbox/inbox atomicity (Testcontainers + PostgreSQL)
3. **API / Event contract tests** — OpenAPI & AsyncAPI schema compliance (REST Assured / Pact / schema validators)
4. **Provider adapter tests** — Recorded sanitised fixtures & fault-injecting simulators
5. **Sandbox tests** — Official partner-issued sandbox creds when available (`P25`)
6. **End-to-end customer journeys** — Onboarding, accounts, payments, recharge/bills, cards, loans, disputes (Flutter / Playwright)
7. **Admin workflow & dual-control tests** — `SUPER_ADMIN` scopes, `approver_id != initiator_id`, masked reveal audit
8. **Multi-tenant isolation tests** — Tenant A↔B access blocked across API, DB, cache, events, files
9. **Security tests** — OWASP API Top 10, BOLA/BFLA, SSRF, secret scan, webhook forgery/replay, SAST/DAST (OWASP ZAP)
10. **Resilience tests** — Timeout before/after submit, duplicate/out-of-order callbacks, broker outage, DB failover, retry storm
11. **Reconciliation & financial invariant tests** — Unmatched/duplicate/late/contradictory breaks + all **12 zero-tolerance invariants** (`RELEASE_GATES.md` §4)
12. **Accessibility, localisation & compatibility** — WCAG 2.2 AA, VoiceOver/TalkBack, Devanagari rendering, Android/iOS/desktop viewports
13. **Load & soak tests** — Synthetic-data baselines measured on real hardware before setting partner SLOs

## 2. Tooling Baseline
`JUnit`, `Testcontainers`, `REST Assured`, `Flutter test / integration_test`, `Playwright`, `Pact` (or equivalent), `OWASP ZAP`, dependency/SCA & secret scanners.
