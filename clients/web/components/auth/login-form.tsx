'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useRouter } from 'next/navigation';
import { LogIn, Loader2, ShieldCheck, Lock, User as UserIcon } from 'lucide-react';
import { useAuth } from '@/context/auth-context';
import { StateError } from '@/components/ui/state-error';
import { LoginShell } from '@/components/auth/login-shell';

const loginSchema = z.object({
  username: z.string().min(1, "Le nom d'utilisateur est requis"),
  password: z.string().min(1, 'Le mot de passe est requis'),
});

type LoginFormData = z.infer<typeof loginSchema>;

export function LoginForm() {
  const { login } = useAuth();
  const router = useRouter();
  const [apiError, setApiError] = useState<unknown>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      username: '',
      password: '',
    },
  });

  const onSubmit = async (data: LoginFormData) => {
    setApiError(null);
    try {
      await login({
        username: data.username.trim(),
        password: data.password,
        deviceId: 'happiguest-web-client',
      });
      router.push('/');
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <LoginShell
      eyebrow="Espace opérations"
      title="Accueillez chaque invité avec le bon contexte."
      description="Retrouvez les informations utiles au contrôle d'accès et au suivi de l'accueil terrain, au même endroit."
    >
      <div className="max-w-md">
        <div className="mb-9">
          <div className="mb-4 flex items-center gap-2 text-[11px] font-semibold uppercase tracking-[0.2em] text-[var(--hg-violet)]">
            <span className="size-2 rounded-full bg-[var(--hg-violet)]" aria-hidden="true" />
            Connexion sécurisée
          </div>
          <h2 className="text-3xl font-semibold tracking-[-0.035em] text-[var(--hg-ink)] sm:text-4xl">
            Opérations et accueil terrain
          </h2>
          <p className="mt-4 max-w-md text-sm leading-6 text-[var(--hg-muted)] sm:text-base">
            Connectez-vous pour retrouver les invités attendus et enregistrer les arrivées en temps réel.
          </p>
        </div>

        {Boolean(apiError) && (
          <div className="mb-7">
            <StateError
              error={apiError}
              title="Échec de connexion"
              onRetry={handleSubmit(onSubmit)}
            />
          </div>
        )}

        <form method="post" onSubmit={handleSubmit(onSubmit)} className="space-y-6" noValidate>
          <div>
            <label
              htmlFor="username"
              className="block text-sm font-semibold text-[var(--hg-ink)]"
            >
              Nom d'utilisateur
            </label>
            <div className="relative mt-2">
              <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-4 text-[var(--hg-muted)]">
                <UserIcon className="h-4 w-4" aria-hidden="true" />
              </span>
              <input
                id="username"
                type="text"
                autoComplete="username"
                disabled={isSubmitting}
                aria-invalid={Boolean(errors.username)}
                aria-describedby={errors.username ? 'username-error' : undefined}
                {...register('username')}
                className={`block min-h-13 w-full rounded-xl border bg-white pl-11 pr-4 text-base text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none focus:ring-4 focus:ring-[var(--hg-violet)]/12 ${
                  errors.username
                    ? 'border-rose-500 focus:border-rose-600'
                    : 'border-[var(--hg-line)] focus:border-[var(--hg-violet)]'
                }`}
                placeholder="Votre identifiant"
              />
            </div>
            {errors.username && (
              <p id="username-error" className="mt-2 text-sm text-rose-600">
                {errors.username.message}
              </p>
            )}
          </div>

          <div>
            <label
              htmlFor="password"
              className="block text-sm font-semibold text-[var(--hg-ink)]"
            >
              Mot de passe
            </label>
            <div className="relative mt-2">
              <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-4 text-[var(--hg-muted)]">
                <Lock className="h-4 w-4" aria-hidden="true" />
              </span>
              <input
                id="password"
                type="password"
                autoComplete="current-password"
                disabled={isSubmitting}
                aria-invalid={Boolean(errors.password)}
                aria-describedby={errors.password ? 'password-error' : undefined}
                {...register('password')}
                className={`block min-h-13 w-full rounded-xl border bg-white pl-11 pr-4 text-base text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none focus:ring-4 focus:ring-[var(--hg-violet)]/12 ${
                  errors.password
                    ? 'border-rose-500 focus:border-rose-600'
                    : 'border-[var(--hg-line)] focus:border-[var(--hg-violet)]'
                }`}
                placeholder="Votre mot de passe"
              />
            </div>
            {errors.password && (
              <p id="password-error" className="mt-2 text-sm text-rose-600">
                {errors.password.message}
              </p>
            )}
          </div>

          <button
            type="submit"
            disabled={isSubmitting}
            className="flex min-h-13 w-full items-center justify-center gap-2 rounded-xl bg-[var(--hg-violet)] px-5 text-sm font-semibold text-white transition-colors hover:bg-[var(--hg-violet-dark)] focus:outline-none focus:ring-4 focus:ring-[var(--hg-violet)]/20 disabled:pointer-events-none disabled:opacity-60"
          >
            {isSubmitting ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                <span>Authentification en cours…</span>
              </>
            ) : (
              <>
                <LogIn className="h-4 w-4" aria-hidden="true" />
                <span>Se connecter</span>
              </>
            )}
          </button>
        </form>

        <div className="mt-8 flex items-start gap-3 border-t border-[var(--hg-line)] pt-5 text-xs leading-5 text-[var(--hg-muted)]">
          <ShieldCheck className="mt-0.5 h-4 w-4 shrink-0 text-[var(--hg-success)]" aria-hidden="true" />
          <span>Vos droits d'accès sont vérifiés par le backend HappiGuest.</span>
        </div>
      </div>
    </LoginShell>
  );
}
