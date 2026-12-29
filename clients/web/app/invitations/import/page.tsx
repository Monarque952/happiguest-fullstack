'use client';

import React from 'react';
import Link from 'next/link';
import { ArrowLeft } from 'lucide-react';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { InvitationImportPanel } from '@/components/invitations/invitation-import-panel';
import { useEvent } from '@/context/event-context';
import { StateEmpty } from '@/components/ui/state-empty';

export default function InvitationImportPage() {
  const { currentEvent } = useEvent();

  return (
    <AppLayout>
      <PageHeader
        title="Importer des invitations"
        description="Prévisualisez et importez un fichier CSV dans l’événement sélectionné."
        actions={<Link href="/invitations" className="inline-flex min-h-10 items-center gap-2 rounded-xl border border-[var(--hg-line)] bg-white px-3 text-xs font-semibold text-[var(--hg-muted)] hover:border-[var(--hg-brand)] hover:text-[var(--hg-ink)]"><ArrowLeft className="h-4 w-4" aria-hidden="true" /> Retour aux invitations</Link>}
      />
      <div className="mt-6">
        {currentEvent ? <InvitationImportPanel eventId={currentEvent.eventId} /> : <StateEmpty title="Aucun événement sélectionné" description="Sélectionnez un événement avant d’importer des invitations." />}
      </div>
    </AppLayout>
  );
}
