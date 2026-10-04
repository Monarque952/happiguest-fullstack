import React from 'react';
import Link from 'next/link';
import { FileQuestion, Home } from 'lucide-react';

export default function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-[var(--hg-brand-soft)] p-6 text-center">
      <div className="flex h-14 w-14 items-center justify-center border border-[var(--hg-line)] bg-white text-[var(--hg-ink)]">
        <FileQuestion className="h-8 w-8" aria-hidden="true" />
      </div>

      <h1 className="mt-4 text-2xl font-bold tracking-tight text-[var(--hg-ink)]">
        404 — Page Introuvable
      </h1>

      <p className="mt-2 max-w-md text-sm text-[var(--hg-muted)]">
        L'adresse demandée n'existe pas ou a été déplacée sur la plateforme
        HappiGuest.
      </p>

      <div className="mt-6">
        <Link
          href="/"
          className="inline-flex items-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-5 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)]"
        >
          <Home className="h-4 w-4" aria-hidden="true" />
          Retour au tableau de bord
        </Link>
      </div>
    </div>
  );
}
