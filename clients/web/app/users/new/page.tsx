'use client';

import React from 'react';
import { useRouter } from 'next/navigation';
import { useQueryClient } from '@tanstack/react-query';
import { usersService } from '@/lib/api/users.service';
import { CreateUserRequest } from '@/types/auth.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { UserForm } from '@/components/users/user-form';

export default function NewUserPage() {
  const router = useRouter();
  const queryClient = useQueryClient();

  const handleCreate = async (payload: any) => {
    await usersService.createUser(payload as CreateUserRequest);
    queryClient.invalidateQueries({ queryKey: ['users'] });
    router.push('/users');
  };

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title="Créer un Utilisateur"
        description="Ajout d'un nouvel opérateur avec nom d'utilisateur, mot de passe initial et rôle."
        backHref="/users"
        backLabel="Retour aux utilisateurs"
      />

      <div className="mt-6 max-w-xl">
        <UserForm onSubmit={handleCreate} />
      </div>
    </AppLayout>
  );
}
