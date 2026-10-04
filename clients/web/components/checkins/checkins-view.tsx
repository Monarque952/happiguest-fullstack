'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { RefreshCw, CheckSquare, QrCode } from 'lucide-react';
import { checkinsService } from '@/lib/api/checkins.service';
import { CheckInHistory } from '@/types/checkin.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { CheckinListTable } from '@/components/checkins/checkin-list-table';
import { CheckinReversePanel } from '@/components/checkins/checkin-reverse-panel';
import { PaginationControls } from '@/components/ui/pagination-controls';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';
import { StateEmpty } from '@/components/ui/state-empty';
import { useAuth } from '@/context/auth-context';

export function CheckinsView() {
  const queryClient = useQueryClient();
  const { hasRole } = useAuth();
  const isSupervisorOrAdmin = hasRole(['SUPERVISOR', 'ADMIN']);

  const [currentPage, setCurrentPage] = useState(0);
  const pageSize = 50;

  const [checkinToReverse, setCheckinToReverse] = useState<CheckInHistory | null>(
    null
  );

  const {
    data: result,
    isLoading,
    isFetching,
    error,
    refetch,
  } = useQuery({
    queryKey: ['checkins', currentPage, pageSize],
    queryFn: () =>
      checkinsService.getCheckIns({
        page: currentPage,
        size: pageSize,
      }),
    placeholderData: keepPreviousData,
  });

  const reverseMutation = useMutation({
    mutationFn: ({ id, reason }: { id: string; reason: string }) =>
      checkinsService.reverseCheckIn(id, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['checkins'] });
      queryClient.invalidateQueries({ queryKey: ['statistics'] });
      queryClient.invalidateQueries({ queryKey: ['invitations'] });
      setCheckinToReverse(null);
    },
  });

  return (
    <AppLayout>
      <PageHeader
        title="Historique des Passages & Contrôles"
        description={
          isSupervisorOrAdmin
            ? 'Historique global des admissions et annulations de passage.'
            : 'Historique de vos passages validés en tant qu’agent.'
        }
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

            <Link
              href="/checkins/control"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-3.5 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] sm:w-auto"
            >
              <QrCode className="h-3.5 w-3.5" aria-hidden="true" />
              Contrôler un badge
            </Link>
          </div>
        }
      />

      <div className="mt-6 space-y-4">
        {checkinToReverse && (
          <CheckinReversePanel
            checkin={checkinToReverse}
            isLoading={reverseMutation.isPending}
            onConfirmReverse={async (reason) => {
              await reverseMutation.mutateAsync({
                id: checkinToReverse.id,
                reason,
              });
            }}
            onCancel={() => setCheckinToReverse(null)}
          />
        )}

        {error && (
          <StateError
            error={error}
            title="Impossible de charger l'historique des passages"
            onRetry={() => refetch()}
            isRetrying={isFetching}
          />
        )}

        {isLoading && !result ? (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des passages..." />
          </div>
        ) : result && result.data.length === 0 ? (
          <StateEmpty
            icon={CheckSquare}
            title="Aucun passage enregistré"
            description="Les admissions validées apparaîtront ici avec leur horodatage et les informations de l'opérateur."
          />
        ) : result && result.data.length > 0 ? (
          <div>
            <CheckinListTable
              checkins={result.data}
              onReverse={(c) => setCheckinToReverse(c)}
            />

            <PaginationControls
              pagination={result.pagination}
              onPageChange={(newPage) => setCurrentPage(newPage)}
              isLoading={isFetching}
              totalDisplayed={result.data.length}
            />
          </div>
        ) : null}
      </div>
    </AppLayout>
  );
}
