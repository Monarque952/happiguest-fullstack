'use client';

import React from 'react';
import Link from 'next/link';
import { Eye, Edit2, ShieldAlert, CheckCircle, Ban } from 'lucide-react';
import { Invitation } from '@/types/invitation.types';
import { StatusBadge } from '@/components/ui/status-badge';
import { QrDisplay } from '@/components/ui/qr-display';
import { useAuth } from '@/context/auth-context';

interface InvitationListTableProps {
  invitations: Invitation[];
  onBlock?: (invitation: Invitation) => void;
  onUnblock?: (invitation: Invitation) => void;
  onCancel?: (invitation: Invitation) => void;
}

export function InvitationListTable({
  invitations,
  onBlock,
  onUnblock,
  onCancel,
}: InvitationListTableProps) {
  const { hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN');
  const isSupervisorOrAdmin = hasRole(['SUPERVISOR', 'ADMIN']);

  return (
    <div className="responsive-data-scroll overflow-x-auto border border-slate-200 bg-white">
      <table className="min-w-[60rem] w-full text-left border-collapse text-xs">
        <thead>
          <tr className="border-b border-slate-200 bg-slate-50 font-semibold uppercase tracking-wider text-slate-600">
            <th scope="col" className="px-4 py-3">
              Nom / Libellé
            </th>
            <th scope="col" className="px-4 py-3">
              Type
            </th>
            <th scope="col" className="px-4 py-3">
              Admission
            </th>
            <th scope="col" className="px-4 py-3">
              Table
            </th>
            <th scope="col" className="px-4 py-3">
              Statut
            </th>
            <th scope="col" className="px-4 py-3">
              Code QR
            </th>
            <th scope="col" className="px-4 py-3 text-right">
              Actions
            </th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-200">
          {invitations.map((inv) => {
            const isTerminal = inv.status === 'CANCELLED';
            const isBlocked = inv.status === 'BLOCKED';

            return (
              <tr
                key={inv.id}
                className="hover:bg-slate-50/70 transition-colors"
              >
                <td className="px-4 py-3 font-medium text-slate-900">
                  <Link
                    href={`/invitations/${inv.id}`}
                    className="hover:underline font-semibold"
                  >
                    {inv.displayName}
                  </Link>
                  {inv.phone && (
                    <div className="font-mono text-[11px] text-slate-500">
                      {inv.phone}
                    </div>
                  )}
                  {inv.guests && inv.guests.length > 0 && (
                    <div className="mt-1 text-[11px] text-slate-500">
                      {inv.guests.map((g) => g.name).join(', ')}
                    </div>
                  )}
                </td>

                <td className="px-4 py-3 text-slate-600 font-mono">
                  {inv.type}
                </td>

                <td className="px-4 py-3">
                  <div className="flex items-center gap-1 font-mono">
                    <span className="font-bold text-slate-900">
                      {inv.admittedCount}
                    </span>
                    <span className="text-slate-400">/</span>
                    <span className="text-slate-600">{inv.capacity}</span>
                    <span className="ml-1 text-[11px] text-slate-500">
                      (reste {inv.remainingCount})
                    </span>
                  </div>
                </td>

                <td className="px-4 py-3 text-slate-600">
                  {inv.tableName ? (
                    <span className="font-medium text-slate-800">
                      {inv.tableName}
                    </span>
                  ) : (
                    <span className="text-slate-400 italic">Non assignée</span>
                  )}
                </td>

                <td className="px-4 py-3">
                  <StatusBadge status={inv.status} />
                </td>

                <td className="px-4 py-3">
                  <QrDisplay qrValue={inv.qrValue} />
                </td>

                <td className="px-4 py-3 text-right">
                  <div className="inline-flex items-center gap-1">
                    <Link
                      href={`/invitations/${inv.id}`}
                      className="border border-slate-300 p-1 text-slate-600 hover:bg-slate-100 hover:text-slate-900"
                      title="Voir détails"
                      aria-label={`Voir détails de ${inv.displayName}`}
                    >
                      <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                    </Link>

                    {isAdmin && !isTerminal && (
                      <Link
                        href={`/invitations/${inv.id}/edit`}
                        className="border border-slate-300 p-1 text-slate-600 hover:bg-slate-100 hover:text-slate-900"
                        title="Modifier l'invitation"
                        aria-label={`Modifier ${inv.displayName}`}
                      >
                        <Edit2 className="h-3.5 w-3.5" aria-hidden="true" />
                      </Link>
                    )}

                    {isSupervisorOrAdmin && !isTerminal && (
                      <>
                        {isBlocked ? (
                          <button
                            type="button"
                            onClick={() => onUnblock && onUnblock(inv)}
                            className="border border-emerald-300 bg-emerald-50 p-1 text-emerald-700 hover:bg-emerald-100"
                            title="Débloquer"
                            aria-label={`Débloquer ${inv.displayName}`}
                          >
                            <CheckCircle className="h-3.5 w-3.5" aria-hidden="true" />
                          </button>
                        ) : (
                          <button
                            type="button"
                            onClick={() => onBlock && onBlock(inv)}
                            className="border border-amber-300 bg-amber-50 p-1 text-amber-700 hover:bg-amber-100"
                            title="Bloquer"
                            aria-label={`Bloquer ${inv.displayName}`}
                          >
                            <ShieldAlert className="h-3.5 w-3.5" aria-hidden="true" />
                          </button>
                        )}
                      </>
                    )}

                    {isAdmin && !isTerminal && (
                      <button
                        type="button"
                        onClick={() => onCancel && onCancel(inv)}
                        className="border border-rose-300 bg-rose-50 p-1 text-rose-700 hover:bg-rose-100"
                        title="Annuler définitivement"
                        aria-label={`Annuler l'invitation ${inv.displayName}`}
                      >
                        <Ban className="h-3.5 w-3.5" aria-hidden="true" />
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
