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
    <div className="responsive-data-scroll overflow-x-auto border border-slate-200 bg-white">
      <table className="min-w-[50rem] w-full text-left border-collapse text-xs">
        <thead>
          <tr className="border-b border-slate-200 bg-slate-50 font-semibold uppercase tracking-wider text-slate-600">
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
        <tbody className="divide-y divide-slate-200">
          {tables.map((table) => {
            const isOverCapacity =
              table.capacity !== null &&
              table.assignedGuestsCount > table.capacity;

            return (
              <tr
                key={table.id}
                className="hover:bg-slate-50/70 transition-colors"
              >
                <td className="px-4 py-3 font-semibold text-slate-900">
                  {table.name}
                </td>

                <td className="px-4 py-3 font-mono text-slate-700">
                  {table.capacity !== null ? (
                    `${table.capacity} places`
                  ) : (
                    <span className="text-slate-400 italic">Illimitée</span>
                  )}
                </td>

                <td className="px-4 py-3">
                  <div className="flex items-center gap-1.5 font-mono">
                    <span
                      className={`font-bold ${
                        isOverCapacity ? 'text-rose-600' : 'text-slate-900'
                      }`}
                    >
                      {table.assignedGuestsCount}
                    </span>
                    {table.capacity !== null && (
                      <span className="text-slate-400">/ {table.capacity}</span>
                    )}
                    {isOverCapacity && (
                      <span className="text-[10px] text-rose-600 font-sans">
                        (Dépassement)
                      </span>
                    )}
                  </div>
                </td>

                <td className="px-4 py-3 font-mono text-slate-600">
                  {table.invitationCount}
                </td>

                <td className="px-4 py-3 text-slate-500">
                  {table.notes || '—'}
                </td>

                {isAdmin && (
                  <td className="px-4 py-3 text-right">
                    <div className="inline-flex items-center gap-1">
                      <Link
                        href={`/tables/${table.id}/edit`}
                        className="border border-slate-300 p-1 text-slate-600 hover:bg-slate-100 hover:text-slate-900"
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
