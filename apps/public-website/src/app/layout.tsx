import type { Metadata } from 'next';
import Link from 'next/link';
import './globals.css';

export const metadata: Metadata = {
  title: '[PLATFORM_NAME] — Multi-Institution Financial Services Platform',
  description:
    'Modular software, bidirectional partner integration infrastructure, and operations platform for banks, NBFCs, payment partners, and service providers.',
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>
        <div className="demo-strip" role="status">
          CONCEPT / SIMULATED DEMONSTRATOR · Technology platform vendor — not a licensed bank or regulated entity
        </div>
        <header className="header">
          <div className="container header-inner">
            <Link href="/" className="brand">[PLATFORM_NAME]</Link>
            <nav className="nav" aria-label="Primary navigation">
              <Link href="/#platform">Platform</Link>
              <Link href="/#modules">Modules</Link>
              <Link href="/#security">Security &amp; Architecture</Link>
              <Link href="/enquiry" className="btn btn-primary">Request Demo</Link>
            </nav>
          </div>
        </header>
        <main className="container">{children}</main>
        <footer className="footer">
          <div className="container">
            <strong>[PLATFORM_NAME]</strong> — Placeholder brand pending trademark clearance (OQ-001). All product demonstrations use synthetic data in <span style={{ fontFamily: 'var(--font-mono)' }}>SIMULATED</span> mode. No claims of unearned certifications, live bank partnerships, or free production banking are made.
          </div>
        </footer>
      </body>
    </html>
  );
}
