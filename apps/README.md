# Client Applications (`/apps`)

Boundary manifest created in `P05`. Application code is **not** scaffolded until each surface's implementation phase begins (respecting `G1` Design Gate and `PDR-011`).

| Directory (Target) | Stack | Human Role | Implementation Phase |
|---|---|---|---|
| `customer-mobile/` | Flutter `3.50+` + Dart `3.14+` (Android/iOS) | `CUSTOMER` only | `P11`–`P17` |
| `super-admin/` | React + TypeScript + Vite (`node@24` LTS) | `SUPER_ADMIN` only | `P07`–`P10`, `P21` |
| `public-website/` | Next.js + TypeScript (`node@24` LTS) | Public marketing | `P22` |
| `partner-portal-later/` | React/Next.js + TypeScript (separate boundary) | Machine clients / Super Admin-managed initially (`PDR-022`) | `P23` |
