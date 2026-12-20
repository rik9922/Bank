# Local Partner Simulators (`SIMULATED` Mode Only)

Deterministic synthetic fixtures and fault-injecting HTTP simulators for local development and adapter contract testing (`P05`, `P07`–`P10`, `P13`–`P16`).

- **Zero real PII, PAN, CVV, PIN, funds, or live partner credentials.**
- Every HTTP response emits `X-Platform-Mode: SIMULATED` and `"mode": "SIMULATED"`.

## Files
- `seed.py` — Deterministic (`SEED = 42`) JSON fixture generator writing to `generated/synthetic-seed.json` (gitignored).
- `simulator_server.py` — Stdlib Python `3.12+` HTTP server simulating all 7 providers (`sim-bank-alpha`, `sim-bank-beta`, `sim-upi-psp`, `sim-telecom-airtel-style`, `sim-biller-bbps-style`, `sim-card-issuer`, `sim-nbfc-lender`) with fault injection (`timeout_before_submit`, `timeout_after_submit`, `http_429`, `http_503`, `duplicate_callback`, `out_of_order`, `stale_catalogue`, `price_change`).
- `test_simulator_server.py` — End-to-end integration tests over localhost HTTP (ephemeral port).

## Usage
```bash
# Generate deterministic seed fixture
python3 platform/local-simulators/seed.py

# Start fault-injecting simulator server
python3 platform/local-simulators/simulator_server.py --port 8099

# Run integration tests
python3 -m unittest discover -s platform/local-simulators -v
```
