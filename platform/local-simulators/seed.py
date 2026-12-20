#!/usr/bin/env python3
"""Deterministic synthetic seed generator for SIMULATED operating mode only (P05).

Zero real PII, zero real bank accounts, zero real cards, zero real provider credentials.
Every generated entity carries mode="SIMULATED" and synthetic=True.
"""
from __future__ import annotations

import json
import pathlib
import random
from datetime import datetime, timezone

SEED = 42
GENERATED_AT = "2026-12-20T00:00:00Z"


def build_fixtures() -> dict:
    rng = random.Random(SEED)
    tenant_id = "tenant_sim_demo_in"

    return {
        "meta": {
            "mode": "SIMULATED",
            "synthetic": True,
            "seed": SEED,
            "generated_at_utc": GENERATED_AT,
            "notice": "SIMULATED DEMO DATA ONLY — NOT REAL BANK BALANCES, CARDS, OR REGULATED APPROVALS",
        },
        "tenants": [
            {
                "tenant_id": tenant_id,
                "display_name": "Demo Institution India (Simulated)",
                "region": "IN",
                "currency": "INR",
                "timezone": "Asia/Kolkata",
                "operating_mode": "SIMULATED",
            }
        ],
        "identities": [
            {
                "id": "usr_sim_cust_001",
                "tenant_id": tenant_id,
                "role": "CUSTOMER",
                "display_name": "Aarav Sample",
                "phone_masked": "+91 90000 00001",
                "kyc_status": "PENDING_SIMULATED",
                "synthetic": True,
            },
            {
                "id": "usr_sim_admin_001",
                "tenant_id": tenant_id,
                "role": "SUPER_ADMIN",
                "display_name": "Ops Operator (Simulated)",
                "scopes": ["providers:read", "providers:write", "payments:read", "recon:maker"],
                "synthetic": True,
            },
            {
                "id": "usr_sim_admin_002",
                "tenant_id": tenant_id,
                "role": "SUPER_ADMIN",
                "display_name": "Ops Approver (Simulated)",
                "scopes": ["providers:approve", "recon:checker", "capabilities:approve"],
                "synthetic": True,
            },
        ],
        "providers": [
            {
                "provider_id": "sim-bank-alpha",
                "category": "BANK",
                "business_status": "APPROVED",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
                "schema_variant": "alpha_snake_v1",
            },
            {
                "provider_id": "sim-bank-beta",
                "category": "BANK",
                "business_status": "APPROVED",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
                "schema_variant": "beta_camel_v2",
            },
            {
                "provider_id": "sim-upi-psp",
                "category": "UPI_ECOSYSTEM",
                "business_status": "DUE_DILIGENCE",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
            },
            {
                "provider_id": "sim-telecom-airtel-style",
                "category": "TELECOM",
                "business_status": "APPROVED",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
            },
            {
                "provider_id": "sim-biller-bbps-style",
                "category": "BBPS_ECOSYSTEM",
                "business_status": "DUE_DILIGENCE",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
            },
            {
                "provider_id": "sim-card-issuer",
                "category": "CARD_ECOSYSTEM",
                "business_status": "PROSPECT",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
            },
            {
                "provider_id": "sim-nbfc-lender",
                "category": "LENDING",
                "business_status": "CONTRACT_REVIEW",
                "technical_status": "SANDBOX",
                "production_auth": "NOT_REQUESTED",
                "environment": "SIMULATED",
            },
        ],
        "accounts": [
            {
                "account_ref": "acct_sim_001",
                "tenant_id": tenant_id,
                "owner_id": "usr_sim_cust_001",
                "provider_id": "sim-bank-alpha",
                "masked_number": "XXXX 4821",
                "currency": "INR",
                "available_balance_minor": f"{rng.randint(1500000, 9500000)}",
                "source_timestamp_utc": GENERATED_AT,
                "mode": "SIMULATED",
            }
        ],
        "recharge_plans_sample": [
            {
                "provider_id": "sim-telecom-airtel-style",
                "provider_plan_id": "SIM_PRE_299",
                "operator": "SIM_OP_A",
                "circle": "DL",
                "price_inr": "299.00",
                "validity_days": 28,
                "data": "1.5 GB/day",
                "source_version": "sim-v1",
                "fetched_at_utc": GENERATED_AT,
                "published": True,
                "synthetic": True,
            },
            {
                "provider_id": "sim-telecom-airtel-style",
                "provider_plan_id": "SIM_PRE_719",
                "operator": "SIM_OP_A",
                "circle": "MH",
                "price_inr": "719.00",
                "validity_days": 84,
                "data": "1.5 GB/day",
                "source_version": "sim-v1",
                "fetched_at_utc": GENERATED_AT,
                "published": True,
                "synthetic": True,
            },
        ],
    }


def main() -> None:
    out_dir = pathlib.Path(__file__).resolve().parent / "generated"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_file = out_dir / "synthetic-seed.json"
    data = build_fixtures()
    out_file.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote deterministic SIMULATED fixture: {out_file.relative_to(pathlib.Path(__file__).resolve().parents[2])}")


if __name__ == "__main__":
    main()
