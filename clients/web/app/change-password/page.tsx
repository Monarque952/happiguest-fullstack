'use client';

import React from 'react';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { ChangePasswordForm } from '@/components/auth/change-password-form';

export default function ChangePasswordPage() {
  return (
    <AppLayout>
      <PageHeader
        title="Sécurité & Mot de Passe"
        description="Mise à jour de votre mot de passe d'authentification opérateur."
        backHref="/"
        backLabel="Tableau de bord"
      />

      <div className="mt-6 flex justify-center">
        <ChangePasswordForm />
      </div>
    </AppLayout>
  );
}
