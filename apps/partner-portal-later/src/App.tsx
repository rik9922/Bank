import { useState } from "react";

type Section =
  | "overview"
  | "catalogue"
  | "specs"
  | "credentials"
  | "webhooks"
  | "checklist";

const API_PRODUCTS = [
  {
    id: "identity-access-v1",
    name: "Identity & Consent API",
    version: "1.0.0",
    spec: "OpenAPI 3.1.0",
    status: "SIMULATED",
    scopes: "identity:read consent:record",
  },
  {
    id: "payments-orchestration-v1",
    name: "Payment Intent & Status API",
    version: "1.0.0",
    spec: "Draft / Simulator",
    status: "SIMULATED",
    scopes: "payments:submit payments:read",
  },
  {
    id: "catalogue-sync-v1",
    name: "Partner Catalogue Sync API",
    version: "1.0.0",
    spec: "Draft / Simulator",
    status: "SIMULATED",
    scopes: "catalogue:sync catalogue:read",
  },
  {
    id: "platform-events-v1",
    name: "Platform Webhook & Event Stream",
    version: "1.0.0",
    spec: "AsyncAPI 3.0.0",
    status: "SIMULATED",
    scopes: "webhooks:receive",
  },
];

const MACHINE_CLIENTS = [
  {
    clientId: "m2m_sim_bank_alpha_01",
    actorType: "MACHINE_CLIENT",
    vaultRef: "vault://sim/partners/bank-alpha/hmac-v1",
    scopes: "accounts:read catalogue:read",
    status: "ACTIVE_SIMULATED",
  },
  {
    clientId: "m2m_sim_upi_psp_01",
    actorType: "MACHINE_CLIENT",
    vaultRef: "vault://sim/partners/upi-psp/hmac-v1",
    scopes: "payments:callback webhooks:emit",
    status: "ACTIVE_SIMULATED",
  },
];

const CERT_CHECKS = [
  { id: "G4-01", item: "Idempotent replay returns original payment_id", status: "PASS (SIMULATOR)" },
  { id: "G4-02", item: "timeout_after_submit returns 504 UNKNOWN (never blind retry)", status: "PASS (SIMULATOR)" },
  { id: "G4-03", item: "HMAC-SHA256 constant-time verification & ±5 min skew", status: "PASS (UNIT)" },
  { id: "G4-04", item: "Out-of-order state_version rejected monotonically", status: "PASS (UNIT)" },
  { id: "G4-05", item: "Card references strictly 4-digit masked_last4 (zero PAN/CVV)", status: "PASS (DB + UNIT)" },
  { id: "G7-01", item: "Qualified Indian legal & partner contract sign-off", status: "PENDING (EXTERNAL)" },
];

async function computeHmacHex(secret: string, timestamp: string, payload: string): Promise<string> {
  const enc = new TextEncoder();
  const key = await crypto.subtle.importKey(
    "raw",
    enc.encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"]
  );
  const sig = await crypto.subtle.sign("HMAC", key, enc.encode(`${timestamp}.${payload}`));
  return Array.from(new Uint8Array(sig))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

export function App() {
  const [section, setSection] = useState<Section>("overview");
  const [secret, setSecret] = useState("sim_only_hmac_secret_v1");
  const [timestamp, setTimestamp] = useState("2026-12-20T12:00:00Z");
  const [payload, setPayload] = useState('{"eventId":"evt_sim_01","status":"SUCCESS"}');
  const [signature, setSignature] = useState<string | null>(null);

  const nav: Array<{ id: Section; label: string }> = [
    { id: "overview", label: "Sandbox Overview" },
    { id: "catalogue", label: "API Product Catalogue" },
    { id: "specs", label: "OpenAPI / AsyncAPI Specs" },
    { id: "credentials", label: "Machine Credentials" },
    { id: "webhooks", label: "HMAC Signature Tester" },
    { id: "checklist", label: "Contract Cert Checklist" },
  ];

  const handleSign = async () => {
    const hex = await computeHmacHex(secret, timestamp, payload);
    setSignature(hex);
  };

  return (
    <>
      <div className="sim-banner" role="status">
        SIMULATED MODE — Separate Partner / Developer Boundary (P23 / PDR-022). Scoped MACHINE_CLIENT identities only — no extra human app role added.
      </div>
      <div className="shell">
        <aside className="sidebar" aria-label="Partner portal navigation">
          <div className="brand">[PLATFORM_NAME]</div>
          <div className="brand-sub">Partner &amp; Developer Portal</div>
          {nav.map((item) => (
            <button
              key={item.id}
              type="button"
              className={`nav-btn${section === item.id ? " active" : ""}`}
              onClick={() => setSection(item.id)}
              aria-current={section === item.id ? "page" : undefined}
            >
              {item.label}
            </button>
          ))}
        </aside>

        <main className="main">
          {section === "overview" && (
            <>
              <h1>Sandbox Overview</h1>
              <p className="muted">
                Local institutional integration portal for machine-to-machine sandbox onboarding. Zero real PII, credentials, or live bank connectivity.
              </p>
              <div className="card">
                <h2>Local Simulator Endpoints</h2>
                <table>
                  <thead>
                    <tr>
                      <th>Surface</th>
                      <th>Local Target</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td>API Gateway (APISIX)</td>
                      <td className="mono">http://localhost:9080/healthz</td>
                      <td><span className="badge badge-ok">LOCAL</span></td>
                    </tr>
                    <tr>
                      <td>7 Fault-Injecting Provider Simulators</td>
                      <td className="mono">http://127.0.0.1:8099/_sim/health</td>
                      <td><span className="badge badge-ok">SIMULATED</span></td>
                    </tr>
                    <tr>
                      <td>Keycloak OIDC Realm</td>
                      <td className="mono">finplatform-simulated (:8081)</td>
                      <td><span className="badge badge-ok">LOCAL</span></td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </>
          )}

          {section === "catalogue" && (
            <>
              <h1>API Product Catalogue</h1>
              <p className="muted">Versioned API products exposed to approved machine clients.</p>
              <div className="card">
                <table>
                  <thead>
                    <tr>
                      <th>Product</th>
                      <th>Version</th>
                      <th>Spec Format</th>
                      <th>Required Scopes</th>
                      <th>Mode</th>
                    </tr>
                  </thead>
                  <tbody>
                    {API_PRODUCTS.map((p) => (
                      <tr key={p.id}>
                        <td><strong>{p.name}</strong></td>
                        <td className="mono">{p.version}</td>
                        <td>{p.spec}</td>
                        <td className="mono">{p.scopes}</td>
                        <td><span className="badge badge-ok">{p.status}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}

          {section === "specs" && (
            <>
              <h1>OpenAPI &amp; AsyncAPI Contracts</h1>
              <p className="muted">Canonical contracts checked into the repository under <span className="mono">contracts/</span>.</p>
              <div className="card">
                <table>
                  <thead>
                    <tr>
                      <th>Contract File</th>
                      <th>Standard</th>
                      <th>Coverage</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td className="mono">contracts/openapi/identity-access-v1.yaml</td>
                      <td>OpenAPI 3.1.0</td>
                      <td>6 paths (auth, consent, role check)</td>
                    </tr>
                    <tr>
                      <td className="mono">contracts/asyncapi/platform-events-v1.yaml</td>
                      <td>AsyncAPI 3.0.0</td>
                      <td>3 channels (payment, catalogue, audit)</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </>
          )}

          {section === "credentials" && (
            <>
              <h1>Machine Client Credentials</h1>
              <p className="muted">
                Human application roles remain strictly <span className="mono">CUSTOMER</span> and <span className="mono">SUPER_ADMIN</span> (PDR-004). Partners authenticate via vault-referenced machine identities only; raw secrets are never displayed here.
              </p>
              <div className="card">
                <table>
                  <thead>
                    <tr>
                      <th>Client ID</th>
                      <th>Actor Type</th>
                      <th>Vault Ref</th>
                      <th>Scopes</th>
                      <th>State</th>
                    </tr>
                  </thead>
                  <tbody>
                    {MACHINE_CLIENTS.map((c) => (
                      <tr key={c.clientId}>
                        <td className="mono">{c.clientId}</td>
                        <td className="mono">{c.actorType}</td>
                        <td className="mono">{c.vaultRef}</td>
                        <td className="mono">{c.scopes}</td>
                        <td><span className="badge badge-ok">{c.status}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}

          {section === "webhooks" && (
            <>
              <h1>Webhook HMAC-SHA256 Tester</h1>
              <p className="muted">
                Matches <span className="mono">WebhookGateway.signPayloadHex</span> (<span className="mono">INT-WHK-001</span>): signs <span className="mono">&lt;timestampUtc&gt;.&lt;payload&gt;</span> locally via WebCrypto. Never paste real production secrets.
              </p>
              <div className="card">
                <div className="field">
                  <label htmlFor="hmac-secret">Simulated Signing Secret</label>
                  <input id="hmac-secret" value={secret} onChange={(e) => setSecret(e.target.value)} />
                </div>
                <div className="field">
                  <label htmlFor="hmac-ts">Event Timestamp (UTC ISO-8601)</label>
                  <input id="hmac-ts" value={timestamp} onChange={(e) => setTimestamp(e.target.value)} />
                </div>
                <div className="field">
                  <label htmlFor="hmac-body">Raw JSON Payload</label>
                  <textarea id="hmac-body" rows={3} value={payload} onChange={(e) => setPayload(e.target.value)} />
                </div>
                <button type="button" className="btn" onClick={handleSign}>
                  Compute HMAC-SHA256 Signature
                </button>
                {signature && (
                  <div className="sig-out mono" role="region" aria-label="Computed signature">
                    X-Signature-256: {signature}
                  </div>
                )}
              </div>
            </>
          )}

          {section === "checklist" && (
            <>
              <h1>Contract &amp; Certification Checklist</h1>
              <p className="muted">Truthful status reflecting local automated checks vs. pending external legal/partner approvals.</p>
              <div className="card">
                <table>
                  <thead>
                    <tr>
                      <th>Gate ID</th>
                      <th>Requirement</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {CERT_CHECKS.map((chk) => (
                      <tr key={chk.id}>
                        <td className="mono">{chk.id}</td>
                        <td>{chk.item}</td>
                        <td>
                          <span className={`badge ${chk.status.startsWith("PASS") ? "badge-ok" : "badge-warn"}`}>
                            {chk.status}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}
        </main>
      </div>
    </>
  );
}
