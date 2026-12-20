# Client Applications (`/apps`)

Boundary manifest created in `P05`. All four client surfaces are now scaffolded and passing static checks/tests in `SIMULATED` mode (API wiring to live local services via APISIX is next).

| Directory (Target) | Stack | Human Role | Implementation Phase / Status |
|---|---|---|---|
| `customer-mobile/` | Flutter `3.50.1` + Dart `3.14.0` (`material_ui`, Android/iOS) | `CUSTOMER` only | **`P11` shell + `HomeScreen` live balance + `PayScreen` idempotent submit (`flutter analyze` clean, `9/9` tests pass)** |
| `super-admin/` | React `19` + TypeScript + Vite (`node@24` LTS) | `SUPER_ADMIN` only | **`P21` shell implemented & passing (`tsc --noEmit` + `vite build` clean, `0` vulns)** |
| `public-website/` | Next.js `16.5.3` (Turbopack) + TypeScript (`node@24` LTS) | Public marketing | **`P22` home + enquiry built & typechecked (`0` vulns, `0` warnings, `4/4` static pages)** |
| `partner-portal-later/` | React `19` + TypeScript + Vite (`node@24` LTS, separate boundary) | Machine clients only (`PDR-022`, no extra human role) | **`P23` sandbox portal + WebCrypto HMAC tester built (`tsc --noEmit` + `vite build`, `0` vulns)** |
