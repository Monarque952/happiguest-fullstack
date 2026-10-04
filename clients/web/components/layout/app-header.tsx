'use client';

import React from 'react';
import Image from 'next/image';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
  LogOut,
  Calendar,
  User as UserIcon,
  Shield,
  Menu,
} from 'lucide-react';
import { useAuth } from '@/context/auth-context';
import { useEvent } from '@/context/event-context';
import { StatusBadge } from '@/components/ui/status-badge';
import { getOperationalEvents } from '@/lib/event-context-state';

interface AppHeaderProps {
  onToggleSidebar?: () => void;
}

export function AppHeader({ onToggleSidebar }: AppHeaderProps) {
  const { user, logout } = useAuth();
  const {
    currentEvent,
    events,
    eventsError,
    isLoadingEvents,
    refreshEvents,
    setCurrentEventId,
  } = useEvent();
  const router = useRouter();
  const operationalEvents = getOperationalEvents(events);

  const handleLogout = async () => {
    await logout();
    router.push('/login');
  };

  return (
    <header className="sticky top-0 z-30 flex min-h-16 w-full min-w-0 items-center justify-between gap-3 border-b border-[var(--hg-line)] bg-[var(--hg-surface-raised)]/95 px-3 py-2 backdrop-blur sm:px-6">
      <div className="flex min-w-0 items-center gap-2 sm:gap-3">
        <button
          type="button"
          onClick={onToggleSidebar}
          className="grid min-h-11 min-w-11 place-items-center rounded-lg text-[var(--hg-muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)] md:hidden"
          aria-label="Ouvrir le menu"
        >
          <Menu className="h-5 w-5" aria-hidden="true" />
        </button>

        <div className="flex items-center gap-2">
          <Link
            href="/"
            className="flex items-center gap-2 text-sm font-bold tracking-tight text-[var(--hg-ink)]"
          >
            <Image src="/icon.svg" alt="" width={28} height={28} className="h-7 w-7" />
            <span className="hidden sm:inline">HappiGuest</span>
          </Link>
          <span className="hidden font-mono text-xs text-[var(--hg-line)] sm:inline">
            /
          </span>
          <span className="hidden text-xs text-[var(--hg-muted)] sm:inline">
            Portail Web Officiel
          </span>
        </div>
      </div>

      <div className="flex min-w-0 items-center justify-end gap-2 sm:gap-4">
        {/* Event selector */}
        {operationalEvents.length > 0 ? (
          <div className="flex min-w-0 max-w-[48vw] items-center gap-2 rounded-xl border border-[var(--hg-line)] bg-[var(--hg-brand-soft)] px-2.5 py-1.5 text-xs sm:max-w-none">
            <Calendar className="h-3.5 w-3.5 text-[var(--hg-brand)]" aria-hidden="true" />
            <label htmlFor="event-selector" className="sr-only">
              Événement actif
            </label>
            <select
              id="event-selector"
              value={currentEvent?.eventId || ''}
              onChange={(e) => setCurrentEventId(e.target.value || null)}
              className="min-w-0 max-w-[35vw] bg-transparent font-medium text-[var(--hg-ink)] outline-none sm:max-w-none"
            >
              {operationalEvents.map((ev) => (
                <option key={ev.id} value={ev.eventId}>
                  {ev.eventName} ({ev.role})
                </option>
              ))}
            </select>
          </div>
        ) : (
          <div className="hidden items-center gap-1.5 text-xs text-[var(--hg-muted)] md:flex">
            <Calendar className="h-3.5 w-3.5 text-[var(--hg-brand)]" aria-hidden="true" />
            <span>Événement par défaut</span>
          </div>
        )}

        {Boolean(eventsError) && (
          <button
            type="button"
            onClick={() => void refreshEvents()}
            disabled={isLoadingEvents}
            className="hidden items-center gap-2 rounded-lg border border-amber-300 bg-amber-50 px-2.5 py-1 text-xs text-amber-900 hover:bg-amber-100 disabled:opacity-60 sm:flex"
            title="Les données affichées sont les dernières données connues"
          >
            <span aria-hidden="true">!</span>
            <span>{isLoadingEvents ? 'Actualisation…' : 'Réessayer les événements'}</span>
          </button>
        )}

        {/* User info */}
        {user && (
          <div className="flex min-w-0 items-center gap-2 sm:gap-3">
            <Link
              href="/profile"
              className="flex items-center gap-2 border-l border-[var(--hg-line)] pl-3 text-left hover:opacity-80"
              title="Voir mon profil"
            >
              <div className="hidden flex-col items-end text-xs sm:flex">
                <span className="max-w-[8rem] truncate font-semibold text-[var(--hg-ink)]">
                  {user.displayName}
                </span>
                <span className="font-mono text-[10px] text-[var(--hg-muted)]">
                  @{user.username}
                </span>
              </div>
              <div className="flex h-8 w-8 items-center justify-center rounded-full border border-[var(--hg-line)] bg-[var(--hg-brand-soft)] text-[var(--hg-brand)]">
                <UserIcon className="h-3.5 w-3.5" aria-hidden="true" />
              </div>
            </Link>

            <span className="hidden sm:inline">
              <StatusBadge status={user.role} />
            </span>

            <button
              type="button"
              onClick={handleLogout}
              className="grid min-h-10 min-w-10 place-items-center rounded-lg border border-[var(--hg-line)] text-[var(--hg-muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
              title="Se déconnecter"
              aria-label="Se déconnecter"
            >
              <LogOut className="h-4 w-4" aria-hidden="true" />
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
