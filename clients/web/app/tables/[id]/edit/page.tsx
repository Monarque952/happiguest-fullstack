'use client';

import React, { use } from 'react';
import { useRouter } from 'next/navigation';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { tablesService } from '@/lib/api/tables.service';
import { TableRequest } from '@/types/table.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { TableForm } from '@/components/tables/table-form';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';

export default function EditTablePage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = use(params);
  const router = useRouter();
  const queryClient = useQueryClient();

  const {
    data: table,
    isLoading,
    error,
    refetch,
  } = useQuery({
    queryKey: ['table', id],
    queryFn: () => tablesService.getTableById(id),
  });

  const handleUpdate = async (payload: TableRequest) => {
    await tablesService.updateTable(id, payload);
    queryClient.invalidateQueries({ queryKey: ['table', id] });
    queryClient.invalidateQueries({ queryKey: ['tables'] });
    router.push('/tables');
  };

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title={table ? `Modifier : ${table.name}` : 'Modifier la table'}
        description="Mise à jour des informations de la table."
        backHref="/tables"
        backLabel="Retour aux tables"
      />

      <div className="mt-6 max-w-xl">
        {isLoading && (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement de la table..." />
          </div>
        )}

        {error && (
          <StateError
            error={error}
            title="Impossible de charger la table"
            onRetry={() => refetch()}
          />
        )}

        {table && <TableForm initialData={table} onSubmit={handleUpdate} />}
      </div>
    </AppLayout>
  );
}
