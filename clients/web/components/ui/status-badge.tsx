import React from 'react';
import { InvitationStatus } from '@/types/invitation.types';

interface StatusBadgeProps {
  status: InvitationStatus | 'ACTIVE' | 'REVOKED' | 'EXPIRED' | 'DRAFT' | 'ARCHIVED' | string;
}

const STATUS_CONFIG: Record<
  string,
  { label: string; dotClass: string; textClass: string }
> = {
  ACTIVE: {
    label: 'Actif',
    dotClass: 'bg-emerald-500',
    textClass: 'text-emerald-800',
  },
  PARTIALLY_USED: {
    label: 'Partiellement admis',
    dotClass: 'bg-amber-500',
    textClass: 'text-amber-800',
  },
  USED: {
    label: 'Totalement admis',
    dotClass: 'bg-blue-500',
    textClass: 'text-blue-800',
  },
  BLOCKED: {
    label: 'Bloqué',
    dotClass: 'bg-rose-500',
    textClass: 'text-rose-800',
  },
  CANCELLED: {
    label: 'Annulé',
    dotClass: 'bg-slate-400',
    textClass: 'text-[var(--hg-muted)] line-through',
  },
  EXPIRED: {
    label: 'Expiré',
    dotClass: 'bg-slate-400',
    textClass: 'text-[var(--hg-muted)]',
  },
  REVOKED: {
    label: 'Révoqué',
    dotClass: 'bg-rose-400',
    textClass: 'text-rose-700',
  },
  DRAFT: {
    label: 'Brouillon',
    dotClass: 'bg-slate-400',
    textClass: 'text-[var(--hg-muted)]',
  },
  ARCHIVED: {
    label: 'Archivé',
    dotClass: 'bg-slate-400',
    textClass: 'text-[var(--hg-muted)]',
  },
};

export function StatusBadge({ status }: StatusBadgeProps) {
  const config = STATUS_CONFIG[status] || {
    label: status,
    dotClass: 'bg-slate-400',
    textClass: 'text-[var(--hg-ink)]',
  };

  return (
    <span className={`inline-flex items-center gap-1.5 text-xs font-medium ${config.textClass}`}>
      <span className={`h-1.5 w-1.5 shrink-0 ${config.dotClass}`} aria-hidden="true" />
      <span>{config.label}</span>
    </span>
  );
}
