'use client';

import React, { useState } from 'react';
import { ShieldX, Loader2, CheckCircle2 } from 'lucide-react';
import { Invitation } from '@/types/invitation.types';
import { refusalsService } from '@/lib/api/refusals.service';
import { IdempotencyKeyManager } from '@/lib/api/idempotency';
import { StateError } from '@/components/ui/state-error';

interface AccessRefusalPanelProps {
  invitation?: Invitation | null;
  unknownQr?: string | null;
  onSuccess: () => void;
  onCancel: () => void;
}

export function AccessRefusalPanel({
  invitation,
  unknownQr,
  onSuccess,
  onCancel,
}: AccessRefusalPanelProps) {
  const [reason, setReason] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [apiError, setApiError] = useState<unknown>(null);
  const [success, setSuccess] = useState(false);
  const [keyManager] = useState(() => new IdempotencyKeyManager());

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!reason.trim()) return;

    setIsSubmitting(true);
    setApiError(null);

    const payload = {
      invitationId: invitation?.id || null,
      qrValue: unknownQr || null,
      reason: reason.trim(),
      deviceId: 'happiguest-web-client',
    };

    const idempotencyKey = keyManager.getKeyForPayload(payload);

    try {
      await refusalsService.recordRefusal(payload, idempotencyKey);
      setSuccess(true);
      setTimeout(() => {
        onSuccess();
      }, 1500);
    } catch (err) {
      setApiError(err);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="border border-rose-300 bg-rose-50/60 p-6">
      <div className="flex items-center gap-2 border-b border-rose-200 pb-3">
        <ShieldX className="h-5 w-5 text-rose-700" aria-hidden="true" />
        <h3 className="text-sm font-bold uppercase tracking-wider text-rose-950">
          Enregistrement officiel d'un refus d'accès
        </h3>
      </div>

      <p className="mt-2 text-xs text-rose-800">
        Cette déclaration sera consignée dans l'audit et comptera dans les
        statistiques de sécurité.
        {invitation && (
          <span className="block mt-1 font-semibold">
            Invitation liée : {invitation.displayName} ({invitation.id})
          </span>
        )}
        {unknownQr && (
          <span className="block mt-1 font-mono text-[11px]">
            Code QR non reconnu : valeur conservée côté serveur sans affichage.
          </span>
        )}
      </p>

      {success && (
        <div
          role="status"
          className="mt-4 flex items-center gap-2 border border-emerald-300 bg-emerald-50 p-3 text-xs text-emerald-900"
        >
          <CheckCircle2 className="h-4 w-4 text-emerald-600" aria-hidden="true" />
          <span>Refus d'accès enregistré et journalisé avec succès.</span>
        </div>
      )}

      {Boolean(apiError) && (
        <div className="mt-4">
          <StateError
            error={apiError}
            title="Échec de l'enregistrement du refus"
          />
        </div>
      )}

      <form onSubmit={handleSubmit} className="mt-4 space-y-4">
        <div>
          <label
            htmlFor="refusalReason"
            className="block text-xs font-semibold uppercase tracking-wider text-rose-950"
          >
            Motif explicite du refus *
          </label>
          <textarea
            id="refusalReason"
            rows={3}
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            disabled={isSubmitting}
            required
            placeholder="ex: Invitation déjà utilisée, comportement hostile, pièce d'identité non conforme, QR falsifié..."
            className="mt-1 block w-full border border-rose-300 bg-white p-2.5 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-rose-700 focus:outline-none"
            autoFocus
          />
        </div>

        <div className="flex flex-col-reverse items-stretch justify-end gap-2 pt-2 sm:flex-row sm:items-center">
          <button
            type="button"
            onClick={onCancel}
            disabled={isSubmitting}
            className="border border-[var(--hg-line)] bg-white px-4 py-2 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-brand-soft)] disabled:opacity-50"
          >
            Annuler
          </button>

          <button
            type="submit"
            disabled={isSubmitting || !reason.trim()}
            className="inline-flex items-center gap-2 border border-rose-700 bg-rose-700 px-5 py-2 text-xs font-semibold uppercase tracking-wider text-white hover:bg-rose-800 disabled:opacity-60"
          >
            {isSubmitting && (
              <Loader2 className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
            )}
            Consigner le refus
          </button>
        </div>
      </form>
    </div>
  );
}
