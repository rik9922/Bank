# Master Phase Roadmap (`P00`–`P25`)

**Document ID:** `DEL-MPR-001`  
**Phase:** `P00`–`P25` (Living status index)  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Delivery Lead  
**Related PDRs / Requirements:** [PHASE_DEPENDENCY_GRAPH.md](../00-governance/PHASE_DEPENDENCY_GRAPH.md)

| Phase(s) | Blueprint Stage | Spec / Design Status | Runtime / Live Code Status | Key Blocker / Note |
|---|---|---|---|---|
| `P00` | A | `COMPLETE` | N/A | Verified & pushed |
| `P01` | A | `COMPLETE` | N/A | Field interviews/legal review pending |
| `P02` | A | `COMPLETE` (Territory B locked `PDR-028`) | N/A | Final name/trademark check (`OQ-001`) |
| `P03` | A | `COMPLETE` (`tokens.json` + 17 WCAG AA checks) | Code tokens pending `P11`/`P21` | Live Figma files pending |
| `P04` | A | `COMPLETE` (IA + 239 screens + states) | N/A | Clickable Figma & usability runs pending |
| `P05` | A | `COMPLETE` (Compose/SQL/CI/seed/docs) | **Java 25.0.5.1 installed**; Docker Desktop pending | `brew reinstall --cask docker-desktop` |
| `P06` | B | `COMPLETE` (security docs, OpenAPI, realm) | **`identity-access` Java 25 domain/policy/audit core implemented & tested; HTTP/DB/Keycloak pending Docker** | Starts full container wiring after Docker Desktop repair |
| `P07`–`P10` | B | `COMPLETE` (standards, FSM, events, AsyncAPI) | **`partner-catalogue` Java 25 core (`4-axis`, canonical mapper, LKG sync, `3/3` tests) passing; DB/HTTP/webhook pending Docker** | Compose runtime pending Docker Desktop repair |
| `P11`–`P14` | C | Specs in `P01`/`P04`/`P08` | **`P11` Flutter shell (`4/4` tests) & `P13` Java 25 payments core (`6/6` tests) passing; DB/rail adapters pending Docker** | Android/iOS emulators pending `flutter doctor` (`DEP-003`) |
| `P15`–`P21` | D | Specs in `P01`/`P04` | **`P19` Java 25 recon/subledger (`3/3` tests) & `P21` `apps/super-admin/` (`tsc`+`vite build` clean); `P15`–`P18`/`P20` pending** | Backend API wiring pending Docker repair |
| `P22`–`P24` | E | Web/portal IA complete | `PENDING` demo apps | Genuine screenshots, portal, full QA |
| `P25` | F | Approval checklists ready | `PENDING` partner & `G7`/`G8` | Paid/sponsored POC & funded prod infra |
