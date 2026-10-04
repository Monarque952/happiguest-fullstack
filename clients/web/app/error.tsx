'use client';

import React, { useEffect } from 'react';
import Link from 'next/link';
import { AlertTriangle, RefreshCw, Home } from 'lucide-react';

export default function GlobalError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  useEffect(() => {
    // Log error to console in dev
    console.error('Unhandled app error:', error);
  }, [error]);

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-[var(--hg-brand-soft)] p-6 text-center">
      <div className="flex h-14 w-14 items-center justify-center border border-rose-300 bg-rose-50 text-rose-700">
        <AlertTriangle className="h-8 w-8" aria-hidden="true" />
      </div>

      <h1 className="mt-4 text-2xl font-bold tracking-tight text-[var(--hg-ink)]">
        Une erreur inattendue est survenue
      </h1>

      <p className="mt-2 max-w-md text-sm text-[var(--hg-muted)]">
        {error.message ||
          'Une anomalie temporaire a interrompu le traitement de votre demande.'}
      </p>

      {error.digest && (
        <p className="mt-1 font-mono text-xs text-[var(--hg-muted)]">
          ID Diagnostic : {error.digest}
        </p>
      )}

      <div className="mt-6 flex flex-wrap items-center justify-center gap-3">
        <button
          type="button"
          onClick={() => reset()}
          className="inline-flex items-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-4 py-2 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)]"
        >
          <RefreshCw className="h-4 w-4" aria-hidden="true" />
          Réessayer
        </button>

        <Link
          href="/"
          className="inline-flex items-center gap-2 border border-[var(--hg-line)] bg-white px-4 py-2 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)]"
        >
          <Home className="h-4 w-4" aria-hidden="true" />
          Retour au tableau de bord
        </Link>
      </div>
    </div>
  );
}
