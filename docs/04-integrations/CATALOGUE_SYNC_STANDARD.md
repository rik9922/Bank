# Catalogue Synchronisation Standard

**Document ID:** `INT-CSS-001`  
**Phase:** `P10 — Product catalogue and recharge/biller management`  
**Version:** `1.0.0`  
**Status:** `APPROVED`  
**Baseline / Last updated:** `2026-12-20`  
**Owner:** Product Catalogue Lead  
**Related PDRs / Requirements:** `BIL-001`, `BIL-002`, `API-007`

1. **Three layers:** `RAW` (immutable provider payload + hash) → `NORMALISED` (validated, deduplicated, diffed) → `PUBLISHED` (approved customer-facing catalogue with effective dates & tenant/operator/circle scoping).
2. **Triggers:** manual `SUPER_ADMIN` trigger, scheduled sync (with overlap lock), or provider change event.
3. **Failure safety:** A failed or partial sync **must never erase** the last-known-good (LKG) published catalogue; emit `catalogue.sync.completed.v1` with `preservedLastKnownGood: true` and raise a stale-catalogue alert.
4. **Price/benefit diffs:** Flag price increases, removed plans, or benefit changes for operator review before auto-publishing; require customer re-confirmation if price changes between plan browse and checkout.
5. **Freshness disclosure:** Always expose `fetchedAtUtc` / `sourceVersion` so UI can disclose stale data honestly.
