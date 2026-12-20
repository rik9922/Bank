import { useState } from 'react';
import {
  NAV_GROUPS,
  type NavGroup,
  SIM_APPROVALS,
  SIM_CATALOGUE_PLANS,
  SIM_PAYMENTS,
  SIM_PROVIDERS,
} from './data/fixtures';

function statusBadgeClass(status: string): string {
  if (['SUCCESS', 'APPROVED', 'HEALTHY', 'PUBLISHED (LKG)'].includes(status)) return 'badge badge-success';
  if (['UNKNOWN', 'PENDING_SECOND_APPROVAL'].includes(status)) return 'badge badge-unknown';
  if (['PENDING', 'DUE_DILIGENCE', 'CONTRACT_REVIEW', 'DEGRADED'].includes(status)) return 'badge badge-warning';
  if (['FAILED', 'REVOKED', 'DOWN'].includes(status)) return 'badge badge-danger';
  if (['SANDBOX'].includes(status)) return 'badge badge-info';
  return 'badge badge-neutral';
}

export function App() {
  const [active, setActive] = useState<NavGroup>('Overview');
  const [tenant, setTenant] = useState('tenant_sim_demo_in');
  const [currentAdmin, setCurrentAdmin] = useState<'usr_sim_admin_001' | 'usr_sim_admin_002'>('usr_sim_admin_001');
  const [approvalMsg, setApprovalMsg] = useState<string>('');
  const [revealReason, setRevealReason] = useState('');
  const [revealed, setRevealed] = useState(false);
  const [liveStatus, setLiveStatus] = useState<string>('Fixture mode (local API not queried)');
  const [livePayments, setLivePayments] = useState<Array<{
    payment_id: string;
    utr_ref: string | null;
    status: string;
    raw_provider_status: string;
    amount_minor: number;
  }> | null>(null);
  const [liveWebhooks, setLiveWebhooks] = useState<Array<{
    provider_id: string;
    event_id: string;
    resource_id: string;
    state_version: number;
    disposition: string;
  }> | null>(null);

  const handleCheckLiveApi = async () => {
    try {
      const [hResp, pResp, wResp] = await Promise.all([
        fetch('http://127.0.0.1:8088/api/v1/health'),
        fetch('http://127.0.0.1:8088/api/v1/payments'),
        fetch('http://127.0.0.1:8088/api/v1/webhooks/deliveries'),
      ]);
      if (!hResp.ok || !pResp.ok || !wResp.ok) {
        setLivePayments(null);
        setLiveWebhooks(null);
        setLiveStatus(`Live API unreachable (HTTP ${hResp.status}/${pResp.status}/${wResp.status}) — showing SIMULATED fixture.`);
        return;
      }
      const h = (await hResp.json()) as { db_tables?: number };
      const p = (await pResp.json()) as {
        payments?: Array<{
          payment_id: string;
          utr_ref: string | null;
          status: string;
          raw_provider_status: string;
          amount_minor: number;
        }>;
      };
      const w = (await wResp.json()) as {
        deliveries?: Array<{
          provider_id: string;
          event_id: string;
          resource_id: string;
          state_version: number;
          disposition: string;
        }>;
      };
      const rows = p.payments ?? [];
      const wRows = w.deliveries ?? [];
      setLivePayments(rows);
      setLiveWebhooks(wRows);
      setLiveStatus(`LIVE LOCAL PG (:5433) · ${h.db_tables ?? '?'} tables · ${rows.length} payments · ${wRows.length} webhooks`);
    } catch {
      setLivePayments(null);
      setLiveWebhooks(null);
      setLiveStatus('Live API offline (:8088) — showing SIMULATED fixture.');
    }
  };

  const formatMinorInr = (minor: number): string => {
    const abs = Math.abs(Math.trunc(minor));
    const rupees = Math.floor(abs / 100).toLocaleString('en-IN');
    const paise = String(abs % 100).padStart(2, '0');
    return `${minor < 0 ? '-' : ''}₹${rupees}.${paise}`;
  };

  const handleApprove = (initiator: string) => {
    if (currentAdmin === initiator) {
      setApprovalMsg('BLOCKED (Dual control PDR-004): approver_id cannot equal initiator_id.');
      return;
    }
    setApprovalMsg(`APPROVED by ${currentAdmin} (simulated immutable AuditEvent logged).`);
  };

  return (
    <>
      <div className="env-banner" role="status">
        SIMULATED MODE · Synthetic demo data only — no live bank connections, real PII, or production approvals
      </div>
      <div className="shell">
        <nav className="sidebar" aria-label="Super Admin navigation">
          <div className="brand-slot">[PLATFORM_NAME] · Ops</div>
          {NAV_GROUPS.map((group) => (
            <button
              key={group}
              type="button"
              className={`nav-item ${active === group ? 'active' : ''}`}
              aria-current={active === group ? 'page' : undefined}
              onClick={() => setActive(group)}
            >
              <span>{group}</span>
            </button>
          ))}
        </nav>

        <div className="main">
          <header className="topbar">
            <div>
              <strong>{active}</strong>
              <span className="muted"> · Role: SUPER_ADMIN (dual control via scopes, PDR-004)</span>
            </div>
            <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
              <label className="muted" htmlFor="tenant-sel">Tenant</label>
              <select id="tenant-sel" value={tenant} onChange={(e) => setTenant(e.target.value)}>
                <option value="tenant_sim_demo_in">Demo Institution India (Simulated)</option>
              </select>
              <label className="muted" htmlFor="actor-sel">Operator</label>
              <select
                id="actor-sel"
                value={currentAdmin}
                onChange={(e) => {
                  setCurrentAdmin(e.target.value as 'usr_sim_admin_001' | 'usr_sim_admin_002');
                  setApprovalMsg('');
                }}
              >
                <option value="usr_sim_admin_001">usr_sim_admin_001 (maker)</option>
                <option value="usr_sim_admin_002">usr_sim_admin_002 (approver)</option>
              </select>
              <button type="button" className="btn" onClick={handleCheckLiveApi}>
                Check Live API (:8088)
              </button>
              <span className="muted" role="status">{liveStatus}</span>
            </div>
          </header>

          <main className="content">
            {(active === 'Overview' || active === 'Providers & Integrations') && (
              <>
                {active === 'Overview' && (
                  <section className="grid-4" aria-label="Operational summary (simulated)">
                    <div className="card">
                      <div className="kpi-label">Registered Providers (Sim)</div>
                      <div className="kpi-value">{SIM_PROVIDERS.length}</div>
                      <div className="muted">All 4 axes tracked separately</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">UNKNOWN Payments Queue</div>
                      <div className="kpi-value">1</div>
                      <div className="muted">Do not auto-fail on timeout</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Published Recharge Plans</div>
                      <div className="kpi-value">{SIM_CATALOGUE_PLANS.length}</div>
                      <div className="muted">LKG preserved on failed sync</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Pending Dual Approvals</div>
                      <div className="kpi-value">{SIM_APPROVALS.length}</div>
                      <div className="muted">approver_id != initiator_id</div>
                    </div>
                  </section>
                )}

                <section className="card">
                  <h2 style={{ marginTop: 0, fontSize: 16 }}>Provider Registry — 4-Axis Lifecycle (PRV-002)</h2>
                  <div className="table-wrap">
                    <table>
                      <thead>
                        <tr>
                          <th>Provider ID</th>
                          <th>Category</th>
                          <th>Business</th>
                          <th>Technical</th>
                          <th>Prod Auth</th>
                          <th>Sim Health</th>
                        </tr>
                      </thead>
                      <tbody>
                        {SIM_PROVIDERS.map((p) => (
                          <tr key={p.providerId}>
                            <td className="mono">{p.providerId}</td>
                            <td>{p.category}</td>
                            <td><span className={statusBadgeClass(p.business)}>{p.business}</span></td>
                            <td><span className={statusBadgeClass(p.technical)}>{p.technical}</span></td>
                            <td><span className={statusBadgeClass(p.productionAuth)}>{p.productionAuth}</span></td>
                            <td><span className={statusBadgeClass(p.envHealth)}>{p.envHealth}</span></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </section>
              </>
            )}

            {(active === 'Overview' || active === 'Financial Operations' || active === 'Reconciliation & Settlement') && (
              <section className="card">
                <h2 style={{ marginTop: 0, fontSize: 16 }}>
                  Payment Operations Queue (PAY-006 / PDR-013) ·{' '}
                  <span className="badge badge-info">{livePayments ? 'LIVE LOCAL PG (:5433)' : 'SIMULATED FIXTURE'}</span>
                </h2>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Payment ID</th>
                        <th>UTR / Ref</th>
                        <th>Provider</th>
                        <th>Amount</th>
                        <th>Raw Status</th>
                        <th>Normalised</th>
                        <th>Age</th>
                      </tr>
                    </thead>
                    <tbody>
                      {livePayments && livePayments.length > 0
                        ? livePayments.map((tx) => (
                            <tr key={tx.payment_id}>
                              <td className="mono">{tx.payment_id}</td>
                              <td className="mono">{tx.utr_ref ?? '—'}</td>
                              <td className="mono">sim-upi-psp</td>
                              <td className="tabular">{formatMinorInr(tx.amount_minor)}</td>
                              <td className="mono">{tx.raw_provider_status}</td>
                              <td><span className={statusBadgeClass(tx.status)}>{tx.status}</span></td>
                              <td className="tabular">live</td>
                            </tr>
                          ))
                        : SIM_PAYMENTS.map((tx) => (
                            <tr key={tx.paymentId}>
                              <td className="mono">{tx.paymentId}</td>
                              <td className="mono">{tx.utr}</td>
                              <td className="mono">{tx.providerId}</td>
                              <td className="tabular">{tx.amountInr}</td>
                              <td className="mono">{tx.rawStatus}</td>
                              <td><span className={statusBadgeClass(tx.normalisedStatus)}>{tx.normalisedStatus}</span></td>
                              <td className="tabular">{tx.ageLabel}</td>
                            </tr>
                          ))}
                    </tbody>
                  </table>
                </div>
              </section>
            )}

            {liveWebhooks && (active === 'Overview' || active === 'Providers & Integrations' || active === 'Audit & Governance') && (
              <section className="card">
                <h2 style={{ marginTop: 0, fontSize: 16 }}>
                  Webhook Inbox Deliveries (P09 / INT-WHK-001) ·{' '}
                  <span className="badge badge-info">LIVE LOCAL PG (:5433)</span>
                </h2>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Provider</th>
                        <th>Event ID</th>
                        <th>Resource</th>
                        <th>Version</th>
                        <th>Disposition</th>
                      </tr>
                    </thead>
                    <tbody>
                      {liveWebhooks.length === 0 ? (
                        <tr><td colSpan={5} className="muted">No webhook deliveries persisted yet.</td></tr>
                      ) : (
                        liveWebhooks.map((d) => (
                          <tr key={`${d.provider_id}:${d.event_id}`}>
                            <td className="mono">{d.provider_id}</td>
                            <td className="mono">{d.event_id}</td>
                            <td className="mono">{d.resource_id}</td>
                            <td className="tabular">{d.state_version}</td>
                            <td><span className={statusBadgeClass(d.disposition)}>{d.disposition}</span></td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </table>
                </div>
              </section>
            )}

            {active === 'Product Catalogues' && (
              <section className="card">
                <h2 style={{ marginTop: 0, fontSize: 16 }}>3-Tier Recharge Catalogue — Last-Known-Good (BIL-001)</h2>
                <p className="muted">Failed syncs never erase published plans; source version and freshness remain visible.</p>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr><th>Plan ID</th><th>Operator</th><th>Circle</th><th>Price</th><th>Validity</th><th>Source</th><th>State</th></tr>
                    </thead>
                    <tbody>
                      {SIM_CATALOGUE_PLANS.map((pl) => (
                        <tr key={pl.id}>
                          <td className="mono">{pl.id}</td>
                          <td>{pl.operator}</td>
                          <td>{pl.circle}</td>
                          <td className="tabular">{pl.price}</td>
                          <td>{pl.validity}</td>
                          <td className="mono">{pl.sourceVersion}</td>
                          <td><span className={statusBadgeClass(pl.status)}>{pl.status}</span></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </section>
            )}

            {active === 'Customers' && (
              <section className="card">
                <h2 style={{ marginTop: 0, fontSize: 16 }}>Customer 360 — Masked by Default (ADM-003)</h2>
                <p>Account: <span className="mono">{revealed ? 'SIM-ACCT-00004821' : 'XXXX 4821'}</span> · Phone: <span className="mono">{revealed ? '+91 90000 00001 (Synthetic)' : '+91 90XXX XXX01'}</span></p>
                <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', alignItems: 'center' }}>
                  <input
                    aria-label="Reason code for audited reveal"
                    placeholder="Reason code (e.g. TICKET_104)"
                    value={revealReason}
                    onChange={(e) => setRevealReason(e.target.value)}
                  />
                  <button
                    type="button"
                    className="btn"
                    onClick={() => {
                      if (revealReason.trim().length > 0) setRevealed(!revealed);
                    }}
                  >
                    {revealed ? 'Re-mask' : 'Audited reveal'}
                  </button>
                </div>
                <p className="muted">No balance-editing control exists; balances are CBS/simulator-sourced only.</p>
              </section>
            )}

            {(active === 'Overview' || active === 'Security & Access' || active === 'Audit & Governance') && (
              <section className="card">
                <h2 style={{ marginTop: 0, fontSize: 16 }}>Dual-Control Approval Queue (ADM-006)</h2>
                {SIM_APPROVALS.map((a) => (
                  <div key={a.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
                    <div>
                      <span className="mono">{a.id}</span> · <strong>{a.action}</strong> on <span className="mono">{a.resource}</span>
                      <div className="muted">Initiator: {a.initiator} · Active Operator: {currentAdmin}</div>
                    </div>
                    <button type="button" className="btn btn-primary" onClick={() => handleApprove(a.initiator)}>
                      Approve (Check Dual Control)
                    </button>
                  </div>
                ))}
                {approvalMsg && <p style={{ marginTop: 12, fontWeight: 600 }}>{approvalMsg}</p>}
              </section>
            )}

            {!['Overview', 'Providers & Integrations', 'Financial Operations', 'Reconciliation & Settlement', 'Product Catalogues', 'Customers', 'Security & Access', 'Audit & Governance'].includes(active) && (
              <section className="card">
                <h2 style={{ marginTop: 0, fontSize: 16 }}>{active}</h2>
                <p className="muted">
                  Workspace route registered in <span className="mono">SUPER_ADMIN_IA.md</span> (`{tenant}`, SIMULATED mode).
                  Full API wiring activates once backend containers &amp; domain endpoints come online after Docker Desktop repair.
                </p>
              </section>
            )}
          </main>
        </div>
      </div>
    </>
  );
}
