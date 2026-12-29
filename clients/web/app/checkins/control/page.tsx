'use client';

import React from 'react';
import Link from 'next/link';
import { History } from 'lucide-react';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { AccessControlPanel } from '@/components/checkins/access-control-panel';
import { useEvent } from '@/context/event-context';

export default function AccessControlPage() {
  const { currentEvent } = useEvent();

  return (
    <AppLayout>
      <PageHeader
        title="Poste de Contrôle d'Accès & Scanner QR"
        description="Résolution instantanée, vérification des capacités et validation d'admission."
        actions={
          <div className="flex w-full flex-col gap-2 sm:w-auto sm:flex-row sm:flex-wrap">
            <Link
              href="/checkins"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] sm:w-auto"
            >
              <History className="h-3.5 w-3.5" aria-hidden="true" />
              Consulter l'historique
            </Link>
          </div>
        }
      />

      <div className="mt-6 max-w-4xl">
        {currentEvent ? (
          <AccessControlPanel eventId={currentEvent.eventId} />
        ) : (
          <div role="status" className="rounded-2xl border border-[var(--hg-line)] bg-white p-8 text-center">
            <h2 className="text-lg font-semibold text-[var(--hg-ink)]">Aucun événement sélectionné</h2>
            <p className="mt-2 text-sm leading-6 text-[var(--hg-muted)]">Sélectionnez un événement actif avant d&apos;ouvrir un poste de contrôle.</p>
          </div>
        )}
      </div>
    </AppLayout>
  );
}
