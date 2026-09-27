'use client';

import React from 'react';
import Link from 'next/link';
import { KeyRound, ArrowRight } from 'lucide-react';
import { useAuth } from '@/context/auth-context';

export function MustChangePasswordBanner() {
  const { mustChangePassword } = useAuth();

  if (!mustChangePassword) return null;

  return (
    <div
      role="alert"
      className="flex items-center justify-between border-b border-amber-300 bg-amber-100 px-6 py-2.5 text-xs text-amber-950"
    >
      <div className="flex items-center gap-2 font-medium">
        <KeyRound className="h-4 w-4 text-amber-800" aria-hidden="true" />
        <span>
          Changement de mot de passe obligatoire requis par la politique de
          sécurité.
        </span>
      </div>
      <Link
        href="/change-password"
        className="inline-flex items-center gap-1 font-semibold underline hover:text-amber-900"
      >
        Mettre à jour maintenant
        <ArrowRight className="h-3 w-3" aria-hidden="true" />
      </Link>
    </div>
  );
}
