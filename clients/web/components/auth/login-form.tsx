'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useRouter } from 'next/navigation';
import { LogIn, Loader2, ShieldCheck, Lock, User as UserIcon } from 'lucide-react';
import { useAuth } from '@/context/auth-context';
import { StateError } from '@/components/ui/state-error';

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
    <div className="w-full max-w-md border border-slate-300 bg-white p-4 sm:p-8">
      <div className="mb-6 border-b border-slate-200 pb-5">
        <div className="flex items-center gap-2">
          <div className="flex h-9 w-9 items-center justify-center border border-slate-900 bg-slate-900 text-white font-mono font-bold text-sm">
            HG
          </div>
          <div>
            <h2 className="text-lg font-bold text-slate-900">
              Connexion Opérateur
            </h2>
            <p className="text-xs text-slate-500">
              HappiGuest Back-Office & Contrôle d'Accès
            </p>
          </div>
        </div>
      </div>

      {Boolean(apiError) && (
        <div className="mb-6">
          <StateError
            error={apiError}
            title="Échec de connexion"
            onRetry={handleSubmit(onSubmit)}
          />
        </div>
      )}

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <div>
          <label
            htmlFor="username"
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
          >
            Nom d'utilisateur
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-slate-400">
              <UserIcon className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="username"
              type="text"
              autoComplete="username"
              disabled={isSubmitting}
              {...register('username')}
              className={`block w-full border bg-white py-2 pl-9 pr-3 text-sm text-slate-900 placeholder-slate-400 focus:outline-none ${
                errors.username
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-slate-300 focus:border-slate-900'
              }`}
              placeholder="ex: admin, supervisor1, agent2"
            />
          </div>
          {errors.username && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.username.message}
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="password"
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
          >
            Mot de passe
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-slate-400">
              <Lock className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="password"
              type="password"
              autoComplete="current-password"
              disabled={isSubmitting}
              {...register('password')}
              className={`block w-full border bg-white py-2 pl-9 pr-3 text-sm text-slate-900 placeholder-slate-400 focus:outline-none ${
                errors.password
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-slate-300 focus:border-slate-900'
              }`}
              placeholder="••••••••••••"
            />
          </div>
          {errors.password && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.password.message}
            </p>
          )}
        </div>

        <div className="pt-2">
          <button
            type="submit"
            disabled={isSubmitting}
            className="flex w-full items-center justify-center gap-2 border border-slate-900 bg-slate-900 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-slate-800 disabled:opacity-60"
          >
            {isSubmitting ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                <span>Authentification en cours...</span>
              </>
            ) : (
              <>
                <LogIn className="h-4 w-4" aria-hidden="true" />
                <span>Se connecter</span>
              </>
            )}
          </button>
        </div>
      </form>

      <div className="mt-6 border-t border-slate-200 pt-4 text-center">
        <div className="flex items-center justify-center gap-1.5 text-[11px] text-slate-500">
          <ShieldCheck className="h-3.5 w-3.5 text-slate-600" aria-hidden="true" />
          <span>Contrôle d'autorité centralisé par le backend HappiGuest</span>
        </div>
      </div>
    </div>
  );
}
