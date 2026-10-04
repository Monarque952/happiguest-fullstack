'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Loader2, Save, Shield } from 'lucide-react';
import {
  CreateUserRequest,
  UpdateUserRequest,
  User,
  UserRole,
} from '@/types/auth.types';
import { StateError } from '@/components/ui/state-error';

const baseSchema = z.object({
  displayName: z.string().min(1, 'Le nom complet est obligatoire'),
  role: z.enum(['AGENT', 'SUPERVISOR', 'ADMIN']),
});

const createSchema = baseSchema.extend({
  username: z.string().min(3, "Le nom d'utilisateur doit avoir au moins 3 caractères"),
  password: z
    .string()
    .min(10, 'Le mot de passe initial doit contenir au moins 10 caractères'),
});

type FormValues = {
  displayName: string;
  role: UserRole;
  username?: string;
  password?: string;
};

interface UserFormProps {
  initialData?: User;
  onSubmit: (data: CreateUserRequest | UpdateUserRequest) => Promise<void>;
  isLoading?: boolean;
}

export function UserForm({
  initialData,
  onSubmit,
  isLoading = false,
}: UserFormProps) {
  const isEditing = Boolean(initialData);
  const [apiError, setApiError] = useState<unknown>(null);

  const schema = isEditing ? baseSchema : createSchema;

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      displayName: initialData?.displayName || '',
      role: initialData?.role || 'AGENT',
      username: initialData?.username || '',
      password: '',
    },
  });

  const handleFormSubmit = async (data: FormValues) => {
    setApiError(null);
    try {
      if (isEditing) {
        const payload: UpdateUserRequest = {
          displayName: data.displayName.trim(),
          role: data.role,
        };
        await onSubmit(payload);
      } else {
        const payload: CreateUserRequest = {
          username: (data.username || '').trim(),
          displayName: data.displayName.trim(),
          password: data.password || '',
          role: data.role,
        };
        await onSubmit(payload);
      }
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <div className="min-w-0 border border-[var(--hg-line)] bg-white p-4 sm:p-6 lg:p-8">
      {Boolean(apiError) && (
        <div className="mb-6">
          <StateError
            error={apiError}
            title="Erreur lors de l'enregistrement de l'utilisateur"
          />
        </div>
      )}

      <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-5" noValidate>
        {!isEditing && (
          <div>
            <label
              htmlFor="username"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Nom d'utilisateur (Identifiant unique) *
            </label>
            <input
              id="username"
              type="text"
              disabled={isSubmitting || isLoading}
              {...register('username')}
              placeholder="ex: jean.dupont, agent_nord"
              className={`mt-1.5 block w-full border bg-white px-3 py-2 text-xs font-mono text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                errors.username
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
            {errors.username && (
              <p className="mt-1 text-xs text-rose-600">
                {errors.username.message}
              </p>
            )}
          </div>
        )}

        <div>
          <label
            htmlFor="displayName"
            className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
          >
            Nom complet / Affichage *
          </label>
          <input
            id="displayName"
            type="text"
            disabled={isSubmitting || isLoading}
            {...register('displayName')}
            placeholder="ex: Jean Dupont"
            className={`mt-1.5 block w-full border bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
              errors.displayName
                ? 'border-rose-500 focus:border-rose-600'
                : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
            }`}
          />
          {errors.displayName && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.displayName.message}
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="role"
            className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
          >
            Rôle et Autorité Serveur *
          </label>
          <select
            id="role"
            disabled={isSubmitting || isLoading}
            {...register('role')}
            className="mt-1.5 block w-full border border-[var(--hg-line)] bg-white px-3 py-2 text-xs font-medium text-[var(--hg-ink)] focus:border-[var(--hg-brand)] focus:outline-none"
          >
            <option value="AGENT">AGENT — Recherche, scanner QR, check-in, refus</option>
            <option value="SUPERVISOR">
              SUPERVISOR — Agent + Historique global, blocage/déblocage, reverse check-in, audit
            </option>
            <option value="ADMIN">
              ADMIN — Superviseur + Gestion invitations, tables, utilisateurs, annulations
            </option>
          </select>
        </div>

        {!isEditing && (
          <div>
            <label
              htmlFor="password"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Mot de passe initial (Min. 10 caractères) *
            </label>
            <input
              id="password"
              type="password"
              autoComplete="new-password"
              disabled={isSubmitting || isLoading}
              {...register('password')}
              placeholder="••••••••••••"
              className={`mt-1.5 block w-full border bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                errors.password
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
            {errors.password && (
              <p className="mt-1 text-xs text-rose-600">
                {errors.password.message}
              </p>
            )}
          </div>
        )}

        <div className="flex flex-col-reverse items-stretch justify-end border-t border-[var(--hg-line)] pt-5 sm:flex-row sm:items-center">
          <button
            type="submit"
            disabled={isSubmitting || isLoading}
            className="inline-flex min-h-11 w-full items-center justify-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-6 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-60 sm:w-auto"
          >
            {isSubmitting || isLoading ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                <span>Enregistrement...</span>
              </>
            ) : (
              <>
                <Save className="h-4 w-4" aria-hidden="true" />
                <span>
                  {isEditing
                    ? "Enregistrer les modifications"
                    : "Créer l'utilisateur"}
                </span>
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}
