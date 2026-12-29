'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { Plus, RefreshCw, Mail, Upload } from 'lucide-react';
import { invitationsService } from '@/lib/api/invitations.service';
import { Invitation } from '@/types/invitation.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { InvitationFilters } from '@/components/invitations/invitation-filters';
import { InvitationListTable } from '@/components/invitations/invitation-list-table';
import { PaginationControls } from '@/components/ui/pagination-controls';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';
import { StateEmpty } from '@/components/ui/state-empty';
import { ConfirmActionPanel } from '@/components/ui/confirm-action-panel';
import { useAuth } from '@/context/auth-context';
import { useEvent } from '@/context/event-context';
import { InvitationAnalyticsPanel } from '@/components/invitations/invitation-analytics-panel';

export default function InvitationsPage() {
  const queryClient = useQueryClient();
  const { hasRole } = useAuth();
  const { currentEvent } = useEvent();
  const router = useRouter();
  const isAdmin = hasRole('ADMIN');

  const [searchQuery, setSearchQuery] = useState('');
  const [currentPage, setCurrentPage] = useState(0);
  const pageSize = 50;

  // Selected invitation for block / unblock / cancel
  const [actionTarget, setActionTarget] = useState<{
    invitation: Invitation;
    type: 'block' | 'unblock' | 'cancel';
  } | null>(null);
  const [actionReason, setActionReason] = useState('');

  const {
    data: result,
    isLoading,
    isFetching,
    error,
    refetch,
  } = useQuery({
    queryKey: ['invitations', currentEvent?.eventId, searchQuery, currentPage, pageSize],
    queryFn: () =>
      invitationsService.getInvitations({
        query: searchQuery || undefined,
        page: currentPage,
        size: pageSize,
      }),
    placeholderData: keepPreviousData,
  });

  const blockMutation = useMutation({
    mutationFn: ({ id, reason }: { id: string; reason: string }) =>
      invitationsService.blockInvitation(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
      setActionTarget(null);
      setActionReason('');
    },
  });

  const unblockMutation = useMutation({
    mutationFn: ({ id, reason }: { id: string; reason: string }) =>
      invitationsService.unblockInvitation(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
      setActionTarget(null);
      setActionReason('');
    },
  });

  const cancelMutation = useMutation({
    mutationFn: ({ id, reason }: { id: string; reason: string }) =>
      invitationsService.cancelInvitation(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
      setActionTarget(null);
      setActionReason('');
    },
  });

  const handleConfirmAction = async () => {
    if (!actionTarget || !actionReason.trim()) return;
    const { invitation, type } = actionTarget;
    if (type === 'block') {
      await blockMutation.mutateAsync({ id: invitation.id, reason: actionReason.trim() });
    } else if (type === 'unblock') {
      await unblockMutation.mutateAsync({ id: invitation.id, reason: actionReason.trim() });
    } else if (type === 'cancel') {
      await cancelMutation.mutateAsync({ id: invitation.id, reason: actionReason.trim() });
    }
  };

  const handleSearch = (q: string) => {
    setSearchQuery(q);
    setCurrentPage(0);
  };

  const isActionLoading =
    blockMutation.isPending ||
    unblockMutation.isPending ||
    cancelMutation.isPending;

  return (
    <AppLayout>
      <PageHeader
        title="Gestion des Invitations"
        description="Recherche, suivi des capacités et gestion des accès invités."
        actions={
          <div className="flex w-full flex-col gap-2 sm:w-auto sm:flex-row sm:flex-wrap">
            <button
              type="button"
              onClick={() => refetch()}
              disabled={isFetching}
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] disabled:opacity-50 sm:w-auto"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${isFetching ? 'animate-spin' : ''}`}
                aria-hidden="true"
              />
              Actualiser
            </button>

            {isAdmin && (
              <Link
                href="/invitations/new"
                className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-3.5 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] sm:w-auto"
              >
                <Plus className="h-3.5 w-3.5" aria-hidden="true" />
                Créer une invitation
              </Link>
            )}
            <Link
              href="/invitations/import"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 rounded-xl border border-[var(--hg-line)] bg-white px-3.5 py-1.5 text-xs font-semibold text-[var(--hg-muted)] hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)] sm:w-auto"
            >
              <Upload className="h-3.5 w-3.5" aria-hidden="true" />
              Importer un CSV
            </Link>
          </div>
        }
      />

      <div className="mt-6 space-y-4">
          {currentEvent && <InvitationAnalyticsPanel key={currentEvent.eventId} eventId={currentEvent.eventId} />}

        {/* Filters */}
        <InvitationFilters
          initialQuery={searchQuery}
          onSearch={handleSearch}
          isLoading={isFetching}
        />

        {/* Inline Confirmation Panel for sensitive actions */}
        {actionTarget && (
          <ConfirmActionPanel
            title={
              actionTarget.type === 'block'
                ? `Bloquer l'invitation ${actionTarget.invitation.displayName}`
                : actionTarget.type === 'unblock'
                ? `Débloquer l'invitation ${actionTarget.invitation.displayName}`
                : `Annuler définitivement l'invitation ${actionTarget.invitation.displayName}`
            }
            description={
              actionTarget.type === 'cancel'
                ? "Attention : L'annulation est irréversible. L'accès sera définitivement refusé et consigné en audit."
                : 'Indiquez le motif de cette action opérationnelle pour conservation dans le journal d’audit.'
            }
            confirmLabel={
              actionTarget.type === 'block'
                ? 'Bloquer'
                : actionTarget.type === 'unblock'
                ? 'Débloquer'
                : 'Annuler définitivement'
            }
            isDestructive={
              actionTarget.type === 'cancel' || actionTarget.type === 'block'
            }
            isLoading={isActionLoading}
            onConfirm={handleConfirmAction}
            onCancel={() => {
              setActionTarget(null);
              setActionReason('');
            }}
          >
            <div className="mt-2">
              <label
                htmlFor="reasonInput"
                className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
              >
                Motif obligatoire *
              </label>
              <input
                id="reasonInput"
                type="text"
                value={actionReason}
                onChange={(e) => setActionReason(e.target.value)}
                placeholder="ex: Perte de carte, annulation demandée..."
                className="mt-1 block w-full border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none"
                autoFocus
              />
            </div>
          </ConfirmActionPanel>
        )}

        {/* Error State */}
        {error && (
          <StateError
            error={error}
            title="Impossible de charger les invitations"
            onRetry={() => refetch()}
            isRetrying={isFetching}
          />
        )}

        {/* Loading State */}
        {isLoading && !result && (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des invitations..." />
          </div>
        )}

        {/* Empty State */}
        {result && result.data.length === 0 && !isLoading && (
          <StateEmpty
            icon={Mail}
            title="Aucune invitation trouvée"
            description={
              searchQuery
                ? `Aucun résultat ne correspond à la recherche "${searchQuery}".`
                : 'Aucune invitation enregistrée pour le moment.'
            }
            action={
              isAdmin
                ? {
                    label: 'Créer la première invitation',
                    onClick: () => {
                      router.push('/invitations/new');
                    },
                  }
                : undefined
            }
          />
        )}

        {/* Results Table & Pagination */}
        {result && result.data.length > 0 && (
          <div>
            <InvitationListTable
              invitations={result.data}
              onBlock={(inv) =>
                setActionTarget({ invitation: inv, type: 'block' })
              }
              onUnblock={(inv) =>
                setActionTarget({ invitation: inv, type: 'unblock' })
              }
              onCancel={(inv) =>
                setActionTarget({ invitation: inv, type: 'cancel' })
              }
            />

            <PaginationControls
              pagination={result.pagination}
              onPageChange={(newPage) => setCurrentPage(newPage)}
              isLoading={isFetching}
              totalDisplayed={result.data.length}
            />
          </div>
        )}
      </div>
    </AppLayout>
  );
}
