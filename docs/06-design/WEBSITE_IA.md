# Public Website & Future Partner Portal — Information Architecture

**Document ID:** `DSN-WIA-001`  
**Phase:** `P04 — Complete UX architecture and clickable prototypes`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** UX & Web Lead  
**Related PDRs / Requirements:** `PDR-004`, `PDR-011`, `PDR-022`, `WEB-001`, `WEB-002`, `API-006`

---

## 1. Public Marketing Website (`Next.js + TypeScript` — `P22`)

- **Header:** Brand mark, Platform dropdown (Overview, Customer App, Provider Integration, Super Admin, White-Label), Solutions (Banks/NBFCs, Payments, Bills/Recharge, Lending), Resources (Architecture, Security, Docs), Contact, primary **Request Demo** CTA.
- **Mobile nav:** Accessible drawer w/ focus trap & `Esc` close.
- **Footer:** Product, Solutions, Resources, Company, Legal (Privacy, Terms, Cookies if applicable, Accessibility), real contact only.
- **Pages:** All 23 page types defined in [WEBSITE_CONTENT_STRATEGY.md](../01-product/WEBSITE_CONTENT_STRATEGY.md).
- **Content integrity:** Zero fake logos, metrics, certifications, or invented screenshots.

## 2. Future Partner / Developer Portal (`P23` — Separate App Boundary)

> **Role rule (`PDR-022`):** Separate surface & machine-client identity model. **Never** silently adds a third human role to the Customer App. Initially Super Admin-managed.

20 planned screens:
1. Partner invite/registration  
2. Organisation verification & agreement status  
3. API product catalogue  
4. Product detail & access request  
5. API reference w/ examples  
6. OpenAPI / AsyncAPI download  
7. Sandbox environment status  
8. Credential issue / rotate / revoke  
9. Webhook endpoint setup  
10. Webhook signature tester  
11. Sample payload library  
12. SDK & code samples  
13. Contract test runner  
14. Test evidence & cert checklist  
15. API usage & quotas  
16. Error & latency dashboard  
17. Version & deprecation notices  
18. Incident / status notices  
19. Support ticket & escalation  
20. Audit & access history
