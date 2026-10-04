'use client';

import React, { useState } from 'react';
import { Copy, Check, ShieldAlert, QrCode } from 'lucide-react';
import { useAuth } from '@/context/auth-context';

interface QrDisplayProps {
  qrValue: string | null | undefined;
  className?: string;
  showAdminBadge?: boolean;
}

export function QrDisplay({
  qrValue,
  className = '',
  showAdminBadge = true,
}: QrDisplayProps) {
  const { hasRole } = useAuth();
  const isAdmin = hasRole('ADMIN');
  const [copied, setCopied] = useState(false);

  // If user is not admin or qrValue is missing, mask it
  if (!qrValue || !isAdmin) {
    const maskedText = qrValue
      ? `${qrValue.slice(0, 5)}••••••••••••${qrValue.slice(-4)}`
      : 'Identifiant QR protégé';

    return (
      <div
        className={`inline-flex items-center gap-2 font-mono text-xs text-[var(--hg-muted)] ${className}`}
        title="Code QR masqué pour les rôles non-administrateurs"
      >
        <QrCode className="h-3.5 w-3.5 text-[var(--hg-muted)]" aria-hidden="true" />
        <span className="select-none tracking-wider">{maskedText}</span>
        {showAdminBadge && (
          <span className="text-[10px] text-[var(--hg-muted)]">
            (réservé ADMIN)
          </span>
        )}
      </div>
    );
  }

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(qrValue);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      // Fallback
    }
  };

  return (
    <div className={`flex min-w-0 max-w-full flex-wrap items-center gap-2 ${className}`}>
      <span className="min-w-0 max-w-full break-all font-mono text-xs font-semibold text-[var(--hg-ink)] select-all">
        {qrValue}
      </span>
      <button
        type="button"
        onClick={handleCopy}
        className="inline-flex items-center gap-1 border border-[var(--hg-line)] bg-white px-2 py-0.5 text-[11px] font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)]"
        title="Copier le code QR exact"
        aria-label="Copier le code QR"
      >
        {copied ? (
          <>
            <Check className="h-3 w-3 text-emerald-600" aria-hidden="true" />
            <span className="text-emerald-700">Copié</span>
          </>
        ) : (
          <>
            <Copy className="h-3 w-3 text-[var(--hg-muted)]" aria-hidden="true" />
            <span>Copier</span>
          </>
        )}
      </button>
    </div>
  );
}
