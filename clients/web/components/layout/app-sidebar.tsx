'use client';

import React from 'react';
import Image from 'next/image';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import {
  LayoutDashboard,
  QrCode,
  Mail,
  Grid3X3,
  CheckSquare,
  FileText,
  Users,
  User,
  KeyRound,
  X,
  Shield,
  Building2,
  Ban,
} from 'lucide-react';
import { useAuth } from '@/context/auth-context';
import { UserRole } from '@/types/auth.types';

interface AppSidebarProps {
  isOpen?: boolean;
  onClose?: () => void;
}

interface NavItem {
  label: string;
  href: string;
  icon: React.ComponentType<{ className?: string; 'aria-hidden'?: boolean | 'true' | 'false' }>;
  roles?: UserRole[];
}

const NAV_ITEMS: NavItem[] = [
  {
    label: 'Tableau de bord',
    href: '/',
    icon: LayoutDashboard,
  },
  {
    label: 'Contrôle & Scanner QR',
    href: '/checkins/control',
    icon: QrCode,
  },
  {
    label: 'Invitations',
    href: '/invitations',
    icon: Mail,
  },
  {
    label: 'Tables',
    href: '/tables',
    icon: Grid3X3,
  },
  {
    label: 'Historique des passages',
    href: '/checkins',
    icon: CheckSquare,
  },
  {
    label: "Journal d'audit",
    href: '/audit',
    icon: FileText,
    roles: ['SUPERVISOR', 'ADMIN'],
  },
  {
    label: 'Organisations',
    href: '/organizations',
    icon: Building2,
    roles: ['ADMIN'],
  },
  {
    label: "Refus d'accès",
    href: '/access-refusals',
    icon: Ban,
    roles: ['SUPERVISOR', 'ADMIN'],
  },
  {
    label: 'Utilisateurs',
    href: '/users',
    icon: Users,
    roles: ['ADMIN'],
  },
  {
    label: 'Mon profil',
    href: '/profile',
    icon: User,
  },
  {
    label: 'Changer mot de passe',
    href: '/change-password',
    icon: KeyRound,
  },
];

export function AppSidebar({ isOpen = false, onClose }: AppSidebarProps) {
  const pathname = usePathname();
  const { user, hasRole } = useAuth();

  const filteredItems = NAV_ITEMS.filter((item) => {
    if (!item.roles) return true;
    return hasRole(item.roles);
  });

  const sidebarContent = (
    <div data-testid="operations-sidebar" className="flex h-full flex-col justify-between border-r border-[var(--hg-line)] bg-[var(--hg-surface-raised)] text-[var(--hg-ink)]">
      <div className="flex flex-col">
        <div className="flex h-16 items-center justify-between border-b border-[var(--hg-line)] px-5">
          <div className="flex items-center gap-2.5">
            <Image src="/icon.svg" alt="HappiGuest" width={32} height={32} className="h-8 w-8 rounded-full" />
            <div className="flex flex-col">
              <span className="text-sm font-bold tracking-tight text-[var(--hg-ink)]">
                HappiGuest
              </span>
              <span className="text-[10px] uppercase tracking-[0.16em] text-[var(--hg-muted)]">
                Opérations terrain
              </span>
            </div>
          </div>
          {onClose && (
            <button
              type="button"
              onClick={onClose}
              className="p-1 text-[var(--hg-muted)] hover:text-white md:hidden"
              aria-label="Fermer le menu"
            >
              <X className="h-5 w-5" aria-hidden="true" />
            </button>
          )}
        </div>

        <nav aria-label="Navigation opérations" className="flex flex-col gap-2 p-4">
          {filteredItems.map((item) => {
            const Icon = item.icon;
            const isActive =
              item.href === '/'
                ? pathname === '/'
                : pathname === item.href || pathname.startsWith(`${item.href}/`);

            return (
              <Link
                key={item.href}
                href={item.href}
                onClick={onClose}
                aria-current={isActive ? 'page' : undefined}
                className={`flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-semibold transition-colors ${
                  isActive
                    ? 'bg-[var(--hg-brand)] text-white shadow-sm'
                    : 'text-[var(--hg-muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]'
                }`}
              >
                <Icon
                  className={`h-4 w-4 shrink-0 ${
                    isActive ? 'text-white' : 'text-[var(--hg-brand)]'
                  }`}
                  aria-hidden="true"
                />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>
      </div>

      <div className="border-t border-[var(--hg-line)] p-4">
        {user && (
          <div className="flex items-center gap-3 text-xs">
            <Shield className="h-4 w-4 text-[var(--hg-brand)]" aria-hidden="true" />
            <div className="flex flex-col overflow-hidden">
              <span className="truncate font-semibold text-[var(--hg-ink)]">
                {user.displayName}
              </span>
              <span className="font-mono text-[10px] text-[var(--hg-muted)]">
                Rôle : {user.role}
              </span>
            </div>
          </div>
        )}
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop sidebar */}
      <aside className="hidden w-64 shrink-0 md:block">{sidebarContent}</aside>

      {/* Mobile drawer overlay */}
      {isOpen && (
        <div className="fixed inset-0 z-50 flex md:hidden">
          <div
            className="fixed inset-0 bg-[var(--hg-ink)]/60"
            onClick={onClose}
            aria-hidden="true"
          />
          <div className="relative flex w-[min(18rem,calc(100vw-2.5rem))] max-w-full flex-1 flex-col">
            {sidebarContent}
          </div>
        </div>
      )}
    </>
  );
}
