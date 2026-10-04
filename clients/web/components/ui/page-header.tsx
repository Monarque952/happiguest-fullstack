import React from 'react';
import Link from 'next/link';
import { ArrowLeft } from 'lucide-react';

interface PageHeaderProps {
  title: string;
  description?: string;
  backHref?: string;
  backLabel?: string;
  actions?: React.ReactNode;
}

export function PageHeader({
  title,
  description,
  backHref,
  backLabel = 'Retour',
  actions,
}: PageHeaderProps) {
  return (
    <div className="border-b border-[var(--hg-line)] bg-[var(--hg-surface-raised)] px-4 py-5 sm:px-6 sm:py-6">
      <div className="flex min-w-0 flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="min-w-0">
          {backHref && (
            <Link
              href={backHref}
              className="mb-2 inline-flex items-center gap-1.5 rounded-lg px-2 py-1 text-xs font-semibold text-[var(--hg-muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
            >
              <ArrowLeft className="h-3.5 w-3.5" aria-hidden="true" />
              {backLabel}
            </Link>
          )}
          <h1 className="break-words text-2xl font-semibold tracking-tight text-[var(--hg-ink)] sm:text-3xl">
            {title}
          </h1>
          {description && (
            <p className="mt-2 max-w-3xl text-sm leading-6 text-[var(--hg-muted)]">{description}</p>
          )}
        </div>
        {actions && (
          <div className="flex w-full min-w-0 flex-col gap-2 sm:w-auto sm:flex-row sm:flex-wrap sm:items-center sm:justify-end">
            {actions}
          </div>
        )}
      </div>
    </div>
  );
}
