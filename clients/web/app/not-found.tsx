import React from 'react';
import Link from 'next/link';
import { FileQuestion, Home } from 'lucide-react';

export default function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-slate-100 p-6 text-center">
      <div className="flex h-14 w-14 items-center justify-center border border-slate-300 bg-white text-slate-700">
        <FileQuestion className="h-8 w-8" aria-hidden="true" />
      </div>

      <h1 className="mt-4 text-2xl font-bold tracking-tight text-slate-900">
        404 — Page Introuvable
      </h1>

      <p className="mt-2 max-w-md text-sm text-slate-600">
        L'adresse demandée n'existe pas ou a été déplacée sur la plateforme
        HappiGuest.
      </p>

      <div className="mt-6">
        <Link
          href="/"
          className="inline-flex items-center gap-2 border border-slate-900 bg-slate-900 px-5 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-slate-800"
        >
          <Home className="h-4 w-4" aria-hidden="true" />
          Retour au tableau de bord
        </Link>
      </div>
    </div>
  );
}
