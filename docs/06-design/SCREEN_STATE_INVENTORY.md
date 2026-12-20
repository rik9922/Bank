# Screen-State Variant Inventory

**Document ID:** `DSN-SSI-001`  
**Phase:** `P04 — Complete UX architecture and clickable prototypes`  
**Version:** `1.0.0`  
**Status:** `APPROVED` *(gate input for `G1` — no screen moves to build without defined data source & failure state)*  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** UX Lead  
**Related PDRs / Requirements:** `EXR-004`, `PDR-013`, `DSN-003`

Every primary flow across Customer App and Super Admin must cover all applicable states below — **zero happy-path-only screens** (`EXR-004`).

| Flow / Surface | Source of Truth | `Loading` | `Empty` | `Error` | `Offline` | `Pending` | `Unknown` | `Success` | `Disabled / Unsupported` | `Denied / Expired` | Action Outcome Rule |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **Auth / OTP / Device** | Identity Service | Spinner/inline | N/A | Wrong/expired OTP, preserve phone | Retry banner | Resending | Timeout msg | Session issued | Method disabled | Throttled / locked | Revoking device kills token |
| **Home / Balances** | Partner Bank CBS (or sim) | Skeleton | New user guide | Bank error + retry | Cached + stale badge | Refreshing | N/A | Balance + timestamp | Account unsupported | Session expired | Never fabricate balance |
| **Payment / UPI / Transfer** | PSP / Bank Rail (or sim) | Progress (locked CTA) | No payees | Pre-submit validation | Block submit safely | Submitted / processing | **Explicit amber/violet: do not re-pay** | Authoritative receipt + UTR | Rail disabled | Step-up denied / limit hit | Timeout post-submit != `FAILED` |
| **Recharge & Bills** | Catalogue + Provider/BBPOU | Skeleton | No plans / no bill | Biller error, keep input | Offline block | Submitted | Checking provider status | Receipt + provider ref | Unsupported biller hidden | Stale plan → re-confirm price | HTTP `200` ack != fulfilment |
| **Accounts & Statements** | Partner Bank CBS (or sim) | Skeleton | Zero txns | Fetch fail + retry | Cached stmt notice | Generating PDF | Bank timeout | Masked preview/download | Cheque/closure unavailable | Authz / BOLA blocked | Closure tracks bank state |
| **Card Controls** | Card Issuer (or sim) | Toggle pending | No cards | Issuer reject | Block toggle | Awaiting issuer | Do not assume frozen | Issuer-confirmed state | Feature unsupported | Step-up denied | Zero PAN/CVV/PIN persisted |
| **Lending / KFS / EMI** | Regulated Lender (or sim) | Skeleton | No offers | Doc/upload fail | Draft saved locally | Underwriter review | Lender timeout | KFS signed / loan active | Not eligible | Consent missing | Platform never underwrites |
| **Deposits & Goals** | Bank (FD/RD) / Internal (Goals) | Skeleton | Zero goals | Calc/book error | Cached view | Booking submitted | Bank timeout | Partner receipt / goal saved | FD/RD partner off | Limit hit | Goals labelled non-bank |
| **Activity / Disputes** | Activity Read Model / Disputes | Skeleton | Zero activity | Load fail | Cached history | Case in review | Status syncing | Refund/resolution linked | Cannot dispute type | Unauthorized | Original txn immutable |
| **Admin Provider & API Config** | Partner Registry / API Cat | Table skeleton | Zero providers | Schema/SSRF error | Banner | Dual approval pending | Probe timeout | Active (per 4-axis) | Prod console restricted | Missing scope | Self-approval rejected |
| **Admin Plan Catalogue Sync** | Catalogue Service | Sync progress | No sync runs | Failed sync (keeps LKG!) | N/A | Diff awaiting review | Partial sync | Published w/ version | Stale warning | Missing scope | Failed sync never wipes LKG |
| **Admin Recon & Subledger** | Recon / Subledger | Table skeleton | Zero breaks | Bad checksum | N/A | Maker awaiting checker | Late file pending | Matched / closed | Period locked | Missing scope | Adjustments append evidence |
| **Admin AI Doc Review** | Document AI Worker | Extracting | No docs | Low quality / model down | N/A | Queue review | Low confidence flag | Human-confirmed field | AI disabled fallback | Access audited | AI never auto-approves |
