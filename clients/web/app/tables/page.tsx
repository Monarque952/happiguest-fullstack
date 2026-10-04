'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Plus, RefreshCw, Grid3X3 } from 'lucide-react';
import { tablesService } from '@/lib/api/tables.service';
import { Table } from '@/types/table.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { TableListTable } from '@/components/tables/table-list-table';
import { ConfirmActionPanel } from '@/components/ui/confirm-action-panel';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';
import { StateEmpty } from '@/components/ui/state-empty';
import { useAuth } from '@/context/auth-context';
import { shouldShowEmptyState } from '@/lib/ui-state';

export default function TablesPage() {
  const queryClient = useQueryClient();
  const { hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN');
  const router = useRouter();

  const [tableToDelete, setTableToDelete] = useState<Table | null>(null);

  const {
    data: tables = [],
    isLoading,
    isFetching,
    error,
    refetch,
  } = useQuery({
    queryKey: ['tables'],
    queryFn: () => tablesService.getTables(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => tablesService.deleteTable(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['tables'] });
      setTableToDelete(null);
    },
  });

  const handleConfirmDelete = async () => {
    if (!tableToDelete) return;
    await deleteMutation.mutateAsync(tableToDelete.id);
  };

  return (
    <AppLayout>
      <PageHeader
        title="Gestion des Tables"
        description="Configuration des tables, capacités assises et répartition des invités."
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
                href="/tables/new"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-3.5 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] sm:w-auto"
              >
                <Plus className="h-3.5 w-3.5" aria-hidden="true" />
                Créer une table
              </Link>
            )}
          </div>
        }
      />

      <div className="mt-6 space-y-4">
        {tableToDelete && (
          <ConfirmActionPanel
            title={`Supprimer la table "${tableToDelete.name}"`}
            description={
              tableToDelete.invitationCount > 0
                ? `Attention : ${tableToDelete.invitationCount} invitation(s) (${tableToDelete.assignedGuestsCount} places) sont associées à cette table.`
                : 'Êtes-vous sûr de vouloir supprimer définitivement cette table ?'
            }
            confirmLabel="Confirmer la suppression"
            isDestructive
            isLoading={deleteMutation.isPending}
            onConfirm={handleConfirmDelete}
            onCancel={() => setTableToDelete(null)}
          />
        )}

        {error && (
          <StateError
            error={error}
            title="Impossible de charger les tables"
            onRetry={() => refetch()}
            isRetrying={isFetching}
          />
        )}

        {isLoading ? (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des tables..." />
          </div>
        ) : shouldShowEmptyState({
            hasError: Boolean(error),
            isLoading,
            hasData: tables.length > 0,
          }) ? (
          <StateEmpty
            icon={Grid3X3}
            title="Aucune table configurée"
            description="Créez des tables pour assigner des places aux différentes invitations."
            action={
              isAdmin
                ? {
                    label: 'Créer une table',
                    onClick: () => {
                      router.push('/tables/new');
                    },
                  }
                : undefined
            }
          />
        ) : (
          <TableListTable
            tables={tables}
            onDelete={(tbl) => setTableToDelete(tbl)}
          />
        )}
      </div>
    </AppLayout>
  );
}
