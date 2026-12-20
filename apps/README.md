# Client Applications (`/apps`)

Boundary manifest created in `P05`. Application code is **not** scaffolded until each surface's implementation phase begins (respecting `G1` Design Gate and `PDR-011`).

| Directory (Target) | Stack | Human Role | Implementation Phase / Status |
|---|---|---|---|
| `customer-mobile/` | Flutter `3.50.1` + Dart `3.14.0` (`material_ui`, Android/iOS) | `CUSTOMER` only | **`P11` shell implemented & passing (`flutter analyze` clean, `4/4` tests pass)** |
| `super-admin/` | React `19` + TypeScript + Vite (`node@24` LTS) | `SUPER_ADMIN` only | **`P21` shell implemented & passing (`tsc --noEmit` + `vite build` clean, `0` vulns)** |
| `public-website/` | Next.js + TypeScript (`node@24` LTS) | Public marketing | Planned (`P22`) |
| `partner-portal-later/` | React/Next.js + TypeScript (separate boundary) | Machine clients / Super Admin-managed initially (`PDR-022`) | Planned (`P23`) |
