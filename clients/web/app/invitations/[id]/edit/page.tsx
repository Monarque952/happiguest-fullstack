'use client';

import React, { use } from 'react';
import { useRouter } from 'next/navigation';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { invitationsService } from '@/lib/api/invitations.service';
import { tablesService } from '@/lib/api/tables.service';
import { UpdateInvitationRequest } from '@/types/invitation.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { InvitationForm } from '@/components/invitations/invitation-form';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';

export default function EditInvitationPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = use(params);
  const router = useRouter();
  const queryClient = useQueryClient();

  const {
    data: invitation,
    isLoading: isLoadingInvitation,
    error: invitationError,
    refetch,
  } = useQuery({
    queryKey: ['invitation', id],
    queryFn: () => invitationsService.getInvitationById(id),
  });

  const { data: tables = [], isLoading: isLoadingTables } = useQuery({
    queryKey: ['tables'],
    queryFn: () => tablesService.getTables(),
  });

  const handleUpdate = async (payload: any) => {
    await invitationsService.updateInvitation(
      id,
      payload as UpdateInvitationRequest
    );
    queryClient.invalidateQueries({ queryKey: ['invitation', id] });
    queryClient.invalidateQueries({ queryKey: ['invitations'] });
    router.push(`/invitations/${id}`);
  };

  const isLoading = isLoadingInvitation || isLoadingTables;

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title={
          invitation
            ? `Modifier : ${invitation.displayName}`
            : "Modifier l'invitation"
        }
        description="Mise à jour des informations, capacité et invités rattachés. Le code QR est immuable."
        backHref={`/invitations/${id}`}
        backLabel="Retour aux détails"
      />

      <div className="mt-6 max-w-3xl">
        {isLoading && (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des données de l'invitation..." />
          </div>
        )}

        {invitationError && (
          <StateError
            error={invitationError}
            title="Impossible de charger l'invitation"
            onRetry={() => refetch()}
          />
        )}

        {invitation && (
          <InvitationForm
            initialData={invitation}
            tables={tables}
            onSubmit={handleUpdate}
          />
        )}
      </div>
    </AppLayout>
  );
}
