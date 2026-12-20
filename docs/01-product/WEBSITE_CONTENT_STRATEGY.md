# Public Website Content Strategy

**Document ID:** `PRD-WEB-001`  
**Phase:** `P01 — Market, user, provider and regulatory discovery`  
**Version:** `1.0.0`  
**Status:** `APPROVED` (implementation in `P22` after `P02`–`P03` & demo screenshots)  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product & Marketing Lead  
**Related PDRs / Requirements:** `PDR-001`, `PDR-011`, `PDR-012`, `PDR-015`, `WEB-001`, `WEB-002`

---

## 1. Strategic Job & Audience

Explain clearly in **under 60 seconds** what the platform is, whom it serves (banks, SFBs, NBFCs, fintechs, payment/biller/card partners, tech integrators), and how it can be adopted modularly — converting qualified buyers into demo/partner conversations.

## 2. Truthful-Claims Policy (Zero-Fabrication Guardrails)

- **Never** invent client logos, bank partnerships, adoption numbers, TPS claims, testimonials, or unearned security/compliance badges (e.g., SOC 2, ISO 27001, PCI certified) before actually obtained.
- **Never** state or imply the company is a bank or offers free production banking.
- **Never** use vague AI buzzwords (*"AI-powered everything"*) or generic startup gradients/floating 3D blobs.
- **Always** label synthetic demos, concept screenshots, and `LATER-CAPABILITY` / roadmap features transparently.
- Use genuine screenshots captured from working demo apps (`P14`/`P21`) in `P22`.

## 3. Page-by-Page Sitemap (23 Page Types)

| # | Page | Core Message / Job | Primary CTA |
|---|---|---|---|
| 1 | Home | Clear positioning, 3 product surfaces, modular story, security principles | Request Demo |
| 2 | Platform Overview | Customer app + Provider integration + Super Admin + API layer | Explore Architecture |
| 3 | Customer Financial App | Feature families, sample journeys, white-label flexibility | View Demo Flows |
| 4 | Banking & NBFC Solutions | Institutional outcomes, deployment options, governance boundaries | Talk to Team |
| 5 | Provider Integration Platform | 12-stage onboarding, API catalogue, mapping, sandbox, webhooks, SLA | Inspect Platform |
| 6 | Payment & Transaction Ops | Orchestration, `UNKNOWN` safety, exceptions, recon (no false rail claims) | Request Demo |
| 7 | Recharge & Biller Solutions | 3-tier catalogue, dynamic biller schemas, plan sync, status lifecycle | Request Demo |
| 8 | Lending & Repayment | RE–LSP boundary, KFS/APR, distinct EMI models, mandate servicing | Request Demo |
| 9 | Super Admin Operations | Provider workspace, Customer 360, payment ops, recon & analytics | Request Demo |
| 10 | White-Label & Licensing | Modular packaging, branding, deployment model, implementation path | Partner Enquiry |
| 11 | API & Integration Overview | OpenAPI/AsyncAPI, protocols, versioning, partner resources | View Specs |
| 12 | Security & Privacy | Truthful controls, encryption, masking, DPDP readiness (no fake badges) | Read Approach |
| 13 | Architecture | High-level system context, event-driven model, data ownership | Read Docs |
| 14 | Resources | Docs index, glossary, product notes, public specs when published | Browse |
| 15 | About | Mission, engineering approach, verified company details only | Contact |
| 16 | Contact / Partner Enquiry | Accessible, rate-limited enquiry form | Submit |
| 17 | Request a Demo | Qualified demo booking form w/ validation & error recovery | Submit |
| 18–21 | Legal & Accessibility | Privacy Policy, Terms of Use, Cookie Policy (if used), Accessibility Statement | — |
| 22 | Status Page Link | Link **only** once a real status service exists | — |
| 23 | System Error Pages | `404`, `500`, maintenance & form-error states | Return Home |

## 4. Global Shell & Accessibility Requirements
- Responsive header (brand, platform nav, resources, contact, demo CTA) + accessible mobile menu.
- Footer covering product areas, company, resources, legal, contact, and social links (only real links).
- Cookie/privacy controls matched strictly to actual tracking implemented (`DPDP` aligned; no dark patterns).
- Target WCAG 2.2 AA, fast Core Web Vitals, clean SEO metadata, and Next.js + TypeScript implementation in `P22`.
