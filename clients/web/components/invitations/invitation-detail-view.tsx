'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import {
  Edit2,
  ShieldAlert,
  CheckCircle,
  Ban,
  User,
  Phone,
  Grid3X3,
  FileText,
  Clock,
} from 'lucide-react';
import { Invitation } from '@/types/invitation.types';
import { StatusBadge } from '@/components/ui/status-badge';
import { QrDisplay } from '@/components/ui/qr-display';
import { ConfirmActionPanel } from '@/components/ui/confirm-action-panel';
import { useAuth } from '@/context/auth-context';

interface InvitationDetailViewProps {
  invitation: Invitation;
  onBlock: (reason: string) => Promise<void>;
  onUnblock: (reason: string) => Promise<void>;
  onCancel: (reason: string) => Promise<void>;
  isLoadingAction?: boolean;
}

export function InvitationDetailView({
  invitation,
  onBlock,
  onUnblock,
  onCancel,
  isLoadingAction = false,
}: InvitationDetailViewProps) {
  const { hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN');
  const isSupervisorOrAdmin = hasRole(['SUPERVISOR', 'ADMIN']);

  const [activeAction, setActiveAction] = useState<
    'block' | 'unblock' | 'cancel' | null
  >(null);
  const [reason, setReason] = useState('');

  const isTerminal = invitation.status === 'CANCELLED';
  const isBlocked = invitation.status === 'BLOCKED';

  const handleConfirmAction = async () => {
    if (!reason.trim()) return;
    if (activeAction === 'block') {
      await onBlock(reason.trim());
    } else if (activeAction === 'unblock') {
      await onUnblock(reason.trim());
    } else if (activeAction === 'cancel') {
      await onCancel(reason.trim());
    }
    setActiveAction(null);
    setReason('');
  };

  return (
    <div className="space-y-6">
      {/* Top Banner / Summary */}
      <div className="border border-[var(--hg-line)] bg-white p-6">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between border-b border-[var(--hg-line)] pb-5">
          <div>
            <div className="flex items-center gap-2">
              <h2 className="text-lg font-bold text-[var(--hg-ink)]">
                {invitation.displayName}
              </h2>
              <StatusBadge status={invitation.status} />
            </div>
            <p className="mt-1 break-all font-mono text-xs text-[var(--hg-muted)]">
              ID Système : {invitation.id}
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {isAdmin && !isTerminal && (
              <Link
                href={`/invitations/${invitation.id}/edit`}
                className="inline-flex items-center gap-1.5 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)]"
              >
                <Edit2 className="h-3.5 w-3.5" aria-hidden="true" />
                Modifier
              </Link>
            )}

            {isSupervisorOrAdmin && !isTerminal && (
              <>
                {isBlocked ? (
                  <button
                    type="button"
                    onClick={() => setActiveAction('unblock')}
                    className="inline-flex items-center gap-1.5 border border-emerald-300 bg-emerald-50 px-3 py-1.5 text-xs font-medium text-emerald-800 hover:bg-emerald-100"
                  >
                    <CheckCircle className="h-3.5 w-3.5" aria-hidden="true" />
                    Débloquer
                  </button>
                ) : (
                  <button
                    type="button"
                    onClick={() => setActiveAction('block')}
                    className="inline-flex items-center gap-1.5 border border-amber-300 bg-amber-50 px-3 py-1.5 text-xs font-medium text-amber-800 hover:bg-amber-100"
                  >
                    <ShieldAlert className="h-3.5 w-3.5" aria-hidden="true" />
                    Bloquer
                  </button>
                )}
              </>
            )}

            {isAdmin && !isTerminal && (
              <button
                type="button"
                onClick={() => setActiveAction('cancel')}
                className="inline-flex items-center gap-1.5 border border-rose-300 bg-rose-50 px-3 py-1.5 text-xs font-medium text-rose-800 hover:bg-rose-100"
              >
                <Ban className="h-3.5 w-3.5" aria-hidden="true" />
                Annuler
              </button>
            )}
          </div>
        </div>

        {/* Action confirmation panel (inline without modal) */}
        {activeAction && (
          <div className="mt-5">
            <ConfirmActionPanel
              title={
                activeAction === 'block'
                  ? "Bloquer l'invitation"
                  : activeAction === 'unblock'
                  ? "Débloquer l'invitation"
                  : "Annuler définitivement l'invitation"
              }
              description={
                activeAction === 'cancel'
                  ? "Attention : L'annulation est irréversible. L'accès sera définitivement refusé et l'invitation ne pourra plus être réactivée."
                  : "Veuillez renseigner un motif pour consigner l'opération dans le journal d'audit de sécurité."
              }
              confirmLabel={
                activeAction === 'block'
                  ? 'Confirmer le blocage'
                  : activeAction === 'unblock'
                  ? 'Confirmer le déblocage'
                  : "Confirmer l'annulation définitive"
              }
              isDestructive={activeAction === 'cancel' || activeAction === 'block'}
              isLoading={isLoadingAction}
              onConfirm={handleConfirmAction}
              onCancel={() => {
                setActiveAction(null);
                setReason('');
              }}
            >
              <div className="mt-2">
                <label
                  htmlFor="actionReason"
                  className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
                >
                  Motif obligatoire *
                </label>
                <input
                  id="actionReason"
                  type="text"
                  value={reason}
                  onChange={(e) => setReason(e.target.value)}
                  placeholder="ex: Perte de badge, comportement inapproprié, annulation par l'hôte..."
                  className="mt-1 block w-full border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none"
                  autoFocus
                />
              </div>
            </ConfirmActionPanel>
          </div>
        )}

        {/* Grid info */}
        <div className="mt-5 grid grid-cols-1 gap-6 sm:grid-cols-3">
          <div className="border border-[var(--hg-line)] p-4">
            <span className="text-[11px] font-semibold uppercase tracking-wider text-[var(--hg-muted)]">
              Type & Capacité
            </span>
            <div className="mt-2 font-mono text-base font-bold text-[var(--hg-ink)]">
              {invitation.type}
            </div>
            <div className="mt-1 text-xs text-[var(--hg-muted)]">
              Capacité totale :{' '}
              <span className="font-bold text-[var(--hg-ink)]">
                {invitation.capacity}
              </span>{' '}
              personne(s)
            </div>
          </div>

          <div className="border border-[var(--hg-line)] p-4">
            <span className="text-[11px] font-semibold uppercase tracking-wider text-[var(--hg-muted)]">
              Contrôle d'accès & Fréquentation
            </span>
            <div className="mt-2 flex items-baseline gap-2 font-mono">
              <span className="text-xl font-bold text-[var(--hg-ink)]">
                {invitation.admittedCount}
              </span>
              <span className="text-xs text-[var(--hg-muted)]">admises</span>
              <span className="text-[var(--hg-muted)]">/</span>
              <span className="text-xl font-bold text-[var(--hg-ink)]">
                {invitation.remainingCount}
              </span>
              <span className="text-xs text-[var(--hg-muted)]">restantes</span>
            </div>
          </div>

          <div className="border border-[var(--hg-line)] p-4">
            <span className="text-[11px] font-semibold uppercase tracking-wider text-[var(--hg-muted)]">
              Identifiant Code QR
            </span>
            <div className="mt-2 min-w-0">
              <QrDisplay qrValue={invitation.qrValue} />
            </div>
          </div>
        </div>

        {/* Extra Metadata */}
        <div className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-3 border-t border-[var(--hg-line)] pt-5 text-xs">
          <div className="flex min-w-0 items-center gap-2">
            <Grid3X3 className="h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
            <span className="text-[var(--hg-muted)]">Table :</span>
            <span className="min-w-0 break-words font-semibold text-[var(--hg-ink)]">
              {invitation.tableName || 'Aucune table assignée'}
            </span>
          </div>

          <div className="flex min-w-0 items-center gap-2">
            <Phone className="h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
            <span className="text-[var(--hg-muted)]">Téléphone :</span>
            <span className="min-w-0 break-all font-mono font-medium text-[var(--hg-ink)]">
              {invitation.phone || 'Non renseigné'}
            </span>
          </div>

          <div className="flex min-w-0 items-center gap-2">
            <FileText className="h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
            <span className="text-[var(--hg-muted)]">Notes :</span>
            <span className="min-w-0 break-words text-[var(--hg-ink)]">{invitation.notes || 'Aucune note'}</span>
          </div>
        </div>
      </div>

      {/* Guests table */}
      <div className="border border-[var(--hg-line)] bg-white">
        <div className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] px-5 py-3">
          <h3 className="text-xs font-bold uppercase tracking-wider text-[var(--hg-ink)]">
            Invités nominatifs rattachés ({invitation.guests?.length || 0})
          </h3>
        </div>

        {invitation.guests && invitation.guests.length > 0 ? (
          <div className="responsive-data-scroll overflow-x-auto">
            <table className="min-w-[40rem] w-full text-left text-xs border-collapse">
              <thead>
                <tr className="border-b border-[var(--hg-line)] bg-white text-[var(--hg-muted)] uppercase tracking-wider font-semibold">
                  <th scope="col" className="px-5 py-2.5">
                    Nom & Prénom
                  </th>
                  <th scope="col" className="px-5 py-2.5">
                    ID Invité
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--hg-line)]">
                {invitation.guests.map((guest) => (
                  <tr key={guest.id} className="hover:bg-[var(--hg-surface)]">
                    <td className="px-5 py-2.5 font-medium text-[var(--hg-ink)] flex items-center gap-2">
                      <User className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
                      {guest.name}
                    </td>
                    <td className="break-all px-5 py-2.5 font-mono text-[11px] text-[var(--hg-muted)]">
                      {guest.id}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="p-6 text-center text-xs text-[var(--hg-muted)]">
            Aucun nom d'invité nominatif n'a été spécifié. L'admission sera
            validée selon la capacité numérique.
          </div>
        )}
      </div>
    </div>
  );
}
