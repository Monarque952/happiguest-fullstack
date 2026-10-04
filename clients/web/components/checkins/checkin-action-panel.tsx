'use client';

import React, { useState } from 'react';
import {
  CheckCircle,
  UserCheck,
  ShieldAlert,
  Ban,
  Loader2,
  Users,
  Grid3X3,
  AlertTriangle,
} from 'lucide-react';
import { Invitation } from '@/types/invitation.types';
import { CheckInResponse } from '@/types/checkin.types';
import { checkinsService } from '@/lib/api/checkins.service';
import { IdempotencyKeyManager } from '@/lib/api/idempotency';
import { StatusBadge } from '@/components/ui/status-badge';
import { StateError } from '@/components/ui/state-error';

interface CheckinActionPanelProps {
  invitation: Invitation;
  onSuccess: (response: CheckInResponse) => void;
  onRefuseAccess: (invitation: Invitation) => void;
  onReset: () => void;
}

export function CheckinActionPanel({
  invitation,
  onSuccess,
  onRefuseAccess,
  onReset,
}: CheckinActionPanelProps) {
  const [persons, setPersons] = useState(
    invitation.remainingCount > 0 ? 1 : 0
  );
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [apiError, setApiError] = useState<unknown>(null);
  const [keyManager] = useState(() => new IdempotencyKeyManager());

  const isBlocked = invitation.status === 'BLOCKED';
  const isCancelled = invitation.status === 'CANCELLED';
  const isFullyUsed = invitation.remainingCount <= 0;
  const canAdmit = !isBlocked && !isCancelled && !isFullyUsed;

  const handlePerformCheckIn = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    if (!canAdmit || persons < 1) return;

    setIsSubmitting(true);
    setApiError(null);

    const payload = {
      invitationId: invitation.id,
      persons: Number(persons),
      deviceId: 'happiguest-web-checkin',
    };

    // Idempotency management: same key on retry with same payload; new key on change
    const idempotencyKey = keyManager.getKeyForPayload(payload);

    try {
      const result = await checkinsService.recordCheckIn(payload, idempotencyKey);
      onSuccess(result);
    } catch (err) {
      setApiError(err);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="border border-[var(--hg-line)] bg-white p-6">
      {/* Header Info */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between border-b border-[var(--hg-line)] pb-4">
        <div>
          <div className="flex items-center gap-2">
            <h3 className="text-base font-bold text-[var(--hg-ink)]">
              {invitation.displayName}
            </h3>
            <StatusBadge status={invitation.status} />
          </div>
          <p className="mt-1 font-mono text-xs text-[var(--hg-muted)]">
            Type: {invitation.type} · ID: {invitation.id}
          </p>
        </div>

        <button
          type="button"
          onClick={onReset}
          className="border border-[var(--hg-line)] bg-white px-3 py-1 text-xs font-medium text-[var(--hg-muted)] hover:bg-[var(--hg-surface)]"
        >
          Nouveau scan
        </button>
      </div>

      {Boolean(apiError) && (
        <div className="mt-4">
          <StateError
            error={apiError}
            title="Échec de l'admission"
            onRetry={() => handlePerformCheckIn()}
          />
        </div>
      )}

      {/* Capacity & Table stats */}
      <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="border border-[var(--hg-line)] p-3 bg-[var(--hg-surface)]">
          <span className="text-[11px] font-semibold uppercase text-[var(--hg-muted)]">
            Places restantes
          </span>
          <div className="mt-1 font-mono text-2xl font-bold text-[var(--hg-ink)]">
            {invitation.remainingCount}{' '}
            <span className="text-xs font-normal text-[var(--hg-muted)]">
              / {invitation.capacity}
            </span>
          </div>
        </div>

        <div className="border border-[var(--hg-line)] p-3 bg-[var(--hg-surface)]">
          <span className="text-[11px] font-semibold uppercase text-[var(--hg-muted)]">
            Déjà admises
          </span>
          <div className="mt-1 font-mono text-2xl font-bold text-[var(--hg-ink)]">
            {invitation.admittedCount} pers.
          </div>
        </div>

        <div className="border border-[var(--hg-line)] p-3 bg-[var(--hg-surface)]">
          <span className="text-[11px] font-semibold uppercase text-[var(--hg-muted)]">
            Table assignée
          </span>
          <div className="mt-1 text-xs font-semibold text-[var(--hg-ink)] flex items-center gap-1.5">
            <Grid3X3 className="h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
            <span>{invitation.tableName || 'Placement libre'}</span>
          </div>
        </div>
      </div>

      {/* Guest names */}
      {invitation.guests && invitation.guests.length > 0 && (
        <div className="mt-4 border border-[var(--hg-line)] p-3">
          <span className="text-[11px] font-semibold uppercase text-[var(--hg-muted)]">
            Invités nominatifs :
          </span>
          <div className="mt-1 flex flex-wrap gap-2 text-xs text-[var(--hg-ink)]">
            {invitation.guests.map((g) => (
              <span
                key={g.id}
                className="border border-[var(--hg-line)] bg-[var(--hg-brand-soft)] px-2 py-0.5"
              >
                {g.name}
              </span>
            ))}
          </div>
        </div>
      )}

      {/* Status Warning if not active */}
      {!canAdmit && (
        <div
          role="alert"
          className="mt-4 border border-rose-300 bg-rose-50 p-4 text-xs text-rose-900"
        >
          <div className="flex items-center gap-2 font-bold">
            <AlertTriangle className="h-4 w-4 text-rose-700" aria-hidden="true" />
            <span>Admission interdite pour cette invitation :</span>
          </div>
          <p className="mt-1 text-rose-800">
            {isCancelled &&
              "Cette invitation a été annulée de façon permanente. L'accès est strictement refusé."}
            {isBlocked &&
              "Cette invitation est actuellement bloquée par un superviseur. L'accès est refusé."}
            {isFullyUsed &&
              "La totalité de la capacité de cette invitation a déjà été admise lors de passages antérieurs."}
          </p>
        </div>
      )}

      {/* Admission Form */}
      <div className="mt-6 border-t border-[var(--hg-line)] pt-5">
        <form onSubmit={handlePerformCheckIn} className="space-y-4">
          <div>
            <label
              htmlFor="personsToAdmit"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Nombre de personnes à admettre maintenant *
            </label>
            <div className="mt-1.5 flex items-center gap-3">
              <input
                id="personsToAdmit"
                type="number"
                min={1}
                max={invitation.remainingCount || 1}
                value={persons}
                onChange={(e) => setPersons(Number(e.target.value))}
                disabled={!canAdmit || isSubmitting}
                className="w-28 border border-[var(--hg-line)] bg-white px-3 py-2 text-sm font-mono font-bold text-[var(--hg-ink)] focus:border-[var(--hg-brand)] focus:outline-none disabled:opacity-50"
              />
              <span className="text-xs text-[var(--hg-muted)]">
                (Maximum autorisé : {invitation.remainingCount} personne
                {invitation.remainingCount > 1 ? 's' : ''})
              </span>
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 pt-3">
            <button
              type="button"
              onClick={() => onRefuseAccess(invitation)}
              className="border border-rose-300 bg-rose-50 px-4 py-2 text-xs font-medium text-rose-800 hover:bg-rose-100"
            >
              Enregistrer un refus d'accès
            </button>

            <button
              type="submit"
              disabled={!canAdmit || isSubmitting || persons < 1}
              className="inline-flex min-h-11 w-full items-center justify-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-6 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-50 sm:w-auto"
            >
              {isSubmitting ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                  <span>Validation du passage...</span>
                </>
              ) : (
                <>
                  <UserCheck className="h-4 w-4" aria-hidden="true" />
                  <span>Valider l'admission ({persons} pers.)</span>
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
