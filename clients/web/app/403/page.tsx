'use client';

import React from 'react';
import Link from 'next/link';
import { ShieldAlert, ArrowLeft, Home } from 'lucide-react';
import { AppLayout } from '@/components/layout/app-layout';

export default function ForbiddenPage() {
  return (
    <AppLayout>
      <div className="flex min-h-[60vh] flex-col items-center justify-center p-6 text-center">
        <div className="flex h-14 w-14 items-center justify-center border border-rose-300 bg-rose-50 text-rose-700">
          <ShieldAlert className="h-8 w-8" aria-hidden="true" />
        </div>

        <h1 className="mt-4 text-2xl font-bold tracking-tight text-[var(--hg-ink)]">
          403 — Accès Refusé
        </h1>

        <p className="mt-2 max-w-md text-sm text-[var(--hg-muted)]">
          Votre rôle opérateur actuel ne dispose pas des privilèges nécessaires
          pour accéder à cette interface ou exécuter cette action.
        </p>

        <div className="mt-6 flex flex-wrap items-center justify-center gap-3">
          <Link
            href="/"
            className="inline-flex items-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-4 py-2 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)]"
          >
            <Home className="h-4 w-4" aria-hidden="true" />
            Retour au tableau de bord
          </Link>
          <Link
            href="/checkins/control"
            className="inline-flex items-center gap-2 border border-[var(--hg-line)] bg-white px-4 py-2 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)]"
          >
            <ArrowLeft className="h-4 w-4" aria-hidden="true" />
            Poste de contrôle
          </Link>
        </div>
      </div>
    </AppLayout>
  );
}
