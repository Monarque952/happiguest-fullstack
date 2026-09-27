'use client';

import React from 'react';
import { useRouter } from 'next/navigation';
import { useQueryClient } from '@tanstack/react-query';
import { tablesService } from '@/lib/api/tables.service';
import { TableRequest } from '@/types/table.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { TableForm } from '@/components/tables/table-form';

export default function NewTablePage() {
  const router = useRouter();
  const queryClient = useQueryClient();

  const handleCreate = async (payload: TableRequest) => {
    await tablesService.createTable(payload);
    queryClient.invalidateQueries({ queryKey: ['tables'] });
    router.push('/tables');
  };

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title="Créer une Table"
        description="Ajout d'une table avec nom, capacité et remarques d'emplacement."
        backHref="/tables"
        backLabel="Retour aux tables"
      />

      <div className="mt-6 max-w-xl">
        <TableForm onSubmit={handleCreate} />
      </div>
    </AppLayout>
  );
}
