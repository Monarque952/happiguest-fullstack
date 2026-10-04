'use client';

import React from 'react';
import Link from 'next/link';
import { User, Shield, Calendar, KeyRound, Clock, CheckCircle } from 'lucide-react';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { StatusBadge } from '@/components/ui/status-badge';
import { useAuth } from '@/context/auth-context';
import { useEvent } from '@/context/event-context';

export default function ProfilePage() {
  const { user } = useAuth();
  const { events, currentEvent, setCurrentEventId } = useEvent();

  return (
    <AppLayout>
      <PageHeader
        title="Mon Profil Opérateur"
        description="Informations de votre compte, rôle système et événements autorisés."
        backHref="/"
        backLabel="Tableau de bord"
        actions={
          <Link
            href="/change-password"
            className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-3.5 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] sm:w-auto"
          >
            <KeyRound className="h-3.5 w-3.5" aria-hidden="true" />
            Modifier mon mot de passe
          </Link>
        }
      />

      <div className="mt-6 max-w-3xl space-y-6">
        {/* User Identity Panel */}
        {user && (
          <div className="border border-[var(--hg-line)] bg-white p-6">
            <div className="flex items-center gap-3 border-b border-[var(--hg-line)] pb-4">
              <div className="flex h-12 w-12 items-center justify-center border border-[var(--hg-line)] bg-[var(--hg-brand-soft)] text-[var(--hg-ink)]">
                <User className="h-6 w-6" aria-hidden="true" />
              </div>
              <div>
                <h2 className="text-base font-bold text-[var(--hg-ink)]">
                  {user.displayName}
                </h2>
                <p className="font-mono text-xs text-[var(--hg-muted)]">
                  Identifiant : @{user.username} · ID : {user.id}
                </p>
              </div>
            </div>

            <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-3 text-xs">
              <div>
                <span className="font-semibold text-[var(--hg-muted)] uppercase tracking-wider">
                  Rôle Système :
                </span>
                <div className="mt-1">
                  <StatusBadge status={user.role} />
                </div>
              </div>

              <div>
                <span className="font-semibold text-[var(--hg-muted)] uppercase tracking-wider">
                  État du compte :
                </span>
                <div className="mt-1 font-medium text-emerald-800">
                  {user.active ? 'Actif & Opérationnel' : 'Désactivé'}
                </div>
              </div>

              <div>
                <span className="font-semibold text-[var(--hg-muted)] uppercase tracking-wider">
                  Politique mot de passe :
                </span>
                <div className="mt-1">
                  {user.mustChangePassword ? (
                    <span className="text-amber-800 font-semibold">
                      Changement obligatoire requis
                    </span>
                  ) : (
                    <span className="text-[var(--hg-ink)]">À jour</span>
                  )}
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Event Memberships List */}
        <div className="border border-[var(--hg-line)] bg-white">
          <div className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] px-6 py-3.5">
            <h3 className="text-xs font-bold uppercase tracking-wider text-[var(--hg-ink)] flex items-center gap-2">
              <Calendar className="h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
              <span>
                Adhésions Événementielles ({events?.length || 0})
              </span>
            </h3>
          </div>

          {events && events.length > 0 ? (
            <div className="divide-y divide-[var(--hg-line)] text-xs">
              {events.map((membership) => {
                const isSelected = currentEvent?.eventId === membership.eventId;

                return (
                  <div
                    key={membership.id}
                    className="flex flex-col gap-2 p-5 sm:flex-row sm:items-center sm:justify-between hover:bg-[var(--hg-surface)]"
                  >
                    <div>
                      <div className="flex items-center gap-2">
                        <span className="font-semibold text-[var(--hg-ink)] text-sm">
                          {membership.eventName}
                        </span>
                        <StatusBadge status={membership.status} />
                        {isSelected && (
                          <span className="border border-[var(--hg-brand)] bg-[var(--hg-ink)] text-white font-mono text-[10px] px-1.5 py-0.5">
                            Actif
                          </span>
                        )}
                      </div>
                      <div className="mt-1 flex items-center gap-3 text-[var(--hg-muted)] font-mono text-[11px]">
                        <span>Rôle événementiel : {membership.role}</span>
                        <span>·</span>
                        <span>ID Événement : {membership.eventId.slice(0, 8)}…</span>
                      </div>
                    </div>

                    {!isSelected && membership.status === 'ACTIVE' && (
                      <button
                        type="button"
                        onClick={() => setCurrentEventId(membership.eventId)}
                        className="border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-brand-soft)]"
                      >
                        Sélectionner comme contexte
                      </button>
                    )}
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="p-6 text-center text-xs text-[var(--hg-muted)]">
              Aucune adhésion événementielle explicite attribuée à ce compte. Le
              serveur applique le contexte par défaut.
            </div>
          )}
        </div>
      </div>
    </AppLayout>
  );
}
