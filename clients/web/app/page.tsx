'use client';

import React from 'react';
import Link from 'next/link';
import { useQuery } from '@tanstack/react-query';
import {
  QrCode,
  Mail,
  Grid3X3,
  CheckSquare,
  Plus,
  RefreshCw,
} from 'lucide-react';
import { statisticsService } from '@/lib/api/statistics.service';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { KpiGrid } from '@/components/statistics/kpi-grid';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';
import { useAuth } from '@/context/auth-context';
import { useEvent } from '@/context/event-context';

export default function DashboardPage() {
  const { hasRole } = useAuth();
  const { currentEvent } = useEvent();
  const isAdmin = hasRole('ADMIN');

  const {
    data: stats,
    isLoading,
    error,
    refetch,
    isFetching,
  } = useQuery({
    queryKey: ['statistics', 'dashboard', currentEvent?.eventId],
    queryFn: () => statisticsService.getDashboardStatistics(),
  });

  return (
    <AppLayout>
      <PageHeader
        title="Tableau de Bord Opérationnel"
        description={
          currentEvent
            ? `Événement actif : ${currentEvent.eventName} (${currentEvent.role})`
            : "Supervision opérationnelle des admissions et de l'état des invitations."
        }
        actions={
          <div className="flex w-full flex-col gap-2 sm:w-auto sm:flex-row sm:flex-wrap">
            <button
              type="button"
              onClick={() => refetch()}
              disabled={isFetching}
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50 sm:w-auto"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${isFetching ? 'animate-spin' : ''}`}
                aria-hidden="true"
              />
              Actualiser
            </button>

            <Link
              href="/checkins/control"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-slate-900 bg-slate-900 px-3.5 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-slate-800 sm:w-auto"
            >
              <QrCode className="h-3.5 w-3.5" aria-hidden="true" />
              Contrôler un badge QR
            </Link>

            {isAdmin && (
              <Link
                href="/invitations/new"
                className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50 sm:w-auto"
              >
                <Plus className="h-3.5 w-3.5" aria-hidden="true" />
                Nouvelle invitation
              </Link>
            )}
          </div>
        }
      />

      <div className="mt-6 space-y-6">
        {isLoading && (
          <div className="border border-slate-200 bg-white p-12">
            <StateLoading message="Chargement des indicateurs opérationnels..." />
          </div>
        )}

        {error && (
          <StateError
            error={error}
            title="Impossible de charger les statistiques"
            onRetry={() => refetch()}
            isRetrying={isFetching}
          />
        )}

        {stats && <KpiGrid stats={stats} />}

        {/* Quick action bar */}
        <div className="border border-slate-200 bg-white p-5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-600 mb-3">
            Accès rapides aux modules
          </h2>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-4">
            <Link
              href="/checkins/control"
              className="flex items-center gap-3 border border-slate-200 p-3 hover:bg-slate-50"
            >
              <div className="flex h-8 w-8 items-center justify-center border border-slate-900 bg-slate-900 text-white">
                <QrCode className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-slate-900">
                  Contrôle & Scanner
                </div>
                <div className="text-[11px] text-slate-500">
                  Vérification de QR et check-in
                </div>
              </div>
            </Link>

            <Link
              href="/invitations"
              className="flex items-center gap-3 border border-slate-200 p-3 hover:bg-slate-50"
            >
              <div className="flex h-8 w-8 items-center justify-center border border-slate-300 bg-slate-100 text-slate-700">
                <Mail className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-slate-900">Invitations</div>
                <div className="text-[11px] text-slate-500">
                  Recherche, filtres et gestion
                </div>
              </div>
            </Link>

            <Link
              href="/tables"
              className="flex items-center gap-3 border border-slate-200 p-3 hover:bg-slate-50"
            >
              <div className="flex h-8 w-8 items-center justify-center border border-slate-300 bg-slate-100 text-slate-700">
                <Grid3X3 className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-slate-900">Tables</div>
                <div className="text-[11px] text-slate-500">
                  Affectations et capacités
                </div>
              </div>
            </Link>

            <Link
              href="/checkins"
              className="flex items-center gap-3 border border-slate-200 p-3 hover:bg-slate-50"
            >
              <div className="flex h-8 w-8 items-center justify-center border border-slate-300 bg-slate-100 text-slate-700">
                <CheckSquare className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-slate-900">
                  Historique passages
                </div>
                <div className="text-[11px] text-slate-500">
                  Journal et reverse check-in
                </div>
              </div>
            </Link>
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
