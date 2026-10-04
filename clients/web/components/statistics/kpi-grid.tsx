import React from 'react';
import {
  Users,
  UserCheck,
  UserX,
  Mail,
  CheckCircle,
  Clock,
  ShieldAlert,
  Ban,
  AlertTriangle,
} from 'lucide-react';
import { DashboardStatistics } from '@/types/statistics.types';
import { KpiMetric } from '@/components/statistics/kpi-metric';

interface KpiGridProps {
  stats: DashboardStatistics;
}

export function KpiGrid({ stats }: KpiGridProps) {
  const admissionRate =
    stats.peopleExpected > 0
      ? Math.round((stats.peopleAdmitted / stats.peopleExpected) * 100)
      : 0;

  return (
    <div className="space-y-6">
      {/* People Aggregates */}
      <div>
        <h2 className="mb-3 text-xs font-bold uppercase tracking-[0.16em] text-[var(--hg-muted)]">
          Personnes & Fréquentation
        </h2>
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-4">
          <KpiMetric
            label="Personnes attendues"
            value={stats.peopleExpected}
            icon={Users}
            variant="default"
          />
          <KpiMetric
            label="Personnes admises"
            value={stats.peopleAdmitted}
            subValue={`(${admissionRate}%)`}
            icon={UserCheck}
            variant="success"
          />
          <KpiMetric
            label="Personnes restantes"
            value={stats.peopleRemaining}
            icon={UserX}
            variant="warning"
          />
          <KpiMetric
            label="Tentatives refusées"
            value={stats.refusedAttempts}
            icon={AlertTriangle}
            variant={stats.refusedAttempts > 0 ? 'danger' : 'default'}
          />
        </div>
      </div>

      {/* Invitations Aggregates */}
      <div>
        <h2 className="mb-3 text-xs font-bold uppercase tracking-[0.16em] text-[var(--hg-muted)]">
          État des Invitations
        </h2>
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-5">
          <KpiMetric
            label="Total invitations"
            value={stats.invitationsTotal}
            icon={Mail}
            variant="default"
          />
          <KpiMetric
            label="Actives"
            value={stats.invitationsActive}
            icon={CheckCircle}
            variant="success"
          />
          <KpiMetric
            label="Partielles"
            value={stats.invitationsPartiallyUsed}
            icon={Clock}
            variant="warning"
          />
          <KpiMetric
            label="Totalement utilisées"
            value={stats.invitationsUsed}
            icon={UserCheck}
            variant="default"
          />
          <div className="grid grid-cols-2 gap-3 sm:col-span-2 lg:col-span-1">
            <KpiMetric
              label="Bloquées"
              value={stats.invitationsBlocked}
              icon={ShieldAlert}
              variant={stats.invitationsBlocked > 0 ? 'danger' : 'default'}
            />
            <KpiMetric
              label="Annulées"
              value={stats.invitationsCancelled}
              icon={Ban}
              variant="default"
            />
          </div>
        </div>
      </div>
    </div>
  );
}
