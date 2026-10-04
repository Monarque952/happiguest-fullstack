'use client';

import React, { useState } from 'react';
import { Filter, X } from 'lucide-react';

interface AuditFiltersProps {
  initialAction?: string;
  onFilter: (action?: string) => void;
  isLoading?: boolean;
}

export function AuditFilters({
  initialAction = '',
  onFilter,
  isLoading = false,
}: AuditFiltersProps) {
  const [action, setAction] = useState(initialAction);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onFilter(action.trim() || undefined);
  };

  const handleReset = () => {
    setAction('');
    onFilter(undefined);
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="flex flex-col gap-2 border border-[var(--hg-line)] bg-white p-4 sm:flex-row sm:items-center sm:justify-between"
    >
      <div className="flex-1">
        <label htmlFor="audit-action-filter" className="sr-only">
          Filtrer par type d'action
        </label>
        <div className="relative">
          <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
            <Filter className="h-4 w-4" aria-hidden="true" />
          </span>
          <input
            id="audit-action-filter"
            type="text"
            value={action}
            onChange={(e) => setAction(e.target.value)}
            placeholder="Filtrer par action (ex: LOGIN, INVITATION_CREATED, CHECKIN_CREATED...)"
            className="w-full border border-[var(--hg-line)] bg-white py-2 pl-9 pr-8 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none"
          />
          {action && (
            <button
              type="button"
              onClick={handleReset}
              className="absolute inset-y-0 right-0 flex items-center pr-2.5 text-[var(--hg-muted)] hover:text-[var(--hg-ink)]"
              aria-label="Effacer le filtre"
            >
              <X className="h-3.5 w-3.5" aria-hidden="true" />
            </button>
          )}
        </div>
      </div>

      <div className="flex items-center gap-2">
        <button
          type="submit"
          disabled={isLoading}
          className="border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-4 py-2 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-60"
        >
          {isLoading ? 'Filtrage...' : 'Filtrer'}
        </button>
      </div>
    </form>
  );
}
