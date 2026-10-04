'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Plus, RefreshCw, Users } from 'lucide-react';
import { usersService } from '@/lib/api/users.service';
import { User, UpdateUserRequest } from '@/types/auth.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { UserListTable } from '@/components/users/user-list-table';
import { UserForm } from '@/components/users/user-form';
import { UserResetPasswordPanel } from '@/components/users/user-reset-password-panel';
import { ConfirmActionPanel } from '@/components/ui/confirm-action-panel';
import { StateLoading } from '@/components/ui/state-loading';
import { StateError } from '@/components/ui/state-error';
import { StateEmpty } from '@/components/ui/state-empty';

export default function UsersPage() {
  const queryClient = useQueryClient();

  const [editingUser, setEditingUser] = useState<User | null>(null);
  const [userToResetPassword, setUserToResetPassword] = useState<User | null>(
    null
  );
  const [userToToggleStatus, setUserToToggleStatus] = useState<User | null>(
    null
  );

  const {
    data: users = [],
    isLoading,
    isFetching,
    error,
    refetch,
  } = useQuery({
    queryKey: ['users'],
    queryFn: () => usersService.getUsers(),
  });

  const toggleStatusMutation = useMutation({
    mutationFn: async (user: User) => {
      if (user.active) {
        await usersService.disableUser(user.id);
      } else {
        await usersService.enableUser(user.id);
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      setUserToToggleStatus(null);
    },
  });

  const updateMutation = useMutation({
    mutationFn: async ({
      id,
      payload,
    }: {
      id: string;
      payload: UpdateUserRequest;
    }) => {
      await usersService.updateUser(id, payload);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      setEditingUser(null);
    },
  });

  const resetPasswordMutation = useMutation({
    mutationFn: async ({ id, password }: { id: string; password: string }) => {
      await usersService.resetPassword(id, { password });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
    },
  });

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title="Administration des Utilisateurs"
        description="Gestion des comptes opérateurs, rôles serveur et réinitialisation de mots de passe."
        actions={
          <div className="flex w-full flex-col gap-2 sm:w-auto sm:flex-row sm:flex-wrap">
            <button
              type="button"
              onClick={() => refetch()}
              disabled={isFetching}
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] disabled:opacity-50 sm:w-auto"
            >
              <RefreshCw
                className={`h-3.5 w-3.5 ${isFetching ? 'animate-spin' : ''}`}
                aria-hidden="true"
              />
              Actualiser
            </button>

            <Link
              href="/users/new"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-3.5 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] sm:w-auto"
            >
              <Plus className="h-3.5 w-3.5" aria-hidden="true" />
              Créer un utilisateur
            </Link>
          </div>
        }
      />

      <div className="mt-6 space-y-4">
        {/* Edit User Inline Form */}
        {editingUser && (
          <div className="border border-[var(--hg-line)] bg-white p-5">
            <div className="flex items-center justify-between border-b border-[var(--hg-line)] pb-3 mb-4">
              <h3 className="text-xs font-bold uppercase tracking-wider text-[var(--hg-ink)]">
                Modifier l'utilisateur @{editingUser.username}
              </h3>
              <button
                type="button"
                onClick={() => setEditingUser(null)}
                className="text-xs text-[var(--hg-muted)] hover:text-[var(--hg-ink)]"
              >
                Fermer
              </button>
            </div>
            <UserForm
              initialData={editingUser}
              onSubmit={async (payload) => {
                await updateMutation.mutateAsync({
                  id: editingUser.id,
                  payload: payload as UpdateUserRequest,
                });
              }}
              isLoading={updateMutation.isPending}
            />
          </div>
        )}

        {/* Reset Password Inline Panel */}
        {userToResetPassword && (
          <UserResetPasswordPanel
            user={userToResetPassword}
            onReset={async (password) => {
              await resetPasswordMutation.mutateAsync({
                id: userToResetPassword.id,
                password,
              });
            }}
            onCancel={() => setUserToResetPassword(null)}
            isLoading={resetPasswordMutation.isPending}
          />
        )}

        {/* Status Toggle Inline Confirmation */}
        {userToToggleStatus && (
          <ConfirmActionPanel
            title={
              userToToggleStatus.active
                ? `Désactiver le compte de ${userToToggleStatus.displayName} (@${userToToggleStatus.username})`
                : `Activer le compte de ${userToToggleStatus.displayName} (@${userToToggleStatus.username})`
            }
            description={
              userToToggleStatus.active
                ? "L'utilisateur ne pourra plus s'authentifier et recevra une erreur 401 ACCOUNT_DISABLED. Ses sessions en cours seront immédiatement révoquées."
                : "L'utilisateur pourra à nouveau se connecter avec ses identifiants."
            }
            confirmLabel={
              userToToggleStatus.active
                ? 'Désactiver le compte'
                : 'Activer le compte'
            }
            isDestructive={userToToggleStatus.active}
            isLoading={toggleStatusMutation.isPending}
            onConfirm={async () => {
              await toggleStatusMutation.mutateAsync(userToToggleStatus);
            }}
            onCancel={() => setUserToToggleStatus(null)}
          />
        )}

        {error && (
          <StateError
            error={error}
            title="Impossible de charger la liste des utilisateurs"
            onRetry={() => refetch()}
            isRetrying={isFetching}
          />
        )}

        {isLoading ? (
          <div className="border border-[var(--hg-line)] bg-white p-12">
            <StateLoading message="Chargement des utilisateurs..." />
          </div>
        ) : users.length === 0 ? (
          <StateEmpty
            icon={Users}
            title="Aucun utilisateur"
            description="Créez des utilisateurs pour déléguer les opérations de contrôle ou de supervision."
          />
        ) : (
          <UserListTable
            users={users}
            onEdit={(u) => setEditingUser(u)}
            onToggleStatus={(u) => setUserToToggleStatus(u)}
            onResetPassword={(u) => setUserToResetPassword(u)}
          />
        )}
      </div>
    </AppLayout>
  );
}
