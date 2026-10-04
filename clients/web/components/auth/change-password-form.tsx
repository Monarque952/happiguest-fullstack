'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useRouter } from 'next/navigation';
import { KeyRound, Loader2, CheckCircle2, Lock } from 'lucide-react';
import { authService } from '@/lib/api/auth.service';
import { useAuth } from '@/context/auth-context';
import { StateError } from '@/components/ui/state-error';

const changePasswordSchema = z
  .object({
    currentPassword: z.string().min(1, 'Le mot de passe actuel est requis'),
    newPassword: z
      .string()
      .min(10, 'Le nouveau mot de passe doit comporter au moins 10 caractères'),
    confirmPassword: z.string().min(1, 'Veuillez confirmer le mot de passe'),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: 'Les nouveaux mots de passe ne correspondent pas',
    path: ['confirmPassword'],
  });

type ChangePasswordFormData = z.infer<typeof changePasswordSchema>;

export function ChangePasswordForm() {
  const { refreshUser } = useAuth();
  const router = useRouter();
  const [apiError, setApiError] = useState<unknown>(null);
  const [success, setSuccess] = useState(false);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<ChangePasswordFormData>({
    resolver: zodResolver(changePasswordSchema),
    defaultValues: {
      currentPassword: '',
      newPassword: '',
      confirmPassword: '',
    },
  });

  const onSubmit = async (data: ChangePasswordFormData) => {
    setApiError(null);
    try {
      await authService.changePassword({
        currentPassword: data.currentPassword,
        newPassword: data.newPassword,
      });
      setSuccess(true);
      reset();
      await refreshUser();
      setTimeout(() => {
        router.push('/');
      }, 1500);
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <div className="w-full max-w-lg border border-[var(--hg-line)] bg-white p-4 sm:p-6 lg:p-8">
      <div className="mb-6 border-b border-[var(--hg-line)] pb-4">
        <h2 className="text-base font-bold text-[var(--hg-ink)]">
          Changement de mot de passe
        </h2>
        <p className="mt-1 text-xs text-[var(--hg-muted)]">
          Pour la sécurité de votre compte, votre nouveau mot de passe doit
          contenir au moins 10 caractères.
        </p>
      </div>

      {success && (
        <div
          role="status"
          className="mb-6 flex items-center gap-2 border border-emerald-300 bg-emerald-50 p-4 text-xs font-medium text-emerald-900"
        >
          <CheckCircle2 className="h-4 w-4 text-emerald-600" aria-hidden="true" />
          <span>
            Mot de passe mis à jour avec succès. Redirection vers le tableau de
            bord...
          </span>
        </div>
      )}

      {Boolean(apiError) && (
        <div className="mb-6">
          <StateError
            error={apiError}
            title="Impossible de changer le mot de passe"
          />
        </div>
      )}

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <div>
          <label
            htmlFor="currentPassword"
            className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
          >
            Mot de passe actuel
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
              <Lock className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="currentPassword"
              type="password"
              autoComplete="current-password"
              disabled={isSubmitting}
              {...register('currentPassword')}
              className={`block w-full border bg-white py-2 pl-9 pr-3 text-sm text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                errors.currentPassword
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
          </div>
          {errors.currentPassword && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.currentPassword.message}
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="newPassword"
            className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
          >
            Nouveau mot de passe (min. 10 caractères)
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
              <KeyRound className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="newPassword"
              type="password"
              autoComplete="new-password"
              disabled={isSubmitting}
              {...register('newPassword')}
              className={`block w-full border bg-white py-2 pl-9 pr-3 text-sm text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                errors.newPassword
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
          </div>
          {errors.newPassword && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.newPassword.message}
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="confirmPassword"
            className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
          >
            Confirmer le nouveau mot de passe
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
              <KeyRound className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="confirmPassword"
              type="password"
              autoComplete="new-password"
              disabled={isSubmitting}
              {...register('confirmPassword')}
              className={`block w-full border bg-white py-2 pl-9 pr-3 text-sm text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                errors.confirmPassword
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
          </div>
          {errors.confirmPassword && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.confirmPassword.message}
            </p>
          )}
        </div>

        <div className="pt-2">
          <button
            type="submit"
            disabled={isSubmitting}
            className="flex items-center justify-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-5 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-60"
          >
            {isSubmitting ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                <span>Mise à jour en cours...</span>
              </>
            ) : (
              <span>Enregistrer le nouveau mot de passe</span>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}
