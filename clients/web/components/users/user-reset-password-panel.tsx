'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { KeyRound, Loader2, CheckCircle2 } from 'lucide-react';
import { User } from '@/types/auth.types';
import { StateError } from '@/components/ui/state-error';

const resetSchema = z.object({
  password: z
    .string()
    .min(10, 'Le mot de passe doit comporter au moins 10 caractères'),
});

type ResetFormData = z.infer<typeof resetSchema>;

interface UserResetPasswordPanelProps {
  user: User;
  onReset: (newPassword: string) => Promise<void>;
  onCancel: () => void;
  isLoading?: boolean;
}

export function UserResetPasswordPanel({
  user,
  onReset,
  onCancel,
  isLoading = false,
}: UserResetPasswordPanelProps) {
  const [apiError, setApiError] = useState<unknown>(null);
  const [success, setSuccess] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<ResetFormData>({
    resolver: zodResolver(resetSchema),
  });

  const onSubmit = async (data: ResetFormData) => {
    setApiError(null);
    try {
      await onReset(data.password);
      setSuccess(true);
      setTimeout(() => {
        onCancel();
      }, 1500);
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <div className="border border-[var(--hg-line)] bg-[var(--hg-surface)] p-5">
      <div className="flex items-center gap-2 border-b border-[var(--hg-line)] pb-3">
        <KeyRound className="h-4 w-4 text-[var(--hg-ink)]" aria-hidden="true" />
        <h3 className="text-xs font-bold uppercase tracking-wider text-[var(--hg-ink)]">
          Réinitialisation du mot de passe pour {user.displayName} (@{user.username})
        </h3>
      </div>

      <p className="mt-2 text-xs text-[var(--hg-muted)]">
        Toutes les sessions actives de cet utilisateur seront immédiatement
        révoquées par le serveur.
      </p>

      {success && (
        <div
          role="status"
          className="mt-3 flex items-center gap-2 border border-emerald-300 bg-emerald-50 p-3 text-xs text-emerald-900"
        >
          <CheckCircle2 className="h-4 w-4 text-emerald-600" aria-hidden="true" />
          <span>Mot de passe réinitialisé avec succès.</span>
        </div>
      )}

      {Boolean(apiError) && (
        <div className="mt-3">
          <StateError
            error={apiError}
            title="Échec de réinitialisation"
          />
        </div>
      )}

      <form onSubmit={handleSubmit(onSubmit)} className="mt-4 space-y-3" noValidate>
        <div>
          <label
            htmlFor="reset-password-input"
            className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
          >
            Nouveau mot de passe temporaire (min. 10 caractères) *
          </label>
          <input
            id="reset-password-input"
            type="password"
            autoComplete="new-password"
            disabled={isLoading}
            {...register('password')}
            placeholder="••••••••••••"
            className={`mt-1 block w-full border bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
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

        <div className="flex flex-col-reverse items-stretch justify-end gap-2 pt-2 sm:flex-row sm:items-center">
          <button
            type="button"
            onClick={onCancel}
            disabled={isLoading}
            className="border border-[var(--hg-line)] bg-white px-4 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-brand-soft)] disabled:opacity-50"
          >
            Annuler
          </button>
          <button
            type="submit"
            disabled={isLoading}
            className="inline-flex items-center gap-1.5 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-4 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-60"
          >
            {isLoading && (
              <Loader2 className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
            )}
            Confirmer la réinitialisation
          </button>
        </div>
      </form>
    </div>
  );
}
