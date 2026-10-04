'use client';

import React, { useEffect } from 'react';
import { useRouter, usePathname } from 'next/navigation';
import { useAuth } from '@/context/auth-context';
import { UserRole } from '@/types/auth.types';
import { StateLoading } from '@/components/ui/state-loading';

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRoles?: UserRole[];
}

export function ProtectedRoute({
  children,
  allowedRoles,
}: ProtectedRouteProps) {
  const { user, isAuthenticated, isLoading, mustChangePassword, hasRole } =
    useAuth();
  const router = useRouter();
  const pathname = usePathname();

  useEffect(() => {
    if (isLoading) return;

    if (!isAuthenticated) {
      router.replace('/login');
      return;
    }

    if (mustChangePassword && pathname !== '/change-password') {
      router.replace('/change-password');
      return;
    }

    if (allowedRoles && !hasRole(allowedRoles)) {
      router.replace('/403');
    }
  }, [
    isAuthenticated,
    isLoading,
    mustChangePassword,
    pathname,
    allowedRoles,
    hasRole,
    router,
  ]);

  if (isLoading) {
    return (
      <div className="flex h-screen items-center justify-center bg-[var(--hg-surface)]">
        <StateLoading message="Vérification des droits d'accès..." />
      </div>
    );
  }

  if (!isAuthenticated) {
    return null;
  }

  if (mustChangePassword && pathname !== '/change-password') {
    return null;
  }

  if (allowedRoles && !hasRole(allowedRoles)) {
    return null;
  }

  return <>{children}</>;
}
