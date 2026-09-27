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
    <div className="border border-slate-300 bg-slate-50 p-5">
      <div className="flex items-center gap-2 border-b border-slate-200 pb-3">
        <KeyRound className="h-4 w-4 text-slate-700" aria-hidden="true" />
        <h3 className="text-xs font-bold uppercase tracking-wider text-slate-800">
          Réinitialisation du mot de passe pour {user.displayName} (@{user.username})
        </h3>
      </div>

      <p className="mt-2 text-xs text-slate-500">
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
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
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
            className={`mt-1 block w-full border bg-white px-3 py-2 text-xs text-slate-900 placeholder-slate-400 focus:outline-none ${
              errors.password
                ? 'border-rose-500 focus:border-rose-600'
                : 'border-slate-300 focus:border-slate-900'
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
            className="border border-slate-300 bg-white px-4 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100 disabled:opacity-50"
          >
            Annuler
          </button>
          <button
            type="submit"
            disabled={isLoading}
            className="inline-flex items-center gap-1.5 border border-slate-900 bg-slate-900 px-4 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-slate-800 disabled:opacity-60"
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
