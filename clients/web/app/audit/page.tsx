'use client';

import React, { useState } from 'react';
import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { RefreshCw, FileText } from 'lucide-react';
import { auditService } from '@/lib/api/audit.service';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { AuditFilters } from '@/components/audit/audit-filters';
import { AuditListTable } from '@/components/audit/audit-list-table';
import { PaginationControls } from '@/components/ui/pagination-controls';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';
import { StateEmpty } from '@/components/ui/state-empty';

export default function AuditPage() {
  const [currentPage, setCurrentPage] = useState(0);
  const [actionFilter, setActionFilter] = useState<string | undefined>(undefined);
  const pageSize = 50;

  const {
    data: result,
    isLoading,
    isFetching,
    error,
    refetch,
  } = useQuery({
    queryKey: ['audit', currentPage, pageSize, actionFilter],
    queryFn: () =>
      auditService.getAuditLogs({
        page: currentPage,
        size: pageSize,
        action: actionFilter,
      }),
    placeholderData: keepPreviousData,
  });

  const handleFilter = (action?: string) => {
    setActionFilter(action);
    setCurrentPage(0);
  };

  return (
    <AppLayout allowedRoles={['SUPERVISOR', 'ADMIN']}>
      <PageHeader
        title="Journal d'Audit Immuable"
        description="Traçabilité append-only des événements de sécurité, admissions, modifications et refus d'accès."
        actions={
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
        }
      />

      <div className="mt-6 space-y-4">
        <AuditFilters
          initialAction={actionFilter}
          onFilter={handleFilter}
          isLoading={isFetching}
        />

        {error && (
          <StateError
            error={error}
            title="Impossible de charger le journal d'audit"
            onRetry={() => refetch()}
            isRetrying={isFetching}
          />
        )}

        {isLoading && !result ? (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des entrées d'audit..." />
          </div>
        ) : result && result.data.length === 0 ? (
          <StateEmpty
            icon={FileText}
            title="Aucune entrée d'audit trouvée"
            description={
              actionFilter
                ? `Aucun événement ne correspond à l'action "${actionFilter}".`
                : "Le journal d'audit est actuellement vide."
            }
          />
        ) : result && result.data.length > 0 ? (
          <div>
            <AuditListTable auditLogs={result.data} />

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
