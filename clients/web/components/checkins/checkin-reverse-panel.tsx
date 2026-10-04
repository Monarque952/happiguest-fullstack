'use client';

import React, { useState } from 'react';
import { RotateCcw, Loader2 } from 'lucide-react';
import { CheckInHistory } from '@/types/checkin.types';
import { StateError } from '@/components/ui/state-error';

interface CheckinReversePanelProps {
  checkin: CheckInHistory;
  onConfirmReverse: (reason: string) => Promise<void>;
  onCancel: () => void;
  isLoading?: boolean;
}

export function CheckinReversePanel({
  checkin,
  onConfirmReverse,
  onCancel,
  isLoading = false,
}: CheckinReversePanelProps) {
  const [reason, setReason] = useState('');
  const [apiError, setApiError] = useState<unknown>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!reason.trim()) return;
    setApiError(null);
    try {
      await onConfirmReverse(reason.trim());
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <div className="border border-amber-300 bg-amber-50/60 p-5">
      <div className="flex items-center gap-2 border-b border-amber-200 pb-3">
        <RotateCcw className="h-4 w-4 text-amber-700" aria-hidden="true" />
        <h3 className="text-xs font-bold uppercase tracking-wider text-amber-950">
          Annulation de passage (Reverse Check-in)
        </h3>
      </div>

      <p className="mt-2 text-xs text-amber-900">
        Vous vous apprêtez à annuler le passage de{' '}
        <strong>{checkin.persons} personne(s)</strong> pour l'invitation{' '}
        <strong>{checkin.invitationName || checkin.invitationId}</strong>. La ligne
        d'origine sera conservée en audit et le compteur de l'invitation sera
        recalculé.
      </p>

      {Boolean(apiError) && (
        <div className="mt-3">
          <StateError
            error={apiError}
            title="Échec de l'annulation du passage"
          />
        </div>
      )}

      <form onSubmit={handleSubmit} className="mt-4 space-y-3">
        <div>
          <label
            htmlFor="reverseReason"
            className="block text-xs font-semibold uppercase tracking-wider text-amber-950"
          >
            Motif de l'annulation *
          </label>
          <input
            id="reverseReason"
            type="text"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            disabled={isLoading}
            required
            placeholder="ex: Erreur de saisie opérateur, personne ressortie..."
            className="mt-1 block w-full border border-amber-300 bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-amber-700 focus:outline-none"
            autoFocus
          />
        </div>

        <div className="flex flex-col-reverse items-stretch justify-end gap-2 pt-2 sm:flex-row sm:items-center">
          <button
            type="button"
            onClick={onCancel}
            disabled={isLoading}
            className="border border-[var(--hg-line)] bg-white px-4 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-brand-soft)] disabled:opacity-50"
          >
            Abandonner
          </button>
          <button
            type="submit"
            disabled={isLoading || !reason.trim()}
            className="inline-flex items-center gap-1.5 border border-amber-800 bg-amber-800 px-4 py-1.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-amber-900 disabled:opacity-60"
          >
            {isLoading && (
              <Loader2 className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
            )}
            Confirmer le reverse
          </button>
        </div>
      </form>
    </div>
  );
}
