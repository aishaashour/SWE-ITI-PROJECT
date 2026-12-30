import type { ReactNode } from 'react';

export function AuthLayout({ title, intro, children }: { title: string; intro?: ReactNode; children?: ReactNode }) {
  return (
    <main className="auth">
      <title>{`${title} · Gym Management`}</title>
      <p className="brand">Gym Management</p>
      <section className="card">
        <h1>{title}</h1>
        {intro && <p className="intro">{intro}</p>}
        {children}
      </section>
    </main>
  );
}
