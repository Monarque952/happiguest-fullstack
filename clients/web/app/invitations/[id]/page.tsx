'use client';

import React, { use } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { invitationsService } from '@/lib/api/invitations.service';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { InvitationDetailView } from '@/components/invitations/invitation-detail-view';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';

export default function InvitationDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = use(params);
  const queryClient = useQueryClient();

  const {
    data: invitation,
    isLoading,
    error,
    refetch,
  } = useQuery({
    queryKey: ['invitation', id],
    queryFn: () => invitationsService.getInvitationById(id),
  });

  const blockMutation = useMutation({
    mutationFn: (reason: string) => invitationsService.blockInvitation(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invitation', id] });
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
    },
  });

  const unblockMutation = useMutation({
    mutationFn: (reason: string) => invitationsService.unblockInvitation(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invitation', id] });
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
    },
  });

  const cancelMutation = useMutation({
    mutationFn: (reason: string) => invitationsService.cancelInvitation(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invitation', id] });
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
    },
  });

  return (
    <AppLayout>
      <PageHeader
        title={invitation ? invitation.displayName : "Détail de l'invitation"}
        description="Fiche complète, suivi des admissions et statut de sécurité."
        backHref="/invitations"
        backLabel="Retour à la liste"
      />

      <div className="mt-6">
        {isLoading && (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des détails de l'invitation..." />
          </div>
        )}

        {error && (
          <StateError
            error={error}
            title="Impossible d'afficher l'invitation"
            onRetry={() => refetch()}
          />
        )}

        {invitation && (
          <InvitationDetailView
            invitation={invitation}
            onBlock={async (reason) => {
              await blockMutation.mutateAsync(reason);
            }}
            onUnblock={async (reason) => {
              await unblockMutation.mutateAsync(reason);
            }}
            onCancel={async (reason) => {
              await cancelMutation.mutateAsync(reason);
            }}
            isLoadingAction={
              blockMutation.isPending ||
              unblockMutation.isPending ||
              cancelMutation.isPending
            }
          />
        )}
      </div>
    </AppLayout>
  );
}
