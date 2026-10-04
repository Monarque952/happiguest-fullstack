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
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 rounded-xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] px-3 py-1.5 text-xs font-semibold text-[var(--hg-muted)] transition-colors hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)] disabled:opacity-50 sm:w-auto"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${isFetching ? 'animate-spin' : ''}`}
                aria-hidden="true"
              />
              Actualiser
            </button>

            <Link
              href="/checkins/control"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 rounded-xl border border-[var(--hg-brand)] bg-[var(--hg-brand)] px-3.5 py-1.5 text-xs font-semibold text-white transition-colors hover:bg-[var(--hg-brand-strong)] sm:w-auto"
            >
              <QrCode className="h-3.5 w-3.5" aria-hidden="true" />
              Contrôler un badge QR
            </Link>

            {isAdmin && (
              <Link
                href="/invitations/new"
                className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 rounded-xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] px-3 py-1.5 text-xs font-semibold text-[var(--hg-muted)] transition-colors hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)] sm:w-auto"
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
            <div className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-12 shadow-[var(--hg-shadow-soft)]">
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
        <div className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-5 shadow-[var(--hg-shadow-soft)]">
          <h2 className="mb-3 text-xs font-bold uppercase tracking-[0.16em] text-[var(--hg-muted)]">
            Accès rapides aux modules
          </h2>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-4">
            <Link
              href="/checkins/control"
              className="flex items-center gap-3 rounded-xl border border-[var(--hg-line)] p-3 transition-colors hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)]"
            >
              <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-[var(--hg-brand)] text-white">
                <QrCode className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-[var(--hg-ink)]">
                  Contrôle & Scanner
                </div>
                <div className="text-[11px] text-[var(--hg-muted)]">
                  Vérification de QR et check-in
                </div>
              </div>
            </Link>

            <Link
              href="/invitations"
              className="flex items-center gap-3 rounded-xl border border-[var(--hg-line)] p-3 transition-colors hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)]"
            >
              <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-[var(--hg-brand-soft)] text-[var(--hg-brand)]">
                <Mail className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-[var(--hg-ink)]">Invitations</div>
                <div className="text-[11px] text-[var(--hg-muted)]">
                  Recherche, filtres et gestion
                </div>
              </div>
            </Link>

            <Link
              href="/tables"
              className="flex items-center gap-3 rounded-xl border border-[var(--hg-line)] p-3 transition-colors hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)]"
            >
              <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-[var(--hg-brand-soft)] text-[var(--hg-brand)]">
                <Grid3X3 className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-[var(--hg-ink)]">Tables</div>
                <div className="text-[11px] text-[var(--hg-muted)]">
                  Affectations et capacités
                </div>
              </div>
            </Link>

            <Link
              href="/checkins"
              className="flex items-center gap-3 rounded-xl border border-[var(--hg-line)] p-3 transition-colors hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)]"
            >
              <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-[var(--hg-brand-soft)] text-[var(--hg-brand)]">
                <CheckSquare className="h-4 w-4" aria-hidden="true" />
              </div>
              <div>
                <div className="text-xs font-bold text-[var(--hg-ink)]">
                  Historique passages
                </div>
                <div className="text-[11px] text-[var(--hg-muted)]">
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
