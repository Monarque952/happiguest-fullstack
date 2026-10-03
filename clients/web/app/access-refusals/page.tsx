'use client';

import { useState } from 'react';
import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { Ban, RefreshCw } from 'lucide-react';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { PaginationControls } from '@/components/ui/pagination-controls';
import { StateEmpty } from '@/components/ui/state-empty';
import { StateError } from '@/components/ui/state-error';
import { StateLoading } from '@/components/ui/state-loading';
import { accessRefusalsService } from '@/lib/api/access-refusals.service';

export default function AccessRefusalsPage() {
  const [page, setPage] = useState(0);
  const pageSize = 50;
  const query = useQuery({
    queryKey: ['access-refusals', page, pageSize],
    queryFn: () => accessRefusalsService.getHistory({ page, size: pageSize }),
    placeholderData: keepPreviousData,
  });

  return (
    <AppLayout allowedRoles={['SUPERVISOR', 'ADMIN']}>
      <PageHeader title="Refus d’accès" description="Historique opérationnel des accès refusés, sans exposer les QR codes ni les données sensibles." actions={<button type="button" onClick={() => query.refetch()} disabled={query.isFetching} className="inline-flex min-h-10 items-center justify-center gap-1.5 border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"><RefreshCw className={`h-3.5 w-3.5 ${query.isFetching ? 'animate-spin' : ''}`} />Actualiser</button>} />
      <div className="mt-6 space-y-4">
        {query.error && <StateError error={query.error} title="Impossible de charger les refus d’accès" onRetry={() => query.refetch()} isRetrying={query.isFetching} />}
        {query.isLoading && !query.data ? (
          <div className="border border-slate-200 bg-white p-12"><StateLoading message="Chargement de l’historique..." /></div>
        ) : query.data && query.data.data.length === 0 ? (
          <StateEmpty icon={Ban} title="Aucun refus d’accès" description="Les refus enregistrés apparaîtront ici pour faciliter le suivi terrain." />
        ) : query.data ? (
          <div className="overflow-x-auto border border-slate-200 bg-white">
            <table className="min-w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase tracking-wider text-slate-500"><tr><th className="px-4 py-3">Date</th><th className="px-4 py-3">Agent</th><th className="px-4 py-3">Motif</th><th className="px-4 py-3">Empreinte QR</th><th className="px-4 py-3">Appareil</th></tr></thead>
              <tbody className="divide-y divide-slate-100">
                {query.data.data.map((refusal) => <tr key={refusal.id}><td className="whitespace-nowrap px-4 py-4 text-xs text-slate-500">{new Date(refusal.createdAt).toLocaleString('fr-FR')}</td><td className="px-4 py-4 font-medium text-slate-900">{refusal.agentName || refusal.agentUserId}</td><td className="px-4 py-4 text-slate-700">{refusal.reason}</td><td className="px-4 py-4 font-mono text-xs text-slate-500">{refusal.qrFingerprint || '—'}</td><td className="px-4 py-4 text-xs text-slate-500">{refusal.deviceId || '—'}</td></tr>)}
              </tbody>
            </table>
            <PaginationControls pagination={query.data.pagination} onPageChange={setPage} isLoading={query.isFetching} totalDisplayed={query.data.data.length} />
          </div>
        ) : null}
      </div>
    </AppLayout>
  );
}
