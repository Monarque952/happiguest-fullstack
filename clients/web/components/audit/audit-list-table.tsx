'use client';

import React from 'react';
import { Clock, User, ShieldCheck, Hash } from 'lucide-react';
import { Audit } from '@/types/audit.types';

interface AuditListTableProps {
  auditLogs: Audit[];
}

export function AuditListTable({ auditLogs }: AuditListTableProps) {
  const formatDate = (dateStr: string) => {
    try {
      const d = new Date(dateStr);
      return new Intl.DateTimeFormat('fr-FR', {
        dateStyle: 'short',
        timeStyle: 'medium',
      }).format(d);
    } catch {
      return dateStr;
    }
  };

  return (
    <div className="responsive-data-scroll overflow-x-auto border border-[var(--hg-line)] bg-white">
      <table className="min-w-[60rem] w-full text-left border-collapse text-xs">
        <thead>
          <tr className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] font-semibold uppercase tracking-wider text-[var(--hg-muted)]">
            <th scope="col" className="px-4 py-3">
              Horodatage
            </th>
            <th scope="col" className="px-4 py-3">
              Action
            </th>
            <th scope="col" className="px-4 py-3">
              Acteur
            </th>
            <th scope="col" className="px-4 py-3">
              Entité cible
            </th>
            <th scope="col" className="px-4 py-3">
              Description
            </th>
            <th scope="col" className="px-4 py-3">
              ID Requête
            </th>
          </tr>
        </thead>
        <tbody className="divide-y divide-[var(--hg-line)]">
          {auditLogs.map((log) => (
            <tr key={log.id} className="hover:bg-[var(--hg-surface)]/70 transition-colors">
              <td className="px-4 py-3 font-mono text-[var(--hg-ink)] whitespace-nowrap">
                <div className="flex items-center gap-1.5">
                  <Clock className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                  <span>{formatDate(log.createdAt)}</span>
                </div>
              </td>

              <td className="px-4 py-3">
                <span className="font-mono text-xs font-semibold text-[var(--hg-ink)] border border-[var(--hg-line)] bg-[var(--hg-brand-soft)] px-1.5 py-0.5">
                  {log.action}
                </span>
              </td>

              <td className="px-4 py-3 text-[var(--hg-ink)]">
                <div className="flex items-center gap-1">
                  <User className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                  <span className="font-medium">
                    {log.actorDisplayName || log.actorUserId?.slice(0, 8) || 'Système'}
                  </span>
                </div>
              </td>

              <td className="px-4 py-3 text-[var(--hg-muted)]">
                {log.invitationName ? (
                  <span className="font-semibold text-[var(--hg-ink)]">
                    {log.invitationName}
                  </span>
                ) : log.entityType ? (
                  <span className="font-mono text-[11px] text-[var(--hg-muted)]">
                    {log.entityType} ({log.entityId?.slice(0, 8)})
                  </span>
                ) : (
                  '—'
                )}
              </td>

              <td className="px-4 py-3 text-[var(--hg-ink)] max-w-xs truncate" title={log.description}>
                {log.description}
              </td>

              <td className="px-4 py-3 font-mono text-[11px] text-[var(--hg-muted)] whitespace-nowrap">
                <div className="flex items-center gap-1">
                  <Hash className="h-3 w-3 text-[var(--hg-muted)]" aria-hidden="true" />
                  <span>{log.requestId.slice(0, 10)}…</span>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
