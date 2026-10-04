'use client';

import React from 'react';
import { useRouter } from 'next/navigation';
import { useQuery } from '@tanstack/react-query';
import { tablesService } from '@/lib/api/tables.service';
import { invitationsService } from '@/lib/api/invitations.service';
import { CreateInvitationRequest } from '@/types/invitation.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { InvitationForm } from '@/components/invitations/invitation-form';
import { StateLoading } from '@/components/ui/state-loading';

export default function NewInvitationPage() {
  const router = useRouter();

  const { data: tables = [], isLoading: isLoadingTables } = useQuery({
    queryKey: ['tables'],
    queryFn: () => tablesService.getTables(),
  });

  const handleCreate = async (payload: any) => {
    const created = await invitationsService.createInvitation(
      payload as CreateInvitationRequest
    );
    router.push(`/invitations/${created.id}`);
  };

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title="Créer une Invitation"
        description="Enregistrement d'une nouvelle invitation avec son code QR préexistant."
        backHref="/invitations"
        backLabel="Retour aux invitations"
      />

      <div className="mt-6 max-w-3xl">
        {isLoadingTables ? (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des tables disponibles..." />
          </div>
        ) : (
          <InvitationForm
            tables={tables}
            onSubmit={handleCreate}
          />
        )}
      </div>
    </AppLayout>
  );
}
