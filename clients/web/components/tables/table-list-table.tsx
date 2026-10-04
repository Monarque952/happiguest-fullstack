'use client';

import React from 'react';
import Link from 'next/link';
import { Edit2, Trash2, Users, FileText } from 'lucide-react';
import { Table } from '@/types/table.types';
import { useAuth } from '@/context/auth-context';

interface TableListTableProps {
  tables: Table[];
  onDelete?: (table: Table) => void;
}

export function TableListTable({ tables, onDelete }: TableListTableProps) {
  const { hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN');

  return (
    <div className="responsive-data-scroll overflow-x-auto rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] shadow-[var(--hg-shadow-soft)]">
      <table className="min-w-[50rem] w-full text-left border-collapse text-xs">
        <thead>
          <tr className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] font-semibold uppercase tracking-[0.14em] text-[var(--hg-muted)]">
            <th scope="col" className="px-4 py-3">
              Nom de la Table
            </th>
            <th scope="col" className="px-4 py-3">
              Capacité Max
            </th>
            <th scope="col" className="px-4 py-3">
              Places Assignées
            </th>
            <th scope="col" className="px-4 py-3">
              Invitations Rattachées
            </th>
            <th scope="col" className="px-4 py-3">
              Remarques
            </th>
            {isAdmin && (
              <th scope="col" className="px-4 py-3 text-right">
                Actions
              </th>
            )}
          </tr>
        </thead>
        <tbody className="divide-y divide-[var(--hg-line)]">
          {tables.map((table) => {
            const isOverCapacity =
              table.capacity !== null &&
              table.assignedGuestsCount > table.capacity;

            return (
              <tr
                key={table.id}
                className="transition-colors hover:bg-[var(--hg-brand-soft)]/45"
              >
                <td className="px-4 py-3 font-semibold text-[var(--hg-ink)]">
                  {table.name}
                </td>

                <td className="px-4 py-3 font-mono text-[var(--hg-muted)]">
                  {table.capacity !== null ? (
                    `${table.capacity} places`
                  ) : (
                    <span className="italic text-[var(--hg-muted)]">Illimitée</span>
                  )}
                </td>

                <td className="px-4 py-3">
                  <div className="flex items-center gap-1.5 font-mono">
                    <span
                      className={`font-bold ${
                        isOverCapacity ? 'text-[var(--hg-danger)]' : 'text-[var(--hg-ink)]'
                      }`}
                    >
                      {table.assignedGuestsCount}
                    </span>
                    {table.capacity !== null && (
                      <span className="text-[var(--hg-muted)]">/ {table.capacity}</span>
                    )}
                    {isOverCapacity && (
                      <span className="text-[10px] text-rose-600 font-sans">
                        (Dépassement)
                      </span>
                    )}
                  </div>
                </td>

                <td className="px-4 py-3 font-mono text-[var(--hg-muted)]">
                  {table.invitationCount}
                </td>

                <td className="px-4 py-3 text-[var(--hg-muted)]">
                  {table.notes || '—'}
                </td>

                {isAdmin && (
                  <td className="px-4 py-3 text-right">
                    <div className="inline-flex items-center gap-1">
                      <Link
                        href={`/tables/${table.id}/edit`}
                        className="rounded-lg border border-[var(--hg-line)] p-2 text-[var(--hg-muted)] hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
                        title="Modifier la table"
                        aria-label={`Modifier ${table.name}`}
                      >
                        <Edit2 className="h-3.5 w-3.5" aria-hidden="true" />
                      </Link>

                      <button
                        type="button"
                        onClick={() => onDelete && onDelete(table)}
                        className="border border-rose-300 bg-rose-50 p-1 text-rose-700 hover:bg-rose-100"
                        title="Supprimer la table"
                        aria-label={`Supprimer ${table.name}`}
                      >
                        <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                      </button>
                    </div>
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
