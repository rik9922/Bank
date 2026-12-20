'use client';

import { useState } from 'react';

export default function EnquiryPage() {
  const [name, setName] = useState('');
  const [org, setOrg] = useState('');
  const [email, setEmail] = useState('');
  const [interest, setInterest] = useState('Full white-label platform');
  const [notes, setNotes] = useState('');
  const [error, setError] = useState('');
  const [submitted, setSubmitted] = useState(false);

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim() || !org.trim() || !email.includes('@')) {
      setError('Please enter your name, organisation, and a valid work email address.');
      return;
    }
    setError('');
    setSubmitted(true);
  }

  return (
    <section className="section" style={{ maxWidth: 640 }}>
      <span className="tag">DEMO &amp; PARTNER ENQUIRY · SIMULATED FORM</span>
      <h1>Request a platform walkthrough</h1>
      <p className="lead">
        This local preview validates input client-side only — zero personal data is transmitted externally.
        Production enquiry handling requires rate limiting, server validation, and an approved privacy notice.
      </p>

      <div className="card">
        {error && <div className="error" role="alert">{error}</div>}
        <form onSubmit={handleSubmit} noValidate>
          <div className="field">
            <label htmlFor="enq-name">Full name</label>
            <input id="enq-name" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div className="field">
            <label htmlFor="enq-org">Institution / organisation</label>
            <input id="enq-org" value={org} onChange={(e) => setOrg(e.target.value)} required />
          </div>
          <div className="field">
            <label htmlFor="enq-email">Work email</label>
            <input id="enq-email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="field">
            <label htmlFor="enq-interest">Module of interest</label>
            <select id="enq-interest" value={interest} onChange={(e) => setInterest(e.target.value)}>
              <option>Full white-label platform</option>
              <option>Provider integration &amp; API platform</option>
              <option>Customer app &amp; banking UX</option>
              <option>Recharge, bills &amp; 3-tier catalogue</option>
              <option>Lending, KFS/APR &amp; EMI servicing</option>
              <option>Reconciliation &amp; operations console</option>
            </select>
          </div>
          <div className="field">
            <label htmlFor="enq-notes">Context (optional)</label>
            <textarea id="enq-notes" rows={3} value={notes} onChange={(e) => setNotes(e.target.value)} />
          </div>
          <button type="submit" className="btn btn-primary">Validate Enquiry (Simulated)</button>
        </form>
        {submitted && (
          <div className="ok" role="status">
            Enquiry validated locally for <strong>{org}</strong> ({interest}). No external submission occurred in SIMULATED mode.
          </div>
        )}
      </div>
    </section>
  );
}
