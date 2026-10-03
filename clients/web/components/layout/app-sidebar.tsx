'use client';

import React from 'react';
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
    <div className="flex h-full flex-col justify-between border-r border-slate-200 bg-slate-900 text-slate-100">
      <div className="flex flex-col">
        <div className="flex h-16 items-center justify-between border-b border-slate-800 px-5">
          <div className="flex items-center gap-2.5">
            <span className="flex h-8 w-8 items-center justify-center border border-white font-mono text-sm font-bold text-white">
              HG
            </span>
            <div className="flex flex-col">
              <span className="text-sm font-bold tracking-tight text-white">
                HappiGuest
              </span>
              <span className="text-[10px] uppercase tracking-wider text-slate-400">
                Back-Office Web
              </span>
            </div>
          </div>
          {onClose && (
            <button
              type="button"
              onClick={onClose}
              className="p-1 text-slate-400 hover:text-white md:hidden"
              aria-label="Fermer le menu"
            >
              <X className="h-5 w-5" aria-hidden="true" />
            </button>
          )}
        </div>

        <nav className="flex flex-col gap-1 p-3">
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
                className={`flex items-center gap-3 px-3 py-2.5 text-xs font-medium transition-colors ${
                  isActive
                    ? 'border-l-2 border-white bg-slate-800 text-white'
                    : 'text-slate-300 hover:bg-slate-800/60 hover:text-white'
                }`}
              >
                <Icon
                  className={`h-4 w-4 shrink-0 ${
                    isActive ? 'text-white' : 'text-slate-400'
                  }`}
                  aria-hidden="true"
                />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>
      </div>

      <div className="border-t border-slate-800 p-4">
        {user && (
          <div className="flex items-center gap-3 text-xs">
            <Shield className="h-4 w-4 text-slate-400" aria-hidden="true" />
            <div className="flex flex-col overflow-hidden">
              <span className="truncate font-semibold text-white">
                {user.displayName}
              </span>
              <span className="font-mono text-[10px] text-slate-400">
                Rôle serveur : {user.role}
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
            className="fixed inset-0 bg-slate-900/60"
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
