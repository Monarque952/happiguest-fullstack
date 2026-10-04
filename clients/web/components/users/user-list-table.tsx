'use client';

import React from 'react';
import { Edit2, ShieldAlert, CheckCircle, KeyRound, User as UserIcon } from 'lucide-react';
import { User } from '@/types/auth.types';
import { StatusBadge } from '@/components/ui/status-badge';

interface UserListTableProps {
  users: User[];
  onEdit: (user: User) => void;
  onToggleStatus: (user: User) => void;
  onResetPassword: (user: User) => void;
}

export function UserListTable({
  users,
  onEdit,
  onToggleStatus,
  onResetPassword,
}: UserListTableProps) {
  return (
    <div className="responsive-data-scroll overflow-x-auto border border-[var(--hg-line)] bg-white">
      <table className="min-w-[50rem] w-full text-left border-collapse text-xs">
        <thead>
          <tr className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] font-semibold uppercase tracking-wider text-[var(--hg-muted)]">
            <th scope="col" className="px-4 py-3">
              Utilisateur
            </th>
            <th scope="col" className="px-4 py-3">
              Nom complet
            </th>
            <th scope="col" className="px-4 py-3">
              Rôle
            </th>
            <th scope="col" className="px-4 py-3">
              État du compte
            </th>
            <th scope="col" className="px-4 py-3">
              Mot de passe
            </th>
            <th scope="col" className="px-4 py-3 text-right">
              Actions
            </th>
          </tr>
        </thead>
        <tbody className="divide-y divide-[var(--hg-line)]">
          {users.map((user) => (
            <tr key={user.id} className="hover:bg-[var(--hg-surface)]/70 transition-colors">
              <td className="px-4 py-3 font-mono font-bold text-[var(--hg-ink)] flex items-center gap-2">
                <UserIcon className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                @{user.username}
              </td>

              <td className="px-4 py-3 font-medium text-[var(--hg-ink)]">
                {user.displayName}
              </td>

              <td className="px-4 py-3">
                <StatusBadge status={user.role} />
              </td>

              <td className="px-4 py-3">
                <span
                  className={`inline-flex items-center gap-1.5 text-xs font-medium ${
                    user.active ? 'text-emerald-800' : 'text-rose-800'
                  }`}
                >
                  <span
                    className={`h-1.5 w-1.5 shrink-0 ${
                      user.active ? 'bg-emerald-500' : 'bg-rose-500'
                    }`}
                    aria-hidden="true"
                  />
                  <span>{user.active ? 'Actif' : 'Désactivé'}</span>
                </span>
              </td>

              <td className="px-4 py-3 text-[var(--hg-muted)]">
                {user.mustChangePassword ? (
                  <span className="text-amber-700 font-medium">
                    Changement requis
                  </span>
                ) : (
                  <span>À jour</span>
                )}
              </td>

              <td className="px-4 py-3 text-right">
                <div className="inline-flex items-center gap-1">
                  <button
                    type="button"
                    onClick={() => onEdit(user)}
                    className="border border-[var(--hg-line)] p-1 text-[var(--hg-muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
                    title="Modifier l'utilisateur"
                    aria-label={`Modifier ${user.username}`}
                  >
                    <Edit2 className="h-3.5 w-3.5" aria-hidden="true" />
                  </button>

                  <button
                    type="button"
                    onClick={() => onResetPassword(user)}
                    className="border border-[var(--hg-line)] p-1 text-[var(--hg-muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
                    title="Réinitialiser le mot de passe"
                    aria-label={`Réinitialiser le mot de passe de ${user.username}`}
                  >
                    <KeyRound className="h-3.5 w-3.5" aria-hidden="true" />
                  </button>

                  <button
                    type="button"
                    onClick={() => onToggleStatus(user)}
                    className={`border p-1 ${
                      user.active
                        ? 'border-rose-300 bg-rose-50 text-rose-700 hover:bg-rose-100'
                        : 'border-emerald-300 bg-emerald-50 text-emerald-700 hover:bg-emerald-100'
                    }`}
                    title={user.active ? 'Désactiver le compte' : 'Activer le compte'}
                    aria-label={
                      user.active
                        ? `Désactiver le compte de ${user.username}`
                        : `Activer le compte de ${user.username}`
                    }
                  >
                    {user.active ? (
                      <ShieldAlert className="h-3.5 w-3.5" aria-hidden="true" />
                    ) : (
                      <CheckCircle className="h-3.5 w-3.5" aria-hidden="true" />
                    )}
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
