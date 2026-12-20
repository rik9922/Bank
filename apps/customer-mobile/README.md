# Customer Mobile App (`apps/customer-mobile`)

Flutter `3.50.1` + Dart `3.14.0` (`package:material_ui/material_ui.dart`) customer application shell for the Multi-Institution Financial Services Platform (`P11`, `CUSTOMER` role only — `PDR-004`).

- **Operating mode:** `SIMULATED` (synthetic demo data only — zero real balances, cards, or PII)
- **Design tokens:** Territory B — Contemporary Institutional (`docs/06-design/tokens/tokens.json`, `PDR-028`)
- **Screens:** Five-tab shell (`Home`, `Pay` w/ `UNKNOWN` timeout sheet, `Services` w/ distinct `Loan EMI`/`Card EMI`/`Merchant EMI`/`Savings Goal`, `Activity` filterable timeline, `Profile` w/ DPDP consent toggle & device revocation)

## Verify Locally
```bash
flutter pub get
flutter analyze
flutter test
```
