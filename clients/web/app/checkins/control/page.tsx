'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { CheckCircle2, RotateCcw, ArrowLeft, History } from 'lucide-react';
import { Invitation } from '@/types/invitation.types';
import { CheckInResponse } from '@/types/checkin.types';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { QrResolverPanel } from '@/components/checkins/qr-resolver-panel';
import { CheckinActionPanel } from '@/components/checkins/checkin-action-panel';
import { AccessRefusalPanel } from '@/components/checkins/access-refusal-panel';

export default function AccessControlPage() {
  const [resolvedInvitation, setResolvedInvitation] = useState<Invitation | null>(
    null
  );
  const [unknownQrValue, setUnknownQrValue] = useState<string | null>(null);
  const [showRefusalPanel, setShowRefusalPanel] = useState(false);
  const [lastCheckinResult, setLastCheckinResult] =
    useState<CheckInResponse | null>(null);

  const handleReset = () => {
    setResolvedInvitation(null);
    setUnknownQrValue(null);
    setShowRefusalPanel(false);
    setLastCheckinResult(null);
  };

  const handleInvitationResolved = (invitation: Invitation) => {
    setResolvedInvitation(invitation);
    setUnknownQrValue(null);
    setShowRefusalPanel(false);
    setLastCheckinResult(null);
  };

  const handleUnknownQr = (qr: string) => {
    setUnknownQrValue(qr);
    setResolvedInvitation(null);
  };

  const handleCheckinSuccess = (response: CheckInResponse) => {
    setLastCheckinResult(response);
    setResolvedInvitation(null);
  };

  return (
    <AppLayout>
      <PageHeader
        title="Poste de Contrôle d'Accès & Scanner QR"
        description="Résolution instantanée, vérification des capacités et validation d'admission."
        actions={
          <div className="flex w-full flex-col gap-2 sm:w-auto sm:flex-row sm:flex-wrap">
            <Link
              href="/checkins"
              className="inline-flex min-h-10 w-full items-center justify-center gap-1.5 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] sm:w-auto"
            >
              <History className="h-3.5 w-3.5" aria-hidden="true" />
              Consulter l'historique
            </Link>
          </div>
        }
      />

      <div className="mt-6 max-w-3xl space-y-6">
        {/* Success Banner */}
        {lastCheckinResult && (
          <div
            role="status"
            className="border border-emerald-300 bg-emerald-50 p-6 text-emerald-950"
          >
            <div className="flex items-center justify-between border-b border-emerald-200 pb-3">
              <div className="flex items-center gap-2">
                <CheckCircle2 className="h-5 w-5 text-emerald-600" aria-hidden="true" />
                <h3 className="text-sm font-bold uppercase tracking-wider text-emerald-950">
                  Admission validée avec succès !
                </h3>
              </div>
              <span className="font-mono text-xs text-emerald-700">
                Check-in ID : {lastCheckinResult.checkInId.slice(0, 8)}…
              </span>
            </div>

            <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-3 text-xs">
              <div>
                <span className="text-emerald-700">Personnes admises :</span>
                <div className="font-mono text-xl font-bold text-emerald-950">
                  {lastCheckinResult.persons}
                </div>
              </div>

              <div>
                <span className="text-emerald-700">Total cumulé admis :</span>
                <div className="font-mono text-xl font-bold text-emerald-950">
                  {lastCheckinResult.admittedCount}
                </div>
              </div>

              <div>
                <span className="text-emerald-700">Capacité restante :</span>
                <div className="font-mono text-xl font-bold text-emerald-950">
                  {lastCheckinResult.remainingCount}
                </div>
              </div>
            </div>

            <div className="mt-5 flex justify-end">
              <button
                type="button"
                onClick={handleReset}
                className="border border-emerald-800 bg-emerald-800 px-4 py-2 text-xs font-semibold uppercase tracking-wider text-white hover:bg-emerald-900"
              >
                Passer au scan suivant
              </button>
            </div>
          </div>
        )}

        {/* Refusal Panel */}
        {showRefusalPanel ? (
          <AccessRefusalPanel
            invitation={resolvedInvitation}
            unknownQr={unknownQrValue}
            onSuccess={handleReset}
            onCancel={() => setShowRefusalPanel(false)}
          />
        ) : resolvedInvitation ? (
          /* Check-in Admission Action Panel */
          <CheckinActionPanel
            invitation={resolvedInvitation}
            onSuccess={handleCheckinSuccess}
            onRefuseAccess={() => setShowRefusalPanel(true)}
            onReset={handleReset}
          />
        ) : (
          /* QR Code Scanner / Resolver */
          <>
            <QrResolverPanel
              onInvitationResolved={handleInvitationResolved}
              onUnknownQr={handleUnknownQr}
            />

            {unknownQrValue && (
              <div className="border border-rose-300 bg-rose-50 p-4 text-xs text-rose-900">
                <p className="font-semibold">
                  Le code QR présenté n'a pas été reconnu par le serveur.
                </p>
                <div className="mt-3 flex gap-2">
                  <button
                    type="button"
                    onClick={() => setShowRefusalPanel(true)}
                    className="border border-rose-700 bg-rose-700 px-3 py-1.5 text-xs font-semibold uppercase text-white hover:bg-rose-800"
                  >
                    Consigner un refus officiel
                  </button>
                  <button
                    type="button"
                    onClick={handleReset}
                    className="border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs text-[var(--hg-ink)] hover:bg-[var(--hg-brand-soft)]"
                  >
                    Réessayer avec un autre code
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </AppLayout>
  );
}
