'use client';

import React, { useState } from 'react';
import { AppHeader } from '@/components/layout/app-header';
import { AppSidebar } from '@/components/layout/app-sidebar';
import { MustChangePasswordBanner } from '@/components/auth/must-change-password-banner';
import { ProtectedRoute } from '@/components/layout/protected-route';
import { UserRole } from '@/types/auth.types';

interface AppLayoutProps {
  children: React.ReactNode;
  allowedRoles?: UserRole[];
}

export function AppLayout({ children, allowedRoles }: AppLayoutProps) {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <ProtectedRoute allowedRoles={allowedRoles}>
      <div className="flex min-h-[100dvh] min-w-0 bg-[var(--hg-surface)] text-[var(--hg-ink)]">
        <a className="hg-skip-link" href="#main-content">Aller au contenu principal</a>
        <AppSidebar
          isOpen={sidebarOpen}
          onClose={() => setSidebarOpen(false)}
        />

        <div className="flex min-w-0 flex-1 flex-col overflow-x-hidden">
          <MustChangePasswordBanner />
          <AppHeader onToggleSidebar={() => setSidebarOpen(true)} />
          <main id="main-content" tabIndex={-1} className="min-w-0 flex-1 p-3 outline-none sm:p-5 lg:p-8">{children}</main>
        </div>
      </div>
    </ProtectedRoute>
  );
}
