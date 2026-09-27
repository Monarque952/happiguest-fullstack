'use client';

import React, { useState } from 'react';
import { QrCode, Search, Loader2 } from 'lucide-react';
import { invitationsService } from '@/lib/api/invitations.service';
import { Invitation } from '@/types/invitation.types';
import { StateError } from '@/components/ui/state-error';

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

  const handleResolve = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    const exactQr = qrInput.trim();
    if (!exactQr) return;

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
      setIsResolving(false);
    }
  };

  return (
    <div className="border border-slate-200 bg-white p-6">
      <div className="flex items-center gap-2 border-b border-slate-200 pb-4">
        <div className="flex h-8 w-8 items-center justify-center border border-slate-900 bg-slate-900 text-white">
          <QrCode className="h-4 w-4" aria-hidden="true" />
        </div>
        <div>
          <h2 className="text-sm font-bold uppercase tracking-wider text-slate-900">
            Résolution & Contrôle de Code QR
          </h2>
          <p className="text-xs text-slate-500">
            Saisie ou scan direct du badge invité. Résolution exacte et
            sensible à la casse.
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

      <form onSubmit={handleResolve} className="mt-5 space-y-4">
        <div>
          <label
            htmlFor="qrScannerInput"
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
          >
            Valeur du Code QR exact *
          </label>
          <div className="relative mt-1.5">
            <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-slate-400">
              <QrCode className="h-4 w-4" aria-hidden="true" />
            </span>
            <input
              id="qrScannerInput"
              type="text"
              value={qrInput}
              onChange={(e) => setQrInput(e.target.value)}
              disabled={isResolving || isLoading}
              placeholder="ex: I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4"
              className="block w-full border border-slate-300 bg-white py-2.5 pl-9 pr-3 font-mono text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:outline-none"
              autoFocus
            />
          </div>
          <p className="mt-1 text-[11px] text-slate-500">
            Note de sécurité : la valeur est transmise de manière sécurisée en POST
            au serveur et n'est jamais exposée dans l'URL.
          </p>
        </div>

        <div className="flex items-center justify-between pt-2">
          <button
            type="button"
            onClick={() =>
              setQrInput('I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4')
            }
            className="text-[11px] font-mono text-slate-500 hover:text-slate-800 underline"
          >
            Tester QR de référence
          </button>

          <button
            type="submit"
            disabled={isResolving || isLoading || !qrInput.trim()}
            className="inline-flex min-h-11 w-full items-center justify-center gap-2 border border-slate-900 bg-slate-900 px-5 py-2 text-xs font-semibold uppercase tracking-wider text-white hover:bg-slate-800 disabled:opacity-60 sm:w-auto"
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
