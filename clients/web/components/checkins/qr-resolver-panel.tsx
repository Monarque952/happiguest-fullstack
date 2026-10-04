'use client';

import React, { useRef, useState } from 'react';
import { QrCode, Search, Loader2 } from 'lucide-react';
import { invitationsService } from '@/lib/api/invitations.service';
import { Invitation } from '@/types/invitation.types';
import { StateError } from '@/components/ui/state-error';
import { QrCameraScanner } from './qr-camera-scanner';

interface QrResolverPanelProps {
  onInvitationResolved: (invitation: Invitation) => void;
  onUnknownQr: (qrValue: string) => void;
  isLoading?: boolean;
}

export function QrResolverPanel({
  onInvitationResolved,
  onUnknownQr,
  isLoading = false,
}: QrResolverPanelProps) {
  const [qrInput, setQrInput] = useState('');
  const [isResolving, setIsResolving] = useState(false);
  const [apiError, setApiError] = useState<unknown>(null);
  const isResolvingRef = useRef(false);

  const handleResolve = async (qrValue?: string, e?: React.FormEvent) => {
    if (e) e.preventDefault();
    const exactQr = qrValue ?? qrInput;
    if (!exactQr.trim()) return;
    if (isResolvingRef.current) return;

    isResolvingRef.current = true;
    setIsResolving(true);
    setApiError(null);

    try {
      // Exact resolution without uppercase/lowercase normalization
      const invitation = await invitationsService.resolveQr(exactQr);
      onInvitationResolved(invitation);
      setQrInput('');
    } catch (err: any) {
      setApiError(err);
      if (err?.code === 'UNKNOWN_INVITATION' || err?.code === 'NOT_FOUND') {
        onUnknownQr(exactQr);
      }
    } finally {
      isResolvingRef.current = false;
      setIsResolving(false);
    }
  };

  return (
    <div className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-5 shadow-[var(--hg-shadow-soft)] sm:p-6">
      <div className="flex items-center gap-3 border-b border-[var(--hg-line)] pb-5">
        <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-[var(--hg-brand)] text-white">
          <QrCode className="h-4 w-4" aria-hidden="true" />
        </div>
        <div>
          <h2 className="text-sm font-semibold tracking-tight text-[var(--hg-ink)]">
            Résolution & Contrôle de Code QR
          </h2>
          <p className="text-xs leading-5 text-[var(--hg-muted)]">
            Scannez le badge invité ou saisissez sa valeur. La résolution reste
            exacte et sensible à la casse.
          </p>
        </div>
      </div>

      {Boolean(apiError) && (
        <div className="mt-4">
          <StateError
            error={apiError}
            title="Résolution impossible"
            onRetry={() => handleResolve()}
          />
        </div>
      )}

      <div className="mt-5">
        <QrCameraScanner
          disabled={isLoading || isResolving}
          onDetected={(value) => void handleResolve(value)}
        />
      </div>

      <div className="my-6 flex items-center gap-3 text-[11px] font-semibold uppercase tracking-[0.14em] text-[var(--hg-muted)]">
        <span className="h-px flex-1 bg-[var(--hg-line)]" />
        <span>Ou saisir manuellement</span>
        <span className="h-px flex-1 bg-[var(--hg-line)]" />
      </div>

      <form onSubmit={(event) => void handleResolve(undefined, event)} className="space-y-4">
        <div>
          <label
            htmlFor="qrScannerInput"
            className="block text-xs font-semibold uppercase tracking-[0.14em] text-[var(--hg-ink)]"
          >
            Valeur du Code QR exact *
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
              <QrCode className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="qrScannerInput"
              type="text"
              value={qrInput}
              onChange={(e) => setQrInput(e.target.value)}
              disabled={isResolving || isLoading}
              placeholder="ex: I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4"
              className="block min-h-11 w-full rounded-xl border border-[var(--hg-line)] bg-white py-2.5 pl-9 pr-3 font-mono text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none focus:ring-4 focus:ring-[var(--hg-brand)]/10"
              autoFocus
            />
          </div>
          <p className="mt-2 text-[11px] leading-5 text-[var(--hg-muted)]">
            Note de sécurité : la valeur est transmise de manière sécurisée en POST
            au serveur et n'est jamais exposée dans l'URL.
          </p>
        </div>

        <div className="flex items-center justify-end pt-2">
          <button
            type="submit"
            disabled={isResolving || isLoading || !qrInput.trim()}
            className="inline-flex min-h-11 w-full items-center justify-center gap-2 rounded-xl bg-[var(--hg-brand)] px-5 py-2 text-xs font-semibold text-white hover:bg-[var(--hg-brand-strong)] disabled:opacity-60 sm:w-auto"
          >
            {isResolving ? (
              <>
                <Loader2 className="h-3.5 w-3.5 animate-spin" aria-hidden="true" />
                <span>Résolution...</span>
              </>
            ) : (
              <>
                <Search className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Vérifier l'accès</span>
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}
