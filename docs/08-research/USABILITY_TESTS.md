# Usability Test Plan & Findings Log

**Document ID:** `RES-UST-001`  
**Phase:** `P04 — Complete UX architecture and clickable prototypes`  
**Version:** `1.0.0`  
**Status:** `DRAFT` *(test plan ready — **0 moderated sessions executed yet**)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** UX Research Lead  
**Related PDRs / Requirements:** `DSN-003`, `ASM-007`, `UXR-01`–`05`

> **Evidence integrity note:** Zero participant sessions have been run as of `2026-12-20`. Do **not** record invented success rates, quotes, or "validated" claims until real sessions execute against Figma prototypes or the `SIMULATED` demo apps.

---

## 1. Planned Test Scenarios

| ID | Surface | Task Script | Primary Metric / Question | Status |
|---|---|---|---|---|
| `UT-01` | Customer App | First-time onboarding, consent review, synthetic KYC doc capture & correction | Completion rate, consent comprehension, camera-denial fallback clarity | `PENDING` |
| `UT-02` | Customer App | Find Pay, transfer ₹500 to saved beneficiary, encounter **`UNKNOWN` timeout** | Does user avoid double-paying? Can they locate status & UTR? | `PENDING` |
| `UT-03` | Customer App | Prepaid recharge: confirm operator/circle, filter plans, spot **stale/price-diff disclosure** | Task time, filter discoverability, freshness comprehension | `PENDING` |
| `UT-04` | Customer App | Explain difference between `Loan EMI`, `Card EMI`, `Savings Goal`, and `SIMULATED` balance | Comprehension accuracy (`>= 80%` target after sessions) | `PENDING` |
| `UT-05` | Customer App | Freeze a card during issuer timeout & raise dispute from Activity | Does user know card is **not yet confirmed frozen**? | `PENDING` |
| `UT-06` | Super Admin | Onboard Airtel-style simulator, map 2 schemas, inspect failed catalogue sync | Error count, 4-axis state clarity, confidence LKG wasn't wiped | `PENDING` |
| `UT-07` | Super Admin | Trace `UNKNOWN` payment → attempt → callback → recon exception (masked reveal + dual approval) | Time to diagnose, keyboard operability, clarity of immutable audit | `PENDING` |

## 2. Session Capture Template (Use per Participant)
`session_id | date | participant_segment | device_viewport | task_id | outcome (pass/fail/assist) | time_sec | confusion_notes | severity (P0-P3) | design_fix_ref`

## 3. Findings Log
*(Empty — awaiting live prototype / demo sessions.)*
