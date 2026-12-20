import Link from 'next/link';

const SURFACES = [
  {
    tag: 'CUSTOMER APP · FLUTTER',
    title: 'Unified Customer Financial App',
    body: 'Five-tab mobile experience covering partner-sourced accounts, transfers, recharge/bills, cards, lending/EMI, activity timelines, consent, and support — with honest PENDING/UNKNOWN payment states.',
  },
  {
    tag: 'INTEGRATIONS · BIDIRECTIONAL',
    title: 'Partner Ecosystem & API Platform',
    body: 'Onboard banks, NBFCs, telcos, billers, and issuers with 4-axis lifecycle tracking, canonical schema mapping, OpenAPI/AsyncAPI catalogues, webhook replay protection, and 3-tier LKG plan sync.',
  },
  {
    tag: 'OPERATIONS · SUPER ADMIN',
    title: 'Operations & Reconciliation Console',
    body: '16-group desktop workspace for provider ops, UNKNOWN payment queues, masked Customer 360 with audited reveal, reconciliation exceptions, balanced commercial subledger, and dual-control approvals.',
  },
];

const MODULES = [
  'Full white-label financial-services platform',
  'Customer mobile app & banking experience',
  'Provider integration & API management',
  'Recharge, bill-payment & 3-tier catalogue sync',
  'Payment orchestration & UNKNOWN-safe operations',
  'Lending origination, KFS/APR & distinct EMIs',
  'KYC & assistive document intelligence (human-reviewed)',
  'Reconciliation, disputes & platform subledger',
];

export default function HomePage() {
  return (
    <>
      <section className="hero">
        <span className="tag">INDIA-FIRST · MODULAR · MULTI-INSTITUTION</span>
        <h1>Calm, verifiable software for banks, NBFCs, and financial service providers.</h1>
        <p>
          [PLATFORM_NAME] is a reusable financial-services technology platform combining customer mobile
          experiences, a governed bidirectional API integration engine, and an operations control plane.
          We are a software vendor — regulated accounts, balances, cards, credit decisions, and payment
          finality stay with the authorised partner institution.
        </p>
        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
          <Link href="/enquiry" className="btn btn-primary">Request a Demo</Link>
          <Link href="/#security" className="btn">Read Security &amp; Architecture</Link>
        </div>
      </section>

      <section id="platform" className="section">
        <h2>Three coordinated product surfaces</h2>
        <p className="lead">One brand family and semantic token system, purposefully shaped for each audience and density.</p>
        <div className="grid-3">
          {SURFACES.map((s) => (
            <article key={s.title} className="card">
              <span className="tag">{s.tag}</span>
              <h3>{s.title}</h3>
              <p>{s.body}</p>
            </article>
          ))}
        </div>
      </section>

      <section id="modules" className="section">
        <h2>Adopt module by module or white-label the full suite</h2>
        <p className="lead">Live regulated capabilities activate only after contracts, legal review, sandbox testing, and written partner approvals.</p>
        <div className="grid-3">
          {MODULES.map((m) => (
            <div key={m} className="card">
              <h3 style={{ fontSize: 15, fontWeight: 600 }}>{m}</h3>
            </div>
          ))}
        </div>
      </section>

      <section id="security" className="section">
        <h2>Truthful security, governance, and architecture principles</h2>
        <div className="grid-3">
          <div className="card">
            <h3>Strict Authority Boundaries</h3>
            <p>Deposit balances, card PAN/tokens, loan sanction/APR/KFS, and payment finality remain owned by the regulated partner. Our platform commercial subledger never impersonates a bank CBS.</p>
          </div>
          <div className="card">
            <h3>Financial State Safety</h3>
            <p>Integer minor-unit money, idempotency keys, transactional outbox/inbox, immutable refunds/reversals, and post-submission timeouts held as UNKNOWN — never auto-failed.</p>
          </div>
          <div className="card">
            <h3>Two Roles + Machine Clients</h3>
            <p>CUSTOMER and SUPER_ADMIN are the only human app roles. Fine-grained scopes and dual control (approver != initiator) protect privileged actions without role sprawl.</p>
          </div>
        </div>
      </section>
    </>
  );
}
