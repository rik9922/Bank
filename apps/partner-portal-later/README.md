# Partner & Developer Portal (`P23` — Separate Boundary)

React 19 + TypeScript + Vite scaffold for the separate institutional API / sandbox portal (`PDR-022`, [WEBSITE_IA.md](../../docs/06-design/WEBSITE_IA.md) §2).

- **Role rule:** Authenticates scoped `MACHINE_CLIENT` identities only — never adds a third human role to the main app (`PDR-004`).
- **Mode:** Strictly `SIMULATED` local sandbox UI; zero raw secrets, zero real PII, zero fabricated live certifications.
- Includes a client-side WebCrypto **HMAC-SHA256 signature tester** matching `WebhookGateway.signPayloadHex` (`<timestampUtc>.<payload>`).

```bash
PATH="/opt/homebrew/opt/node@24/bin:$PATH" npm install
PATH="/opt/homebrew/opt/node@24/bin:$PATH" npm run build
```
