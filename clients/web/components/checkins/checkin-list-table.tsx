'use client';

import React from 'react';
import Link from 'next/link';
import { RotateCcw, Clock, User, Grid3X3, CheckCircle } from 'lucide-react';
import { CheckInHistory } from '@/types/checkin.types';
import { useAuth } from '@/context/auth-context';

interface CheckinListTableProps {
  checkins: CheckInHistory[];
  onReverse?: (checkin: CheckInHistory) => void;
}

export function CheckinListTable({ checkins, onReverse }: CheckinListTableProps) {
  const { hasRole } = useAuth();
  const isSupervisorOrAdmin = hasRole(['SUPERVISOR', 'ADMIN']);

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
              Date & Heure
            </th>
            <th scope="col" className="px-4 py-3">
              Invitation
            </th>
            <th scope="col" className="px-4 py-3">
              Personnes
            </th>
            <th scope="col" className="px-4 py-3">
              Table
            </th>
            <th scope="col" className="px-4 py-3">
              Opérateur / Agent
            </th>
            <th scope="col" className="px-4 py-3">
              État
            </th>
            {isSupervisorOrAdmin && (
              <th scope="col" className="px-4 py-3 text-right">
                Actions
              </th>
            )}
          </tr>
        </thead>
        <tbody className="divide-y divide-[var(--hg-line)]">
          {checkins.map((checkin) => {
            const isReversed = Boolean(checkin.reversedAt);

            return (
              <tr
                key={checkin.id}
                className={`transition-colors ${
                  isReversed ? 'bg-[var(--hg-surface)]/60 opacity-70' : 'hover:bg-[var(--hg-surface)]/70'
                }`}
              >
                <td className="px-4 py-3 font-mono text-[var(--hg-ink)] whitespace-nowrap">
                  <div className="flex items-center gap-1.5">
                    <Clock className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                    <span>{formatDate(checkin.createdAt)}</span>
                  </div>
                </td>

                <td className="px-4 py-3 font-semibold text-[var(--hg-ink)]">
                  <Link
                    href={`/invitations/${checkin.invitationId}`}
                    className="hover:underline"
                  >
                    {checkin.invitationName || checkin.invitationId.slice(0, 8)}
                  </Link>
                </td>

                <td className="px-4 py-3 font-mono font-bold text-[var(--hg-ink)]">
                  {checkin.persons} pers.
                </td>

                <td className="px-4 py-3 text-[var(--hg-muted)]">
                  {checkin.tableName ? (
                    <span className="flex items-center gap-1">
                      <Grid3X3 className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                      {checkin.tableName}
                    </span>
                  ) : (
                    <span className="text-[var(--hg-muted)] italic">Non assignée</span>
                  )}
                </td>

                <td className="px-4 py-3 text-[var(--hg-ink)]">
                  <div className="flex items-center gap-1">
                    <User className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                    <span>{checkin.agentName || checkin.agentUserId.slice(0, 8)}</span>
                  </div>
                </td>

                <td className="px-4 py-3">
                  {isReversed ? (
                    <div className="flex flex-col text-[11px] text-rose-700 font-medium">
                      <span className="line-through">Passage annulé</span>
                      {checkin.reverseReason && (
                        <span className="text-[var(--hg-muted)] font-normal">
                          Motif : {checkin.reverseReason}
                        </span>
                      )}
                    </div>
                  ) : (
                    <span className="inline-flex items-center gap-1 font-medium text-emerald-700">
                      <CheckCircle className="h-3.5 w-3.5 text-emerald-600" aria-hidden="true" />
                      Validé
                    </span>
                  )}
                </td>

                {isSupervisorOrAdmin && (
                  <td className="px-4 py-3 text-right">
                    {!isReversed && (
                      <button
                        type="button"
                        onClick={() => onReverse && onReverse(checkin)}
                        className="inline-flex items-center gap-1 border border-amber-300 bg-amber-50 px-2 py-1 text-[11px] font-medium text-amber-800 hover:bg-amber-100"
                        title="Annuler ce check-in (Reverse)"
                        aria-label={`Annuler le check-in de ${checkin.invitationName || checkin.invitationId}`}
                      >
                        <RotateCcw className="h-3 w-3" aria-hidden="true" />
                        Reverse
                      </button>
                    )}
                  </td>
                )}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
